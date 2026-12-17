package pages;

import java.time.Duration;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ProductDetailsPage {

    private WebDriver driver;
    private WebDriverWait wait;

    private By productTitle =
            By.cssSelector("div.v1zwn21n.v1zwn28");

    private By productPrice =
            By.cssSelector("div.v1zwn21n.v1zwn20");

    // Text based locator instead of the obfuscated class 'tcQ9va'
    private By addToCartButton =
            By.xpath("//*[normalize-space(text())='Add to cart']");

    private By goToCartButton =
            By.xpath("//*[normalize-space(text())='Go to cart']");

    private By cartLink = By.cssSelector("a[title='Cart']");

    // Product title shown in the cart (direct text inside div[@dir='auto'])
    private By cartProductName = By.xpath(
            "//div[@dir='auto' and contains(normalize-space(text()),'HP G-Series MediaTek MT8183')]");

    private By seeOtherSellers =
            By.cssSelector("a[href*='/sellers?pid=']");

    public ProductDetailsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void switchToProductTab(String originalWindow) {

        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> windows = driver.getWindowHandles();

        for (String window : windows) {
            if (!window.equals(originalWindow)) {
                driver.switchTo().window(window);
                break;
            }
        }

        wait.until(ExpectedConditions.visibilityOfElementLocated(productTitle));
    }

    public String getProductName() {
        WebElement title = wait.until(
                ExpectedConditions.visibilityOfElementLocated(productTitle));
        return title.getText();
    }

    public String getProductPrice() {
        WebElement price = wait.until(
                ExpectedConditions.visibilityOfElementLocated(productPrice));
        return price.getText();
    }

    // Returns the first displayed "Add to cart" element, because the text
    // can match several elements (hidden duplicates, parent/child)
    private WebElement waitForVisibleAddToCart() {
        return wait.until(d -> {
            for (WebElement e : d.findElements(addToCartButton)) {
                try {
                    if (e.isDisplayed()) {
                        return e;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // element re-rendered, try again on next poll
                }
            }
            return null;
        });
    }

    private void safeClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].click();", element);
        }
    }

    public void clickAddToCart() {

        WebElement addButton = waitForVisibleAddToCart();

        safeClick(addButton);

        System.out.println("Clicked Add to cart.");

        try {
            // Give the normal flow a short chance first
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(
                    ExpectedConditions.visibilityOfElementLocated(goToCartButton));

            System.out.println("Go to cart button displayed.");

        } catch (TimeoutException e) {

            // Flipkart gets stuck buffering here, a refresh lands on the product page
            System.out.println("Page stuck loading. Refreshing browser.");

            driver.navigate().refresh();

            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(goToCartButton));
                System.out.println("Go to cart button displayed after refresh.");
            } catch (TimeoutException ex) {
                // Not fatal here, the cart assertion in the test is the real check
                System.out.println("Go to cart not shown after refresh, will verify via cart page.");
            }
        }
    }

    public void openCart() {

        WebElement cart = wait.until(
                ExpectedConditions.elementToBeClickable(cartLink));

        cart.click();

        wait.until(ExpectedConditions.urlContains("viewcart"));

        System.out.println("Cart page opened.");
    }

    // Reads the product name in the cart, refreshes once if the page is still buffering
    public String getCartProductName() {

        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                return new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                        ExpectedConditions.visibilityOfElementLocated(cartProductName))
                        .getText();
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    System.out.println("Cart item not shown. Refreshing.");
                    driver.navigate().refresh();
                }
            }
        }

        throw new RuntimeException("HP laptop not found in cart even after refresh.");
    }

    public void clickSeeOtherSellers() {

        boolean clicked = false;
        Set<String> windowsBefore = driver.getWindowHandles();

        for (int attempt = 1; attempt <= 3; attempt++) {

            try {
                WebElement sellers = wait.until(
                        ExpectedConditions.elementToBeClickable(seeOtherSellers));

                safeClick(sellers);

                clicked = true;
                System.out.println("Clicked See other sellers.");
                break;

            } catch (StaleElementReferenceException e) {
                System.out.println("Element refreshed. Retrying: " + attempt);
            }
        }

        if (!clicked) {
            throw new RuntimeException(
                    "Unable to click See other sellers after 3 attempts.");
        }

        // The link may open a new tab, so switch if one appeared
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(
                    d -> d.getWindowHandles().size() > windowsBefore.size());

            for (String handle : driver.getWindowHandles()) {
                if (!windowsBefore.contains(handle)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }
            System.out.println("Switched to new sellers tab.");
        } catch (TimeoutException ignored) {
            // same tab, nothing to switch
        }

        // Debug info to see where the click actually landed
        System.out.println("URL after click: " + driver.getCurrentUrl());
        System.out.println("Window count: " + driver.getWindowHandles().size());

        waitForVisibleAddToCart();

        System.out.println("Sellers section opened.");
        System.out.println("Add to cart button is visible.");
    }
}