package com.cts.connectease.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ExcelUtils {

    private static final String DATA_FILE = "testdata/ConnectEase_TestData.xlsx";

    private ExcelUtils() {}

    public static String get(String sheetName, String key) {
        Map<String, String> map = getSheet(sheetName);
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        throw new IllegalArgumentException(
            "Key '" + key + "' not found in sheet '" + sheetName + "' of " + DATA_FILE);
    }

    public static Map<String, String> getSheet(String sheetName) {
        try (InputStream in = openStream();
             Workbook wb   = new XSSFWorkbook(in)) {

            Sheet sheet = wb.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException(
                    "Sheet '" + sheetName + "' not found in " + DATA_FILE +
                    ". Available sheets: " + listSheets(wb));
            }

            Map<String, String> result = new LinkedHashMap<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {   
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String k = cellText(row, 0);
                String v = cellText(row, 1);
                if (!k.isEmpty()) result.put(k, v);
            }
            return result;

        } catch (IllegalArgumentException iae) {
            throw iae;
        } catch (Exception e) {
            throw new RuntimeException("Failed to read sheet '" + sheetName +
                "' from " + DATA_FILE + ": " + e.getMessage(), e);
        }
    }

    public static Object[][] asDataProvider(String sheetName) {
        Map<String, String> map = getSheet(sheetName);
        Object[][] arr = new Object[map.size()][2];
        int i = 0;
        for (Map.Entry<String, String> e : map.entrySet()) {
            arr[i][0] = e.getKey();
            arr[i][1] = e.getValue();
            i++;
        }
        return arr;
    }

    public static Object[][] asRowDataProvider(String sheetName) {
        Map<String, String> map = getSheet(sheetName);
        Object[] values = map.values().toArray(new Object[0]);
        return new Object[][] { values };
    }

    private static InputStream openStream() {
        
        ClassLoader ctx = Thread.currentThread().getContextClassLoader();
        InputStream in = null;
        if (ctx != null) in = ctx.getResourceAsStream(DATA_FILE);
        
        if (in == null) in = ExcelUtils.class.getClassLoader().getResourceAsStream(DATA_FILE);
        
        if (in == null) in = ExcelUtils.class.getResourceAsStream("/" + DATA_FILE);

        if (in == null) {
            throw new IllegalStateException(
                DATA_FILE + " not found on classpath.\n" +
                "Make sure src/test/resources/testdata/ConnectEase_TestData.xlsx " +
                "exists and the project has been compiled (mvn test-compile).");
        }
        return in;
    }

    private static String cellText(Row row, int col) {
        Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return "";
        DataFormatter fmt = new DataFormatter();
        return fmt.formatCellValue(cell).trim();
    }

    private static String listSheets(Workbook wb) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < wb.getNumberOfSheets(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(wb.getSheetName(i));
        }
        return sb.append("]").toString();
    }
}
