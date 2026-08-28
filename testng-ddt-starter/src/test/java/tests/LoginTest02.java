package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utils.ExcelReader;

import java.io.File;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class LoginTest02 {

    private WebDriver driver;

    private String getExcelPath() {
        URL resource = getClass().getClassLoader().getResource("testdata/login-data.xlsx");
        if (resource == null) {
            throw new RuntimeException("File login-data.xlsx tidak ditemukan di folder resources/testdata!");
        }
        try {
            String decodedPath = URLDecoder.decode(resource.getPath(), StandardCharsets.UTF_8.name());
            return new File(decodedPath).getAbsolutePath();
        } catch (Exception e) {
            throw new RuntimeException("Gagal memproses path file Excel", e);
        }
    }

    @BeforeMethod
    public void setUp() {
        // TODO: Create WebDriver
        driver = new ChromeDriver();

        // TODO: Open https://www.saucedemo.com/
        driver.manage().window().maximize();
        driver.get("https://www.saucedemo.com/");
    }

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        // TODO: Read login-data.xlsx using Apache POI
        return ExcelReader.readExcel(getExcelPath());
    }

    @Test(dataProvider = "loginData")
    public void hardAssertLoginTest(String testCase, String username, String password, String expectedResult) {
        // 1. Perform a Login
        driver.findElement(By.id("user-name")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();

        assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/inventory.html", "Hard Assert Gagal untuk " + testCase);
    }

    @Test(dataProvider = "loginData")
    public void softAssertLoginTest(String testCase, String username, String password, String expectedResult) {
        driver.findElement(By.id("user-name")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();

        SoftAssert softAssert = new SoftAssert();

        String actualUrl = driver.getCurrentUrl();
        softAssert.assertEquals(actualUrl, "https://www.saucedemo.com/inventory.html", "URL tidak sesuai untuk " + testCase + "!");

        boolean isInventoryDisplayed = false;
        try {
            isInventoryDisplayed = driver.findElement(By.id("inventory_container")).isDisplayed();
        } catch (Exception e) {
        }

        softAssert.assertTrue(isInventoryDisplayed, "Halaman inventory tidak ditampilkan untuk " + testCase + "!");


        softAssert.assertAll();
    }

    @Test(dataProvider = "loginData")
    public void dataDrivenLoginTest(
            String testCase,
            String username,
            String password,
            String expectedResult) {
        // TODO:
        driver.findElement(By.id("user-name")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();

        if (expectedResult.equalsIgnoreCase("SUCCESS")) {
            assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/inventory.html", "Login sukses gagal untuk " + testCase);
        } else {
            boolean isErrorDisplayed = driver.findElement(By.cssSelector("h3[data-test='error']")).isDisplayed();
            assertTrue(isErrorDisplayed, "Pesan error tidak muncul untuk " + testCase);
        }
    }

    @AfterMethod
    public void tearDown() {
        // TODO: Quit browser
        if (driver != null) {
            driver.quit();
        }
    }
}