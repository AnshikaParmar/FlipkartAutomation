# Flipkart Automation Testing

A UI automation testing project for [Flipkart](https://www.flipkart.com/) using **Java, Selenium WebDriver, TestNG, and Maven**, following the **Page Object Model (POM)** design pattern.

The project automates key customer journeys, including homepage verification, product search, filters, sorting, product details, adding products to the cart, and cart validation.

## Technologies Used

- Java (JDK 17)
- Selenium WebDriver 4.51.0
- TestNG 7.11.0
- Maven
- WebDriverManager 6.3.3
- Eclipse IDE
- Google Chrome

## Prerequisites

- Java JDK 17 or above
- Google Chrome browser
- Maven (or Eclipse with TestNG support)
- Internet connection

## Project Structure

```text
FlipkartAutomation/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── pages/
│   │           ├── HomePage.java
│   │           ├── SearchResultsPage.java
│   │           ├── ProductDetailsPage.java
│   │           └── CartPage.java
│   │
│   └── test/
│       └── java/
│           ├── base/
│           │   └── BaseTest.java
│           └── tests/
│               └── HomePageTest.java
│
├── pom.xml
├── testng.xml
└── README.md
```

## Setup and Execution

### Using Eclipse

1. Clone or download this repository.
2. Import the project into Eclipse as an **Existing Maven Project**.
3. Wait for Maven to download the required dependencies.
4. Right-click on `testng.xml`.
5. Select **Run As → TestNG Suite**.

### Using Command Line

Open a terminal in the project root directory and execute:

```bash
mvn clean test
```

## Test Scenarios

| Test Method | Description |
|---|---|
| `verifyFlipkartHomePage` | Verifies that the Flipkart homepage opens successfully. |
| `verifyProductSearch` | Verifies product search using the keyword "laptop". |
| `verifyBrandAndPriceFilters` | Applies the HP brand filter, maximum price filter, and sorts results by price (Low to High). |
| `verifyProductDetails` | Verifies the selected product name and price. |
| `verifyAddToCart` | Adds the selected HP laptop to the cart and verifies its presence. |
| `verifyCartUpdates` | Verifies cart contents, item count, total amount, quantity, and item removal. |

## Test Execution Report

**Execution Date:** 17 December 2026

**Test Framework:** TestNG 7.11.0

| Metric | Result |
|---|---:|
| Total Test Cases | 6 |
| Passed | 6 |
| Failed | 0 |
| Skipped | 0 |

**Execution Status:** All six test cases passed successfully in the final TestNG suite execution.

## Framework Features

- Page Object Model (POM) for reusable and maintainable page classes.
- Explicit waits for handling dynamically loaded web elements.
- TestNG assertions for validating expected results.
- WebDriverManager for ChromeDriver setup.
- Retry and refresh handling for certain inconsistent page-loading scenarios.
- Separate test methods for individual customer journeys.

## Scope and Limitations

- Tests use anonymous browsing; no user login is performed.
- Checkout and payment workflows are not completed.
- No payment details are entered and no order is placed.
- Flipkart's dynamic UI may occasionally affect element identification and page loading.
