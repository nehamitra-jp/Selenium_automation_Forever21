package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {

    WebDriver driver;
    WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // Popup
    By closePopup = By.xpath("//button[@aria-label='Close dialog']");

    // Login
    By loginIcon =
            By.xpath("//a[contains(@href,'/customer_authentication')]");

    By emailField =
            By.id("customer-authentication-web-email");

    By continueButton =
            By.cssSelector("button[data-testid='login-button']");

    public void closePopup() {

        try {

            wait.until(ExpectedConditions.elementToBeClickable(closePopup))
                    .click();

        } catch (Exception e) {

            // Popup not displayed
        }

    }

    public void login(String email) throws InterruptedException {

        // Close advertisement popup if it appears
        closePopup();

        Thread.sleep(1000);

        // Click Login Icon
        wait.until(ExpectedConditions.elementToBeClickable(loginIcon))
                .click();

        Thread.sleep(1000);

        // Enter Email
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailField))
                .sendKeys(email);

        Thread.sleep(1000);

        // Click Continue with Shop
        // Wait for the shadow host
WebElement host = wait.until(
        ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("shop-login")));

// Access the shadow root
SearchContext shadowRoot = host.getShadowRoot();

// Find the button inside the shadow root
WebElement continueBtn = shadowRoot.findElement(
        By.cssSelector("button[data-testid='login-button']"));

// Click it
continueBtn.click();

        System.out.println("Please enter OTP manually...");

Thread.sleep(30000);

// Click Shop Now
WebElement shopNow = wait.until(
    ExpectedConditions.visibilityOfElementLocated(
        By.xpath("//a[contains(@href,'?country=US&sso=silent')]")));

shopNow.click();

// Wait until Forever21 homepage loads
wait.until(
        ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//li[contains(@class,'header__search-link')]//a")));

System.out.println("Login completed successfully.");

    }

}