package com.cts.connectease.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ReviewsRatingsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By reviewCards = By.cssSelector(
            ".review-card, [class*='review-card'], .review-item, [class*='review-item'], " +
            ".review, [class*='reviews'] > div, [class*='review-list'] > div");

    private final By noReviewsLocator = By.cssSelector(
            ".no-reviews, [class*='no-review'], [class*='empty-reviews'], " +
            "[class*='no-ratings']");

    private final By reviewerNameLocator = By.cssSelector(
            ".reviewer-name, [class*='reviewer'], .review-author, [class*='review-user']");

    private final By reviewDateLocator = By.cssSelector(
            ".review-date, [class*='review-date'], .review-time, time");

    private final By reviewTextLocator = By.cssSelector(
            ".review-text, [class*='review-text'], .review-comment, [class*='comment']");

    private final By reviewRatingStars = By.cssSelector(
            ".review-stars, [class*='review-star'], [class*='star-rating'], .rating-stars");

    private final By averageRatingLocator = By.cssSelector(
            ".average-rating, [class*='avg-rating'], [class*='average-rating'], " +
            ".overall-rating, [class*='overall-rating']");

    private final By starPickerStars = By.cssSelector(
            ".star-picker .star, [class*='star-picker'] span, [class*='star-input'] span, " +
            ".rating-input .star, [class*='rating-picker'] [class*='star'], " +
            "label[class*='star'], [class*='interactive-star']");

    private final By starPickerLabel = By.cssSelector(
            ".star-label, [class*='star-label'], .rating-label, [class*='rating-label']");

    private final By[] reviewFormLocators = {
            By.cssSelector(".review-form"),
            By.cssSelector("form[class*='review']"),
            By.cssSelector("[class*='review-form']"),
            By.cssSelector("[class*='add-review']"),
            By.cssSelector("[class*='write-review']")
    };

    private final By[] reviewTextInputLocators = {
            By.cssSelector("textarea[name='review']"),
            By.cssSelector("textarea[name='comment']"),
            By.cssSelector("textarea[name='text']"),
            By.cssSelector("textarea[placeholder*='review' i]"),
            By.cssSelector("textarea[placeholder*='comment' i]"),
            By.cssSelector(".review-form textarea"),
            By.cssSelector("textarea")
    };

    private final By[] submitReviewLocators = {
            By.cssSelector(".review-form button[type='submit']"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'submit review')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'submit')]"),
            By.xpath("//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'post review')]")
    };

    private final By[] deleteReviewLocators = {
            By.cssSelector(".review-card .delete-btn, .review-item .delete-btn"),
            By.cssSelector("[class*='review-delete']"),
            By.xpath("//div[contains(@class,'review')]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete')]")
    };

    public ReviewsRatingsPage(WebDriver driver) {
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

    public void scrollToReviews() {
        try {
            WebElement reviewSection = driver.findElement(
                By.cssSelector(".reviews, .review-section, [class*='review']"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", reviewSection);
        } catch (Exception e) {
            try { ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight * 0.7);"); }
            catch (Exception ignored) {}
        }
    }

    public int getReviewCount() {
        return (int) driver.findElements(reviewCards).stream().filter(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        }).count();
    }

    public boolean hasReviews() { return getReviewCount() > 0; }

    public boolean isReviewerNameVisible() {
        return !driver.findElements(reviewerNameLocator).isEmpty();
    }

    public boolean isReviewTextVisible() {
        return driver.findElements(reviewTextLocator).stream().anyMatch(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        });
    }

    public boolean isReviewRatingStarsVisible() {
        return !driver.findElements(reviewRatingStars).isEmpty();
    }

    public boolean isNoReviewsMessageVisible() {
        List<WebElement> els = driver.findElements(noReviewsLocator);
        if (els.stream().anyMatch(e -> { try { return e.isDisplayed(); } catch (Exception ex) { return false; } }))
            return true;
        
        try {
            return !driver.findElements(By.xpath(
                "//*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no review') or " +
                "contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'be the first')]")).isEmpty();
        } catch (Exception e) { return false; }
    }

    public boolean isStarPickerVisible() { return !driver.findElements(starPickerStars).isEmpty(); }

    public int getStarPickerCount() {
        return (int) driver.findElements(starPickerStars).stream().filter(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        }).count();
    }

    public void hoverStar(int starIndex) {
        List<WebElement> stars = driver.findElements(starPickerStars);
        if (stars.size() >= starIndex) {
            WebElement star = stars.get(starIndex - 1);
            highlight(star);
            try {
                new org.openqa.selenium.interactions.Actions(driver).moveToElement(star).perform();
            } catch (Exception ignored) {}
        }
    }

    public void clickStar(int starIndex) {
        List<WebElement> stars = driver.findElements(starPickerStars);
        if (stars.size() >= starIndex) {
            WebElement star = stars.get(starIndex - 1);
            highlight(star);
            try { star.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", star); }
        }
    }

    public boolean isStarLabelVisible() {
        return !driver.findElements(starPickerLabel).isEmpty();
    }

    public boolean isPageDisplayed() {
        if (!driver.getCurrentUrl().contains("/services/")) return false;

        By[] pageIndicators = {
            By.cssSelector("h1"),
            By.cssSelector("h2"),
            By.cssSelector(".sd-page, .sd-wrap, .sd-grid, .sd-main"),
            By.cssSelector(".info-card"),
            By.cssSelector(".service-detail"),
            By.cssSelector("[class*='service-detail']"),
            By.cssSelector("[class*='detail']"),
            By.cssSelector("main")
        };
        for (By loc : pageIndicators) {
            try {
                if (!driver.findElements(loc).isEmpty()) return true;
            } catch (Exception ignored) {}
        }
        
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(
                "return document.querySelectorAll('h1,h2,main,[class*=\"detail\"],[class*=\"service\"]').length > 0;");
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            return false;
        }
    }

    public int getSelectedStarCount() {
        By selectedStars = By.cssSelector(
            "[class*='star'][class*='active'], [class*='star'][class*='selected'], " +
            "[class*='star'][class*='filled'], [class*='star'][class*='checked'], " +
            "[class*='star-active'], [class*='star-filled'], [class*='star-selected'], " +
            "label.active[class*='star'], label.checked[class*='star']");
        return (int) driver.findElements(selectedStars).stream().filter(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        }).count();
    }

    public boolean isRatingLabelVisible() { return isStarLabelVisible(); }

    public boolean isReviewTextInputVisible() { return findFirst(reviewTextInputLocators) != null; }

    public boolean isReviewFormVisible() { return findFirst(reviewFormLocators) != null; }

    public boolean isSubmitReviewButtonEnabled() {
        WebElement btn = findFirst(submitReviewLocators);
        if (btn == null) return false;
        try { return btn.isEnabled(); } catch (Exception e) { return false; }
    }

    public boolean isDeleteReviewButtonVisible() {
        return findFirst(deleteReviewLocators) != null;
    }

    public String getAverageRatingText() {
        List<WebElement> els = driver.findElements(averageRatingLocator);
        for (WebElement e : els) {
            try { if (e.isDisplayed()) return e.getText().trim(); } catch (Exception ignored) {}
        }
        return "";
    }

    public boolean isAverageRatingVisible() {
        return !driver.findElements(averageRatingLocator).isEmpty();
    }

    public void enterReviewText(String text) {
        WebElement ta = findFirst(reviewTextInputLocators);
        if (ta != null) { highlight(ta); ta.clear(); ta.sendKeys(text); }
    }

    public void submitReview(int starRating, String text) {
        scrollToReviews();
        clickStar(starRating);
        enterReviewText(text);
        WebElement btn = findFirst(submitReviewLocators);
        if (btn != null) {
            highlight(btn);
            try { btn.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn); }
        }
    }

    public void deleteFirstOwnReview() {
        WebElement btn = findFirst(deleteReviewLocators);
        if (btn != null) {
            highlight(btn);
            try { btn.click(); }
            catch (Exception e) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn); }
        }
    }

    public void clickDeleteFirstOwnReview() { deleteFirstOwnReview(); }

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

    public boolean isFormResetAfterSubmit() {
        WebElement ta = findFirst(reviewTextInputLocators);
        if (ta == null) return true;
        try { return ta.getAttribute("value") == null || ta.getAttribute("value").isEmpty(); }
        catch (Exception e) { return false; }
    }

}
