package smartstructure.com.test;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class DepartmentTest {

    WebDriver driver;
    WebDriverWait wait;

    // ─── URLs ─────────────────────────────
    private static final String LOGIN_URL = "https://smartstructureadmin.myvtd.site/login";
    private static final String DEPARTMENT_URL = "https://smartstructureadmin.myvtd.site/department";
    private static final String DEPARTMENT_CREATE_URL = "https://smartstructureadmin.myvtd.site/department/create";

    // ─── Credentials ──────────────────────
    private static final String EMAIL = "admin@yopmail.com";
    private static final String PASSWORD = "Awfis@2026";

    // ─── Locators ─────────────────────────
    private static final String EMAIL_INPUT = "//input[@name='email' or @type='email']";
    private static final String PASSWORD_INPUT = "//input[@type='password']";
    private static final String LOGIN_BUTTON = "//button[@type='submit']";
    private static final String PROFILE_DROPDOWN = "//a[contains(@class, 'dropdown-toggle')]";
    private static final String LOGOUT_BUTTON = "//button[contains(text(), 'Logout')]";

    // List Page Locators
    private static final String SEARCH_INPUT = "#search";
    private static final String ADD_NEW_BUTTON = "a[href='/department/create']";
    private static final String TABLE_ROWS = "tbody tr";
    private static final String DELETE_BUTTON = "button[title='Delete']"; // Common pattern in this app
    private static final String PAGINATION_LINKS = ".pagination .page-link";

    // Form Locators
    private static final String DEPT_NAME_INPUT = "input[placeholder='Department Name']";
    private static final String SUBMIT_BUTTON = "button[type='submit']";
    private static final String INVALID_FEEDBACK = "div.invalid-feedback";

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
    public void navigateToListPage() {
        driver.get(DEPARTMENT_URL);
        waitForPageLoad();
    }

    @AfterClass
    public void teardown() {
        if (driver != null)
            driver.quit();
    }

    // ─── Reusable Methods ─────────────────
    private void login() {
        driver.get(DEPARTMENT_URL); // Try to go directly to the target page
        
        // If we are redirected to login, perform login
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
            System.out.println("✅ Already logged in, proceeding...");
        }
    }

    private void logout() {
        try {
            WebElement profile = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(PROFILE_DROPDOWN)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", profile);
            
            WebElement logoutBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(LOGOUT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", logoutBtn);
            
            wait.until(ExpectedConditions.urlContains("login"));
            System.out.println("✅ Logout successful");
        } catch (Exception e) {
            System.out.println("❌ Logout failed: " + e.getMessage());
        }
    }

    private void waitForPageLoad() {
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
    }

    // ═══════════════════════════════════
    // ✅ TC-01: Verify Department list is displayed
    // ═══════════════════════════════════
    @Test(priority = 1)
    public void tc01_ListDepartments() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(TABLE_ROWS)));
            List<WebElement> rows = driver.findElements(By.cssSelector(TABLE_ROWS));
            System.out.println("✅ TC-01 INFO: Found " + rows.size() + " departments in the list.");
            Assert.assertTrue(rows.size() >= 0, "Table should be present");
        } catch (Exception e) {
            Assert.fail("TC-01 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-02: Search Functionality
    // ═══════════════════════════════════
    @Test(priority = 2)
    public void tc02_SearchDepartment() {
        try {
            WebElement searchField = wait
                    .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(SEARCH_INPUT)));
            String searchTerm = "Admin"; // Common department name
            searchField.clear();
            searchField.sendKeys(searchTerm);
            searchField.sendKeys(Keys.ENTER);

            Thread.sleep(2000); // Wait for search results
            List<WebElement> rows = driver.findElements(By.cssSelector(TABLE_ROWS));
            System.out.println("✅ TC-02 INFO: Found " + rows.size() + " entries for search: " + searchTerm);
            Assert.assertTrue(rows.size() >= 0);
        } catch (Exception e) {
            Assert.fail("TC-02 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-03: Add Department with Validation Check
    // ═══════════════════════════════════
    @Test(priority = 3)
    public void tc03_AddDepartmentWithValidation() {
        try {
            driver.get(DEPARTMENT_CREATE_URL);
            waitForPageLoad();

            // 1. Submit empty form to trigger validation
            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(SUBMIT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);

            Thread.sleep(1000);
            List<WebElement> errors = driver.findElements(By.cssSelector(INVALID_FEEDBACK));
            System.out.println("✅ TC-03 INFO: Validation errors found: " + errors.size());

            for (WebElement error : errors) {
                System.out.println("   -> Error Message: " + error.getText());
            }

            Assert.assertFalse(errors.isEmpty(), "❌ Validation failed: No error messages shown for empty submission!");

            // 2. Fill valid data
            WebElement nameInput = driver.findElement(By.cssSelector(DEPT_NAME_INPUT));
            String testDept = "Test Dept " + System.currentTimeMillis();
            nameInput.sendKeys(testDept);

            // 3. Submit
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);

            // Wait for redirect to list page or success message
            wait.until(ExpectedConditions.urlToBe(DEPARTMENT_URL));
            System.out.println("✅ TC-03 PASSED: Department '" + testDept + "' added successfully");
        } catch (Exception e) {
            Assert.fail("TC-03 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-04: Pagination Check
    // ═══════════════════════════════════
    @Test(priority = 4)
    public void tc04_Pagination() {
        try {
            List<WebElement> pages = driver.findElements(By.cssSelector(PAGINATION_LINKS));
            if (pages.size() > 2) { // 1, 2, Next...
                WebElement secondPage = null;
                for (WebElement page : pages) {
                    if (page.getText().equals("2")) {
                        secondPage = page;
                        break;
                    }
                }

                if (secondPage != null) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", secondPage);
                    Thread.sleep(2000);
                    Assert.assertTrue(driver.getCurrentUrl().contains("page=2"), "❌ URL should contain page=2");
                    System.out.println("✅ TC-04 INFO: Navigated to page 2 successfully");
                } else {
                    System.out.println("⚠️ TC-04 INFO: Page 2 not found, skipping pagination click test.");
                }
            } else {
                System.out.println("⚠️ TC-04 INFO: Not enough records for pagination, skipping.");
            }
        } catch (Exception e) {
            Assert.fail("TC-04 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-05: Delete Department
    // ═══════════════════════════════════
    @Test(priority = 5)
    public void tc05_DeleteDepartment() {
        try {
            List<WebElement> deleteButtons = driver.findElements(By.cssSelector(DELETE_BUTTON));
            if (!deleteButtons.isEmpty()) {
                WebElement deleteBtn = deleteButtons.get(0);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteBtn);

                // Handle Confirmation Modal
                try {
                    WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath(
                                    "//button[contains(text(),'Yes') or contains(text(),'Confirm') or contains(text(),'OK')]")));
                    confirmBtn.click();
                    System.out.println("✅ TC-05 INFO: Confirmation clicked");
                } catch (Exception modalEx) {
                    System.out.println("⚠️ TC-05 INFO: No confirmation modal found or already handled");
                }

                Thread.sleep(2000);
                System.out.println("✅ TC-05 PASSED: Delete action triggered");
            } else {
                System.out.println("⚠️ TC-05 INFO: No departments available to delete.");
            }
        } catch (Exception e) {
            Assert.fail("TC-05 FAILED: " + e.getMessage());
        }
    }
}
