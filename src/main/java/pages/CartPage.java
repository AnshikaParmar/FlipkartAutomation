package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CartPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // Product title shown in the cart (direct text inside div[@dir='auto'])
    private By cartItemName = By.xpath(
            "//div[@dir='auto' and contains(normalize-space(text()),'HP G-Series MediaTek MT8183')]");

    // "Qty: 1" label
    private By quantityLabel = By.xpath(
            "//div[@dir='auto' and starts-with(normalize-space(text()),'Qty:')]");

    private By totalAmount = By.xpath(
            "//*[normalize-space(text())='Total Amount']"
          + "/following::*[contains(text(),'₹')][1]");

    // Locator still unverified, needs the real HTML of the Remove link
    private By removeButton =
            By.xpath("//*[normalize-space(text())='Remove']");

    // Locator still unverified, needs the real HTML of the confirmation dialog
    private By confirmRemove = By.xpath(
            "//div[normalize-space(text())='Remove']"
          + "[ancestor::*[contains(.,'Are you sure')]]");

    private By emptyCartMessage = By.xpath(
            "//*[contains(normalize-space(text()),'Your cart is empty')"
          + " or contains(normalize-space(text()),'Missing Cart items')]");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // Looks for the product, refreshes once if the cart page is still buffering
    public boolean isProductInCart() {
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                return new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                        ExpectedConditions.visibilityOfElementLocated(cartItemName))
                        .isDisplayed();
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    System.out.println("Cart item not shown. Refreshing.");
                    driver.navigate().refresh();
                }
            }
        }
        return false;
    }

    // Counts cart items by their "Remove" links (one per item)
    public int getCartCount() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(removeButton));

        int count = 0;
        for (WebElement e : driver.findElements(removeButton)) {
            if (e.isDisplayed()) {
                count++;
            }
        }
        return count;
    }

    public int getTotalAmount() {
        WebElement total = wait.until(
                ExpectedConditions.visibilityOfElementLocated(totalAmount));
        return Integer.parseInt(total.getText().replaceAll("[^0-9]", ""));
    }

    // Reads the number from "Qty: 1"
    public int getQuantity() {
        String text = wait.until(
                ExpectedConditions.visibilityOfElementLocated(quantityLabel)).getText();
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    public void removeItem() {
        click(wait.until(ExpectedConditions.elementToBeClickable(removeButton)));

        // A confirmation dialog may appear
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(
                    ExpectedConditions.elementToBeClickable(confirmRemove)).click();
        } catch (TimeoutException ignored) {
            // no confirmation dialog shown
        }
        System.out.println("Removed item from cart.");
    }

    public boolean isCartEmpty() {
        try {
            return wait.until(
                    ExpectedConditions.visibilityOfElementLocated(emptyCartMessage))
                    .isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void click(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].click();", element);
        }
    }
}