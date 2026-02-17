package com.amazon.helpers

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

/**
 * Reusable actions for Amazon.eg automation
 */
class AmazonActions {

	/**
	 * Opens Amazon.eg in the browser.
	 */
	@Keyword
	static void openAmazonEg() {
		WebUI.openBrowser('')
		WebUI.navigateToUrl('https://www.amazon.eg')
		WebUI.maximizeWindow()
		WebUI.waitForPageLoad(30)
	}

	/**
	 * Searches for a product using the search bar.
	 *
	 * @param productName The search term
	 */
	@Keyword
	static void searchProduct(String productName) {
		TestObject searchBox = findTestObject('Object Repository/Pages/Amazon/SearchBox')
		TestObject searchButton = findTestObject('Object Repository/Pages/Amazon/SearchButton')

		WebUI.waitForElementVisible(searchBox, 15)
		WebUI.clearText(searchBox)
		WebUI.setText(searchBox, productName)
		WebUI.click(searchButton)
		WebUI.waitForPageLoad(30)
	}

	/**
	 * Clicks on the first search result to open product details.
	 */
	@Keyword
	static void openFirstSearchResult() {
		TestObject firstResult = findTestObject('Object Repository/Pages/Amazon/SearchResultFirstItem')

		WebUI.waitForElementClickable(firstResult, 15)
		WebUI.click(firstResult)
		WebUI.waitForPageLoad(30)

		// Handle new tab if opened
		switchToNewTab()
	}

	/**
	 * Gets the product name from the product detail page.
	 *
	 * @return Product title text
	 */
	@Keyword
	static String getProductName() {
		TestObject productTitle = findTestObject('Object Repository/Pages/Amazon/ProductTitle')
		WebUI.waitForElementVisible(productTitle, 15)
		String name = WebUI.getText(productTitle).trim()
		WebUI.comment("Product Name: ${name}")
		return name
	}

	/**
	 * Gets the product price from the product detail page.
	 *
	 * @return Raw price text
	 */
	@Keyword
	static String getProductPrice() {
		TestObject productPrice = findTestObject('Object Repository/Pages/Amazon/ProductPrice')
		WebUI.waitForElementVisible(productPrice, 15)
		String price = WebUI.getText(productPrice).trim()
		WebUI.comment("Product Price: ${price}")
		return price
	}

	/**
	 * Clicks the Add to Cart button on the product detail page.
	 */
	@Keyword
	static void addToCart() {
		TestObject addToCartBtn = findTestObject('Object Repository/Pages/Amazon/AddToCartButton')
		WebUI.waitForElementClickable(addToCartBtn, 15)
		WebUI.click(addToCartBtn)
		WebUI.delay(3) // Wait for add-to-cart confirmation
	}

	/**
	 * Navigates to the shopping cart page.
	 */
	@Keyword
	static void goToCart() {
		TestObject cartIcon = findTestObject('Object Repository/Pages/Amazon/CartIcon')
		WebUI.waitForElementClickable(cartIcon, 15)
		WebUI.click(cartIcon)
		WebUI.waitForPageLoad(30)
	}

	/**
	 * Switches to a newly opened browser tab.
	 */
	@Keyword
	static void switchToNewTab() {
		List<String> windowHandles = WebUI.getWindowIndex()
		if (windowHandles != null && windowHandles.size() > 1) {
			WebUI.switchToWindowIndex(windowHandles.size() - 1)
		}
	}

	/**
	 * Closes the browser and ends the session.
	 */
	@Keyword
	static void closeBrowser() {
		WebUI.closeBrowser()
	}
}
