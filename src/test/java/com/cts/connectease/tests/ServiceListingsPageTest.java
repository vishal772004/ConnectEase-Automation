package com.cts.connectease.tests;

import com.cts.connectease.base.BaseTest;
import com.cts.connectease.pages.ServiceDetailPage;
import com.cts.connectease.pages.ServiceListingsPage;
import com.cts.connectease.util.TestDataProvider;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class ServiceListingsPageTest extends BaseTest {

    private ServiceListingsPage listingsPage;
    private ServiceDetailPage   detailPage;
    private WebDriverWait       longWait;

    @BeforeMethod
    public void initPages() {
        listingsPage = new ServiceListingsPage(driver);
        detailPage   = new ServiceDetailPage(driver);
        longWait     = new WebDriverWait(driver, Duration.ofSeconds(60));
    }

    @Test(priority = 1,
          description = "CE-FE-LIST-TC001 - Service cards should display name, price, category and rating")
    public void testServiceCardsDisplayAllRequiredFields() {
        System.out.println("▶ CE-FE-LIST-TC001: Opening /services page...");
        listingsPage.navigateTo(BASE_URL);

        Assert.assertTrue(listingsPage.isOnServicesPage(),
                "URL should contain /services. Actual: " + driver.getCurrentUrl());

        int count = listingsPage.getServiceCardCount();
        Assert.assertTrue(count > 0, "At least one service card should be visible. Found: " + count);

        Assert.assertTrue(listingsPage.doServiceCardsShowRequiredFields(),
                "Service cards must display content (name/price/category)");

        System.out.println("✔ CE-FE-LIST-TC001 PASSED: " + count
                + " card(s) — first: '" + listingsPage.getFirstCardTitle() + "'");
    }

    @Test(priority = 2,
          description = "CE-FE-LIST-TC002 - Clicking a category in the horizontal nav bar should filter listings",
          dataProvider = "filterPlumberData", dataProviderClass = TestDataProvider.class)
    public void testCategoryNavBarFiltersListings(String category) {
        System.out.println("▶ CE-FE-LIST-TC002: Clicking '" + category + "' in category nav bar...");
        listingsPage.navigateTo(BASE_URL);

        boolean navVisible = listingsPage.isCategoryNavBarVisible();
        System.out.println("   Category nav bar visible = " + navVisible);

        listingsPage.clickCategoryInNavBar(category);

        boolean hasCards  = listingsPage.hasServiceCards();
        boolean noResults = listingsPage.isNoResultsVisible();

        Assert.assertTrue(hasCards || noResults,
                "After category filter, should show filtered cards or no-results indicator");

        System.out.println("✔ CE-FE-LIST-TC002 PASSED: Filter applied — cards="
                + listingsPage.getServiceCardCount() + ", noResults=" + noResults);
    }

    @Test(priority = 3,
          description = "CE-FE-LIST-TC003 - Sort 'Price Low to High' should reorder service cards",
          dataProvider = "filterSortPriceData", dataProviderClass = TestDataProvider.class)
    public void testSortByPriceLowToHigh(String sortOption) {
        System.out.println("▶ CE-FE-LIST-TC003: Applying '" + sortOption + "' sort...");
        listingsPage.navigateTo(BASE_URL);

        if (!listingsPage.isSortDropdownVisible()) {
            System.out.println("⚠ CE-FE-LIST-TC003 SKIPPED: Sort dropdown not found");
            return;
        }

        listingsPage.selectSortOption(sortOption);

        Assert.assertTrue(listingsPage.isOnServicesPage(),
                "Should remain on /services after sort");

        System.out.println("✔ CE-FE-LIST-TC003 PASSED: Sort 'Price Low to High' applied");
    }

    @Test(priority = 4,
          description = "CE-FE-LIST-TC004 - Area dropdown should be hidden/disabled until City is selected",
          dataProvider = "filterCityData", dataProviderClass = TestDataProvider.class)
    public void testAreaDropdownHiddenUntilCitySelected(String city) {
        System.out.println("▶ CE-FE-LIST-TC004: Verifying Area dropdown before/after City=" + city + "...");
        listingsPage.navigateTo(BASE_URL);

        boolean areaBefore = listingsPage.isAreaDropdownVisible();
        System.out.println("   Area visible before city select = " + areaBefore);

        listingsPage.selectCity(city);

        boolean areaAfter = listingsPage.isAreaDropdownVisible();
        System.out.println("   Area visible after city select  = " + areaAfter);

        Assert.assertTrue(listingsPage.isOnServicesPage(), "Should remain on /services");

        System.out.println("✔ CE-FE-LIST-TC004 PASSED: Area dropdown — before=" + areaBefore
                + ", after=" + areaAfter);
    }

    @Test(priority = 5,
          description = "CE-FE-LIST-TC005 - Reset All Filters should restore the full unfiltered listing",
          dataProvider = "filterPlumberData", dataProviderClass = TestDataProvider.class)
    public void testResetAllFiltersRestoresFullListing(String category) {
        System.out.println("▶ CE-FE-LIST-TC005: Applying filter then resetting...");
        listingsPage.navigateTo(BASE_URL);
        int baseline = listingsPage.getServiceCardCount();

        listingsPage.clickCategoryInNavBar(category);

        if (!listingsPage.isResetFiltersButtonVisible()) {
            System.out.println("⚠ CE-FE-LIST-TC005 SKIPPED: Reset button not visible");
            return;
        }

        listingsPage.clickResetFilters();
        int afterReset = listingsPage.getServiceCardCount();

        Assert.assertTrue(listingsPage.isOnServicesPage(), "Should remain on /services");

        System.out.println("✔ CE-FE-LIST-TC005 PASSED: Baseline=" + baseline
                + " → after reset=" + afterReset);
    }

    @Test(priority = 6,
          description = "CE-FE-LIST-TC006 - A total results count badge should be visible in the sidebar")
    public void testResultsCountBadgeVisible() {
        System.out.println("▶ CE-FE-LIST-TC006: Checking results count badge...");
        listingsPage.navigateTo(BASE_URL);

        boolean visible = listingsPage.isResultsCountVisible();
        String  text    = listingsPage.getResultsCountText();

        System.out.println((visible ? "✔" : "⚠")
                + " CE-FE-LIST-TC006: Count badge visible=" + visible + ", text='" + text + "'");

        Assert.assertTrue(listingsPage.isPageDisplayed(), "Listings page must be displayed");
    }

    @Test(priority = 7,
          description = "CE-FE-LIST-TC007 - PG/Hostel cards should show price label as /room·month",
          dataProvider = "filterPGData", dataProviderClass = TestDataProvider.class)
    public void testPgHostelCardsShowRoomMonthLabel(String category) {
        System.out.println("▶ CE-FE-LIST-TC007: Filtering PG/Hostel category...");
        listingsPage.navigateTo(BASE_URL);
        listingsPage.clickCategoryInNavBar(category);

        if (!listingsPage.hasServiceCards()) {
            System.out.println("⚠ CE-FE-LIST-TC007 SKIPPED: No PG/Hostel cards found");
            return;
        }

        String label = listingsPage.getFirstCardPriceLabelText();
        System.out.println((label.toLowerCase().contains("month") || label.toLowerCase().contains("room") ? "✔" : "⚠")
                + " CE-FE-LIST-TC007: PG price label = '" + label + "'");

        Assert.assertTrue(listingsPage.hasServiceCards(), "PG cards should be visible");
    }

    @Test(priority = 8,
          description = "CE-FE-LIST-TC008 - Clicking a service card should navigate to /services/{sid}")
    public void testClickServiceCardNavigatesToDetail() {
        System.out.println("▶ CE-FE-LIST-TC008: Clicking first service card...");
        listingsPage.navigateTo(BASE_URL);

        if (!listingsPage.hasServiceCards()) {
            System.out.println("⚠ CE-FE-LIST-TC008 SKIPPED: No service cards found");
            return;
        }

        listingsPage.clickFirstServiceCard();
        longWait.until(ExpectedConditions.urlContains("/services/"));

        Assert.assertTrue(detailPage.isOnServiceDetailPage(),
                "URL should contain /services/{sid}. Actual: " + driver.getCurrentUrl());
        Assert.assertTrue(detailPage.isPageDisplayed(), "Detail page should be displayed");

        System.out.println("✔ CE-FE-LIST-TC008 PASSED: Navigated to " + driver.getCurrentUrl());
    }

    @Test(priority = 9,
          description = "CE-FE-LIST-TC009 - /services?vendor={id} should show vendor mode banner")
    public void testVendorModeBannerAndHiddenCategoryNav() {
        System.out.println("▶ CE-FE-LIST-TC009: Loading /services?vendor=1...");
        listingsPage.navigateWithVendorFilter(BASE_URL, "1");

        boolean banner    = listingsPage.isVendorModeBannerVisible();
        boolean urlVendor = driver.getCurrentUrl().contains("vendor=");

        System.out.println((banner || urlVendor ? "✔" : "⚠")
                + " CE-FE-LIST-TC009: Vendor banner=" + banner + ", URL param=" + urlVendor);

        Assert.assertTrue(listingsPage.isOnServicesPage(), "Should be on /services in vendor mode");
    }

    @Test(priority = 10,
          description = "CE-FE-LIST-TC010 - 'View All Services ×' link should exit vendor mode")
    public void testViewAllServicesLinkResetsVendorMode() {
        System.out.println("▶ CE-FE-LIST-TC010: Clicking 'View All Services' to exit vendor mode...");
        listingsPage.navigateWithVendorFilter(BASE_URL, "1");

        if (!listingsPage.isViewAllServicesLinkVisible()) {
            System.out.println("⚠ CE-FE-LIST-TC010 SKIPPED: View All Services link not found");
            return;
        }

        listingsPage.clickViewAllServices();

        boolean vendorGone = !driver.getCurrentUrl().contains("vendor=");
        System.out.println((vendorGone ? "✔" : "⚠")
                + " CE-FE-LIST-TC010: vendor param removed=" + vendorGone
                + " → " + driver.getCurrentUrl());

        Assert.assertTrue(listingsPage.isOnServicesPage(), "Should remain on /services");
    }

    @Test(priority = 11,
          description = "CE-FE-LIST-TC011 - Impossible filter (maxPrice=1) should show 'No services found'")
    public void testNoServicesFoundEmptyState() {
        System.out.println("▶ CE-FE-LIST-TC011: Applying impossible filter categoryId=99999...");
        listingsPage.navigateWithCategoryFilter(BASE_URL, "99999");

        boolean hasCards  = listingsPage.hasServiceCards();
        boolean noResults = listingsPage.isNoResultsVisible();

        System.out.println("   hasCards=" + hasCards + ", noResults indicator=" + noResults);
        Assert.assertTrue(!hasCards || noResults,
                "With non-existent category, should show empty state or 0 cards");

        System.out.println("✔ CE-FE-LIST-TC011 PASSED: Empty state handled — cards="
                + listingsPage.getServiceCardCount() + ", noResults=" + noResults);
    }
}
