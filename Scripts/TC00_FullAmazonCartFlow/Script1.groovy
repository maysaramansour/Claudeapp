import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.amazon.helpers.PriceHelper
import com.amazon.helpers.AmazonActions

import internal.GlobalVariable

/*=============================================================
 * TC00: Full Amazon.eg Cart Automation Flow (End-to-End)
 *
 * This single test case performs the complete flow:
 * 1. Open browser -> Amazon.eg
 * 2. Search "iPhone 17" -> Check name & price -> Add to cart -> Verify cart price
 * 3. Search "Apple AirPods" -> Check name & price -> Add to cart -> Verify cart price
 * 4. Assert each item price in cart
 * 5. Assert total price = sum of individual prices
 * 6. Close browser
 *=============================================================*/

// ===================== VARIABLES =====================
BigDecimal iPhone17Price = BigDecimal.ZERO
BigDecimal airPodsPrice = BigDecimal.ZERO
String iPhone17Name = ""
String airPodsName = ""

// =====================================================
// PHASE 1: Open Amazon.eg
// =====================================================
WebUI.comment("========== PHASE 1: Open Amazon.eg ==========")
AmazonActions.openAmazonEg()
WebUI.verifyTextPresent('Amazon', false, FailureHandling.CONTINUE_ON_FAILURE)
WebUI.comment("Amazon.eg loaded successfully")

// =====================================================
// PHASE 2: Search for iPhone 17
// =====================================================
WebUI.comment("========== PHASE 2: Search iPhone 17 ==========")

// Search
AmazonActions.searchProduct('iPhone 17')
WebUI.comment("Search completed for 'iPhone 17'")

// Open first result
AmazonActions.openFirstSearchResult()

// Check product name
iPhone17Name = AmazonActions.getProductName()
WebUI.comment("Product Name: ${iPhone17Name}")
WebUI.verifyMatch(iPhone17Name.toLowerCase(), '.*iphone.*', true, FailureHandling.CONTINUE_ON_FAILURE)
WebUI.comment("PASS: Product name contains 'iPhone'")

// Check product price
String iPhone17PriceText = AmazonActions.getProductPrice()
iPhone17Price = PriceHelper.extractPrice(iPhone17PriceText)
WebUI.comment("iPhone 17 Price: ${PriceHelper.formatPrice(iPhone17Price)}")

// Verify price is a positive value
WebUI.verifyGreaterThan(iPhone17Price.doubleValue(), 0, FailureHandling.STOP_ON_FAILURE)
WebUI.comment("PASS: iPhone 17 price is a valid positive number")

// Add to cart
AmazonActions.addToCart()
WebUI.comment("iPhone 17 added to cart")

// Go to cart and verify price
AmazonActions.goToCart()

TestObject cartItemPriceObj = findTestObject('Object Repository/Pages/Amazon/CartItemPrice')
WebUI.waitForElementVisible(cartItemPriceObj, 15)
String cartIPhonePrice = WebUI.getText(cartItemPriceObj)
BigDecimal cartIPhone17Price = PriceHelper.extractPrice(cartIPhonePrice)

WebUI.comment("iPhone 17 Price on detail page: ${PriceHelper.formatPrice(iPhone17Price)}")
WebUI.comment("iPhone 17 Price in cart:        ${PriceHelper.formatPrice(cartIPhone17Price)}")

boolean iPhone17PriceMatch = PriceHelper.pricesMatch(iPhone17Price, cartIPhone17Price)
WebUI.verifyEqual(iPhone17PriceMatch, true, FailureHandling.STOP_ON_FAILURE)
WebUI.comment("PASS: iPhone 17 cart price matches product detail price")

// =====================================================
// PHASE 3: Search for Apple AirPods
// =====================================================
WebUI.comment("========== PHASE 3: Search Apple AirPods ==========")

// Search
AmazonActions.searchProduct('Apple AirPods')
WebUI.comment("Search completed for 'Apple AirPods'")

// Open first result
AmazonActions.openFirstSearchResult()

// Check product name
airPodsName = AmazonActions.getProductName()
WebUI.comment("Product Name: ${airPodsName}")
WebUI.verifyMatch(airPodsName.toLowerCase(), '.*airpods.*', true, FailureHandling.CONTINUE_ON_FAILURE)
WebUI.comment("PASS: Product name contains 'AirPods'")

// Check product price
String airPodsPriceText = AmazonActions.getProductPrice()
airPodsPrice = PriceHelper.extractPrice(airPodsPriceText)
WebUI.comment("AirPods Price: ${PriceHelper.formatPrice(airPodsPrice)}")

// Verify price is a positive value
WebUI.verifyGreaterThan(airPodsPrice.doubleValue(), 0, FailureHandling.STOP_ON_FAILURE)
WebUI.comment("PASS: AirPods price is a valid positive number")

// Add to cart
AmazonActions.addToCart()
WebUI.comment("AirPods added to cart")

