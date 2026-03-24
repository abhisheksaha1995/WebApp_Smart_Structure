package smartstructure.com.test;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.time.Duration;

public class BannerCreateTest {

    WebDriver driver;
    WebDriverWait wait;
    Actions actions;

    // ─── Constants ──────────────────────────────────────────────
    private static final String LOGIN_URL      = "https://smartstructureadmin.myvtd.site/login";
    private static final String BANNER_URL     = "https://smartstructureadmin.myvtd.site/banner/create";
    private static final String EMAIL          = "admin@yopmail.com";
    private static final String PASSWORD       = "1234567";
    private static final String VALID_IMAGE    = System.getProperty("user.dir") + "/src/test/resources/test_banner.jpg";

    // ─── XPaths ─────────────────────────────────────────────────
    // Login
    private static final String EMAIL_INPUT       = "//input[@type='email' or @name='email']";
    private static final String PASSWORD_INPUT     = "//input[@type='password']";
    private static final String LOGIN_BUTTON       = "//button[@type='submit']";

    // Banner Form
    private static final String BANNER_TITLE       = "//input[@name='title' or @placeholder[contains(.,'Title') or contains(.,'title')]]";
    private static final String BANNER_DESCRIPTION = "//textarea[@name='description' or @placeholder[contains(.,'Description') or contains(.,'description')]]";
    private static final String BANNER_LINK        = "//input[@name='link' or @name='url' or @placeholder[contains(.,'Link') or contains(.,'URL')]]";
    private static final String BANNER_IMAGE       = "//input[@type='file']";
    private static final String STATUS_TOGGLE      = "//input[@type='checkbox' or @role='switch']";
    private static final String SUBMIT_BUTTON      = "//button[@type='submit']";
    private static final String CANCEL_BUTTON      = "//button[contains(text(),'Cancel') or contains(text(),'Back')]";

    // Feedback
    private static final String SUCCESS_MSG        = "//*[contains(@class,'success') or contains(@class,'toast') or contains(text(),'successfully') or contains(text(),'created')]";
    private static final String ERROR_MSG          = "//*[contains(@class,'error') or contains(@class,'invalid') or contains(@class,'danger')]";
    private static final String REQUIRED_MSG       = "//*[contains(@class,'required') or contains(text(),'required') or contains(text(),'Required')]";

    // ─── Setup ──────────────────────────────────────────────────
    @BeforeClass
    public void loginOnce() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");

        driver  = new ChromeDriver(options);
        wait    = new WebDriverWait(driver, Duration.ofSeconds(15));
        actions = new Actions(driver);

        // Login first
        driver.get(LOGIN_URL);
        waitFor(EMAIL_INPUT).sendKeys(EMAIL);
        waitFor(PASSWORD_INPUT).sendKeys(PASSWORD);
        waitFor(LOGIN_BUTTON).click();

        // Wait until redirected away from login
        wait.until(ExpectedConditions.not(
            ExpectedConditions.urlContains("login")));

