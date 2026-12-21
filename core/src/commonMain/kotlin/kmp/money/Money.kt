package kmp.money

import kotlin.math.abs

/** Amounts are kept as Long minor units (cents) so balances stay exact on every platform. */
const val MINOR_UNITS_IN_MAJOR = 100L

private val AMOUNT_PATTERN = Regex("""\d{0,12}(\.\d{0,2})?""")

/** 123456 -> "1,234.56" */
fun Long.formatMoney(): String {
    val sign = if (this < 0) "-" else ""
    val absolute = abs(this)
    val major = (absolute / MINOR_UNITS_IN_MAJOR).toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    val minor = (absolute % MINOR_UNITS_IN_MAJOR).toString().padStart(2, '0')
    return "$sign$major.$minor"
}

/** 123456 + "EUR" -> "1,234.56 EUR" */
fun Long.formatMoney(currency: String): String = "${formatMoney()} $currency"

/**
 * Parses user input into minor units: "12.3" -> 1230, "" -> 0.
 * Returns null for text that is not an amount or has more than two decimals.
 */
fun String.parseMoneyOrNull(): Long? {
    val text = trim().replace(',', '.')
    if (!AMOUNT_PATTERN.matches(text)) return null
    val major = text.substringBefore('.').ifEmpty { "0" }.toLong()
    val minor = text.substringAfter('.', missingDelimiterValue = "").padEnd(2, '0').toLong()
    return major * MINOR_UNITS_IN_MAJOR + minor
}
