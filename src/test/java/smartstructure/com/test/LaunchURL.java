package smartstructure.com.test;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.time.Duration;

public class LaunchURL {

    @Test
    public void loginTest() {

        Object object = new Object();
		//((Object) object).setup();
        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();
        driver.get("https://smartstructureadmin.myvtd.site/login");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Enter credentials
        driver.findElement(By.name("email")).sendKeys("admin@yopmail.com");
        driver.findElement(By.name("password")).sendKeys("Awfis@2026");

        driver.findElement(By.xpath("//button[@type='submit']")).click();

        // ✅ Wait for either success OR error
		/*
		 * try { wait.until(ExpectedConditions.or(
		 * ExpectedConditions.urlContains("dashboard"),
		 * ExpectedConditions.visibilityOfElementLocated(
		 * By.xpath("//*[contains(text(),'Invalid')]")) ));
		 * 
		 * String currentUrl = driver.getCurrentUrl();
		 * 
		 * if (currentUrl.contains("dashboard")) {
		 * System.out.println("✅ Login Successful"); Assert.assertTrue(true); } else {
		 * String error = driver.findElement(
		 * By.xpath("//*[contains(text(),'Invalid')]")).getText();
		 * System.out.println("❌ Login Failed: " + error); Assert.fail("Login failed");
		 * }
		 * 
		 * } catch (TimeoutException e) {
		 * Assert.fail("❌ Neither login success nor error message appeared"); }
		 * 
		 * driver.quit();
		 */
    }
    
    @Test
    public void InvalidLogin() {

        Object object = new Object();
		//((Object) object).setup();
        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();
        driver.get("https://smartstructureadmin.myvtd.site/login");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Enter credentials
        driver.findElement(By.name("email")).sendKeys("admitestn@yopmail.com");
        driver.findElement(By.name("password")).sendKeys("123554567");

        driver.findElement(By.xpath("//button[@type='submit']")).click();
}
    
    @Test
    public void InvalidPassword() {

        Object object = new Object();
		//((Object) object).setup();
        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();
        driver.get("https://smartstructureadmin.myvtd.site/login");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Enter credentials
        driver.findElement(By.name("email")).sendKeys("admin@yopmail.com");
        driver.findElement(By.name("password")).sendKeys("uytiuii");

        driver.findElement(By.xpath("//button[@type='submit']")).click();
}
    
    
    @Test
    public void InvalidUser() {

        Object object = new Object();
		//((Object) object).setup();
        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();
        driver.get("https://smartstructureadmin.myvtd.site/login");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Enter credentials
        driver.findElement(By.name("email")).sendKeys("admtestin@yopmail.com");
        driver.findElement(By.name("password")).sendKeys("1234567");

        driver.findElement(By.xpath("//button[@type='submit']")).click();
}
    @Test
    public void EmptyFileds() {

        Object object = new Object();
		//((Object) object).setup();
        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();
        driver.get("https://smartstructureadmin.myvtd.site/login");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Enter credentials
        driver.findElement(By.name("email")).sendKeys("");
        driver.findElement(By.name("password")).sendKeys("");
        
        driver.findElement(By.xpath("//button[@type='submit']")).click();
        
        String validation = driver.findElement(By.xpath("//span[contains(text(),'required')]")).getText();
        Assert.assertTrue(validation.contains("required"));

 
    
    }
    
    @Test
    public void OnlyUserFieldBlank() {

        Object object = new Object();
		//((Object) object).setup();
        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();
        driver.get("https://smartstructureadmin.myvtd.site/login");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Enter credentials
        driver.findElement(By.name("email")).sendKeys("");
        driver.findElement(By.name("password")).sendKeys("1234567");

        driver.findElement(By.xpath("//button[@type='submit']")).click();
    
    }
    
    @Test
    public void OnlyPasswordFieldBlank() {

        Object object = new Object();
		//((Object) object).setup();
        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();
        driver.get("https://smartstructureadmin.myvtd.site/login");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Enter credentials
        driver.findElement(By.name("email")).sendKeys("admin@yopmail.com");
        driver.findElement(By.name("password")).sendKeys("");

        driver.findElement(By.xpath("//button[@type='submit']")).click();
}
    
}

