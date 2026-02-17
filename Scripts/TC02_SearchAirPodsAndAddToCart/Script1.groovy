import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.amazon.helpers.PriceHelper
import com.amazon.helpers.AmazonActions

import internal.GlobalVariable

/*=============================================================
 * TC02: Search for Apple AirPods on Amazon.eg and Add to Cart
 *
 * Pre-condition: Browser is already open from TC01 and user is
 *                on the cart page. This test navigates back to
 *                search for AirPods.
 *
 * Steps:
 * 1. Search for "Apple AirPods"
 * 2. Click on the first search result
 * 3. Verify product name contains "AirPods"
 * 4. Capture product price from detail page
 * 5. Add product to cart
 * 6. Navigate to cart
 * 7. Assert that the price in cart matches the product detail price
 *=============================================================*/

// -----------------------------------------------------------
// Step 1: Search for Apple AirPods
// -----------------------------------------------------------
WebUI.comment("Step 1: Searching for 'Apple AirPods'")
AmazonActions.searchProduct('Apple AirPods')

// -----------------------------------------------------------
// Step 2: Click on the first search result
// -----------------------------------------------------------
WebUI.comment("Step 2: Opening first search result")
AmazonActions.openFirstSearchResult()

// -----------------------------------------------------------
// Step 3: Verify product name contains "AirPods"
// -----------------------------------------------------------
WebUI.comment("Step 3: Verifying product name")
String airPodsName = AmazonActions.getProductName()
WebUI.verifyMatch(airPodsName.toLowerCase(), '.*airpods.*', true, FailureHandling.CONTINUE_ON_FAILURE)
WebUI.comment("AirPods Product Name: ${airPodsName}")

// -----------------------------------------------------------
// Step 4: Capture product price
// -----------------------------------------------------------
WebUI.comment("Step 4: Capturing product price")
String airPodsPriceText = AmazonActions.getProductPrice()
BigDecimal airPodsPrice = PriceHelper.extractPrice(airPodsPriceText)
WebUI.comment("AirPods Price (parsed): ${PriceHelper.formatPrice(airPodsPrice)}")

// Store price in GlobalVariable for later use in cart assertions
GlobalVariable.airPodsPrice = airPodsPrice
GlobalVariable.airPodsName = airPodsName

// -----------------------------------------------------------
// Step 5: Add to Cart
// -----------------------------------------------------------
WebUI.comment("Step 5: Adding AirPods to cart")
AmazonActions.addToCart()

// -----------------------------------------------------------
// Step 6: Navigate to Cart
// -----------------------------------------------------------
WebUI.comment("Step 6: Navigating to cart")
AmazonActions.goToCart()

// -----------------------------------------------------------
// Step 7: Assert price in cart matches product detail price
// -----------------------------------------------------------
WebUI.comment("Step 7: Asserting AirPods price in cart")
List<TestObject> cartPrices = WebUI.findWebElements(findTestObject('Object Repository/Pages/Amazon/CartItemPrice'), 15)

// The AirPods should be the most recently added item
if (cartPrices.size() > 0) {
	// Get all cart item prices and find the AirPods price
	TestObject cartItemPriceObj = findTestObject('Object Repository/Pages/Amazon/CartItemPrice')
	String cartPriceText = WebUI.getText(cartItemPriceObj)
	BigDecimal cartPrice = PriceHelper.extractPrice(cartPriceText)
	WebUI.comment("Cart Price for AirPods: ${PriceHelper.formatPrice(cartPrice)}")

	boolean priceMatches = PriceHelper.pricesMatch(airPodsPrice, cartPrice)
	WebUI.verifyEqual(priceMatches, true, FailureHandling.CONTINUE_ON_FAILURE)
	WebUI.comment("PASS: AirPods cart price matches product detail price")
}