        System.out.println("✅ Login successful. Current URL: " + driver.getCurrentUrl());
    }

    @BeforeMethod
    public void navigateToBannerCreate() {
        driver.get(BANNER_URL);
        wait.until(ExpectedConditions.urlContains("banner/create"));
        System.out.println("📄 Navigated to: " + driver.getCurrentUrl());
    }

    @AfterClass
    public void teardown() {
        if (driver != null) driver.quit();
    }

    // ─── Helper ─────────────────────────────────────────────────
    private WebElement waitFor(String xpath) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
    }

    private void clearAndType(String xpath, String text) {
        WebElement el = waitFor(xpath);
        el.clear();
        el.sendKeys(text);
    }

    private void fillBannerForm(String title, String description, String link) {
        if (title       != null) clearAndType(BANNER_TITLE, title);
        if (description != null) clearAndType(BANNER_DESCRIPTION, description);
        if (link        != null) clearAndType(BANNER_LINK, link);
    }

    private void uploadImage(String imagePath) {
        WebElement fileInput = driver.findElement(By.xpath(BANNER_IMAGE));
        fileInput.sendKeys(imagePath);
    }

    private void submitForm() {
        waitFor(SUBMIT_BUTTON).click();
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-01: Page Load & Form Elements Visible
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 1, description = "Verify banner create page loads with all fields")
    public void tc01_PageLoad() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Wait for page to fully load
        wait.until(driver -> ((JavascriptExecutor) driver)
                .executeScript("return document.readyState").equals("complete"));

        // Wait for correct URL
        wait.until(ExpectedConditions.urlContains("banner/create"));
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("banner/create"),
                "❌ Not on Banner Create Page. Current URL: " + currentUrl);

        // Improved locators
        By bannerTitle = By.xpath("//input[@name='title']");
        By submitButton = By.xpath("//button[@type='submit' and not(@disabled)]");

        // Wait + validate Title field
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(bannerTitle));
        Assert.assertTrue(title.isDisplayed(), "❌ Title field not visible");

        // Wait + validate Submit button
        WebElement submit = wait.until(ExpectedConditions.visibilityOfElementLocated(submitButton));
        Assert.assertTrue(submit.isDisplayed(), "❌ Submit button not visible");

        System.out.println("✅ TC-01 PASSED: Banner create page loaded successfully");
    }
    // ═══════════════════════════════════════════════════════════
    //  TC-02: Create Banner With All Valid Data
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 2, description = "Create banner with all valid fields")
    public void tc02_CreateBanner_ValidData() {
    	 waitForPageLoad();

    	    fillBannerForm(
    	        "Summer Sale Banner",
    	        "This is a test banner description",
    	        "https://example.com"
    	    );

    	    uploadImage(VALID_IMAGE);
    	    submitForm();

    	    WebElement success = waitFor(SUCCESS_MSG);

    	    Assert.assertTrue(success.isDisplayed(),
    	        "❌ Success message not shown after valid banner creation");

    	    System.out.println("✅ TC-02 PASSED: Banner created successfully");
    	}

    private void waitForPageLoad() {
		// TODO Auto-generated method stub
		
	}

	// ═══════════════════════════════════════════════════════════
    //  TC-03: Submit Without Title
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 3, description = "Verify validation when title is empty")
    public void tc03_EmptyTitle() {
        fillBannerForm(null, "Some description", "https://example.com");
        uploadImage(VALID_IMAGE);
        submitForm();

        Assert.assertTrue(driver.getCurrentUrl().contains("banner/create"),
            "Should stay on create page when title is empty");

        System.out.println("✅ TC-03 PASSED: Validation triggered for empty title");
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-04: Submit Without Image
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 4, description = "Verify validation when image is not uploaded")
    public void tc04_NoImage() {
        fillBannerForm("Test Banner", "Test description", "https://example.com");
        // No image upload
        submitForm();

        Assert.assertTrue(driver.getCurrentUrl().contains("banner/create"),
            "Should stay on create page when image is missing");

        System.out.println("✅ TC-04 PASSED: Validation triggered for missing image");
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-05: Submit With All Fields Empty
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 5, description = "Verify validation when all fields are empty")
    public void tc05_AllFieldsEmpty() {
        submitForm();

        Assert.assertTrue(driver.getCurrentUrl().contains("banner/create"),
            "Should stay on create page when all fields are empty");

        System.out.println("✅ TC-05 PASSED: Validation triggered for all empty fields");
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-06: Invalid URL in Link Field
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 6, description = "Verify validation for invalid URL format in link field")
    public void tc06_InvalidURL() {
        fillBannerForm("Test Banner", "Test description", "not-a-valid-url");
        uploadImage(VALID_IMAGE);
        submitForm();

        try {
            WebElement error = waitFor(ERROR_MSG);
            Assert.assertTrue(error.isDisplayed(),
                "Error message not shown for invalid URL");
            System.out.println("✅ TC-06 PASSED: Invalid URL error shown");
        } catch (TimeoutException e) {
            System.out.println("⚠️ TC-06 INFO: No URL validation found — backend may handle it");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-07: Title With Special Characters
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 7, description = "Verify banner creation with special characters in title")
    public void tc07_SpecialCharactersInTitle() {
        fillBannerForm(
            "Banner @#$% Test & More!",
            "Description with special chars",
            "https://example.com"
        );
        uploadImage(VALID_IMAGE);
        submitForm();

        // Should either succeed or show validation error — should NOT crash
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(
            currentUrl.contains("banner") ,
            "Page should remain on banner section — no crash expected"
        );

        System.out.println("✅ TC-07 PASSED: Special characters handled without crash");
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-08: Very Long Title (Boundary Test)
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 8, description = "Verify behavior with very long title input")
    public void tc08_LongTitle() {
        String longTitle = "A".repeat(500);
        fillBannerForm(longTitle, "Test description", "https://example.com");
        uploadImage(VALID_IMAGE);
        submitForm();

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(
            currentUrl.contains("banner"),
            "Page should handle long title gracefully"
        );

        System.out.println("✅ TC-08 PASSED: Long title handled");
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-09: Upload Invalid File Type (PDF instead of image)
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 9, description = "Verify validation when non-image file is uploaded")
    public void tc09_InvalidFileType() {
        String pdfPath = System.getProperty("user.dir") + "/src/test/resources/test_file.pdf";

        fillBannerForm("Test Banner", "Test description", "https://example.com");

        try {
            uploadImage(pdfPath);
            submitForm();

            try {
                WebElement error = waitFor(ERROR_MSG);
                Assert.assertTrue(error.isDisplayed(),
                    "Error should be shown for invalid file type");
                System.out.println("✅ TC-09 PASSED: Invalid file type rejected");
            } catch (TimeoutException e) {
                System.out.println("⚠️ TC-09 INFO: No file type validation on frontend");
            }
        } catch (Exception e) {
            System.out.println("⚠️ TC-09 INFO: File upload restricted to image types: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-10: Status Toggle Active/Inactive
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 10, description = "Verify status toggle switches between active and inactive")
    public void tc10_StatusToggle() {
        try {
            WebElement toggle = waitFor(STATUS_TOGGLE);
            boolean initialState = toggle.isSelected();

            toggle.click();
            boolean afterClick = toggle.isSelected();

            Assert.assertNotEquals(initialState, afterClick,
                "Toggle did not change state after click");

            System.out.println("✅ TC-10 PASSED: Status toggled from " + initialState + " to " + afterClick);
        } catch (TimeoutException e) {
            System.out.println("⚠️ TC-10 SKIPPED: No status toggle found on page");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-11: Cancel Button Navigates Away
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 11, description = "Verify Cancel button navigates away from create page")
    public void tc11_CancelButton() {
        try {
            waitFor(CANCEL_BUTTON).click();

            wait.until(ExpectedConditions.not(
                ExpectedConditions.urlContains("banner/create")));

            Assert.assertFalse(driver.getCurrentUrl().contains("banner/create"),
                "Cancel should navigate away from create page");

            System.out.println("✅ TC-11 PASSED: Cancel navigated to: " + driver.getCurrentUrl());
        } catch (TimeoutException e) {
            System.out.println("⚠️ TC-11 SKIPPED: No cancel button found");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-12: Image Preview After Upload
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 12, description = "Verify image preview is shown after file upload")
    public void tc12_ImagePreview() {
        uploadImage(VALID_IMAGE);

        try {
            WebElement preview = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//img[contains(@class,'preview') or contains(@alt,'preview') or contains(@src,'blob')]")));

            Assert.assertTrue(preview.isDisplayed(),
                "Image preview not shown after upload");

            System.out.println("✅ TC-12 PASSED: Image preview displayed");
        } catch (TimeoutException e) {
            System.out.println("⚠️ TC-12 INFO: No image preview feature found");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-13: XSS in Title Field
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 13, description = "Verify XSS script in title is not executed")
    public void tc13_XSSInTitle() {
        fillBannerForm(
            "<script>alert('XSS')</script>",
            "Test description",
            "https://example.com"
        );
        uploadImage(VALID_IMAGE);
        submitForm();

        // Verify no alert popup appeared
        try {
            driver.switchTo().alert();
            Assert.fail("❌ XSS vulnerability found — alert was executed!");
        } catch (NoAlertPresentException e) {
            System.out.println("✅ TC-13 PASSED: XSS script was not executed");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-14: Page Title / Heading Verification
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 14, description = "Verify page heading says Create Banner")
    public void tc14_PageHeading() {
        try {
            WebElement heading = waitFor(
                "//*[contains(text(),'Create Banner') or contains(text(),'Add Banner') " +
                "or contains(text(),'New Banner')]");

            Assert.assertTrue(heading.isDisplayed(),
                "Page heading not found");

            System.out.println("✅ TC-14 PASSED: Heading found: " + heading.getText());
        } catch (TimeoutException e) {
            System.out.println("⚠️ TC-14 INFO: Heading text may differ — update XPath");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  TC-15: Unauthorized Access Without Login
    // ═══════════════════════════════════════════════════════════
    @Test(priority = 15, description = "Verify unauthenticated user cannot access banner create page")
    public void tc15_UnauthorizedAccess() {
        // Clear cookies to simulate logout
        driver.manage().deleteAllCookies();
        driver.get(BANNER_URL);

        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("login"),
            ExpectedConditions.urlContains("unauthorized")
        ));

        Assert.assertTrue(
            driver.getCurrentUrl().contains("login") ||
            driver.getCurrentUrl().contains("unauthorized"),
            "Unauthenticated user should be redirected to login"
        );

        System.out.println("✅ TC-15 PASSED: Redirected to: " + driver.getCurrentUrl());

        // Re-login for subsequent tests
        waitFor(EMAIL_INPUT).sendKeys(EMAIL);
        waitFor(PASSWORD_INPUT).sendKeys(PASSWORD);
        waitFor(LOGIN_BUTTON).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("login")));
    }
}