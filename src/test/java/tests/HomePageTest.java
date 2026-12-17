package tests;

import java.time.Duration;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.HomePage;
import pages.SearchResultsPage;
import pages.ProductDetailsPage;
import pages.CartPage;

public class HomePageTest extends BaseTest {

    // Test 1: Verify Flipkart homepage
    @Test
    public void verifyFlipkartHomePage() {

        String actualTitle = driver.getTitle();

        System.out.println("Page Title: " + actualTitle);

        Assert.assertTrue(
                actualTitle.toLowerCase().contains("online shopping site"),
                "Flipkart homepage title is incorrect"
        );
    }

    // Test 2: Verify product search
    @Test
    public void verifyProductSearch() {

        HomePage homePage = new HomePage(driver);

        homePage.searchProduct("laptop");

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(ExpectedConditions.urlContains("q=laptop"));

        Assert.assertTrue(
                driver.getCurrentUrl().contains("q=laptop"),
                "Product search was not successful"
        );

        System.out.println(
                "Search Results URL: " + driver.getCurrentUrl()
        );
    }

    // Test 3: Verify HP brand filter and price options
    @Test
    public void verifyBrandAndPriceFilters() {

        HomePage homePage = new HomePage(driver);

        homePage.searchProduct("laptop");

        SearchResultsPage resultsPage =
                new SearchResultsPage(driver);

        // Select HP brand
        resultsPage.selectHPBrand();

        // Verify HP filter
        Assert.assertTrue(
                resultsPage.isHPFilterApplied(),
                "HP brand filter was not applied successfully."
        );

        System.out.println(
                "PASS: HP brand filter applied successfully."
        );

        resultsPage.scrollToPriceSection();

        resultsPage.selectMaximumPrice();

        String actualRange = resultsPage.getSelectedPriceRange();

        Assert.assertEquals(
                actualRange,
                "Min-₹100000",
                "Price filter was not applied correctly."
        );

        System.out.println("PASS: Price filter applied successfully.");
        resultsPage.sortPriceLowToHigh();
    }

    // Test 4: Verify product details
    @Test
    public void verifyProductDetails() {

        HomePage homePage = new HomePage(driver);
        homePage.searchProduct("laptop");

        SearchResultsPage resultsPage =
                new SearchResultsPage(driver);

        // Apply HP brand filter
        resultsPage.selectHPBrand();

        Assert.assertTrue(
                resultsPage.isHPFilterApplied(),
                "HP brand filter was not applied."
        );

        // Apply maximum price filter
        resultsPage.scrollToPriceSection();
        resultsPage.selectMaximumPrice();

        Assert.assertEquals(
                resultsPage.getSelectedPriceRange(),
                "Min-₹100000",
                "Price filter was not applied."
        );

        // Sort products by price: Low to High
        resultsPage.sortPriceLowToHigh();

        // Save original browser window
        String originalWindow = driver.getWindowHandle();

        // Open first product
        resultsPage.openFirstProduct();

        // Switch to product details tab
        ProductDetailsPage productPage =
                new ProductDetailsPage(driver);

        productPage.switchToProductTab(originalWindow);

        // Get product name and price
        String productName = productPage.getProductName();
        String productPrice = productPage.getProductPrice();

        System.out.println("Product Name: " + productName);
        System.out.println("Product Price: " + productPrice);

        // Verify product details
        Assert.assertTrue(
                productName.contains("HP"),
                "Product name is incorrect."
        );

        Assert.assertTrue(
                productPrice.contains("₹"),
                "Product price is not displayed correctly."
        );

        System.out.println("PASS: Product details verified.");
    }

