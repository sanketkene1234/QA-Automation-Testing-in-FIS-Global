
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
import org.openqa.selenium.TimeoutException;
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
			driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(80));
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

	/*
	 * Clicks on the first book from search results, adds it to the cart, 
	 * and navigates to the cart view.
	 */
	public void clickOnFirstBookAndToCart() throws Exception {
		try {
			// Wait for "All selected" filter to appear
			moreTimeAsRequired(1000);
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(100));
			wait.until(ExpectedConditions.textToBePresentInElementLocated(
					By.xpath("//span[@aria-label='All selected']"), "All"
					));

			// Click the first search result
			if (!listOfSearchedBookResults.isEmpty()) {
				listOfSearchedBookResults.get(0).click();
			} else {
				throw new NoSuchElementException("No search results found for books.");
			}

			// Switch to the newly opened tab
			ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
			if (tabs.size() > 1) {
				driver.switchTo().window(tabs.get(1));
			} else {
				throw new IllegalStateException("Book details tab did not open.");
			}

			// Scroll to "Buy It Now" or Add to Cart section
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});",
					buyItNowLink
					);

			// Click on "Add to Cart"
			addToCartLink.click();

			// Wait until "See in Cart" is visible
			wait.until(ExpectedConditions.visibilityOf(seeInCartLink));

			// Navigate to the cart
			seeInCartLink.click();

			System.out.println("Book successfully added to cart and navigated to cart page.");

		} catch (TimeoutException e) {
			throw new Exception("Timed out waiting for elements during add-to-cart process.", e);
		} catch (Exception e) {
			throw new Exception("Failed to add the first searched book to cart: " + e.getMessage(), e);
		}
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



	/*
	 * Verifies that the shopping cart count matches the expected number of items.
	 * Waits for the cart count to be visible before validating.
	 */
	public void verifyAddedBookCountInCart() {
		final String EXPECTED_ITEM_COUNT = "1";

		try {
			// Wait until the cart icon's count is visible
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
			wait.until(ExpectedConditions.visibilityOf(cartCountLocator));

			// Fetch and clean the displayed cart count text
			String actualItemCount = cartCountLocator.getText();
			if (actualItemCount != null) {
				actualItemCount = actualItemCount.trim();
			} else {
				throw new AssertionError("Cart count element text is null.");
			}

			System.out.println("Cart count displayed: " + actualItemCount);

			// Validate against expected value
			Assert.assertEquals(
					actualItemCount,
					EXPECTED_ITEM_COUNT,
					"Cart count is not as expected."
					);

			System.out.println("Cart count verified successfully: " + actualItemCount);

		} catch (TimeoutException e) {
			throw new AssertionError("Cart count element was not visible within timeout.", e);
		} catch (Exception e) {
			throw new AssertionError("Failed to verify cart count: " + e.getMessage(), e);
		}
	}

	public void moreTimeAsRequired(int seconds) throws InterruptedException {
		Thread.sleep(seconds);
	}
}
