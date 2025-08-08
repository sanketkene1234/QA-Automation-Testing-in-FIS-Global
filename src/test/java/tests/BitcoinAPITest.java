package tests;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.List;
import static io.restassured.RestAssured.*;

public class BitcoinAPITest {

    private final String BASE_URL = "https://api.coingecko.com/api/v3/coins/bitcoin";

    @Test(priority = 1)
    public void verifyResponseStatusAndCurrencyPresence() {
        Response response = given()
                .when()
                .get(BASE_URL)
                .then()
                .statusCode(200)
                .extract().response();

        Assert.assertNotNull(response.path("market_data.current_price.usd"), "USD not found");
        Assert.assertNotNull(response.path("market_data.current_price.gbp"), "GBP not found");
        Assert.assertNotNull(response.path("market_data.current_price.eur"), "EUR not found");
    }

    @Test(priority = 2)
    public void verifyMarketCapAndVolumePresence() {
        Response response = given().when().get(BASE_URL).then().statusCode(200).extract().response();

        Assert.assertNotNull(response.path("market_data.market_cap.usd"), "Market Cap is missing");
        Assert.assertNotNull(response.path("market_data.total_volume.usd"), "Total Volume is missing");
    }

    @Test(priority = 3)
    public void verifyPriceChangePercentage24hExists() {
        Response response = given().when().get(BASE_URL).then().statusCode(200).extract().response();

        // Correct way to extract numeric values from JSON with unknown type
        Number priceChangeNumber = response.path("market_data.price_change_percentage_24h");

        // Check not null
        Assert.assertNotNull(priceChangeNumber, "Price Change % in 24h is missing");

        // Convert to double
        Double priceChange = priceChangeNumber.doubleValue();
        System.out.println("24h Price Change: " + priceChange);
    }

    @Test(priority = 4)
    public void verifyHomepageUrlIsNotEmpty() {
        Response response = given().when().get(BASE_URL).then().statusCode(200).extract().response();

        List<String> homepageUrls = response.path("links.homepage");
        Assert.assertNotNull(homepageUrls, "Homepage URL list is null");
        Assert.assertFalse(homepageUrls.isEmpty(), "Homepage URL list is empty");

        String homepageUrl = homepageUrls.get(0);
        Assert.assertTrue(homepageUrl != null && !homepageUrl.trim().isEmpty(),
                "Homepage URL is null or empty");
        System.out.println("Homepage URL: " + homepageUrl);
    }
}
