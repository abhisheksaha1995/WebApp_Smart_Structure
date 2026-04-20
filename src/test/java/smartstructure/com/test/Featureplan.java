package smartstructure.com.test;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.*;

import java.time.Duration;

public class Featureplan {

    WebDriver driver;
    WebDriverWait wait;

    String BASE_URL = "https://smartstructureadmin.myvtd.site";
    String PLANS_URL = BASE_URL + "/plans";

    @BeforeClass
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Login (Update locators)
        driver.get(BASE_URL + "/login");

        driver.findElement(By.name("email")).sendKeys("admin@yopmail.com");
        driver.findElement(By.name("password")).sendKeys("Awfis@2026");
        driver.findElement(By.xpath("//button[@type='submit']")).click();
    }

   // @AfterClass
    //public void tearDown() {
      //  driver.quit();
    
    @Test(priority = 1)
    public void verifyPlansPageLoad() {
        driver.get(PLANS_URL);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));

        assert driver.getCurrentUrl().contains("plans");
    }
    @Test(priority = 2)
    public void verifyPlanList() {
        driver.get(PLANS_URL);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));

        int rows = driver.findElements(By.xpath("//table//tr")).size();
        assert rows > 1; // Header + data
    }
    @Test(priority = 3)
    public void createPlanValid() {
        driver.get(PLANS_URL);

        driver.findElement(By.xpath("//a[contains(text(),'Create')]")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));

        driver.findElement(By.name("name")).sendKeys("Test Plan");
        driver.findElement(By.name("price")).sendKeys("100");

        driver.findElement(By.xpath("//button[@type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'success')]")));
    }
    @Test(priority = 4)
    public void createPlanValidation() {
        driver.get(PLANS_URL);

        driver.findElement(By.xpath("//a[contains(text(),'Create')]")).click();

        driver.findElement(By.xpath("//button[@type='submit']")).click();

        WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'required')]")));

        assert error.isDisplayed();
    }
    @Test(priority = 5)
    public void editPlan() {
        driver.get(PLANS_URL);

        driver.findElement(By.xpath("(//a[contains(text(),'Edit')])[1]")).click();

        WebElement nameField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        nameField.clear();
        nameField.sendKeys("Updated Plan");

        driver.findElement(By.xpath("//button[@type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'updated')]")));
    }
    @Test(priority = 7)
    public void unauthorizedAccess() {
        driver.manage().deleteAllCookies();

        driver.get(PLANS_URL);

        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("login"),
                ExpectedConditions.urlContains("unauthorized")));

        assert driver.getCurrentUrl().contains("login");
    }
    
}
