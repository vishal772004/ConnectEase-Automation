package com.cts.connectease.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ServiceDetailPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By[] pageReadyLocators = {
            By.cssSelector(".sd-page"),
            By.cssSelector(".sd-wrap"),
            By.cssSelector(".sd-grid"),
            By.cssSelector(".sd-main"),
            By.cssSelector(".info-card"),
            
            By.cssSelector("h1")
    };

    private final By[] serviceNameLocators = {
            By.cssSelector(".info-header h1"),
            By.cssSelector(".info-card h1"),
            By.cssSelector(".sd-main h1"),
            By.cssSelector("h1"),
            By.cssSelector(".service-name"),
            By.cssSelector("[class*='service-name']")
    };

    private final By[] priceLocators = {
            
            By.cssSelector(".price-tag"),
            By.cssSelector(".price-block"),
            
            By.cssSelector(".service-price"),
            By.cssSelector("[class*='price']")
    };

    private final By[] vendorNameLocators = {
            
            By.cssSelector(".vendor-line"),
            By.cssSelector(".vendor-card"),
            By.cssSelector(".vendor-avatar"),
            
            By.cssSelector(".vendor-name"),
            By.cssSelector("[class*='vendor-name']"),
            By.cssSelector("[class*='vendor']"),
            By.cssSelector(".provider-name"),
            By.cssSelector("[class*='provider']"),
            By.xpath("//*[starts-with(normalize-space(text()),'By ')]")
    };

    private final By[] reviewSectionLocators = {
            By.cssSelector(".reviews"),
            By.cssSelector(".review-section"),
            By.cssSelector("[class*='review']"),
            By.xpath("//*[contains(@class,'review')]")
    };

    private final By[] reviewFormLocators = {
            By.cssSelector(".review-form"),
            By.cssSelector("form[class*='review']"),
            By.cssSelector("[class*='review-form']")
    };

    private final By[] reviewTextInputLocators = {
            By.cssSelector("textarea[name='review']"),
            By.cssSelector("textarea[name='comment']"),
            By.cssSelector("textarea[name='text']"),
            By.cssSelector("textarea[placeholder*='review' i]"),
            By.cssSelector("textarea[placeholder*='comment' i]"),
            By.cssSelector("textarea")
    };

    private final By[] ratingInputLocators = {
            By.cssSelector("input[name='rating']"),
            By.cssSelector("input[name='score']"),
            By.cssSelector("[class*='star']"),
            By.cssSelector("[class*='rating'] input")
    };

    private final By[] submitReviewLocators = {
            By.cssSelector("form button[type='submit']"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'submit')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'review')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'post')]")
    };

    private final By reviewCards = By.cssSelector(
            ".review-card, [class*='review-card'], .review-item, [class*='review-item']");

    private final By[] chatButtonLocators = {
            By.cssSelector(".btn-chat"),
            By.cssSelector("[class*='btn-chat']"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat with vendor')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat')]"),
            By.cssSelector(".chat-vendor-btn, [class*='chat-with-vendor']")
    };

    private final By viewCountLocator = By.cssSelector(
            ".view-count, [class*='view-count'], [class*='views'], .views-count, " +
            "[class*='view'] span, [class*='views'] span");

    private final By[] vendorCardLocators = {
            By.cssSelector(".vendor-card"),
            By.cssSelector("[class*='vendor-card']"),
            By.cssSelector(".provider-card"),
            By.cssSelector(".service-provider-card")
    };

    private final By[] seeAllVendorServicesLocators = {
            By.xpath("//a[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'see all')]"),
            By.xpath("//a[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'all services')]"),
            By.cssSelector("[class*='see-all'], [class*='all-services']")
    };

    private final By thumbnails = By.cssSelector(
            ".thumbnail, [class*='thumbnail'], .gallery-thumb, [class*='gallery'] img[class*='thumb']");

    private final By primaryImage = By.cssSelector(
            ".primary-image img, .main-image img, [class*='primary-image'] img, " +
            "[class*='main-image'] img, .service-image img");

    public ServiceDetailPage(WebDriver driver) {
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

    public void navigateTo(String baseUrl, String sid) {
        driver.get(baseUrl + "/services/" + sid);
        
        wait.until(d -> {
            for (By loc : pageReadyLocators) {
                if (!d.findElements(loc).isEmpty()) return true;
            }
            return false;
        });
    }

    public boolean isPageDisplayed() {
        return findFirst(pageReadyLocators) != null ||
               !driver.findElements(By.cssSelector("h1")).isEmpty();
    }

    public String getServiceName() {
        
        WebElement el = findFirst(serviceNameLocators);
        if (el != null && !el.getText().trim().isEmpty()) return el.getText().trim();

        try {
            Object result = ((JavascriptExecutor) driver).executeScript(
                "var tags = ['h1','h2','.service-title','.listing-title','.detail-name'," +
                "            '.sd-title','.info-title','.card-title','.page-title'];" +
                "for (var t of tags) {" +
                "  var els = document.querySelectorAll(t);" +
                "  for (var e of els) {" +
                "    var txt = (e.textContent || '').trim();" +
                "    if (txt.length > 0 && txt.length < 300) return txt;" +
                "  }" +
                "}" +
                "return '';");
            if (result != null && !result.toString().trim().isEmpty())
                return result.toString().trim();
        } catch (Exception ignored) {}
        return "";
    }

    public boolean isPriceVisible() {
        return findFirst(priceLocators) != null;
    }

    public boolean isVendorNameVisible() {
        
        if (findFirst(vendorNameLocators) != null) return true;
        
        try {
            ((JavascriptExecutor) driver)
                    .executeScript("window.scrollTo(0, document.body.scrollHeight / 2)");
        } catch (Exception ignored) {}
        return findFirst(vendorNameLocators) != null;
    }

    public boolean isReviewSectionVisible() {
        return findFirst(reviewSectionLocators) != null;
    }

    public boolean isReviewFormVisible() {
        return findFirst(reviewFormLocators) != null;
    }

    public int getReviewCount() {
        List<WebElement> reviews = driver.findElements(reviewCards);
        return (int) reviews.stream().filter(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        }).count();
    }

    public boolean isOnServiceDetailPage() {
        return driver.getCurrentUrl().contains("/services/");
    }

    public void submitReview(String reviewText) {
        WebElement textArea = findFirst(reviewTextInputLocators);
        if (textArea != null) {
            highlight(textArea);
            textArea.clear();
            textArea.sendKeys(reviewText);
        }

        List<WebElement> stars = driver.findElements(By.cssSelector("[class*='star'], [class*='rating'] span"));
        if (stars.size() >= 5) {
            WebElement fifthStar = stars.get(4);
            highlight(fifthStar);
            try { fifthStar.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", fifthStar); }
        }

        WebElement submitBtn = findFirst(submitReviewLocators);
        if (submitBtn != null) {
            highlight(submitBtn);
            try { submitBtn.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn); }
        }
    }

    public boolean isChatWithVendorButtonVisible() { return findFirst(chatButtonLocators) != null; }

    public void clickChatWithVendor() {
        WebElement btn = findFirst(chatButtonLocators);
        if (btn != null) {
            highlight(btn);
            try { btn.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn); }
        }
    }

    public String getViewCountText() {
        
        try { ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 400);"); } catch (Exception ignored) {}
        List<WebElement> els = driver.findElements(viewCountLocator);
        for (WebElement e : els) {
            try { if (e.isDisplayed()) return e.getText().trim(); } catch (Exception ignored) {}
        }
        return "";
    }

    public boolean isViewCountVisible() { return !driver.findElements(viewCountLocator).isEmpty(); }

    public boolean isVendorCardVisible() {
        
        WebElement el = findFirst(vendorCardLocators);
        if (el != null) return true;
        
        return isVendorNameVisible();
    }

    public boolean isSeeAllVendorServicesLinkVisible() { return findFirst(seeAllVendorServicesLocators) != null; }

    public void clickSeeAllVendorServices() {
        WebElement link = findFirst(seeAllVendorServicesLocators);
        if (link != null) {
            highlight(link);
            try { link.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link); }
        }
    }

    public boolean isImageGalleryVisible() {
        return !driver.findElements(thumbnails).isEmpty() ||
               !driver.findElements(primaryImage).isEmpty();
    }

    public int getThumbnailCount() {
        return (int) driver.findElements(thumbnails).stream().filter(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        }).count();
    }

    public void clickThumbnailByIndex(int index) {
        List<WebElement> thumbs = driver.findElements(thumbnails);
        if (thumbs.size() > index) {
            WebElement thumb = thumbs.get(index);
            highlight(thumb);
            try { thumb.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", thumb); }
        }
    }

    public String getPriceLabelText() {
        
        WebElement el = findFirst(priceLocators);
        if (el != null && !el.getText().trim().isEmpty()) return el.getText().trim();

        try {
            Object result = ((JavascriptExecutor) driver).executeScript(
                "var selectors = ['.price-tag','.price-block','.price','.service-price'," +
                "                 '[class*=\"price\"]','[class*=\"rate\"]','[class*=\"cost\"]'];" +
                "for (var s of selectors) {" +
                "  var els = document.querySelectorAll(s);" +
                "  for (var e of els) {" +
                "    var txt = (e.textContent || '').trim();" +
                "    if (txt.length > 0 && txt.length < 100) return txt;" +
                "  }" +
                "}" +
                
                "var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);" +
                "var node;" +
                "while ((node = walker.nextNode())) {" +
                "  var t = node.textContent.trim();" +
                "  if ((t.includes('₹') || t.includes('$') || /\\d+/.test(t)) && t.length < 50) return t;" +
                "}" +
                "return '';");
            if (result != null && !result.toString().trim().isEmpty())
                return result.toString().trim();
        } catch (Exception ignored) {}
        return "";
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
}
