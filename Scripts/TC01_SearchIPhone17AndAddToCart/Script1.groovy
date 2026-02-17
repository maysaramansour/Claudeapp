import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject

import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows

import com.amazon.helpers.PriceHelper
import com.amazon.helpers.AmazonActions

import internal.GlobalVariable

/*=============================================================
 * TC01: Search for iPhone 17 on Amazon.eg and Add to Cart
 *
 * Steps:
 * 1. Open browser and navigate to Amazon.eg
 * 2. Search for "iPhone 17"
 * 3. Click on the first search result
 * 4. Verify product name contains "iPhone"
 * 5. Capture product price from detail page
 * 6. Add product to cart
 * 7. Navigate to cart
 * 8. Assert that the price in cart matches the product detail price
 *=============================================================*/

// -----------------------------------------------------------
// Step 1: Open Amazon.eg
// -----------------------------------------------------------
WebUI.comment("Step 1: Opening Amazon.eg")
AmazonActions.openAmazonEg()
WebUI.verifyTextPresent('Amazon', false, FailureHandling.CONTINUE_ON_FAILURE)

// -----------------------------------------------------------
// Step 2: Search for iPhone 17
// -----------------------------------------------------------
WebUI.comment("Step 2: Searching for 'iPhone 17'")
AmazonActions.searchProduct('iPhone 17')

// -----------------------------------------------------------
// Step 3: Click on the first search result
// -----------------------------------------------------------
WebUI.comment("Step 3: Opening first search result")
AmazonActions.openFirstSearchResult()

// -----------------------------------------------------------
// Step 4: Verify product name contains "iPhone"
// -----------------------------------------------------------
WebUI.comment("Step 4: Verifying product name")
String iPhone17Name = AmazonActions.getProductName()
WebUI.verifyMatch(iPhone17Name.toLowerCase(), '.*iphone.*', true, FailureHandling.CONTINUE_ON_FAILURE)
WebUI.comment("iPhone 17 Product Name: ${iPhone17Name}")

// -----------------------------------------------------------
// Step 5: Capture product price
// -----------------------------------------------------------
WebUI.comment("Step 5: Capturing product price")
String iPhone17PriceText = AmazonActions.getProductPrice()
BigDecimal iPhone17Price = PriceHelper.extractPrice(iPhone17PriceText)
WebUI.comment("iPhone 17 Price (parsed): ${PriceHelper.formatPrice(iPhone17Price)}")

// Store price in GlobalVariable for later use in cart assertions
GlobalVariable.iPhone17Price = iPhone17Price
GlobalVariable.iPhone17Name = iPhone17Name

// -----------------------------------------------------------
// Step 6: Add to Cart
// -----------------------------------------------------------
WebUI.comment("Step 6: Adding iPhone 17 to cart")
AmazonActions.addToCart()

// -----------------------------------------------------------
// Step 7: Navigate to Cart
// -----------------------------------------------------------
WebUI.comment("Step 7: Navigating to cart")
AmazonActions.goToCart()

// -----------------------------------------------------------
// Step 8: Assert price in cart matches product detail price
// -----------------------------------------------------------
WebUI.comment("Step 8: Asserting price in cart")
TestObject cartItemPrice = findTestObject('Object Repository/Pages/Amazon/CartItemPrice')
WebUI.waitForElementVisible(cartItemPrice, 15)

String cartPriceText = WebUI.getText(cartItemPrice)
BigDecimal cartPrice = PriceHelper.extractPrice(cartPriceText)
WebUI.comment("Cart Price for iPhone 17: ${PriceHelper.formatPrice(cartPrice)}")

boolean priceMatches = PriceHelper.pricesMatch(iPhone17Price, cartPrice)
WebUI.verifyEqual(priceMatches, true, FailureHandling.STOP_ON_FAILURE)
WebUI.comment("PASS: iPhone 17 cart price matches product detail price")
