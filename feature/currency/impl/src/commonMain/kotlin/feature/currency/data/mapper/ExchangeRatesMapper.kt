package feature.currency.data.mapper

import feature.currency.data.dto.ExchangeRatesDto
import feature.currency.domain.exception.UnknownCurrencyException
import kotlin.math.roundToLong

internal fun ExchangeRatesDto.currencies(): List<String> = (rates.keys + base).distinct().sorted()

/** Converts [amount] minor units of [fromCurrency] into minor units of [toCurrency]. */
internal fun ExchangeRatesDto.convert(fromCurrency: String, toCurrency: String, amount: Long): Long {
    val fromRate = rateOf(fromCurrency)
    val toRate = rateOf(toCurrency)
    return (amount * toRate / fromRate).roundToLong()
}

private fun ExchangeRatesDto.rateOf(currency: String): Double =
    rates[currency]?.takeIf { it > 0 }
        ?: if (currency == base) 1.0 else throw UnknownCurrencyException(currency)
