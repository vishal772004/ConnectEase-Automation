package com.cts.connectease.base;

import com.cts.connectease.constants.AppConstants;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.time.Duration;

public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    protected final String BASE_URL          = AppConstants.BASE_URL;
    protected final String CUSTOMER_EMAIL    = AppConstants.CUSTOMER_EMAIL;
    protected final String CUSTOMER_PASSWORD = AppConstants.CUSTOMER_PASSWORD;
    protected final String VENDOR_EMAIL      = AppConstants.VENDOR_EMAIL;
    protected final String VENDOR_PASSWORD   = AppConstants.VENDOR_PASSWORD;

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().browserVersion("146").setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");           
        options.addArguments("--window-size=1920,1080");  
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-gpu");            

        driver = new ChromeDriver(options);
        wait   = new WebDriverWait(driver, Duration.ofSeconds(60));

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

        driver.get(BASE_URL);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected void highlight(WebElement element) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript(
                "arguments[0].style.outline='3px solid #f59e0b';" +
                "arguments[0].style.backgroundColor='#fef9c3';" +
                "arguments[0].style.transition='all 0.1s';",
                element);
            js.executeScript(
                "arguments[0].style.outline='';" +
                "arguments[0].style.backgroundColor='';",
                element);
        } catch (Exception ignored) {}
    }

    protected void clearSession() {
        try { driver.manage().deleteAllCookies(); } catch (Exception ignored) {}
        try {
            ((JavascriptExecutor) driver).executeScript(
                "try { localStorage.clear(); } catch(e){} " +
                "try { sessionStorage.clear(); } catch(e){}");
        } catch (Exception ignored) {}
    }

}
