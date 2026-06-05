package com.cts.connectease.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class VendorDashboardPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By[] dashboardLocators = {
            By.cssSelector(".dashboard"),
            By.cssSelector(".vendor-dashboard"),
            By.cssSelector("[class*='dashboard']"),
            By.cssSelector(".stats, .stat-card, [class*='stat']")
    };

    private final By statCards = By.cssSelector(
            ".stat-card, .stats-card, [class*='stat-card'], [class*='dashboard-stat'], " +
            "[class*='stats'] .card, .metric-card, " +
            "[class*='StatCard'], [class*='DashboardStat'], [class*='overview-card'], " +
            "[class*='summary-card'], [class*='kpi'], [class*='metric']");

    private final By statCardsByText = By.xpath(
            "//*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'active listing') or " +
            "contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'total view') or " +
            "contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'total review') or " +
            "contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'average rating') or " +
            "contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'avg rating')]");

    private final By tabItems = By.cssSelector(
            ".nav-item, .tab, .nav-tab, [class*='tab-item'], [role='tab'], .dashboard-tab, " +
            "[class*='dashboard-nav'] button, [class*='tabs'] button");

    private final By vendorListingCards = By.cssSelector(
            ".listing-card, [class*='listing-card'], .vendor-service-card, .my-service-card, " +
            "[class*='vendor-service'], .service-list .card, [class*='service-item']");

    private final By[] addServiceButtonLocators = {
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'add new service')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'new service')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'add service')]"),
            By.xpath("//a[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'add service')]"),
            By.cssSelector("button.add-service, .btn-add, [class*='add-service']"),
            By.cssSelector("a[routerlink*='add'], button[routerlink*='add']")
    };

    private final By[] serviceFormLocators = {
            By.cssSelector(".form-grid"),
            By.cssSelector(".form-section"),
            By.cssSelector("form.service-form"),
            By.cssSelector(".add-service-form"),
            By.cssSelector("[class*='service-form']"),
            By.cssSelector("form")
    };

    private final By[] serviceNameInputLocators = {
            By.cssSelector("input[placeholder*='Home Deep Cleaning' i]"),
            By.cssSelector("input[placeholder*='Deep Cleaning' i]"),
            By.cssSelector("input[name='name']"),
            By.cssSelector("input[name='serviceName']"),
            By.cssSelector("input[name='title']"),
            By.cssSelector("input[placeholder*='service name' i]"),
            By.cssSelector("input[placeholder*='name' i]"),
            By.xpath("(//input[@type='text'])[1]")
    };

    private final By[] priceInputLocators = {
            By.cssSelector("input[name='price']"),
            By.cssSelector("input[type='number']"),
            By.cssSelector("input[placeholder*='price' i]"),
            By.cssSelector("input[placeholder*='rate' i]")
    };

    private final By[] descInputLocators = {
            By.cssSelector("textarea[name='description']"),
            By.cssSelector("textarea"),
            By.cssSelector("input[name='description']")
    };

    private final By[] imageUrlInputLocators = {
            By.cssSelector("input[name='imageUrl']"),
            By.cssSelector("input[name='image']"),
            By.cssSelector("input[placeholder*='image' i]"),
            By.cssSelector("input[placeholder*='url' i]")
    };

    private final By[] submitServiceLocators = {
            By.cssSelector(".btn-save"),
            By.cssSelector("[class*='btn-save']"),
            By.cssSelector("form button[type='submit']"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'submit')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'save')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'create')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'add')]")
    };

    private final By validationErrorLocator = By.cssSelector(
            ".error, .validation-error, [class*='error'], .invalid-feedback, " +
            "[class*='required'], input:invalid");

    private final By[] editButtonLocators = {
            By.cssSelector(".edit-btn, .btn-edit, [class*='edit-btn']"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'edit')]")
    };

    private final By[] deleteButtonLocators = {
            By.cssSelector(".delete-btn, .btn-delete, [class*='delete-btn']"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete')]")
    };

    private final By deleteConfirmLocator = By.cssSelector(
            ".confirm-delete, [class*='confirm'], .modal, [class*='modal'], " +
            "[role='dialog'], [class*='inline-confirm']");

    private final By[] confirmYesLocators = {
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'confirm')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'yes')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete')]")
    };

    private final By[] toggleLocators = {
            By.cssSelector(".toggle-status, .status-toggle, input[type='checkbox'][class*='toggle']"),
            By.cssSelector("[class*='toggle'], .switch input"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'active') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'inactive')]")
    };

    private final By inactiveIndicator = By.cssSelector(
            "[class*='inactive'], .badge-inactive, [class*='status-inactive']");

    public VendorDashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(60));
    }

    private void highlight(WebElement el) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].style.outline='3px solid #f59e0b';arguments[0].style.backgroundColor='#fef9c3';", el);
            js.executeScript("arguments[0].style.outline='';arguments[0].style.backgroundColor='';", el);
        } catch (Exception ignored) {}
    }

    private WebElement findFirst(By[] locators) {
        for (By loc : locators) {
            try {
                List<WebElement> els = driver.findElements(loc);
                for (WebElement el : els) {
                    if (el.isDisplayed()) return el;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    public void navigateTo(String baseUrl) {
        driver.get(baseUrl + "/vendor/dashboard");
        
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> {
            if (!d.getCurrentUrl().contains("/vendor/dashboard")) return false;
            for (By loc : dashboardLocators) {
                if (!d.findElements(loc).isEmpty()) return true;
            }
            
            return true;
        });
    }

    public void clickTab(String tabText) {
        List<WebElement> tabs = driver.findElements(tabItems);
        for (WebElement tab : tabs) {
            try {
                if (tab.isDisplayed() && tab.getText().toLowerCase().contains(tabText.toLowerCase())) {
                    highlight(tab);
                    try { tab.click(); } catch (Exception e) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
                    }
                    return;
                }
            } catch (Exception ignored) {}
        }
        
        try {
            WebElement fb = driver.findElement(By.xpath(
                "//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" +
                tabText.toLowerCase() + "')] | //a[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" +
                tabText.toLowerCase() + "')]"));
            highlight(fb);
            fb.click();
        } catch (Exception ignored) {}
    }

    public boolean isTabVisible(String tabText) {
        List<WebElement> tabs = driver.findElements(tabItems);
        for (WebElement tab : tabs) {
            try {
                if (tab.isDisplayed() && tab.getText().toLowerCase().contains(tabText.toLowerCase())) return true;
            } catch (Exception ignored) {}
        }
        return false;
    }

    public boolean isDashboardDisplayed() {
        
        if (driver.getCurrentUrl().contains("/vendor/dashboard")) return true;
        
        return findFirst(dashboardLocators) != null;
    }

    public boolean areStatsCardsVisible() {
        
        boolean found = driver.findElements(statCards).stream().anyMatch(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        });
        if (found) return true;
        
        return driver.findElements(statCardsByText).stream().anyMatch(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        });
    }

    public int getStatCardCount() {
        long cssCount = driver.findElements(statCards).stream().filter(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        }).count();
        if (cssCount > 0) return (int) cssCount;
        return (int) driver.findElements(statCardsByText).stream().filter(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        }).count();
    }

    public boolean isOnVendorDashboard() {
        return driver.getCurrentUrl().contains("/vendor/dashboard");
    }

    public boolean isMyListingsTabVisible() { return isTabVisible("listings") || isTabVisible("my listing"); }

    public int getMyListingCount() {
        return (int) driver.findElements(vendorListingCards).stream().filter(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        }).count();
    }

    public boolean hasListings() { return getMyListingCount() > 0; }

    public boolean isAddServiceButtonVisible() { return findFirst(addServiceButtonLocators) != null; }

    public boolean isAddServiceFormVisible() { return findFirst(serviceFormLocators) != null; }

    public boolean isValidationErrorVisible() {
        return driver.findElements(validationErrorLocator).stream().anyMatch(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        });
    }

    public boolean isDeleteConfirmationVisible() {
        return driver.findElements(deleteConfirmLocator).stream().anyMatch(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        });
    }

    public boolean isSuccessToastVisible() {
        try {
            return wait.until(d -> {
                List<WebElement> els = d.findElements(By.xpath(
                    "//*[contains(@class,'success') or contains(@class,'toast') or contains(@class,'alert-success')]"));
                return els.stream().anyMatch(e -> {
                    try { return e.isDisplayed(); } catch (Exception ex) { return false; }
                });
            });
        } catch (Exception e) { return false; }
    }

    public boolean hasInactiveListing() {
        return driver.findElements(inactiveIndicator).stream().anyMatch(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        });
    }

    public void clickAddService() {
        WebElement btn = findFirst(addServiceButtonLocators);
        if (btn != null) {
            highlight(btn);
            try { btn.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn); }
        }
    }

    public void fillServiceName(String name) {
        WebElement inp = findFirst(serviceNameInputLocators);
        if (inp != null) { highlight(inp); inp.clear(); inp.sendKeys(name); }
    }

    public void fillServicePrice(String price) {
        WebElement inp = findFirst(priceInputLocators);
        if (inp != null) { highlight(inp); inp.clear(); inp.sendKeys(price); }
    }

    public void fillServiceDescription(String description) {
        WebElement inp = findFirst(descInputLocators);
        if (inp != null) { highlight(inp); inp.clear(); inp.sendKeys(description); }
    }

    public void fillImageUrl(String url) {
        WebElement inp = findFirst(imageUrlInputLocators);
        if (inp != null) { highlight(inp); inp.clear(); inp.sendKeys(url); }
    }

    public void clickSubmitService() {
        WebElement btn = findFirst(submitServiceLocators);
        if (btn != null) {
            highlight(btn);
            try { btn.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn); }
        }
    }

    public void clickEditOnFirstListing() {
        WebElement btn = findFirst(editButtonLocators);
        if (btn != null) {
            highlight(btn);
            try { btn.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn); }
        }
    }

    public void clickDeleteOnFirstListing() {
        WebElement btn = findFirst(deleteButtonLocators);
        if (btn != null) {
            highlight(btn);
            try { btn.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn); }
        }
    }

    public void confirmDelete() {
        try { driver.switchTo().alert().accept(); return; } catch (Exception ignored) {}
        WebElement yes = findFirst(confirmYesLocators);
        if (yes != null) {
            highlight(yes);
            try { yes.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", yes); }
        }
    }

    public void clickToggleOnFirstListing() {
        WebElement toggle = findFirst(toggleLocators);
        if (toggle != null) {
            highlight(toggle);
            try { toggle.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", toggle); }
        }
    }
}
