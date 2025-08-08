
package pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import groovy.transform.Final;

public class EbayHomePage {

    WebDriver driver;
    
    @FindBy(xpath = "//input[@placeholder='Search for anything']")
    WebElement inputForSearch;
    
    @FindBy(xpath = "//ul[@role='listbox']//li")
    List<WebElement>listOfDisplayedREsultForBook;
    
    @FindBy(xpath = "//span[@aria-label='All selected']")
    WebElement allSelectedtext;
    
    @FindBy(xpath = "//span[@class='su-styled-text primary default']//ancestor::a")
    List<WebElement> listOfSearchedBookResults;
    
    @FindBy(xpath = "//div[@data-testid='x-item-title']")
    WebElement bookName;
    
    @FindBy(xpath = "//span[text()='Add to cart']//ancestor::a")
    WebElement addToCartLink;
    
    @FindBy(xpath = "//span[text()='Buy It Now']//ancestor::a")
    WebElement buyItNowLink;
    
    @FindBy(xpath = "//div[@class='lightbox-dialog__main']//child::span[text()='See in cart']//ancestor::a")
    WebElement seeInCartLink;
    
    @FindBy(xpath = "//span[@class='gh-cart__icon']")
    WebElement cartCountLocator;

    public EbayHomePage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void searchForItemAndSelectFirstItemFromDisplayedResult(String itemName) {
        try {
            // Enter the item to search
        	driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(50));
        	inputForSearch.click();
            inputForSearch.sendKeys(itemName);
            inputForSearch.click();
            

            // Wait for the search results to be visible
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            wait.until(ExpectedConditions.visibilityOfAllElements(listOfDisplayedREsultForBook));

            // Click on the first result
            if (!listOfDisplayedREsultForBook.isEmpty()) {
                listOfDisplayedREsultForBook.get(0).click();
            } else {
                System.out.println("No results displayed for the search term: " + itemName);
            }

            // Wait for "All" text to be visible on the redirected page
            wait.until(ExpectedConditions.textToBePresentInElement(allSelectedtext, "All"));
        } catch (Exception e) {
            throw new RuntimeException("Failed during search and item selection: " + e.getMessage(), e);
        }
    }
    
    public WebElement finduniqueWebelement(String sectionTextElement) throws Exception {
		WebElement secTextElement = driver.findElements(By.xpath(sectionTextElement))
                .stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new Exception("Element is not Visible"));
		return secTextElement;
	}

    public void clickOnFirstBookAndToCart() throws Exception {
//    	waitUsingFluentWait(allSelectedtext);
    	
    	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

    	wait.until(ExpectedConditions.textToBePresentInElementLocated(
    	    By.xpath("//span[@aria-label='All selected']"), "All"
    	));
    	for (int i = 0; i < listOfSearchedBookResults.size(); i++) {
			listOfSearchedBookResults.get(0).click();
			break;
		}
    	 ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
         driver.switchTo().window(tabs.get(1));
         JavascriptExecutor js = (JavascriptExecutor) driver;
         js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", buyItNowLink);
         addToCartLink.click();
         
         WebDriverWait wait1 = new WebDriverWait(driver, Duration.ofSeconds(20));
         wait1.until(ExpectedConditions.visibilityOfAllElements(seeInCartLink));
         
        seeInCartLink.click();
    }
    
    public void waitUsingFluentWait(WebElement element) {
		 Wait<WebDriver> fluentWait = new FluentWait<>(driver)
		            .withTimeout(Duration.ofSeconds(100))
		            .pollingEvery(Duration.ofMillis(500))
		            .ignoring(NoSuchElementException.class)
		            .ignoring(ElementNotInteractableException.class)
		            .ignoring(StaleElementReferenceException.class);

		    fluentWait.until(driver1 -> {
		        return element.isDisplayed() && element.isEnabled();
		    });	
		    }
	
    
    public void verifyAddedBookCountInCart() {
    	
    	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

    	// Wait until cart icon shows the count
    	wait.until(ExpectedConditions.visibilityOfAllElements(cartCountLocator));

    	// Validate that it shows the expected number of items
    	String itemCount = cartCountLocator.getText().trim();
    	System.out.println("Cart count: " + itemCount);
    	Assert.assertEquals(itemCount, "1", "Cart count is not as expected.");

    }
}
