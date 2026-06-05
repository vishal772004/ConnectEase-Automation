package com.cts.connectease.util;

import com.cts.connectease.utils.ExcelUtils;
import org.testng.annotations.DataProvider;

public final class TestDataProvider {

    private TestDataProvider() {}

    @DataProvider(name = "loginData")
    public static Object[][] loginData() {
        return ExcelUtils.asRowDataProvider("Login");
    }

    @DataProvider(name = "signupInvalidEmailData")
    public static Object[][] signupInvalidEmailData() {
        return ExcelUtils.asRowDataProvider("SignupInvalidEmail");
    }

    @DataProvider(name = "signupWeakPasswordData")
    public static Object[][] signupWeakPasswordData() {
        return ExcelUtils.asRowDataProvider("SignupWeakPassword");
    }

    @DataProvider(name = "signupVendorData")
    public static Object[][] signupVendorData() {
        return ExcelUtils.asRowDataProvider("SignupVendor");
    }

    @DataProvider(name = "aiChatTC002Data")
    public static Object[][] aiChatTC002Data() {
        return ExcelUtils.asRowDataProvider("AIChat_TC002");
    }

    @DataProvider(name = "aiChatTC003Data")
    public static Object[][] aiChatTC003Data() {
        return ExcelUtils.asRowDataProvider("AIChat_TC003");
    }

    @DataProvider(name = "aiChatTC004Data")
    public static Object[][] aiChatTC004Data() {
        return ExcelUtils.asRowDataProvider("AIChat_TC004");
    }

    @DataProvider(name = "homePageData")
    public static Object[][] homePageData() {
        return ExcelUtils.asRowDataProvider("HomePage");
    }

    @DataProvider(name = "profileUpdateData")
    public static Object[][] profileUpdateData() {
        return ExcelUtils.asRowDataProvider("Profile_Update");
    }

    @DataProvider(name = "profileMismatchPwdData")
    public static Object[][] profileMismatchPwdData() {
        return ExcelUtils.asRowDataProvider("Profile_MismatchPwd");
    }

    @DataProvider(name = "profileWrongPwdData")
    public static Object[][] profileWrongPwdData() {
        return ExcelUtils.asRowDataProvider("Profile_WrongPwd");
    }

    @DataProvider(name = "reviewGuestData")
    public static Object[][] reviewGuestData() {
        return ExcelUtils.asRowDataProvider("Review_Guest");
    }

    @DataProvider(name = "reviewValidData")
    public static Object[][] reviewValidData() {
        return ExcelUtils.asRowDataProvider("Review_Valid");
    }

    @DataProvider(name = "filterPlumberData")
    public static Object[][] filterPlumberData() {
        return ExcelUtils.asRowDataProvider("Filter_Plumber");
    }

    @DataProvider(name = "filterPGData")
    public static Object[][] filterPGData() {
        return ExcelUtils.asRowDataProvider("Filter_PG");
    }

    @DataProvider(name = "filterSortPriceData")
    public static Object[][] filterSortPriceData() {
        return ExcelUtils.asRowDataProvider("Filter_SortPrice");
    }

    @DataProvider(name = "filterCityData")
    public static Object[][] filterCityData() {
        return ExcelUtils.asRowDataProvider("Filter_City");
    }

    @DataProvider(name = "vendorValidServiceData")
    public static Object[][] vendorValidServiceData() {
        return ExcelUtils.asRowDataProvider("Vendor_ValidService");
    }

    @DataProvider(name = "vendorNoImageData")
    public static Object[][] vendorNoImageData() {
        return ExcelUtils.asRowDataProvider("Vendor_NoImage");
    }

    @DataProvider(name = "forumCategoryData")
    public static Object[][] forumCategoryData() {
        return ExcelUtils.asRowDataProvider("Forum_Category");
    }

    @DataProvider(name = "forumEditPostData")
    public static Object[][] forumEditPostData() {
        return ExcelUtils.asRowDataProvider("Forum_EditPost");
    }

    @DataProvider(name = "chatMessageData")
    public static Object[][] chatMessageData() {
        return ExcelUtils.asRowDataProvider("Chat_Message");
    }
}
