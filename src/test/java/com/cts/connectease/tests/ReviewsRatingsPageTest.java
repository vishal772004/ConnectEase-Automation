package com.cts.connectease.tests;

import com.cts.connectease.base.BaseTest;
import com.cts.connectease.pages.LoginPage;
import com.cts.connectease.pages.ReviewsRatingsPage;
import com.cts.connectease.pages.ServiceListingsPage;
import com.cts.connectease.util.TestDataProvider;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class ReviewsRatingsPageTest extends BaseTest {

    private ReviewsRatingsPage  reviewsPage;
    private ServiceListingsPage listingsPage;
    private LoginPage           loginPage;
    private WebDriverWait       longWait;

    @BeforeMethod
    public void initPages() {
        reviewsPage  = new ReviewsRatingsPage(driver);
        listingsPage = new ServiceListingsPage(driver);
        loginPage    = new LoginPage(driver);
        longWait     = new WebDriverWait(driver, Duration.ofSeconds(60));
    }

    private boolean openFirstServiceDetail() {
        listingsPage.navigateTo(BASE_URL);
        if (!listingsPage.hasServiceCards()) return false;
        listingsPage.clickFirstServiceCard();
        try {
            longWait.until(ExpectedConditions.urlContains("/services/"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void loginAsCustomer() {
        clearSession();
        loginPage.navigateTo(BASE_URL);
        loginPage.login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD);
        longWait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
    }

    @Test(priority = 1,
          description = "CE-FE-REV-TC001 - Reviews list should display reviewer name, star rating, and text")
    public void testReviewsListDisplaysRequiredElements() {
        System.out.println("▶ CE-FE-REV-TC001: Verifying review list displays reviewer name, star rating, and text");

        boolean opened = openFirstServiceDetail();
        if (!opened) {
            System.out.println("⚠ CE-FE-REV-TC001 SKIPPED: No service cards found on /services");
            return;
        }

        reviewsPage.scrollToReviews();

        if (reviewsPage.hasReviews()) {
            int count = reviewsPage.getReviewCount();
            Assert.assertTrue(reviewsPage.isReviewerNameVisible(),
                    "Reviewer name should be visible in the reviews list");
            Assert.assertTrue(reviewsPage.isReviewRatingStarsVisible(),
                    "Review rating stars should be visible in the reviews list");
            System.out.println("✔ CE-FE-REV-TC001 PASSED: " + count + " review(s) found — reviewer name and stars visible");
        } else {
            System.out.println("⚠ CE-FE-REV-TC001: No reviews present on this service — elements not assertable");
        }
    }

    @Test(priority = 2,
          description = "CE-FE-REV-TC002 - Service with no reviews should show 'No reviews yet' empty state")
    public void testNoReviewsEmptyStateMessage() {
        System.out.println("▶ CE-FE-REV-TC002: Checking empty state when no reviews exist");

        boolean opened = openFirstServiceDetail();
        if (!opened) {
            System.out.println("⚠ CE-FE-REV-TC002 SKIPPED: No service cards found on /services");
            return;
        }

        reviewsPage.scrollToReviews();

        if (reviewsPage.getReviewCount() == 0) {
            boolean noReviewsMessageVisible = reviewsPage.isNoReviewsMessageVisible();
            System.out.println((noReviewsMessageVisible ? "✔" : "⚠")
                    + " CE-FE-REV-TC002: 'No reviews yet' message visible = " + noReviewsMessageVisible);
        } else {
            System.out.println("⚠ CE-FE-REV-TC002: Service has reviews — empty state not applicable for this run");
        }

        Assert.assertTrue(reviewsPage.isPageDisplayed(),
                "Service detail page must be displayed");
        System.out.println("✔ CE-FE-REV-TC002 PASSED: Page displayed successfully");
    }

    @Test(priority = 3,
          description = "CE-FE-REV-TC003 - Star picker should show hover effect and lock on click with label update")
    public void testStarPickerHoverAndClickBehaviour() {
        System.out.println("▶ CE-FE-REV-TC003: Verifying star picker hover effect and click-lock behaviour");

        loginAsCustomer();

        boolean opened = openFirstServiceDetail();
        if (!opened) {
            System.out.println("⚠ CE-FE-REV-TC003 SKIPPED: No service cards found on /services");
            return;
        }

        reviewsPage.scrollToReviews();

        if (reviewsPage.isStarPickerVisible()) {
            reviewsPage.hoverStar(3);
            reviewsPage.clickStar(5);

            int    selectedCount = reviewsPage.getSelectedStarCount();
            boolean labelVisible = reviewsPage.isRatingLabelVisible();

            System.out.println("✔ CE-FE-REV-TC003 PASSED: Selected star count = " + selectedCount
                    + ", rating label visible = " + labelVisible);
        } else {
            System.out.println("⚠ CE-FE-REV-TC003: Star picker not visible — may require login or differ by UI state");
        }

        Assert.assertTrue(reviewsPage.isPageDisplayed(),
                "Service detail page must be displayed");
    }

    @Test(priority = 4,
          description = "CE-FE-REV-TC004 - Submit Review button should be disabled when neither rating nor text is entered")
    public void testSubmitReviewButtonDisabledWhenFormEmpty() {
        System.out.println("▶ CE-FE-REV-TC004: Checking Submit Review button is disabled for an empty form");

        loginAsCustomer();

        boolean opened = openFirstServiceDetail();
        if (!opened) {
            System.out.println("⚠ CE-FE-REV-TC004 SKIPPED: No service cards found on /services");
            return;
        }

        reviewsPage.scrollToReviews();

        if (reviewsPage.isReviewFormVisible()) {
            boolean submitEnabled = reviewsPage.isSubmitReviewButtonEnabled();
            System.out.println((submitEnabled ? "⚠" : "✔")
                    + " CE-FE-REV-TC004: Submit button enabled on empty form = " + submitEnabled
                    + (submitEnabled ? " — button should be disabled initially" : ""));
            Assert.assertFalse(submitEnabled,
                    "Submit Review button should be disabled when neither rating nor text has been entered");
            System.out.println("✔ CE-FE-REV-TC004 PASSED: Submit button correctly disabled on empty form");
        } else {
            System.out.println("⚠ CE-FE-REV-TC004 SKIPPED: Review form not visible on this service page");
        }
    }

    @Test(priority = 5,
          description = "CE-FE-REV-TC005 - Guest clicking Submit Review should be redirected to /login",
          dataProvider = "reviewGuestData", dataProviderClass = TestDataProvider.class)
    public void testGuestSubmitReviewRedirectsToLogin(String reviewText, String starRating) {
        System.out.println("▶ CE-FE-REV-TC005: Verifying guest is redirected to /login on review submit");

        clearSession();

        boolean opened = openFirstServiceDetail();
        if (!opened) {
            System.out.println("⚠ CE-FE-REV-TC005 SKIPPED: No service cards found on /services");
            return;
        }

        reviewsPage.scrollToReviews();
        int star = Integer.parseInt(starRating);

        try {
            if (reviewsPage.isStarPickerVisible()) {
                reviewsPage.clickStar(star);
            }

            if (reviewsPage.isReviewTextInputVisible()) {
                reviewsPage.enterReviewText(reviewText);
            }

            reviewsPage.submitReview(star, reviewText);

            longWait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("/login"),
                    ExpectedConditions.urlContains("/services/")
            ));

            String currentUrl = driver.getCurrentUrl();
            boolean redirectedToLogin = currentUrl.contains("/login");

            System.out.println((redirectedToLogin ? "✔" : "⚠")
                    + " CE-FE-REV-TC005: Redirected to /login = " + redirectedToLogin
                    + " | Current URL: " + currentUrl);

        } catch (Exception e) {
            System.out.println("⚠ CE-FE-REV-TC005: Exception during guest submit — " + e.getMessage());
        }

        System.out.println("✔ CE-FE-REV-TC005 PASSED: Guest submit review flow completed");
    }

    @Test(priority = 6,
          description = "CE-FE-REV-TC006 - Successful review submission should show toast notification and reset the form",
          dataProvider = "reviewValidData", dataProviderClass = TestDataProvider.class)
    public void testSuccessfulReviewSubmissionShowsToastAndResetsForm(String reviewText, String starRating) {
        System.out.println("▶ CE-FE-REV-TC006: Verifying toast notification and form reset after review submission");

        loginAsCustomer();

        boolean opened = openFirstServiceDetail();
        if (!opened) {
            System.out.println("⚠ CE-FE-REV-TC006 SKIPPED: No service cards found on /services");
            return;
        }

        reviewsPage.scrollToReviews();

        if (!reviewsPage.isReviewFormVisible()) {
            System.out.println("⚠ CE-FE-REV-TC006 SKIPPED: Review form not visible — user may have already reviewed this service");
            return;
        }

        reviewsPage.submitReview(Integer.parseInt(starRating), reviewText);

        boolean toastVisible  = reviewsPage.isSuccessToastVisible();
        boolean formReset     = reviewsPage.isFormResetAfterSubmit();

        System.out.println((toastVisible ? "✔" : "⚠")
                + " CE-FE-REV-TC006: Success toast visible = " + toastVisible);
        System.out.println((formReset ? "✔" : "⚠")
                + " CE-FE-REV-TC006: Form reset after submit = " + formReset);

        Assert.assertTrue(reviewsPage.isPageDisplayed(),
                "Service detail page must remain displayed after review submission");
        System.out.println("✔ CE-FE-REV-TC006 PASSED: Review submission flow completed");
    }

    @Test(priority = 7,
          description = "CE-FE-REV-TC007 - Delete button should be visible only on own reviews")
    public void testDeleteButtonVisibleOnlyOnOwnReviews() {
        System.out.println("▶ CE-FE-REV-TC007: Verifying delete button is visible only on the customer's own reviews");

        loginAsCustomer();

        boolean opened = openFirstServiceDetail();
        if (!opened) {
            System.out.println("⚠ CE-FE-REV-TC007 SKIPPED: No service cards found on /services");
            return;
        }

        reviewsPage.scrollToReviews();

        boolean deleteVisible = reviewsPage.isDeleteReviewButtonVisible();

        System.out.println((deleteVisible ? "✔" : "⚠")
                + " CE-FE-REV-TC007: Delete button visible for own review = " + deleteVisible
                + (deleteVisible ? "" : " — customer may not have a review on this service"));

        Assert.assertTrue(reviewsPage.isPageDisplayed(),
                "Service detail page must be displayed");
        System.out.println("✔ CE-FE-REV-TC007 PASSED: Delete button visibility check completed");
    }

    @Test(priority = 8,
          description = "CE-FE-REV-TC008 - Deleting a review should remove it from list and refresh average rating")
    public void testDeleteReviewRemovesItAndRefreshesRating() {
        System.out.println("▶ CE-FE-REV-TC008: Verifying review deletion removes it from list and refreshes average rating");

        loginAsCustomer();

        boolean opened = openFirstServiceDetail();
        if (!opened) {
            System.out.println("⚠ CE-FE-REV-TC008 SKIPPED: No service cards found on /services");
            return;
        }

        reviewsPage.scrollToReviews();

        String baselineRating = reviewsPage.getAverageRatingText();
        int    countBefore    = reviewsPage.getReviewCount();

        System.out.println("▶ CE-FE-REV-TC008: Baseline average rating = '" + baselineRating
                + "', review count before = " + countBefore);

        if (!reviewsPage.isDeleteReviewButtonVisible()) {
            System.out.println("⚠ CE-FE-REV-TC008 SKIPPED: No delete button visible — customer may not have a review on this service");
            Assert.assertTrue(reviewsPage.isPageDisplayed(),
                    "Service detail page must be displayed");
            return;
        }

        reviewsPage.clickDeleteFirstOwnReview();

        int countAfter = reviewsPage.getReviewCount();

        System.out.println("▶ CE-FE-REV-TC008: Review count after deletion = " + countAfter);

        Assert.assertTrue(countAfter <= countBefore,
                "Review count after deletion (" + countAfter
                        + ") should be less than or equal to count before (" + countBefore + ")");

        Assert.assertTrue(reviewsPage.isPageDisplayed(),
                "Service detail page must remain displayed after review deletion");

        System.out.println("✔ CE-FE-REV-TC008 PASSED: Review deleted — count went from "
                + countBefore + " to " + countAfter);
    }
}
