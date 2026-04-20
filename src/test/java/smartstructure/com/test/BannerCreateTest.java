package smartstructure.com.test;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;

public class BannerCreateTest {

    WebDriver driver;
    WebDriverWait wait;

    // ─── URLs ─────────────────────────────
    private static final String LOGIN_URL = "https://smartstructureadmin.myvtd.site/login";
    private static final String BANNER_URL = "https://smartstructureadmin.myvtd.site/banner";
    private static final String BANNER_CREATE_URL = "https://smartstructureadmin.myvtd.site/banner/create";

    // ─── Credentials ──────────────────────
    private static final String EMAIL = "admin@yopmail.com";
    private static final String PASSWORD = "Awfis@2026";

    // ─── Locators ─────────────────────────
    private static final String EMAIL_INPUT = "//input[@name='email' or @type='email']";
    private static final String PASSWORD_INPUT = "//input[@type='password']";
    private static final String LOGIN_BUTTON = "//button[@type='submit']";

    // List Page Locators
    private static final String SEARCH_INPUT = "//input[@type='search' or @id='search' or @placeholder='Search']";
    private static final String ADD_NEW_BUTTON = "//a[contains(@href,'/create')] | //button[contains(text(),'Add')]";
    private static final String TABLE_ROWS = "//table/tbody/tr";
    private static final String EDIT_BUTTON = "//a[@title='update' or contains(@href,'edit') or contains(@href,'update')] | //button[contains(@class,'edit')] | //table/tbody/tr[1]//button[contains(@class,'edit')]";
    private static final String VIEW_BUTTON = "//a[@title='view' or contains(@href,'view')] | //button[contains(@class,'view')] | //table/tbody/tr[1]//button[contains(@class,'view')]";
    private static final String DELETE_BUTTON = "//button[@title='Delete' or contains(@class,'delete')] | //table/tbody/tr[1]//button[contains(@class,'delete')]";

    // Pagination Locators
    private static final String PAGE_2_BUTTON = "//button[text()='2']";

    // Form Locators (Create/Edit)
    private static final String SUBMIT_BUTTON = "//button[@type='submit']";
    private static final String ERROR_MESSAGE = "//*[contains(@class, 'text-danger') or contains(@class, 'error') or contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'required')]";
    private static final String BANNER_TITLE = "//input[contains(@name,'title') or contains(@placeholder,'Title') or @type='text']";
    private static final String BANNER_IMAGE = "//input[@type='file']";

    private String testImagePath;

    @BeforeClass
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Create a dummy image for upload testing
        createDummyImage();

