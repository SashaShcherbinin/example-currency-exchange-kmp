package feature.home.data.mapper

import feature.home.data.dto.ExchangeRatesDto
import feature.home.domain.entity.ExchangeRates
import feature.home.domain.entity.Rate

internal fun ExchangeRatesDto.toDomain(): ExchangeRates = ExchangeRates(
    base = base,
    date = date,
    rates = rates
        .filterKeys { it != base }
        .map { (currency, value) -> Rate(currency = currency, value = value) }
        .sortedBy { it.currency },
)
