package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {

    WebDriver driver;
    WebDriverWait wait;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    By closePopup = By.xpath("//button[@aria-label='Close dialog']");

    By searchIcon = By.xpath("//li[contains(@class,'header__search-link')]//a");

    By searchBox = By.name("q");

    public void closePopup() {

        try {

            wait.until(ExpectedConditions.elementToBeClickable(closePopup)).click();

        } catch (Exception e) {

        }

    }

    public void searchProduct(String product) {

        closePopup();

        WebElement icon = wait.until(
                ExpectedConditions.elementToBeClickable(searchIcon));

        icon.click();

        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(searchBox));

        input.clear();

        input.sendKeys(product);

        input.sendKeys(Keys.ENTER);

    }

}