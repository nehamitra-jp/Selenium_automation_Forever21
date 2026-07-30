package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SearchPage {

    WebDriver driver;
    WebDriverWait wait;

    public SearchPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    By firstProduct = By.xpath("(//a[contains(@href,'/products/')])[1]");

    public void openFirstProduct() {

        wait.until(ExpectedConditions.elementToBeClickable(firstProduct))
                .click();

    }
}