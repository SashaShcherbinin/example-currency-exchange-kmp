package feature.home.data.mapper

import feature.home.data.dto.ExchangeRatesDto
import feature.home.domain.entity.Rate
import kotlin.test.Test
import kotlin.test.assertEquals

class ExchangeRatesMapperTest {

    @Test
    fun ratesAreSortedAndWithoutTheBaseCurrency() {
        val dto = ExchangeRatesDto(
            base = "EUR",
            date = "2026-12-21",
            rates = mapOf("USD" to 1.04, "EUR" to 1.0, "GBP" to 0.83),
        )

        val result = dto.toDomain()

        assertEquals(listOf(Rate("GBP", 0.83), Rate("USD", 1.04)), result.rates)
    }
}
