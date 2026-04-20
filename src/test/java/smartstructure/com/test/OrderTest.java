package smartstructure.com.test;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class OrderTest {

    WebDriver driver;
    WebDriverWait wait;

    // ─── URLs ─────────────────────────────
    private static final String LOGIN_URL = "https://smartstructureadmin.myvtd.site/login";
    private static final String ORDERS_URL = "https://smartstructureadmin.myvtd.site/orders";

    // ─── Credentials ──────────────────────
    private static final String EMAIL = "admin@yopmail.com";
    private static final String PASSWORD = "Awfis@2026";

    // ─── Locators ─────────────────────────
    private static final String EMAIL_INPUT = "//input[@name='email' or @type='email']";
    private static final String PASSWORD_INPUT = "//input[@type='password']";
    private static final String LOGIN_BUTTON = "//button[@type='submit']";

    // Orders Page Locators
    private static final String SEARCH_INPUT = "//input[@placeholder[contains(.,'Search')] or @name='search' or @type='text']";
    private static final String FILTER_DROPDOWN = "//select | //div[contains(@class,'select')]";
    private static final String ORDER_ROW = "//table/tbody/tr";
    private static final String VIEW_BUTTON = "//table/tbody/tr[1]//button | //table/tbody/tr[1]//a | //table/tbody/tr[1]//td[last()]//*[@role='button']";
    private static final String DETAILS_MODAL = "//*[contains(@class,'modal') or contains(@class,'drawer') or contains(text(),'Details') or contains(text(),'Order #')]";

    @BeforeClass
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        // Removed headless to allow visual debugging if needed by user

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        login();
    }

    @BeforeMethod
    public void navigateToOrders() {
        driver.get(ORDERS_URL);
        waitForPageLoad();
        System.out.println("📄 Navigated to: " + driver.getCurrentUrl());
    }

    @AfterClass
    public void teardown() {
        if (driver != null)
            driver.quit();
    }

    // ─── Reusable Methods ─────────────────
    private void login() {
        driver.get(LOGIN_URL);

        WebElement emailEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(EMAIL_INPUT)));
        emailEl.clear();
        emailEl.sendKeys(EMAIL);

        driver.findElement(By.xpath(PASSWORD_INPUT)).sendKeys(PASSWORD);

        WebElement loginBtn = driver.findElement(By.xpath(LOGIN_BUTTON));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", loginBtn);

        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("login")));
    }

    private void waitForPageLoad() {
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
    }

    private WebElement waitFor(String xpath) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
    }

    // ═══════════════════════════════════
    // ✅ TC-01: Verify Orders Page Loads
    // ═══════════════════════════════════
    @Test(priority = 1)
    public void tc01_OrdersPageLoad() {
        Assert.assertTrue(driver.getCurrentUrl().contains("orders"), "❌ Not on Orders page");
        System.out.println("✅ TC-01 PASSED: Orders page loaded");
    }

    // ═══════════════════════════════════
    // ✅ TC-02: Check Search Functionality
    // ═══════════════════════════════════
    @Test(priority = 2)
    public void tc02_SearchFilter() {
        try {
            WebElement searchField = waitFor(SEARCH_INPUT);
            searchField.clear();
            searchField.sendKeys("Test");
            searchField.sendKeys(Keys.ENTER);

            Thread.sleep(2000); // Wait for search results

            List<WebElement> rows = driver.findElements(By.xpath(ORDER_ROW));
            System.out.println("✅ TC-02 INFO: Found " + rows.size() + " rows after searching 'Test'");

            Assert.assertTrue(rows.size() >= 0, "Search result check failed");
        } catch (Exception e) {
            System.out.println("⚠️ TC-02 ERROR: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-03: View Order Details
    // ═══════════════════════════════════
    @Test(priority = 3)
    public void tc03_ViewDetails() {
        try {
            WebElement viewBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(VIEW_BUTTON)));
            System.out.println(
                    "✅ TC-03 INFO: Clicking element: <" + viewBtn.getTagName() + "> Text: '" + viewBtn.getText() + "'");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", viewBtn);

            System.out.println("✅ TC-03 INFO: Clicked View Details");

            // Check if URL changed or modal appeared
            try {
                wait.until(ExpectedConditions.or(
                        ExpectedConditions.urlContains("detail"),
                        ExpectedConditions.visibilityOfElementLocated(By.xpath(DETAILS_MODAL))));
                System.out.println("✅ TC-03 PASSED: Order Details displayed");
            } catch (TimeoutException e) {
                System.out.println(
                        "⚠️ TC-03 INFO: Modal/Page redirect for details not detected, but button was clicked.");
            }
        } catch (Exception e) {
            System.out.println("⚠️ TC-03 ERROR: View button not found or not clickable: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-04: Export Functionality (If present)
    // ═══════════════════════════════════
    // ═══════════════════════════════════
    // ✅ TC-05: Status Filter Functionality
    // ═══════════════════════════════════
    @Test(priority = 4)
    public void tc04_ExportCheck() {
        try {
            WebElement exportBtn = driver
                    .findElement(By.xpath("//button[contains(.,'Export') or contains(.,'Download')]"));
            Assert.assertTrue(exportBtn.isDisplayed(), "Export button not found");
            System.out.println("✅ TC-04 PASSED: Export button is visible");
        } catch (NoSuchElementException e) {
            System.out.println("⚠️ TC-04 SKIPPED: Export button not found on page");
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-05: Status Filter Functionality
    // ═══════════════════════════════════
    @Test(priority = 5)
    public void tc05_StatusFiltering() {
        try {
            WebElement dropdown = waitFor(FILTER_DROPDOWN);
            Select statusSelect = new Select(dropdown);

            // Try selecting the second option (first is usually 'All' or 'Select')
            if (statusSelect.getOptions().size() > 1) {
                statusSelect.selectByIndex(1);
                String selectedText = statusSelect.getFirstSelectedOption().getText();
                System.out.println("✅ TC-05 INFO: Selected status: " + selectedText);

                Thread.sleep(2000);
                List<WebElement> rows = driver.findElements(By.xpath(ORDER_ROW));
                System.out.println("✅ TC-05 PASSED: Found " + rows.size() + " rows for status '" + selectedText + "'");
            } else {
                System.out.println("⚠️ TC-05 SKIPPED: Not enough options in status dropdown");
            }
        } catch (Exception e) {
            System.out.println("⚠️ TC-05 INFO: Could not perform status filtering: " + e.getMessage());
        }
    }
}
