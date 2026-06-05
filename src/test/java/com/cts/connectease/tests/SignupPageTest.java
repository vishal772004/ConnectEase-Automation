package com.cts.connectease.tests;

import com.cts.connectease.base.BaseTest;
import com.cts.connectease.constants.AppConstants;
import com.cts.connectease.pages.SignupPage;
import com.cts.connectease.util.TestDataProvider;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SignupPageTest extends BaseTest {

    private SignupPage signupPage;

    @BeforeMethod
    public void setUpSignupPage() {
        signupPage = new SignupPage(driver);
        signupPage.navigateToSignup();
    }

    @Test(priority = 0, description = "DEBUG — Print all input fields to console")
    public void debugPrintAllInputFields() {
        signupPage.debugPrintInputFields();
        System.out.println("✔ TC_SIGNUP_00: Debug info printed above.");
        Assert.assertTrue(signupPage.isSignupPageDisplayed(),
                "Signup page should have at least one visible input");
    }

    @Test(priority = 1, description = "Verify signup page loads successfully")
    public void testSignupPageIsDisplayed() {
        Assert.assertTrue(signupPage.isSignupPageDisplayed(),
                "Signup page should display at least one visible input field");
        System.out.println("✔ TC_SIGNUP_01 PASSED: Signup page loaded — URL: "
                + signupPage.getCurrentUrl());
    }

    @Test(priority = 2, description = "Register Customer test user (nav@test.com) for login tests")
    public void testRegisterCustomerTestUser() {
        signupPage.signup(
                "Nav Customer",
                AppConstants.CUSTOMER_EMAIL,
                AppConstants.CUSTOMER_PASSWORD,
                AppConstants.SIGNUP_PHONE
        );

        boolean redirected   = signupPage.isSignupSuccessful();
        String  errorText    = signupPage.getErrorMessage().toLowerCase();
        boolean alreadyExists = errorText.contains("already") || errorText.contains("exists")
                || errorText.contains("registered");

        Assert.assertTrue(redirected || alreadyExists,
                "Expected redirect (new user) or 'already exists' error (re-run). "
                + "Error shown: '" + errorText + "'  URL: " + signupPage.getCurrentUrl());

        if (redirected) {
            System.out.println("✔ TC_SIGNUP_02 PASSED: Customer test user registered → "
                    + signupPage.getCurrentUrl());
        } else {
            System.out.println("✔ TC_SIGNUP_02 PASSED: Customer test user already exists — login tests can proceed");
        }
    }

    @Test(priority = 4, description = "Verify validation when name field is empty")
    public void testSignupWithEmptyName() {
        signupPage.signup(
                "",
                "newuser_" + System.currentTimeMillis() + "@example.com",
                AppConstants.SIGNUP_PASSWORD,
                AppConstants.SIGNUP_PHONE
        );

        boolean blocked = signupPage.getCurrentUrl().contains("signup")
                || !signupPage.getErrorMessage().isEmpty();
        Assert.assertTrue(blocked, "Form should not submit with an empty name field");
        System.out.println("✔ TC_SIGNUP_04 PASSED: Empty name blocked");
    }

    @Test(priority = 5, description = "Verify validation for invalid email format",
          dataProvider = "signupInvalidEmailData", dataProviderClass = TestDataProvider.class)
    public void testSignupWithInvalidEmail(String invalidEmail) {
        signupPage.signup(
                AppConstants.SIGNUP_NAME,
                invalidEmail,
                AppConstants.SIGNUP_PASSWORD,
                AppConstants.SIGNUP_PHONE
        );

        boolean blocked = signupPage.getCurrentUrl().contains("signup")
                || !signupPage.getErrorMessage().isEmpty();
        Assert.assertTrue(blocked, "Form should not submit with an invalid email");
        System.out.println("✔ TC_SIGNUP_05 PASSED: Invalid email blocked");
    }

    @Test(priority = 6, description = "Verify validation when phone field is empty")
    public void testSignupWithEmptyPhone() {
        signupPage.signup(
                AppConstants.SIGNUP_NAME,
                "user_" + System.currentTimeMillis() + "@example.com",
                AppConstants.SIGNUP_PASSWORD,
                ""   
        );

        boolean blocked = signupPage.getCurrentUrl().contains("signup")
                || !signupPage.getErrorMessage().isEmpty();
        Assert.assertTrue(blocked, "Form should not submit with an empty phone field");
        System.out.println("✔ TC_SIGNUP_06 PASSED: Empty phone blocked");
    }

    @Test(priority = 7, description = "Verify empty form submission is blocked")
    public void testSignupWithAllFieldsEmpty() {
        signupPage.clickSignupButton();

        boolean blocked = signupPage.getCurrentUrl().contains("signup")
                || !signupPage.getErrorMessage().isEmpty();
        Assert.assertTrue(blocked, "Empty form submission should be blocked");
        System.out.println("✔ TC_SIGNUP_07 PASSED: Empty form blocked");
    }

    @Test(priority = 8, description = "Verify weak password is rejected",
          dataProvider = "signupWeakPasswordData", dataProviderClass = TestDataProvider.class)
    public void testSignupWithWeakPassword(String weakPassword) {
        signupPage.signup(
                AppConstants.SIGNUP_NAME,
                "user_" + System.currentTimeMillis() + "@example.com",
                weakPassword,
                AppConstants.SIGNUP_PHONE
        );

        boolean blocked = signupPage.getCurrentUrl().contains("signup")
                || !signupPage.getErrorMessage().isEmpty();
        Assert.assertTrue(blocked, "Form should reject a weak/short password");
        System.out.println("✔ TC_SIGNUP_08 PASSED: Weak password rejected");
    }

    @Test(priority = 9, description = "Register Vendor test user (navya1.vendor@test.com) for login tests")
    public void testRegisterVendorTestUser() {
        signupPage.signupAsVendor(
                "Navya Vendor",
                AppConstants.VENDOR_EMAIL,      
                AppConstants.VENDOR_PASSWORD,   
                "9123456780"
        );

        boolean redirected   = signupPage.isSignupSuccessful();
        String  errorText    = signupPage.getErrorMessage().toLowerCase();
        boolean alreadyExists = errorText.contains("already") || errorText.contains("exists")
                || errorText.contains("registered");

        Assert.assertTrue(redirected || alreadyExists,
                "Expected redirect (new vendor) or 'already exists' error (re-run). "
                + "Error: '" + errorText + "'  URL: " + signupPage.getCurrentUrl());

        if (redirected) {
            System.out.println("✔ TC_SIGNUP_09 PASSED: Vendor test user registered → "
                    + signupPage.getCurrentUrl());
        } else {
            System.out.println("✔ TC_SIGNUP_09 PASSED: Vendor test user already exists — vendor login tests can proceed");
        }
    }
}
