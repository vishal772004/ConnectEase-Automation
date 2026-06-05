package com.cts.connectease.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public class CreateTestDataExcel {

    public static void main(String[] args) throws Exception {

        String outPath = resolveOutputPath();
        System.out.println("Writing test data Excel to: " + outPath);

        try (Workbook wb = new XSSFWorkbook()) {

            CellStyle headerStyle = buildHeaderStyle(wb);

            addSheet(wb, headerStyle, "SharedData", kv(
                "valid.email",     "navya@gmail.com",
                "valid.password",  "123",
                "invalid.email",   "wronguser@example.com",
                "invalid.password","WrongPass@000",
                "signup.name",     "Navya",
                "signup.phone",    "9876543210",
                "signup.password", "navya@test.com"
            ));

            addSheet(wb, headerStyle, "Login", kv(
                "Email",    "wrong@email.com",
                "Password", "wrongpassword"
            ));

            addSheet(wb, headerStyle, "SignupInvalidEmail", kv(
                "InvalidEmail", "not-an-email@@bad"
            ));
            addSheet(wb, headerStyle, "SignupWeakPassword", kv(
                "WeakPassword", "123"
            ));
            addSheet(wb, headerStyle, "SignupVendor", kv(
                "VendorName",  "Navya Vendor",
                "VendorPhone", "9123456780"
            ));

            addSheet(wb, headerStyle, "AIChat_TC002", kv(
                "Query", "I need a plumber in my area"
            ));
            addSheet(wb, headerStyle, "AIChat_TC003", kv(
                "Query", "Recommend home cleaning services near me"
            ));
            addSheet(wb, headerStyle, "AIChat_TC004", kv(
                "InitialQuery",  "I need a plumber",
                "FollowupQuery", "What is the price range?"
            ));

            addSheet(wb, headerStyle, "HomePage", kv(
                "SearchKeyword", "Find PG near OMR"
            ));

            addSheet(wb, headerStyle, "Profile_Update", kv(
                "FullName", "Nav Updated Name",
                "Phone",    "9988776655"
            ));
            addSheet(wb, headerStyle, "Profile_MismatchPwd", kv(
                "NewPassword",     "newPass123!",
                "ConfirmPassword", "differentPass999"
            ));
            addSheet(wb, headerStyle, "Profile_WrongPwd", kv(
                "CurrentPassword", "wrongPass123",
                "NewPassword",     "newPass123!",
                "ConfirmPassword", "newPass123!"
            ));

            addSheet(wb, headerStyle, "Review_Guest", kv(
                "ReviewText", "Test review from guest user",
                "StarRating", "5"
            ));
            addSheet(wb, headerStyle, "Review_Valid", kv(
                "ReviewText", "Excellent service! Highly recommended.",
                "StarRating", "5"
            ));

            addSheet(wb, headerStyle, "Filter_Plumber", kv(
                "Category", "Plumber"
            ));
            addSheet(wb, headerStyle, "Filter_PG", kv(
                "Category", "PG"
            ));
            addSheet(wb, headerStyle, "Filter_SortPrice", kv(
                "SortOption", "Price Low to High"
            ));
            addSheet(wb, headerStyle, "Filter_City", kv(
                "City", "Hyderabad"
            ));

            addSheet(wb, headerStyle, "Vendor_ValidService", kv(
                "NamePrefix",   "Selenium Test Service",
                "Price",        "299",
                "Description",  "Test service created by Selenium automation",
                "ImageUrl",     "https://placehold.co/400x300"
            ));
            addSheet(wb, headerStyle, "Vendor_NoImage", kv(
                "NamePrefix", "No-Image Service",
                "Price",      "150"
            ));

            addSheet(wb, headerStyle, "Forum_Category", kv(
                "Category", "General"
            ));
            addSheet(wb, headerStyle, "Forum_EditPost", kv(
                "TitlePrefix", "Updated Post"
            ));

            addSheet(wb, headerStyle, "Chat_Message", kv(
                "MessagePrefix", "Selenium automated test message"
            ));

            new File(outPath).getParentFile().mkdirs();
            try (FileOutputStream fos = new FileOutputStream(outPath)) {
                wb.write(fos);
            }
            System.out.println("Done. Sheets written: " + wb.getNumberOfSheets());
        }
    }

    private static String resolveOutputPath() {
        
        String cwd = System.getProperty("user.dir");
        String rel = "src/test/resources/testdata/ConnectEase_TestData.xlsx";
        File candidate = new File(cwd, rel);
        
        if (!candidate.getParentFile().exists()) {
            candidate = new File(cwd, "ConnectEase-Automation/" + rel);
        }
        return candidate.getAbsolutePath();
    }

    private static void addSheet(Workbook wb, CellStyle headerStyle,
                                  String sheetName, Map<String, String> data) {
        Sheet sheet = wb.createSheet(sheetName);
        sheet.setColumnWidth(0, 40 * 256);
        sheet.setColumnWidth(1, 60 * 256);

        Row hdr = sheet.createRow(0);
        Cell k = hdr.createCell(0); k.setCellValue("Key");   k.setCellStyle(headerStyle);
        Cell v = hdr.createCell(1); v.setCellValue("Value"); v.setCellStyle(headerStyle);

        int rowIdx = 1;
        for (Map.Entry<String, String> e : data.entrySet()) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(e.getKey());
            row.createCell(1).setCellValue(e.getValue());
        }
    }

    private static CellStyle buildHeaderStyle(Workbook wb) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont();
        f.setBold(true);
        f.setColor(IndexedColors.WHITE.getIndex());
        s.setFont(f);
        s.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return s;
    }

    private static Map<String, String> kv(String... pairs) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length - 1; i += 2) m.put(pairs[i], pairs[i + 1]);
        return m;
    }
}
