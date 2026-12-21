package feature.currency.data.mapper

import feature.currency.data.dto.ExchangeRatesDto
import feature.currency.domain.exception.UnknownCurrencyException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ExchangeRatesMapperTest {

    private val dto = ExchangeRatesDto(
        base = "EUR",
        date = "2026-12-21",
        rates = mapOf("USD" to 1.103, "GBP" to 0.85),
    )

    @Test
    fun convertsFromTheBaseCurrency() {
        assertEquals(110_30, dto.convert("EUR", "USD", 100_00))
    }

    @Test
    fun convertsBetweenTwoNonBaseCurrencies() {
        // 100 USD -> 90.66 EUR -> 77.06 GBP
        assertEquals(77_06, dto.convert("USD", "GBP", 100_00))
    }

    @Test
    fun includesTheBaseCurrencyInTheSortedList() {
        assertEquals(listOf("EUR", "GBP", "USD"), dto.currencies())
    }

    @Test
    fun failsForAnUnknownCurrency() {
        assertFailsWith<UnknownCurrencyException> { dto.convert("EUR", "XYZ", 1_00) }
    }
}
