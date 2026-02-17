# Amazon.eg Cart Automation - Katalon Project

## Overview
Automated test project for Amazon.eg that searches for products, verifies details, adds them to cart, and asserts prices.

## Test Flow
1. **Open Browser** → Navigate to `https://www.amazon.eg`
2. **Search "iPhone 17"** → Open first result → Verify name & price → Add to cart → Verify price in cart
3. **Search "Apple AirPods"** → Open first result → Verify name & price → Add to cart
4. **Assert Prices** → Verify each item's price in cart matches product detail page
5. **Assert Total** → Verify cart subtotal = iPhone 17 price + AirPods price

## Project Structure

```
├── Object Repository/Pages/Amazon/   # Page object locators (CSS/XPath)
│   ├── SearchBox.rs
│   ├── SearchButton.rs
│   ├── SearchResultFirstItem.rs
│   ├── ProductTitle.rs
│   ├── ProductPrice.rs
│   ├── AddToCartButton.rs
│   ├── CartIcon.rs
│   ├── CartItemPrice.rs
│   ├── CartItemName.rs
│   └── CartSubtotal.rs
├── Keywords/com/amazon/helpers/       # Reusable custom keywords
│   ├── AmazonActions.groovy           # Browser/search/cart actions
│   └── PriceHelper.groovy             # Price parsing & assertions
├── Test Cases/
│   ├── TC00_FullAmazonCartFlow.tc     # Complete E2E test (recommended)
│   ├── TC01_SearchIPhone17AndAddToCart.tc
│   ├── TC02_SearchAirPodsAndAddToCart.tc
│   └── TC03_AssertCartPricesAndTotal.tc
├── Scripts/                           # Groovy test scripts
├── Test Suites/
│   ├── TS_AmazonCartFullFlow.ts       # Runs TC00 (single E2E test)
│   └── TS_AmazonCartModular.ts        # Runs TC01→TC02→TC03 sequentially
├── Profiles/
│   └── default.glbl                   # Global variables & config
└── AmazonEgCartAutomation.prj         # Katalon project file
```

## Test Cases

| ID | Name | Description |
|----|------|-------------|
| TC00 | FullAmazonCartFlow | Complete end-to-end test in a single script |
| TC01 | SearchIPhone17AndAddToCart | Search iPhone 17, verify details, add to cart |
| TC02 | SearchAirPodsAndAddToCart | Search AirPods, verify details, add to cart |
| TC03 | AssertCartPricesAndTotal | Assert individual prices and total in cart |

## Test Suites

| Suite | Description | Test Cases |
|-------|-------------|------------|
| TS_AmazonCartFullFlow | Runs the complete E2E flow | TC00 |
| TS_AmazonCartModular | Runs modular tests sequentially | TC01 → TC02 → TC03 |

## How to Run

1. Open the project in **Katalon Studio**
2. Select a Test Suite:
   - `TS_AmazonCartFullFlow` for the full E2E test
   - `TS_AmazonCartModular` for modular execution
3. Choose browser (Chrome recommended)
4. Click **Run**

## Prerequisites
- Katalon Studio 8.x+
- Chrome browser with compatible ChromeDriver
- Internet access to amazon.eg

## Assertions Performed
- Product name contains expected keyword ("iPhone" / "AirPods")
- Product price is a valid positive number
- Cart item price matches product detail page price (for each product)
- Cart subtotal equals sum of individual product prices (iPhone 17 + AirPods)
