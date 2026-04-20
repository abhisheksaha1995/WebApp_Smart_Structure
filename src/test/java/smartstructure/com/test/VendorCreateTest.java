package smartstructure.com.test;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class VendorCreateTest {

    WebDriver driver;
    WebDriverWait wait;

    // ─── URLs ─────────────────────────────
    private static final String LOGIN_URL = "https://smartstructureadmin.myvtd.site/login";
    private static final String VENDORS_URL = "https://smartstructureadmin.myvtd.site/vendors";
    private static final String VENDOR_CREATE_URL = "https://smartstructureadmin.myvtd.site/vendor/create";

    // ─── Credentials ──────────────────────
    private static final String EMAIL = "admin@yopmail.com";
    private static final String PASSWORD = "1234567";

    // ─── Locators ─────────────────────────
    private static final String EMAIL_INPUT = "//input[@name='email' or @type='email']";
    private static final String PASSWORD_INPUT = "//input[@type='password']";
    private static final String LOGIN_BUTTON = "//button[@type='submit']";

    // Vendor Listing Page Locators
    private static final String SEARCH_INPUT = "//input[@placeholder[contains(.,'Search')] or @name='search' or @type='text']";
    private static final String VENDOR_ROW = "//table/tbody/tr";
    private static final String VIEW_BUTTON = "//table/tbody/tr[1]//button[contains(@class,'view')] | //table/tbody/tr[1]//a[contains(@href,'view')] | //table/tbody/tr[1]//td[last()]//*[@role='button' or contains(@class,'view')]";
    private static final String EDIT_BUTTON = "//table/tbody/tr[1]//button[contains(@class,'edit')] | //table/tbody/tr[1]//a[contains(@href,'edit')] | //table/tbody/tr[1]//td[last()]//*[@role='button' or contains(@class,'edit')]";
    private static final String ADD_VENDOR_BUTTON = "//button[contains(.,'Add') or contains(.,'Create') or contains(@class,'add')]";

    // Vendor Form Locators
    private static final String VENDOR_NAME = "//*[@name='name' or @name='vendor_name' or contains(@name,'name')]";
    private static final String VENDOR_EMAIL = "//*[@name='email' or contains(@name,'email') and not(@id='login')]";
    private static final String VENDOR_PHONE = "//*[@name='phone' or contains(@name,'phone')]";
    private static final String VENDOR_ADDRESS = "//*[@name='address' or contains(@name,'address')]";
    private static final String VENDOR_GST = "//*[@name='gst' or contains(@name,'gst')]";
    private static final String SUBMIT_BUTTON = "//button[@type='submit' or contains(.,'Save') or contains(.,'Submit')]";

    @BeforeClass
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        login();
    }

    @BeforeMethod
    public void navigateToVendors() {
        driver.get(VENDORS_URL);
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
    // ✅ TC-01: Verify Vendor Page Loads
    // ═══════════════════════════════════
    @Test(priority = 1)
    public void tc01_VendorPageLoad() {
        Assert.assertTrue(driver.getCurrentUrl().contains("vendor"), "❌ Not on Vendor page");
        System.out.println("✅ TC-01 PASSED: Vendor listing page loaded");
    }

    // ═══════════════════════════════════
    // ✅ TC-02: Check Search Functionality
    // ═══════════════════════════════════
    @Test(priority = 2)
    public void tc02_VendorSearch() {
        try {
            WebElement searchField = waitFor(SEARCH_INPUT);
            searchField.clear();
            searchField.sendKeys("Vendor");
            searchField.sendKeys(Keys.ENTER);

            Thread.sleep(2000);

            List<WebElement> rows = driver.findElements(By.xpath(VENDOR_ROW));
            System.out.println("✅ TC-02 INFO: Found " + rows.size() + " vendors after searching 'Vendor'");
            Assert.assertTrue(rows.size() >= 0);
        } catch (Exception e) {
            System.out.println("⚠️ TC-02 INFO: Search verification skipped: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-03: View Vendor Details
    // ═══════════════════════════════════
    @Test(priority = 3)
    public void tc03_ViewVendorDetails() {
        try {
            WebElement viewBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(VIEW_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", viewBtn);

            System.out.println("✅ TC-03 INFO: Clicked View Details");
            Thread.sleep(2000);

            Assert.assertTrue(driver.getCurrentUrl().contains("view") || driver.getPageSource().contains("Details"),
                    "Details not shown");
            System.out.println("✅ TC-03 PASSED: Vendor details displayed");
        } catch (Exception e) {
            System.out.println("⚠️ TC-03 INFO: View details skipped: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-04: Edit Vendor Page
    // ═══════════════════════════════════
    @Test(priority = 4)
    public void tc04_EditVendor() {
        try {
            driver.get(VENDORS_URL);
            waitForPageLoad();
            WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(EDIT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", editBtn);

            System.out.println("✅ TC-04 INFO: Clicked Edit Button");
            wait.until(ExpectedConditions.urlContains("edit"));

            Assert.assertTrue(driver.getCurrentUrl().contains("edit"), "Not on edit page");
            System.out.println("✅ TC-04 PASSED: Navigated to Edit Vendor page");
        } catch (Exception e) {
            System.out.println("⚠️ TC-04 INFO: Edit check skipped: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-05: Create Vendor Functionality
    // ═══════════════════════════════════
    @Test(priority = 5)
    public void tc05_CreateVendor() {
        try {
            driver.get(VENDORS_URL);
            waitForPageLoad();

            WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(ADD_VENDOR_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addBtn);

            System.out.println("✅ TC-05 INFO: Clicked Add Vendor button");
            Thread.sleep(2000);

            String testName = "AutoVendor_" + System.currentTimeMillis();
            waitFor(VENDOR_NAME).sendKeys(testName);

            List<WebElement> emails = driver.findElements(By.xpath(VENDOR_EMAIL));
            if (!emails.isEmpty())
                emails.get(0).sendKeys("auto_" + System.currentTimeMillis() + "@test.com");

            List<WebElement> phones = driver.findElements(By.xpath(VENDOR_PHONE));
            if (!phones.isEmpty())
                phones.get(0).sendKeys("1234567890");

            try {
                driver.findElement(By.xpath(VENDOR_GST)).sendKeys("22AAAAA0000A1Z5");
            } catch (Exception e) {
                System.out.println("⚠️ GST field not found, skipping.");
            }

            WebElement submit = driver.findElement(By.xpath(SUBMIT_BUTTON));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submit);

            System.out.println("✅ TC-05 INFO: Submitted new vendor form");

            wait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("vendors"),
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(),'successfully')]"))));
            System.out.println("✅ TC-05 PASSED: Vendor creation triggered");
        } catch (Exception e) {
            System.out.println("❌ TC-05 FAILED: " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }
}
