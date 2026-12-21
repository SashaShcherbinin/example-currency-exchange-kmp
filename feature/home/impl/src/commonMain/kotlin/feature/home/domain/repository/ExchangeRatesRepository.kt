package feature.home.domain.repository

import feature.home.domain.entity.ExchangeRates

interface ExchangeRatesRepository {
    suspend fun getExchangeRates(): Result<ExchangeRates>
}
