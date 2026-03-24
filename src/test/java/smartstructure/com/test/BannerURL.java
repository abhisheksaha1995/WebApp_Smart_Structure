package smartstructure.com.test;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BannerURL {

    private WebDriver driver;
	@Test
    public void login() throws InterruptedException {

    	WebDriver driver = new ChromeDriver();

        driver.get("https://smartstructureadmin.myvtd.site/login");
        driver.manage().window().maximize();

        // Enter Email
        driver.findElement(By.name("email")).sendKeys("admin@yopmail.com");

        // Enter Password
        driver.findElement(By.name("password")).sendKeys("1234567");

        // Click Login
        driver.findElement(By.xpath("//button[@type='submit']")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait and click menu (FIXED XPATH)
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul/li[3]/a/span[2]")
        )).click();
    }
    @Test
    public void createBannerValidData() throws InterruptedException {

        driver.get("https://smartstructureadmin.myvtd.site/banner/create");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Title
        driver.findElement(By.name("title")).sendKeys("Test Banner");

        // Link
        driver.findElement(By.name("link")).sendKeys("https://google.com");

        // Upload Image
        WebElement upload = driver.findElement(By.name("image"));
        upload.sendKeys("C:\\Users\\ABHISHEK\\Pictures\\test.jpg");

        // Submit
        driver.findElement(By.xpath("//button[@type='submit']")).click();

        // Success message
        WebElement success = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'success')]")
        ));

        Assert.assertTrue(success.isDisplayed());
    }
    
    
}