// =====================================================
// PHASE 4: Navigate to Cart and Assert All Prices
// =====================================================
WebUI.comment("========== PHASE 4: Assert All Cart Prices ==========")

AmazonActions.goToCart()
WebUI.comment("Navigated to shopping cart")

// --- Assert Individual Item Prices ---
WebUI.comment("--- Verifying Individual Item Prices ---")

// Get all prices from cart using JavaScript
String jsGetAllPrices = """
    var priceElements = document.querySelectorAll('.sc-item-price-block .a-price .a-offscreen, span.sc-product-price');
    var prices = [];
    for (var i = 0; i < priceElements.length; i++) {
        var text = priceElements[i].textContent.trim();
        if (text.length > 0) prices.push(text);
    }
    return prices.join('|||');
"""
String rawPrices = WebUI.executeJavaScript(jsGetAllPrices, null)
WebUI.comment("All cart item prices (raw): ${rawPrices}")

String[] priceTexts = rawPrices.split("\\|\\|\\|")
BigDecimal sumOfCartItems = BigDecimal.ZERO

WebUI.comment("Number of items in cart: ${priceTexts.length}")

for (int i = 0; i < priceTexts.length; i++) {
	BigDecimal itemPrice = PriceHelper.extractPrice(priceTexts[i])
	sumOfCartItems = sumOfCartItems.add(itemPrice)
	WebUI.comment("Cart item ${i + 1}: ${PriceHelper.formatPrice(itemPrice)}")
}

// Assert iPhone 17 price is present in cart
boolean iPhoneFound = false
for (String pt : priceTexts) {
	BigDecimal p = PriceHelper.extractPrice(pt)
	if (PriceHelper.pricesMatch(iPhone17Price, p)) {
		iPhoneFound = true
		break
	}
}
WebUI.verifyEqual(iPhoneFound, true, FailureHandling.CONTINUE_ON_FAILURE)
WebUI.comment("ASSERT PASS: iPhone 17 price (${PriceHelper.formatPrice(iPhone17Price)}) found in cart")

// Assert AirPods price is present in cart
boolean airPodsFound = false
for (String pt : priceTexts) {
	BigDecimal p = PriceHelper.extractPrice(pt)
	if (PriceHelper.pricesMatch(airPodsPrice, p)) {
		airPodsFound = true
		break
	}
}
WebUI.verifyEqual(airPodsFound, true, FailureHandling.CONTINUE_ON_FAILURE)
WebUI.comment("ASSERT PASS: AirPods price (${PriceHelper.formatPrice(airPodsPrice)}) found in cart")

// --- Assert Total Price ---
WebUI.comment("--- Verifying Total Price ---")

BigDecimal expectedTotal = iPhone17Price.add(airPodsPrice)
WebUI.comment("Expected Total (iPhone 17 + AirPods): ${PriceHelper.formatPrice(expectedTotal)}")

// Get the cart subtotal
TestObject cartSubtotal = findTestObject('Object Repository/Pages/Amazon/CartSubtotal')
WebUI.waitForElementVisible(cartSubtotal, 15)
String subtotalText = WebUI.getText(cartSubtotal)
BigDecimal actualTotal = PriceHelper.extractPrice(subtotalText)
WebUI.comment("Actual Cart Subtotal: ${PriceHelper.formatPrice(actualTotal)}")

// Assert total matches
boolean totalMatches = PriceHelper.pricesMatch(expectedTotal, actualTotal)
WebUI.comment("Expected: ${PriceHelper.formatPrice(expectedTotal)} | Actual: ${PriceHelper.formatPrice(actualTotal)} | Match: ${totalMatches}")
WebUI.verifyEqual(totalMatches, true, FailureHandling.STOP_ON_FAILURE)
WebUI.comment("ASSERT PASS: Cart total matches sum of individual product prices")

// Assert sum of line items matches subtotal
boolean lineItemsSumMatch = PriceHelper.pricesMatch(sumOfCartItems, actualTotal)
WebUI.verifyEqual(lineItemsSumMatch, true, FailureHandling.CONTINUE_ON_FAILURE)
WebUI.comment("ASSERT PASS: Sum of cart line items matches displayed subtotal")

// =====================================================
// PHASE 5: Summary & Close
// =====================================================
WebUI.comment("========== TEST SUMMARY ==========")
WebUI.comment("iPhone 17:  ${iPhone17Name}")
WebUI.comment("            Price: ${PriceHelper.formatPrice(iPhone17Price)}")
WebUI.comment("AirPods:    ${airPodsName}")
WebUI.comment("            Price: ${PriceHelper.formatPrice(airPodsPrice)}")
WebUI.comment("Cart Total: ${PriceHelper.formatPrice(actualTotal)}")
WebUI.comment("Expected:   ${PriceHelper.formatPrice(expectedTotal)}")
WebUI.comment("==================================")
WebUI.comment("ALL ASSERTIONS PASSED")

AmazonActions.closeBrowser()
