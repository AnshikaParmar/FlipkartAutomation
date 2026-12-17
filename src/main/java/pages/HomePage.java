
package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {

    private WebDriver driver;

    // Login popup close button
    private By loginPopupCloseButton =
            By.xpath("//span[@role='button' and normalize-space()='×']");

    // Homepage search field
    private By searchBox = By.name("q");

    // Constructor
    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    // Close login popup if it appears
    public void closeLoginPopup() {

        try {
            WebDriverWait wait =
                    new WebDriverWait(driver, Duration.ofSeconds(10));

            WebElement closeButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            loginPopupCloseButton));

            closeButton.click();

        } catch (TimeoutException e) {
            System.out.println("Login popup did not appear.");
        }
    }

    // Search for a product
    public void searchProduct(String productName) {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement search = wait.until(
                ExpectedConditions.visibilityOfElementLocated(searchBox));

        search.sendKeys(productName);
        search.sendKeys(Keys.ENTER);
    }
}
