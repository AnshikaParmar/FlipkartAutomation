package pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SearchResultsPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // Brand filter
    private By brandHeading =
            By.xpath("//div[normalize-space()='Brand']");

    private By hpOption =
            By.xpath("//div[normalize-space()='HP']");

    // Selected HP filter displayed below Filters
    private By selectedHPFilter =
            By.xpath("//div[@class='cGqwIW' and normalize-space()='HP']");

    // Price filter
    private By priceHeading =
            By.xpath("//span[normalize-space()='Price']");

    private By priceDropdowns =
            By.cssSelector("select.hbnjE2");
    
    private By priceLowToHigh =
            By.xpath("//div[normalize-space()='Price -- Low to High']");
    
    private By firstProductLink =
            By.cssSelector("a.k7wcnx");

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // Expand Brand and select HP
    public void selectHPBrand() {

        WebElement brand = wait.until(
                ExpectedConditions.elementToBeClickable(brandHeading));

        brand.click();

        WebElement hp = wait.until(
                ExpectedConditions.elementToBeClickable(hpOption));

        hp.click();

        System.out.println("HP brand filter clicked.");
    }

    // Verify that HP appears in selected filters
    public boolean isHPFilterApplied() {

        try {
            WebElement selectedFilter = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            selectedHPFilter));

            return selectedFilter.isDisplayed();

        } catch (TimeoutException e) {
            return false;
        }
    }

    // Scroll to Price section
    public void scrollToPriceSection() {

        WebElement price = wait.until(
                ExpectedConditions.visibilityOfElementLocated(priceHeading));

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", price);

        System.out.println("Scrolled to Price section.");
    }

    // Print minimum and maximum price options
    public void printPriceDropdownOptions() {

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                priceDropdowns, 1));

        List<WebElement> dropdowns =
                driver.findElements(priceDropdowns);

        Select minimumPrice = new Select(dropdowns.get(0));
        Select maximumPrice = new Select(dropdowns.get(1));

        System.out.println("Minimum price options:");

        for (WebElement option : minimumPrice.getOptions()) {
            System.out.println(option.getText());
        }

        System.out.println("Maximum price options:");

        for (WebElement option : maximumPrice.getOptions()) {
            System.out.println(option.getText());
        }
    }
    
    public void selectMaximumPrice() {

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                priceDropdowns, 1));

        List<WebElement> dropdowns =
                driver.findElements(priceDropdowns);

        Select maximumPrice = new Select(dropdowns.get(1));

        maximumPrice.selectByVisibleText("₹100000");

        System.out.println("Maximum price selected: ₹100000");
    }
    
    public String getSelectedPriceRange() {

        By selectedPriceRange =
                By.xpath("//div[@class='cGqwIW' and contains(text(),'₹100000')]");

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        selectedPriceRange)
        ).getText();
    }
    
    public void sortPriceLowToHigh() {

        WebElement sortOption = wait.until(
                ExpectedConditions.elementToBeClickable(priceLowToHigh));

        sortOption.click();

        System.out.println("Selected Price -- Low to High.");
    }
    
    public void openFirstProduct() {

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                WebElement product = wait.until(
                        ExpectedConditions.elementToBeClickable(firstProductLink)
                );

                product.click();

                System.out.println("Clicked on the first product.");
                return;

            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                System.out.println(
                        "Product element refreshed. Retrying: " + attempt
                );
            }
        }

        throw new RuntimeException(
                "Unable to click the first product after 3 attempts."
        );
    }
    
}

