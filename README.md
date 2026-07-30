# Forever21 Shopping Flow Automation

Selenium + TestNG automation project that runs an end-to-end shopping flow on forever21.com: login, product search, add to cart, checkout, and card details entry.

## Tech Stack
- Java 17
- Selenium WebDriver 4.34.0
- TestNG
- WebDriverManager (for automatic ChromeDriver setup)
- Maven

## Project Structure

src/
├── main/java/pages/ # Page Object classes (HomePage, SearchPage, ProductPage, CartPage, CheckoutPage, LoginPage)
└── test/java/tests/ # Test classes (ShoppingFlowTest)

## Prerequisites
- Java 17 installed
- Maven installed
- Google Chrome installed

## How to Run
```bash
mvn clean test
```

## Notes
- Uses Shopify's test card number (4242 4242 4242 4242) for payment automation — safe for test/sandbox checkout flows only.
- A manual pause is included during the flow to allow solving any verification challenge if one appears.