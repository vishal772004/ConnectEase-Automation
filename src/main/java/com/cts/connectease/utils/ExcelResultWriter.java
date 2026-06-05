package com.cts.connectease.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class ExcelResultWriter {

    private ExcelResultWriter() {}

    private static final String TEMPLATE_PATH =
            "src/test/resources/testdata/ConnectEase_Test_Suite.xlsx";

    private static final String OUTPUT_DIR  = "test-output";
    private static final String OUTPUT_FILE = OUTPUT_DIR + "/ConnectEase_TestResults.xlsx";

    private static final String SHEET_UI = "testng.xml — Full UI Suite"; 

    private static final int HEADER_ROW = 1; 

    private static final int COL_TC_ID   = 0;  
    private static final int COL_CLASS   = 2;  
    private static final int COL_TC_NAME = 3;  
    private static final int COL_STATUS  = 11; 
    private static final int COL_ACTUAL  = 12; 

    private static final List<ResultRow> BUFFER = new ArrayList<>();

    public static synchronized void record(
            String suite,
            String className,
            String methodName,
            String description,
            String status,
            String actualResult,
            long   durationMs) {

        BUFFER.add(new ResultRow(className, methodName, description, status, actualResult));
    }

    public static synchronized void flush(
            int    passed,
            int    failed,
            int    skipped,
            String suiteName) {

        if (BUFFER.isEmpty()) return;

        try {
            Files.createDirectories(Paths.get(OUTPUT_DIR));

            byte[] templateBytes = Files.readAllBytes(Paths.get(TEMPLATE_PATH));

            try (Workbook wb = new XSSFWorkbook(new java.io.ByteArrayInputStream(templateBytes))) {

                Sheet sheet = findUiSheet(wb);
                if (sheet == null) {
                    System.err.println(
                        "[ExcelResultWriter] Sheet '" + SHEET_UI +
                        "' not found — available: " + listSheets(wb));
                    return;
                }

                CellStyle passStyle   = statusStyle(wb, IndexedColors.LIGHT_GREEN);
                CellStyle failStyle   = statusStyle(wb, IndexedColors.ROSE);
                CellStyle skipStyle   = statusStyle(wb, IndexedColors.LIGHT_YELLOW);
                CellStyle actualStyle = actualStyle(wb);

                Row headerRow = sheet.getRow(HEADER_ROW);
                if (headerRow != null) {
                    Cell hCell = headerRow.getCell(COL_ACTUAL);
                    if (hCell == null) hCell = headerRow.createCell(COL_ACTUAL);
                    if (hCell.getStringCellValue().isEmpty()) {
                        hCell.setCellValue("Actual Result");
                        
                        Cell statusHdr = headerRow.getCell(COL_STATUS);
                        if (statusHdr != null) hCell.setCellStyle(statusHdr.getCellStyle());
                    }
                }
                sheet.setColumnWidth(COL_ACTUAL, 60 * 256);

                int written = 0;
                for (int r = HEADER_ROW + 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;

                    String tcClass = str(row.getCell(COL_CLASS));
                    if (tcClass.isEmpty()) continue;

                    String tcId   = str(row.getCell(COL_TC_ID));
                    String tcName = str(row.getCell(COL_TC_NAME));

                    ResultRow match = bestMatch(tcId, tcClass, tcName);
                    if (match == null) continue;

                    Cell statusCell = row.getCell(COL_STATUS);
                    if (statusCell == null) statusCell = row.createCell(COL_STATUS);
                    statusCell.setCellValue(match.status);
                    statusCell.setCellStyle(
                            "PASS".equals(match.status) ? passStyle :
                            "FAIL".equals(match.status) ? failStyle : skipStyle);

                    Cell actualCell = row.getCell(COL_ACTUAL);
                    if (actualCell == null) actualCell = row.createCell(COL_ACTUAL);
                    actualCell.setCellValue(match.actualResult);
                    actualCell.setCellStyle(actualStyle);

                    written++;
                }

                List<ResultRow> apiRows = BUFFER.stream()
                        .filter(rr -> rr.className.endsWith("ApiTest"))
                        .collect(Collectors.toList());

                if (!apiRows.isEmpty()) {
                    
                    String API_SHEET = "API Test Results";
                    int existingIdx = wb.getSheetIndex(API_SHEET);
                    if (existingIdx >= 0) wb.removeSheetAt(existingIdx);
                    Sheet apiSheet = wb.createSheet(API_SHEET);

                    CellStyle hdrStyle = statusStyle(wb, IndexedColors.GREY_25_PERCENT);
                    String[] hdrs = {"#", "TC-ID", "Test Class", "Method Name",
                                     "Description", "Status", "Actual Result"};
                    Row apiHdr = apiSheet.createRow(0);
                    for (int c = 0; c < hdrs.length; c++) {
                        Cell cell = apiHdr.createCell(c);
                        cell.setCellValue(hdrs[c]);
                        cell.setCellStyle(hdrStyle);
                    }

                    int rowNum = 1;
                    for (ResultRow rr : apiRows) {
                        Row row = apiSheet.createRow(rowNum);
                        row.createCell(0).setCellValue(rowNum);
                        row.createCell(1).setCellValue(extractTcId(rr.description));
                        row.createCell(2).setCellValue(rr.className);
                        row.createCell(3).setCellValue(rr.methodName);
                        row.createCell(4).setCellValue(rr.description);

                        Cell sc = row.createCell(5);
                        sc.setCellValue(rr.status);
                        sc.setCellStyle(
                                "PASS".equals(rr.status) ? passStyle :
                                "FAIL".equals(rr.status) ? failStyle : skipStyle);

                        Cell ac = row.createCell(6);
                        ac.setCellValue(rr.actualResult);
                        ac.setCellStyle(actualStyle);

                        rowNum++;
                    }

                    for (int c = 0; c < hdrs.length; c++) {
                        apiSheet.autoSizeColumn(c);
                    }

                    written += apiRows.size();
                    System.out.println("[ExcelResultWriter] API Test Results sheet written: "
                            + apiRows.size() + " rows → sheet '" + API_SHEET + "'");
                }

                try (FileOutputStream out = new FileOutputStream(OUTPUT_FILE)) {
                    wb.write(out);
                }

                System.out.printf(
                    "[ExcelResultWriter] Saved → %s  " +
                    "(rows updated: %d | PASS=%d FAIL=%d SKIP=%d)%n",
                    new File(OUTPUT_FILE).getAbsolutePath(),
                    written, passed, failed, skipped);
            }

        } catch (Exception e) {
            System.err.println("[ExcelResultWriter] ERROR: " + e.getMessage());
            e.printStackTrace(System.err);
        } finally {
            BUFFER.clear();
        }
    }

    private static ResultRow bestMatch(String tcId, String tcClass, String tcName) {
        ResultRow best  = null;
        int       bestScore = 0;

        for (ResultRow r : BUFFER) {
            if (!tcClass.equalsIgnoreCase(r.className)) continue;
            int score = score(tcId, tcName, r.description, r.methodName);
            if (score > bestScore) {
                bestScore = score;
                best = r;
            }
        }
        return bestScore >= 1 ? best : null;
    }

    private static int score(String tcId, String tcName,
                              String description, String methodName) {

        if (!tcId.isBlank()) {
            String nId   = tcId  .replaceAll("[\\-_\\s]+", "-").toLowerCase();
            String nDesc = description.replaceAll("[\\-_\\s]+", "-").toLowerCase();
            if (nDesc.contains(nId)) return 100;
        }

        String haystack = (description + " " + methodName).toLowerCase();
        int matches = 0;
        for (String word : tcName.toLowerCase().split("[^a-z0-9]+")) {
            if (word.length() > 3 && !STOP_WORDS.contains(word)
                    && haystack.contains(word)) {
                matches++;
            }
        }
        return matches;
    }

    private static final java.util.Set<String> STOP_WORDS = java.util.Set.of(
            "test", "page", "that", "with", "should", "when", "from",
            "this", "have", "been", "will", "show", "does", "into");

    private static final Pattern TC_ID_PATTERN =
            Pattern.compile("CE-[A-Z]+-TC\\d+");

    private static String extractTcId(String description) {
        if (description == null || description.isEmpty()) return "";
        Matcher m = TC_ID_PATTERN.matcher(description);
        return m.find() ? m.group() : "";
    }

    private static CellStyle statusStyle(Workbook wb, IndexedColors bg) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont();
        f.setFontName("Arial");
        f.setBold(true);
        s.setFont(f);
        s.setFillForegroundColor(bg.getIndex());
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
        return s;
    }

    private static CellStyle actualStyle(Workbook wb) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont();
        f.setFontName("Arial");
        s.setFont(f);
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        s.setWrapText(false);
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
        return s;
    }

    private static Sheet findUiSheet(Workbook wb) {
        
        Sheet s = wb.getSheet(SHEET_UI);
        if (s != null) return s;
        
        for (int i = 0; i < wb.getNumberOfSheets(); i++) {
            if (wb.getSheetName(i).contains("Full UI")) return wb.getSheetAt(i);
        }
        return null;
    }

    private static String listSheets(Workbook wb) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < wb.getNumberOfSheets(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(wb.getSheetName(i));
        }
        return sb.append("]").toString();
    }

    private static String str(Cell cell) {
        if (cell == null) return "";
        DataFormatter fmt = new DataFormatter();
        return fmt.formatCellValue(cell).trim();
    }

    private static final class ResultRow {
        final String className;
        final String methodName;
        final String description;
        final String status;
        final String actualResult;

        ResultRow(String className, String methodName, String description,
                  String status, String actualResult) {
            this.className    = className    == null ? "" : className;
            this.methodName   = methodName   == null ? "" : methodName;
            this.description  = description  == null ? "" : description;
            this.status       = status       == null ? "" : status;
            
            String ar = actualResult == null ? "" : actualResult;
            this.actualResult = ar.length() > 500 ? ar.substring(0, 500) + "…" : ar;
        }
    }

}
