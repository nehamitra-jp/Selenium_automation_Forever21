package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;

import pages.CartPage;
import pages.CheckoutPage;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchPage;
import pages.LoginPage;

public class ShoppingFlowTest {

    @Test
    public void shoppingFlow() throws Exception {

        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();

        driver.get("https://www.forever21.com/");
        LoginPage login = new LoginPage(driver);
        login.login("nehamitra0701@gmail.com");

        HomePage home = new HomePage(driver);
        SearchPage search = new SearchPage(driver);
        ProductPage product = new ProductPage(driver);
        CartPage cart = new CartPage(driver);

        home.searchProduct("Embroidered Cherry Cropped Tee");

        search.openFirstProduct();

        product.addToCart();

        cart.clickCheckout();

        CheckoutPage checkout = new CheckoutPage(driver);

        System.out.println("Complete the verification manually...");
        Thread.sleep(30000); // Gives you 30 seconds to solve the challenge

        checkout.fillCardDetails(
                "4242424242424242",  // Shopify Bogus Gateway test card number
                "01/30",            // Expiration date, any future MM / YY
                "123",                // Security code, any 3 digits
                "Neha P"              // Name on card
        );

        System.out.println("Card details filled.");

        Thread.sleep(5000);

        driver.quit();
    }
}