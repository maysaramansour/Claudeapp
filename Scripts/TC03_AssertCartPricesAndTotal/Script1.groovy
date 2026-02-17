import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.amazon.helpers.PriceHelper
import com.amazon.helpers.AmazonActions

import internal.GlobalVariable

/*=============================================================
 * TC03: Assert Prices for Each Item and Total Price in Cart
 *
 * Pre-condition: Browser is open and cart has both iPhone 17
 *                and AirPods added from TC01 and TC02.
 *
 * Steps:
 * 1. Navigate to cart (if not already there)
 * 2. Get all item prices from cart
 * 3. Assert iPhone 17 price matches stored price
 * 4. Assert AirPods price matches stored price
 * 5. Calculate expected total from individual prices
 * 6. Get displayed cart subtotal
 * 7. Assert total matches sum of individual prices
 * 8. Close browser
 *=============================================================*/

// -----------------------------------------------------------
// Step 1: Ensure we are on the cart page
// -----------------------------------------------------------
WebUI.comment("Step 1: Navigating to cart page")
AmazonActions.goToCart()

// -----------------------------------------------------------
// Step 2: Get all item prices from cart
// -----------------------------------------------------------
WebUI.comment("Step 2: Retrieving all cart item prices")
TestObject cartItemPriceObj = findTestObject('Object Repository/Pages/Amazon/CartItemPrice')
TestObject cartItemNameObj = findTestObject('Object Repository/Pages/Amazon/CartItemName')
WebUI.waitForElementVisible(cartItemPriceObj, 15)

// Use JavaScript to get all cart item prices
String jsGetPrices = """
    var priceElements = document.querySelectorAll('span.sc-product-price, .sc-item-price-block .a-price .a-offscreen');
    var prices = [];
    for (var i = 0; i < priceElements.length; i++) {
        prices.push(priceElements[i].textContent.trim());
    }
    return prices.join('|||');
"""
String allPricesRaw = WebUI.executeJavaScript(jsGetPrices, null)
WebUI.comment("Raw cart prices: ${allPricesRaw}")

// Use JavaScript to get all cart item names
String jsGetNames = """
    var nameElements = document.querySelectorAll('span.sc-product-title, .sc-item-content-group .a-truncate-cut');
    var names = [];
    for (var i = 0; i < nameElements.length; i++) {
        var text = nameElements[i].textContent.trim();
        if (text.length > 0) names.push(text);
    }
    return names.join('|||');
"""
String allNamesRaw = WebUI.executeJavaScript(jsGetNames, null)
WebUI.comment("Raw cart item names: ${allNamesRaw}")

// -----------------------------------------------------------
// Step 3 & 4: Parse prices and match with stored values
// -----------------------------------------------------------
WebUI.comment("Step 3-4: Asserting individual item prices")

String[] priceStrings = allPricesRaw.split("\\|\\|\\|")
BigDecimal[] cartPrices = new BigDecimal[priceStrings.length]

BigDecimal sumOfItemPrices = BigDecimal.ZERO

for (int i = 0; i < priceStrings.length; i++) {
	cartPrices[i] = PriceHelper.extractPrice(priceStrings[i])
	sumOfItemPrices = sumOfItemPrices.add(cartPrices[i])
	WebUI.comment("Cart item ${i + 1} price: ${PriceHelper.formatPrice(cartPrices[i])}")
}

// Assert iPhone 17 price
WebUI.comment("Asserting iPhone 17 price...")
BigDecimal storedIPhonePrice = GlobalVariable.iPhone17Price
WebUI.comment("Stored iPhone 17 price: ${PriceHelper.formatPrice(storedIPhonePrice)}")

boolean iPhonePriceFound = false
for (BigDecimal cartPrice : cartPrices) {
	if (PriceHelper.pricesMatch(storedIPhonePrice, cartPrice)) {
		iPhonePriceFound = true
		WebUI.comment("PASS: iPhone 17 price ${PriceHelper.formatPrice(cartPrice)} matches stored price ${PriceHelper.formatPrice(storedIPhonePrice)}")
		break
	}
}
WebUI.verifyEqual(iPhonePriceFound, true, FailureHandling.CONTINUE_ON_FAILURE)

// Assert AirPods price
WebUI.comment("Asserting AirPods price...")
BigDecimal storedAirPodsPrice = GlobalVariable.airPodsPrice
WebUI.comment("Stored AirPods price: ${PriceHelper.formatPrice(storedAirPodsPrice)}")

boolean airPodsPriceFound = false
for (BigDecimal cartPrice : cartPrices) {
	if (PriceHelper.pricesMatch(storedAirPodsPrice, cartPrice)) {
		airPodsPriceFound = true
		WebUI.comment("PASS: AirPods price ${PriceHelper.formatPrice(cartPrice)} matches stored price ${PriceHelper.formatPrice(storedAirPodsPrice)}")
		break
	}
}
WebUI.verifyEqual(airPodsPriceFound, true, FailureHandling.CONTINUE_ON_FAILURE)

// -----------------------------------------------------------
// Step 5: Calculate expected total
// -----------------------------------------------------------
WebUI.comment("Step 5: Calculating expected total price")
BigDecimal expectedTotal = storedIPhonePrice.add(storedAirPodsPrice)
WebUI.comment("Expected total (iPhone 17 + AirPods): ${PriceHelper.formatPrice(expectedTotal)}")

// -----------------------------------------------------------
// Step 6: Get displayed cart subtotal
// -----------------------------------------------------------
WebUI.comment("Step 6: Retrieving cart subtotal")
TestObject cartSubtotal = findTestObject('Object Repository/Pages/Amazon/CartSubtotal')
WebUI.waitForElementVisible(cartSubtotal, 15)
String subtotalText = WebUI.getText(cartSubtotal)
BigDecimal actualTotal = PriceHelper.extractPrice(subtotalText)
WebUI.comment("Actual cart subtotal: ${PriceHelper.formatPrice(actualTotal)}")

// -----------------------------------------------------------
// Step 7: Assert total matches sum of individual prices
// -----------------------------------------------------------
WebUI.comment("Step 7: Asserting total price")
boolean totalMatches = PriceHelper.pricesMatch(expectedTotal, actualTotal)
WebUI.comment("Expected Total: ${PriceHelper.formatPrice(expectedTotal)}")
WebUI.comment("Actual Total:   ${PriceHelper.formatPrice(actualTotal)}")
WebUI.comment("Prices Match:   ${totalMatches}")

WebUI.verifyEqual(totalMatches, true, FailureHandling.STOP_ON_FAILURE)
WebUI.comment("PASS: Cart total price matches sum of individual product prices")

// Also verify sum of cart item prices equals subtotal
WebUI.comment("Additional check: Sum of cart line items = ${PriceHelper.formatPrice(sumOfItemPrices)}")
boolean sumMatchesSubtotal = PriceHelper.pricesMatch(sumOfItemPrices, actualTotal)
WebUI.verifyEqual(sumMatchesSubtotal, true, FailureHandling.CONTINUE_ON_FAILURE)
WebUI.comment("PASS: Sum of cart line items matches displayed subtotal")

// -----------------------------------------------------------
// Step 8: Close browser
// -----------------------------------------------------------
WebUI.comment("Step 8: Closing browser")
AmazonActions.closeBrowser()
WebUI.comment("=== ALL ASSERTIONS PASSED - TEST COMPLETE ===")
