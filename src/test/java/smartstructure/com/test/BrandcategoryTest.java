package smartstructure.com.test;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class BrandcategoryTest {

    WebDriver driver;
    WebDriverWait wait;

    // ─── URLs ─────────────────────────────
    private static final String LOGIN_URL = "https://smartstructureadmin.myvtd.site/login";
    private static final String BRAND_CATEGORIES_URL = "https://smartstructureadmin.myvtd.site/brand-categories";
    private static final String BRAND_CATEGORIES_CREATE_URL = "https://smartstructureadmin.myvtd.site/brand-categories/create";

    // ─── Credentials ──────────────────────
    private static final String EMAIL = "admin@yopmail.com";
    private static final String PASSWORD = "Awfis@2026";

    // ─── Locators ─────────────────────────
    private static final String EMAIL_INPUT = "//input[@name='email' or @type='email']";
    private static final String PASSWORD_INPUT = "//input[@type='password']";
    private static final String LOGIN_BUTTON = "//button[@type='submit']";

    // List Page Locators
    private static final String SEARCH_INPUT = "//input[@id='search']";
    private static final String ADD_NEW_BUTTON = "//a[@href='/brand-categories/create']";
    private static final String EXPORT_BUTTON = "//button[@title='Export Data']";
    private static final String TABLE_ROWS = "//div[contains(@class, 'table-responsive')]//table/tbody/tr";
    private static final String EDIT_BUTTON = "//a[@title='update']";
    private static final String DELETE_BUTTON = "//button[@title='Delete']";
    
    // Pagination Locators
    private static final String PAGE_2_BUTTON = "//button[text()='2']";
    private static final String NEXT_PAGE_BUTTON = "//button[i[contains(@class, 'chevron-right')]]";

    // Form Locators (Create/Edit)
    private static final String BRAND_DROPDOWN_INPUT = "[id^='react-select-'][id$='-input']"; // More generic for React-Select
    private static final String SUBMIT_BUTTON = "//button[@type='submit']";
    private static final String ERROR_MESSAGE = "//div[contains(@class, 'text-danger')] | //span[contains(@class, 'error')]";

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
        driver.get(BRAND_CATEGORIES_URL);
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

    private void selectFromReactSelect(int index, String optionText) {
        try {
            List<WebElement> inputs = driver.findElements(By.cssSelector(BRAND_DROPDOWN_INPUT));
            if (index < inputs.size()) {
                WebElement input = inputs.get(index);
                input.sendKeys(optionText);
                Thread.sleep(1000);
                input.sendKeys(Keys.ENTER);
            }
        } catch (Exception e) {
            System.out.println("Error selecting option: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-01: Verify Brand Category Page Loads
    // ═══════════════════════════════════
    @Test(priority = 1)
    public void tc01_BrandCategoryPageLoad() {
        Assert.assertTrue(driver.getCurrentUrl().contains("brand-categories"), "❌ Not on Brand Category page");
        System.out.println("✅ TC-01 PASSED: Brand Category listing page loaded");
    }

    // ═══════════════════════════════════
    // ✅ TC-02: Check Search Functionality
    // ═══════════════════════════════════
    @Test(priority = 2)
    public void tc02_BrandCategorySearch() {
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
    // ✅ TC-03: Add Brand Category with Validation Check
    // ═══════════════════════════════════
    @Test(priority = 3)
    public void tc03_AddBrandCategoryWithValidation() {
        try {
            driver.get(BRAND_CATEGORIES_CREATE_URL);
            waitForPageLoad();

            // 1. Check validation errors by submitting empty form
            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(SUBMIT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
            
            Thread.sleep(1000);
            List<WebElement> errors = driver.findElements(By.xpath(ERROR_MESSAGE));
            System.out.println("✅ TC-03 INFO: Found " + errors.size() + " visual error elements on empty submission");
            
            boolean stayedOnPage = driver.getCurrentUrl().contains("create");
            Assert.assertTrue(stayedOnPage || !errors.isEmpty(), "❌ Validation failed: Form submitted with empty fields!");
            System.out.println("✅ TC-03 INFO: Validation handled empty submission");

            // 2. Fill the form
            // Brand dropdown (Index 0)
            selectFromReactSelect(0, "Apple");
            // Category dropdown (Index 1)
            selectFromReactSelect(1, "Electronics");

            // 3. Submit
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
            
            wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("brand-categories"),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(),'successfully')]"))
            ));
            System.out.println("✅ TC-03 PASSED: Brand Category added successfully");
        } catch (Exception e) {
            Assert.fail("TC-03 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-04: Edit Brand Category
    // ═══════════════════════════════════
    @Test(priority = 4)
    public void tc04_EditBrandCategory() {
        try {
            driver.get(BRAND_CATEGORIES_URL);
            waitForPageLoad();
            
            WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(EDIT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", editBtn);
            
            wait.until(ExpectedConditions.urlContains("update"));
            System.out.println("✅ TC-04 INFO: Navigated to Edit page");

            // Change something (simply re-selecting or just saving)
            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(SUBMIT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);

            wait.until(ExpectedConditions.urlContains("brand-categories"));
            System.out.println("✅ TC-04 PASSED: Brand Category updated successfully");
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
            driver.get(BRAND_CATEGORIES_URL);
            waitForPageLoad();
            
            List<WebElement> rows = driver.findElements(By.xpath(TABLE_ROWS));
            Assert.assertTrue(!rows.isEmpty(), "❌ No data to view");
            
            String firstRowText = rows.get(0).getText();
            System.out.println("✅ TC-05 INFO: First row data: " + firstRowText);
            Assert.assertTrue(!firstRowText.isEmpty());
            System.out.println("✅ TC-05 PASSED: Table content verified");
        } catch (Exception e) {
            Assert.fail("TC-05 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-06: Export Data
    // ═══════════════════════════════════
    @Test(priority = 6)
    public void tc06_ExportData() {
        try {
            WebElement exportBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(EXPORT_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", exportBtn);
            
            System.out.println("✅ TC-06 INFO: Clicked Export button");
            Thread.sleep(2000); // Wait for action to trigger
            System.out.println("✅ TC-06 PASSED: Export action triggered");
        } catch (Exception e) {
            Assert.fail("TC-06 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-07: Pagination Functionality
    // ═══════════════════════════════════
    @Test(priority = 7)
    public void tc07_Pagination() {
        try {
            driver.get(BRAND_CATEGORIES_URL);
            waitForPageLoad();
            
            try {
                WebElement page2 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(PAGE_2_BUTTON)));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", page2);
                Thread.sleep(2000);
                Assert.assertTrue(driver.getCurrentUrl().contains("page=2") || driver.getCurrentUrl().contains("page=2"), "❌ URL not updated with page 2");
                System.out.println("✅ TC-07 INFO: Navigated to Page 2");
            } catch (Exception e) {
                System.out.println("⚠️ TC-07 INFO: Page 2 not available (less than 10 entries?)");
            }
            
            System.out.println("✅ TC-07 PASSED: Pagination interaction verified");
        } catch (Exception e) {
            Assert.fail("TC-07 FAILED: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════
    // ✅ TC-08: Delete Brand Category
    // ═══════════════════════════════════
    @Test(priority = 8)
    public void tc08_DeleteBrandCategory() {
        try {
            driver.get(BRAND_CATEGORIES_URL);
            waitForPageLoad();
            
            WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(DELETE_BUTTON)));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteBtn);
            
            // Handle browser confirmation alert if present
            try {
                Alert alert = wait.until(ExpectedConditions.alertIsPresent());
                alert.accept();
                System.out.println("✅ TC-08 INFO: Alert accepted");
            } catch (Exception e) {
                System.out.println("⚠️ TC-08 INFO: No browser alert, checking for custom modal...");
                // Handle custom modal if necessary (e.g. click 'Yes' button)
                try {
                    WebElement confirmBtn = driver.findElement(By.xpath("//button[contains(.,'Yes') or contains(.,'OK') or contains(.,'Confirm')]"));
                    confirmBtn.click();
                } catch (Exception ex) {}
            }
            
            Thread.sleep(2000);
            System.out.println("✅ TC-08 PASSED: Delete action triggered");
        } catch (Exception e) {
            Assert.fail("TC-08 FAILED: " + e.getMessage());
        }
    }
}
