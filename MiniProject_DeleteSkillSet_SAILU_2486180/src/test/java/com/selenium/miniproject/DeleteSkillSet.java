package com.selenium.miniproject;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

public class DeleteSkillSet {

    WebDriver driver;
    WebDriverWait wait;
    SoftAssert softAssert = new SoftAssert();

    String url = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";

    // setup
    @Parameters("browser")
    @BeforeClass
    public void setup(String browser) {

        switch (browser.toLowerCase()) {
            case "chrome":
                driver = new ChromeDriver();
                break;
            case "edge":
                driver = new EdgeDriver();
                break;
            case "firefox":
                driver = new FirefoxDriver();
                break;
            default:
                throw new RuntimeException("Invalid Browser");
        }

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
        driver.get(url);
    }
    public WebElement element(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void takeScreenshot(String name) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            File src = ts.getScreenshotAs(OutputType.FILE);

            File folder = new File("Screenshots");
            if (!folder.exists()) {
                folder.mkdir();
            }
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

            File dest = new File(folder, name + "_" + timestamp + ".png");
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

        } catch (Exception e) {
            System.out.println("Screenshot failed: " + e.getMessage());
        }
    }

    //login test
    @Test(priority = 1)
    public void loginTest() {
        element(By.name("username")).sendKeys("Admin");
        element(By.name("password")).sendKeys("admin123");
        element(By.xpath("//button[@type='submit']")).click();

        wait.until(ExpectedConditions.urlContains("dashboard"));
        softAssert.assertTrue(
                driver.getCurrentUrl().contains("dashboard"),
                "Login failed - Dashboard not reached"
        );

        takeScreenshot("Login_Success");
        softAssert.assertAll();
    }

    //navigation method
    public void navigateToJobCategories() {
        element(By.xpath("//span[text()='Admin']")).click();
        element(By.xpath("//span[text()='Job ']")).click();
        element(By.xpath("//a[text()='Job Categories']")).click();

        wait.until(ExpectedConditions.urlContains("jobCategory"));
        softAssert.assertTrue(
                driver.getCurrentUrl().contains("jobCategory"),
                "Job Categories page not loaded"
        );
    }

    //navigation test
    @Test(priority = 2, dependsOnMethods = "loginTest")
    public void navigationTest() {
        navigateToJobCategories();
        takeScreenshot("Navigated_To_Job_Categories");
        softAssert.assertAll();
    }

    //add category
    public void addCategory(String categoryName) {
        element(By.xpath("//button[normalize-space()='Add']")).click();
        element(By.xpath("//label[text()='Name']/following::input[1]"))
                .sendKeys(categoryName);
        element(By.xpath("//button[@type='submit']")).click();

        // Wait until category appears
        element(By.xpath("//div[text()='" + categoryName + "']"));

        takeScreenshot("Category_Added_" + categoryName);
    }

    //add category test
    @Test(priority = 3, dependsOnMethods = "navigationTest")
    public void addCategoryTest() {
        addCategory("Automation Tester");
        softAssert.assertAll();
    }

    //delete category
    public void deleteCategory(String categoryName) {

        WebElement deleteButton = element(
                By.xpath("//div[text()='" + categoryName + "']" +
                        "/ancestor::div[contains(@class,'oxd-table-row')]" +
                        "//button[i[contains(@class,'bi-trash')]]"));

        deleteButton.click();

        element(By.xpath("//button[normalize-space()='Yes, Delete']")).click();
        takeScreenshot("Category_Deleted_" + categoryName);
    }

    //delete category test
    @Test(priority = 4, dependsOnMethods = "addCategoryTest")
    public void deleteCategoryTest() {
        deleteCategory("Automation Tester");
        softAssert.assertAll();
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}