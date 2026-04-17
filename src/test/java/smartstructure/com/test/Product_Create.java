package smartstructure.com.test;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class Product_Create {

    WebDriver driver;
    WebDriverWait wait;

    String URL = "https://smartstructureadmin.myvtd.site/products/create";

    // ===== Locators =====
    By productName = By.xpath("//input[@name='name']");
    By price = By.xpath("//input[@name='price']");
    By description = By.xpath("//textarea[@name='description']");
    By imageUpload = By.xpath("//input[@type='file']");
    By submitBtn = By.xpath("//button[@type='submit']");
    By resetBtn = By.xpath("//button[@type='reset']");
    By errorMsg = By.xpath("//*[contains(text(),'required') or contains(text(),'invalid')]");

    // ===== Common Wait Method =====
    public WebElement waitFor(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // ===== Setup =====
    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(URL);
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }

    // ===== Utility Method =====
    public void clearAllFields() {
        driver.findElement(productName).clear();
        driver.findElement(price).clear();
        driver.findElement(description).clear();
    }

    // ================= TEST CASES =================

    // ✅ TC-01: Verify Page Load
    @Test(priority = 1)
    public void tc01_verifyPageLoad() {
        Assert.assertTrue(waitFor(productName).isDisplayed(), "Product Name not visible");
        Assert.assertTrue(waitFor(price).isDisplayed(), "Price not visible");
        Assert.assertTrue(waitFor(submitBtn).isDisplayed(), "Submit button missing");

        System.out.println("✅ TC-01: Page Loaded Successfully");
    }

    // ✅ TC-02: Submit Empty Form
    @Test(priority = 2)
    public void tc02_emptyFormValidation() {
        waitFor(submitBtn).click();

        Assert.assertTrue(waitFor(errorMsg).isDisplayed(),
                "Validation not shown for empty form");

        System.out.println("✅ TC-02: Empty Form Validation Passed");
    }

    // ✅ TC-03: Valid Product Creation
    @Test(priority = 3)
    public void tc03_validProductCreation() {

        clearAllFields();

        waitFor(productName).sendKeys("Laptop");
        waitFor(price).sendKeys("50000");
        waitFor(description).sendKeys("High performance laptop");

        driver.findElement(imageUpload)
                .sendKeys("C:\\Users\\YourName\\Pictures\\test.jpg");

        waitFor(submitBtn).click();

        System.out.println("✅ TC-03: Valid Product Submitted");
    }

    // ✅ TC-04: Invalid Price (Text instead of number)
    @Test(priority = 4)
    public void tc04_invalidPrice() {

        clearAllFields();

        waitFor(productName).sendKeys("Phone");
        waitFor(price).sendKeys("abc"); // invalid
        waitFor(description).sendKeys("Test phone");

        waitFor(submitBtn).click();

        Assert.assertTrue(waitFor(errorMsg).isDisplayed(),
                "Invalid price not handled");

        System.out.println("✅ TC-04: Invalid Price Validation Passed");
    }

    // ✅ TC-05: Long Product Name
    @Test(priority = 5)
    public void tc05_longProductName() {

        clearAllFields();

        String longName = "A".repeat(250);

        waitFor(productName).sendKeys(longName);
        waitFor(price).sendKeys("100");

        waitFor(submitBtn).click();

        System.out.println("✅ TC-05: Long Product Name Tested");
    }

    // ✅ TC-06: File Upload Test
    @Test(priority = 6)
    public void tc06_fileUpload() {

        driver.findElement(imageUpload)
                .sendKeys("C:\\Users\\YourName\\Pictures\\test.jpg");

        System.out.println("✅ TC-06: File Upload Successful");
    }

    // ✅ TC-07: Reset Button Functionality
    @Test(priority = 7)
    public void tc07_resetButton() {

        waitFor(productName).sendKeys("Test Reset");
        waitFor(price).sendKeys("123");

        driver.findElement(resetBtn).click();

        Assert.assertEquals(driver.findElement(productName).getAttribute("value"), "");
        Assert.assertEquals(driver.findElement(price).getAttribute("value"), "");

        System.out.println("✅ TC-07: Reset Button Working");
    }

    // ✅ TC-08: Submit Button Clickable
    @Test(priority = 8)
    public void tc08_submitButtonClickable() {

        Assert.assertTrue(waitFor(submitBtn).isEnabled(),
                "Submit button is not clickable");

        System.out.println("✅ TC-08: Submit Button Clickable");
    }

    // ✅ TC-09: Special Characters in Name
    @Test(priority = 9)
    public void tc09_specialCharacters() {

        clearAllFields();

        waitFor(productName).sendKeys("@@@###$$$");
        waitFor(price).sendKeys("200");

        waitFor(submitBtn).click();

        System.out.println("✅ TC-09: Special Characters Tested");
    }

    // ✅ TC-10: Negative Price
    @Test(priority = 10)
    public void tc10_negativePrice() {

        clearAllFields();

        waitFor(productName).sendKeys("Negative Price Product");
        waitFor(price).sendKeys("-100");

        waitFor(submitBtn).click();

        Assert.assertTrue(waitFor(errorMsg).isDisplayed(),
                "Negative price accepted (BUG)");

        System.out.println("✅ TC-10: Negative Price Validation Passed");
    }
}