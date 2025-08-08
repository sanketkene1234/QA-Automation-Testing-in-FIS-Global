
package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.EbayHomePage;

import java.time.Duration;
import java.util.ArrayList;

public class EbayDataDrivenTest {

    WebDriver driver;

    @BeforeMethod
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @Test(dataProvider = "bookData")
    public void verifyItemCanBeAddedToCart(String bookName) throws Exception {
        driver.get("https://www.ebay.com");

        EbayHomePage homePage = new EbayHomePage(driver);
        homePage.searchForItemAndSelectFirstItemFromDisplayedResult(bookName);
        homePage.clickOnFirstBookAndToCart();
        homePage.verifyAddedBookCountInCart();

    }

    @DataProvider(name = "bookData")
    public Object[][] bookDataProvider() {
        return new Object[][] {
            { "book" },
            { "java programming" },
            { "data structures" }
        };
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
