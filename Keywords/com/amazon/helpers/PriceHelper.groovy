package com.amazon.helpers

import com.kms.katalon.core.annotation.Keyword

/**
 * Helper class for parsing and manipulating price values from Amazon.eg
 */
class PriceHelper {

	/**
	 * Extracts a numeric price value from Amazon price text.
	 * Handles formats like "EGP 1,234.56", "1,234.56 EGP", "EGP1,234.56", "١٬٢٣٤٫٥٦"
	 *
	 * @param priceText Raw price text from the page
	 * @return BigDecimal parsed price value
	 */
	@Keyword
	static BigDecimal extractPrice(String priceText) {
		if (priceText == null || priceText.trim().isEmpty()) {
			throw new IllegalArgumentException("Price text cannot be null or empty")
		}

		// Remove currency symbols, "EGP", "جنيه", whitespace, and Arabic numerals conversion
		String cleaned = priceText.trim()
		cleaned = cleaned.replaceAll("(?i)EGP", "")
		cleaned = cleaned.replaceAll("جنيه", "")
		cleaned = cleaned.replaceAll("\\s+", "")

		// Convert Arabic-Indic numerals to Western numerals
		cleaned = convertArabicNumerals(cleaned)

		// Remove thousand separators (comma or Arabic comma)
		cleaned = cleaned.replaceAll("[,،٬]", "")

		// Replace Arabic decimal separator with dot
		cleaned = cleaned.replaceAll("٫", ".")

		// Remove any remaining non-numeric characters except dot and minus
		cleaned = cleaned.replaceAll("[^0-9.\\-]", "")

		if (cleaned.isEmpty()) {
			throw new IllegalArgumentException("Could not extract price from: ${priceText}")
		}

		return new BigDecimal(cleaned)
	}

	/**
	 * Converts Arabic-Indic numerals (٠١٢٣٤٥٦٧٨٩) to Western numerals (0123456789)
	 */
	static String convertArabicNumerals(String input) {
		StringBuilder result = new StringBuilder()
		for (char c : input.toCharArray()) {
			if (c >= '\u0660' && c <= '\u0669') {
				result.append((char)(c - '\u0660' + '0'))
			} else if (c >= '\u06F0' && c <= '\u06F9') {
				result.append((char)(c - '\u06F0' + '0'))
			} else {
				result.append(c)
			}
		}
		return result.toString()
	}

	/**
	 * Compares two prices with a tolerance for floating point differences.
	 *
	 * @param expected Expected price
	 * @param actual Actual price
	 * @param tolerance Acceptable difference (default 0.01)
	 * @return true if prices match within tolerance
	 */
	@Keyword
	static boolean pricesMatch(BigDecimal expected, BigDecimal actual, BigDecimal tolerance = new BigDecimal("0.01")) {
		return (expected - actual).abs() <= tolerance
	}

	/**
	 * Formats a price value to a readable string with EGP currency.
	 */
	@Keyword
	static String formatPrice(BigDecimal price) {
		return String.format("EGP %.2f", price)
	}
}