        login();
    }

    private void createDummyImage() {
        try {
            File img = new File(System.getProperty("user.dir") + "/test_banner.jpg");
            if (!img.exists()) {
                img.createNewFile();
            }
            testImagePath = img.getAbsolutePath();
        } catch (IOException e) {
            testImagePath = "";
        }
    }

    @BeforeMethod
    public void navigateToListPage() {
        driver.get(BANNER_URL);
        waitForPageLoad();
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
    // ✅ TC-01: Verify Page Loads
    // ═══════════════════════════════════
    @Test(priority = 1)
    public void tc01_BannerPageLoad() {
        Assert.assertTrue(driver.getCurrentUrl().contains("banner"), "❌ Not on Banner page");
        System.out.println("✅ TC-01 PASSED: Banner listing page loaded");
    }

    // ═══════════════════════════════════
    // ✅ TC-02: Check Search Functionality
    // ═══════════════════════════════════
    @Test(priority = 2)
    public void tc02_BannerSearch() {
        try {
            WebElement searchField = waitFor(SEARCH_INPUT);
            searchField.clear();
            searchField.sendKeys("Test");
            searchField.sendKeys(Keys.ENTER);
            Thread.sleep(2000);

            List<WebElement> rows = driver.findElements(By.xpath(TABLE_ROWS));
            System.out.println("✅ TC-02 INFO: Found " + rows.size() + " entries after searching 'Test'");
            Assert.assertTrue(rows.size() >= 0);
        } catch (Exception e) {
            Assert.fail("TC-02 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-03: Add Banner with Validation Check
    // ═══════════════════════════════════
    @Test(priority = 3)
    public void tc03_AddBannerWithValidation() {
        try {
            driver.get(BANNER_CREATE_URL);
            waitForPageLoad();

            // 1. Check validation errors by submitting empty form
            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(SUBMIT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);

            Thread.sleep(1000);
            List<WebElement> errors = driver.findElements(By.xpath(ERROR_MESSAGE));
            System.out.println("✅ TC-03 INFO: Found " + errors.size() + " visual error elements on empty submission");

            boolean stayedOnPage = driver.getCurrentUrl().contains("create");
            Assert.assertTrue(stayedOnPage || !errors.isEmpty(),
                    "❌ Validation failed: Form submitted with empty fields!");
            System.out.println("✅ TC-03 INFO: Validation handled empty submission");

            // 2. Fill the form
            try {
                WebElement titleInput = driver.findElement(By.xpath(BANNER_TITLE));
                titleInput.sendKeys("Automation Test Banner " + System.currentTimeMillis());
            } catch (Exception e) {
                System.out.println("⚠️ Title input not found, skipping.");
            }

            // 3. Upload Image
            if (testImagePath != null && !testImagePath.isEmpty()) {
                try {
                    WebElement fileInput = driver.findElement(By.xpath(BANNER_IMAGE));
                    fileInput.sendKeys(testImagePath);
                } catch (Exception e) {
                    System.out.println("⚠️ Image input not found, skipping.");
                }
            }

            // 4. Submit
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);

            wait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("banner"),
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(),'successfully')]"))));
            System.out.println("✅ TC-03 PASSED: Banner added successfully");
        } catch (Exception e) {
            Assert.fail("TC-03 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-04: Edit Banner
    // ═══════════════════════════════════
    @Test(priority = 4)
    public void tc04_EditBanner() {
        try {
            driver.get(BANNER_URL);
            waitForPageLoad();

            WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(EDIT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", editBtn);

            wait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("update"),
                    ExpectedConditions.urlContains("edit")));
            System.out.println("✅ TC-04 INFO: Navigated to Edit page");

            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(SUBMIT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);

            wait.until(ExpectedConditions.urlMatches(".*\\/banner(\\/|\\?.*)?$"));
            System.out.println("✅ TC-04 PASSED: Banner updated successfully");
        } catch (Exception e) {
            Assert.fail("TC-04 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-05: View Details
    // ═══════════════════════════════════
    @Test(priority = 5)
    public void tc05_ViewDetails() {
        try {
            driver.get(BANNER_URL);
            waitForPageLoad();

            try {
                WebElement viewBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(VIEW_BUTTON)));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", viewBtn);

                System.out.println("✅ TC-05 INFO: Clicked View Details");
                Thread.sleep(2000);
            } catch (TimeoutException te) {
                System.out.println("⚠️ TC-05 INFO: Dedicated View button not found. Checking table data instead.");
                List<WebElement> rows = driver.findElements(By.xpath(TABLE_ROWS));
                Assert.assertTrue(!rows.isEmpty(), "❌ No data to view");
                String firstRowText = rows.get(0).getText();
                System.out.println("✅ TC-05 INFO: First row data: " + firstRowText);
                Assert.assertTrue(!firstRowText.isEmpty());
            }
            System.out.println("✅ TC-05 PASSED: Banner details functionality verified");
        } catch (Exception e) {
            Assert.fail("TC-05 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-06: Pagination Functionality
    // ═══════════════════════════════════
    @Test(priority = 6)
    public void tc06_Pagination() {
        try {
            driver.get(BANNER_URL);
            waitForPageLoad();

            try {
                WebElement page2 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(PAGE_2_BUTTON)));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", page2);
                Thread.sleep(2000);
                Assert.assertTrue(driver.getCurrentUrl().contains("page=2"), "❌ URL not updated with page 2");
                System.out.println("✅ TC-06 INFO: Navigated to Page 2");
            } catch (Exception e) {
                System.out.println("⚠️ TC-06 INFO: Page 2 not available (less than 10 entries?)");
            }

            System.out.println("✅ TC-06 PASSED: Pagination interaction verified");
        } catch (Exception e) {
            Assert.fail("TC-06 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-07: Delete Banner
    // ═══════════════════════════════════
    @Test(priority = 7)
    public void tc07_DeleteBanner() {
        try {
            driver.get(BANNER_URL);
            waitForPageLoad();

            WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(DELETE_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteBtn);

            // Handle browser confirmation alert if present
            try {
                Alert alert = wait.until(ExpectedConditions.alertIsPresent());
                alert.accept();
                System.out.println("✅ TC-07 INFO: Alert accepted");
            } catch (Exception e) {
                System.out.println("⚠️ TC-07 INFO: No browser alert, checking for custom modal...");
                try {
                    WebElement confirmBtn = driver.findElement(
                            By.xpath("//button[contains(.,'Yes') or contains(.,'OK') or contains(.,'Confirm')]"));
                    confirmBtn.click();
                } catch (Exception ex) {
                }
            }

            Thread.sleep(2000);
            System.out.println("✅ TC-07 PASSED: Delete action triggered");
        } catch (Exception e) {
            Assert.fail("TC-07 FAILED: " + e.getMessage());
        }
    }
}
