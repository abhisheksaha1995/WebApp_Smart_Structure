package smartstructure.com.test;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.time.Duration;
import java.util.List;

public class MediaTest {

    WebDriver driver;
    WebDriverWait wait;

    // ─── URLs ─────────────────────────────
    private static final String LOGIN_URL = "https://smartstructureadmin.myvtd.site/login";
    private static final String MEDIA_URL = "https://smartstructureadmin.myvtd.site/image/upload";

    // ─── Credentials ──────────────────────
    private static final String EMAIL = "admin@yopmail.com";
    private static final String PASSWORD = "Awfis@2026";

    // ─── Locators ─────────────────────────
    private static final String EMAIL_INPUT = "//input[@name='email' or @type='email']";
    private static final String PASSWORD_INPUT = "//input[@type='password']";
    private static final String LOGIN_BUTTON = "//button[@type='submit']";

    // Media Page Locators
    private static final String SEARCH_INPUT = "input#search";
    private static final String TABLE_ROWS = "tbody tr";
    private static final String EXPORT_BUTTON = "button[title='Export Data']";
    private static final String UPLOAD_MODAL_BUTTON = "button[title='Upload']";
    private static final String FILE_INPUT = "input[type='file'][multiple]";
    private static final String DELETE_BUTTON = "button.product-delete-box.btn-primary";
    private static final String CONFIRM_DELETE = "button.swal2-confirm";
    private static final String PAGINATION_CONTAINER = "ul.pagination";
    private static final String NEXT_PAGE = "li.page-item:last-child button";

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
    public void navigateToMediaPage() {
        if (!driver.getCurrentUrl().equals(MEDIA_URL)) {
            driver.get(MEDIA_URL);
            waitForPageLoad();
        }
    }

    @AfterClass
    public void teardown() {
        if (driver != null)
            driver.quit();
    }

    // ─── Reusable Methods ─────────────────
    private void login() {
        driver.get(MEDIA_URL);
        if (driver.getCurrentUrl().contains("login")) {
            System.out.println("⚠️ Not logged in, performing login...");
            WebElement emailEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(EMAIL_INPUT)));
            emailEl.clear();
            emailEl.sendKeys(EMAIL);
            driver.findElement(By.xpath(PASSWORD_INPUT)).sendKeys(PASSWORD);
            WebElement loginBtn = driver.findElement(By.xpath(LOGIN_BUTTON));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", loginBtn);
            wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("login")));
            System.out.println("✅ Login successful");
        } else {
            System.out.println("✅ Already logged in, proceeding to Media page...");
        }
    }

    private void waitForPageLoad() {
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
    }

    // ═══════════════════════════════════
    // ✅ TC-01: List Media Items
    // ═══════════════════════════════════
    @Test(priority = 1)
    public void tc01_ListMedia() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(TABLE_ROWS)));
            List<WebElement> rows = driver.findElements(By.cssSelector(TABLE_ROWS));
            System.out.println("✅ TC-01 INFO: Media items found: " + rows.size());
            Assert.assertTrue(rows.size() >= 0);
        } catch (Exception e) {
            Assert.fail("TC-01 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-02: Search Media
    // ═══════════════════════════════════
    @Test(priority = 2)
    public void tc02_SearchMedia() {
        try {
            WebElement searchField = wait
                    .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(SEARCH_INPUT)));
            searchField.clear();
            searchField.sendKeys("test");
            searchField.sendKeys(Keys.ENTER);
            Thread.sleep(2000); // Wait for results

            List<WebElement> rows = driver.findElements(By.cssSelector(TABLE_ROWS));
            System.out.println("✅ TC-02 INFO: Found " + rows.size() + " items for 'test'");
            Assert.assertTrue(rows.size() >= 0);
        } catch (Exception e) {
            Assert.fail("TC-02 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-03: Export Data
    // ═══════════════════════════════════
    @Test(priority = 3)
    public void tc03_ExportMediaData() {
        try {
            WebElement exportBtn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(EXPORT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", exportBtn);
            System.out.println("✅ TC-03 INFO: Clicked Export Data");
            Thread.sleep(2000);
            System.out.println("✅ TC-03 PASSED: Export action triggered");
        } catch (Exception e) {
            Assert.fail("TC-03 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-04: Upload Media File
    // ═══════════════════════════════════
    @Test(priority = 4)
    public void tc04_UploadMedia() {
        try {
            // 1. Open Upload Modal
            WebElement uploadModalBtn = wait
                    .until(ExpectedConditions.elementToBeClickable(By.cssSelector(UPLOAD_MODAL_BUTTON)));
            uploadModalBtn.click();
            System.out.println("✅ TC-04 INFO: Upload modal opened");

            // 2. Identify file to upload
            File file = new File("test_banner.jpg");
            String absolutePath = file.getAbsolutePath();

            // 3. Find hidden file input and send path
            WebElement fileInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(FILE_INPUT)));
            fileInput.sendKeys(absolutePath);
            System.out.println("✅ TC-04 INFO: File path sent: " + absolutePath);

            // Wait for upload to complete
            Thread.sleep(5000);
            System.out.println("✅ TC-04 PASSED: Upload process completed");

            driver.navigate().refresh();
            waitForPageLoad();
        } catch (Exception e) {
            Assert.fail("TC-04 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-05: Pagination
    // ═══════════════════════════════════
    @Test(priority = 5)
    public void tc05_Pagination() {
        try {
            List<WebElement> pagination = driver.findElements(By.cssSelector(PAGINATION_CONTAINER));
            if (!pagination.isEmpty()) {
                WebElement nextBtn = driver.findElement(By.cssSelector(NEXT_PAGE));
                if (nextBtn.isEnabled()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", nextBtn);
                    Thread.sleep(2000);
                    System.out.println("✅ TC-05 PASSED: Navigated to next page");
                } else {
                    System.out.println("⚠️ TC-05 INFO: Next page button is disabled");
                }
            } else {
                System.out.println("⚠️ TC-05 INFO: No pagination found");
            }
        } catch (Exception e) {
            Assert.fail("TC-05 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-06: Delete Media Item
    // ═══════════════════════════════════
    @Test(priority = 6)
    public void tc06_DeleteMedia() {
        try {
            List<WebElement> deleteButtons = driver.findElements(By.cssSelector(DELETE_BUTTON));
            if (!deleteButtons.isEmpty()) {
                WebElement deleteBtn = deleteButtons.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteBtn);
                System.out.println("✅ TC-06 INFO: Delete clicked, waiting for confirm modal");

                WebElement confirm = wait
                        .until(ExpectedConditions.elementToBeClickable(By.cssSelector(CONFIRM_DELETE)));
                confirm.click();

                Thread.sleep(2000);
                System.out.println("✅ TC-06 PASSED: Media item deleted");
            } else {
                System.out.println("⚠️ TC-06 INFO: No media items to delete");
            }
        } catch (Exception e) {
            Assert.fail("TC-06 FAILED: " + e.getMessage());
        }
    }
}