    // Test 5: Verify Add to Cart functionality
    @Test
    public void verifyAddToCart() {

        HomePage homePage = new HomePage(driver);

        // Step 1: Search for laptop
        homePage.searchProduct("laptop");

        SearchResultsPage resultsPage = new SearchResultsPage(driver);

        // Step 2: Apply HP brand filter
        resultsPage.selectHPBrand();

        Assert.assertTrue(
                resultsPage.isHPFilterApplied(),
                "HP filter was not applied."
        );

        // Step 3: Apply price filter
        resultsPage.scrollToPriceSection();
        resultsPage.selectMaximumPrice();

        Assert.assertEquals(
                resultsPage.getSelectedPriceRange(),
                "Min-₹100000",
                "Price filter was not applied."
        );

        // Step 4: Sort by price low to high
        resultsPage.sortPriceLowToHigh();

        // Step 5: Open first product
        String originalWindow = driver.getWindowHandle();

        resultsPage.openFirstProduct();

        ProductDetailsPage productPage = new ProductDetailsPage(driver);

        productPage.switchToProductTab(originalWindow);

        // Step 6: Verify product details
        String productName = productPage.getProductName();

        System.out.println("Selected Product: " + productName);

        Assert.assertTrue(
                productName.contains("HP"),
                "Selected product is not an HP laptop."
        );

        // Step 7: Open seller section
        productPage.clickSeeOtherSellers();

        // Step 8: Click Add to Cart (refresh recovery is handled inside this method)
        productPage.clickAddToCart();

        // Step 9: Open cart
        productPage.openCart();

        // Step 10: Verify product in cart
        String cartProduct = productPage.getCartProductName();

        System.out.println("Cart Product: " + cartProduct);

        Assert.assertTrue(
                cartProduct.contains("HP G-Series MediaTek MT8183"),
                "HP laptop was not found in cart."
        );

        System.out.println("PASS: Add to Cart functionality verified.");
    }

    // Shared setup for cart tests: search, filter, sort, open product, add to cart, open cart
    private CartPage addHpLaptopAndOpenCart() {

        HomePage homePage = new HomePage(driver);
        homePage.searchProduct("laptop");

        SearchResultsPage resultsPage = new SearchResultsPage(driver);
        resultsPage.selectHPBrand();
        Assert.assertTrue(
                resultsPage.isHPFilterApplied(),
                "HP filter was not applied."
        );

        resultsPage.scrollToPriceSection();
        resultsPage.selectMaximumPrice();
        Assert.assertEquals(
                resultsPage.getSelectedPriceRange(),
                "Min-₹100000",
                "Price filter was not applied."
        );

        resultsPage.sortPriceLowToHigh();

        String originalWindow = driver.getWindowHandle();
        resultsPage.openFirstProduct();

        ProductDetailsPage productPage = new ProductDetailsPage(driver);
        productPage.switchToProductTab(originalWindow);

        Assert.assertTrue(
                productPage.getProductName().contains("HP"),
                "Selected product is not an HP laptop."
        );

        productPage.clickSeeOtherSellers();
        productPage.clickAddToCart();
        productPage.openCart();

        return new CartPage(driver);
    }

    // Test 6: Add a product and verify the cart updates
    @Test
    public void verifyCartUpdates() {

        CartPage cartPage = addHpLaptopAndOpenCart();

        // Product is present and cart count is 1
        Assert.assertTrue(
                cartPage.isProductInCart(),
                "HP laptop was not found in cart."
        );

        Assert.assertEquals(
                cartPage.getCartCount(),
                1,
                "Cart count should be 1 after adding one product."
        );

        int total = cartPage.getTotalAmount();

        Assert.assertTrue(
                total > 0,
                "Cart total should be positive."
        );

        System.out.println("Cart total: " + total);

        // Quantity picker locator is still pending, so verify the displayed quantity
        Assert.assertEquals(
                cartPage.getQuantity(),
                1,
                "Quantity should be 1 after adding one product."
        );

        // Removing the item must empty the cart
        cartPage.removeItem();

        Assert.assertTrue(
                cartPage.isCartEmpty(),
                "Cart should be empty after removing the item."
        );

        System.out.println("PASS: Cart updates verified.");
    }
}