/*package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CheckoutPage {

    WebDriver driver;
    WebDriverWait wait;

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // Contact
    By email = By.id("email");

    // Delivery
    By firstName = By.name("firstName");
    By lastName = By.name("lastName");
    By address = By.name("address1");
    By city = By.name("city");
    By state = By.name("zone");
    By zipCode = By.name("postalCode");
    By phone = By.name("phone");

    // Billing Checkbox
    By billingAddressCheckbox = By.id("billingAddressCheckbox");

    public void fillContactDetails(String emailValue) {

        wait.until(ExpectedConditions.visibilityOfElementLocated(email));

        driver.findElement(email).clear();
        driver.findElement(email).sendKeys(emailValue);
    }

    public void fillDeliveryDetails(String first,
                                    String last,
                                    String addressValue,
                                    String cityValue,
                                    String stateValue,
                                    String zipValue,
                                    String phoneValue) {

        driver.findElement(firstName).clear();
        driver.findElement(firstName).sendKeys(first);

        driver.findElement(lastName).clear();
        driver.findElement(lastName).sendKeys(last);

        driver.findElement(address).clear();
        driver.findElement(address).sendKeys(addressValue);

        driver.findElement(city).clear();
        driver.findElement(city).sendKeys(cityValue);

        Select select = new Select(driver.findElement(state));
        select.selectByVisibleText(stateValue);

        driver.findElement(zipCode).clear();
        driver.findElement(zipCode).sendKeys(zipValue);

        driver.findElement(phone).clear();
        driver.findElement(phone).sendKeys(phoneValue);
    }

    public void clickBillingCheckbox() {

        if (!driver.findElement(billingAddressCheckbox).isSelected()) {
            driver.findElement(billingAddressCheckbox).click();
        }
    }
} */

package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CheckoutPage {

    WebDriver driver;
    WebDriverWait wait;

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ---------- Card payment ----------
    // Shopify renders each card field in its own cross-origin PCI iframe.
    // The iframe id/name has a random suffix per session, so we locate it
    // via the stable wrapper div (data-card-fields=...) instead.
    By numberFieldContainer = By.cssSelector("div[data-card-fields='number']");
    By expiryFieldContainer = By.cssSelector("div[data-card-fields='expiry']");
    By cvcFieldContainer = By.cssSelector("div[data-card-fields='verification_value']");
    By nameFieldContainer = By.cssSelector("div[data-card-fields='name']");

    public void fillCardDetails(String cardNumber, String expiry, String cvc, String nameOnCard) {
        fillFieldInIframe(numberFieldContainer, "number", cardNumber);
        fillFieldInIframe(expiryFieldContainer, "expiry", expiry);
        fillFieldInIframe(cvcFieldContainer, "verification_value", cvc);
        fillFieldInIframe(nameFieldContainer, "name", nameOnCard);
    }

    private void fillFieldInIframe(By containerLocator, String inputId, String value) {

        wait.until(ExpectedConditions.presenceOfElementLocated(containerLocator));
        WebElement container = driver.findElement(containerLocator);

        // Scroll the field into view before interacting with it.
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", container);

        // The iframe id/name is randomized per session, so grab the single
        // iframe living inside the stable container instead.
        WebElement iframe = container.findElement(By.tagName("iframe"));

        driver.switchTo().frame(iframe);
        try {
            By input = By.id(inputId);
            wait.until(ExpectedConditions.visibilityOfElementLocated(input));

            driver.findElement(input).clear();
            driver.findElement(input).sendKeys(value);
        } finally {
            // Always return to the main document, since each field
            // lives in its own separate iframe.
            driver.switchTo().defaultContent();
        }
    }
}