package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ProductPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public CartPage addToCart() {

        By addToCartBtn =
                By.xpath("//button[normalize-space()='Add to cart']");

        WebElement btn = wait.until(
                ExpectedConditions.elementToBeClickable(addToCartBtn));

        btn.click();

        return new CartPage(driver);
    }
}