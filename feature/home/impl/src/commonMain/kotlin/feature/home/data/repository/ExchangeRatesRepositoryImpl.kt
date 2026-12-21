package feature.home.data.repository

import feature.home.data.dto.ExchangeRatesDto
import feature.home.data.mapper.toDomain
import feature.home.domain.entity.ExchangeRates
import feature.home.domain.repository.ExchangeRatesRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kmp.result.runCatchingSuspended

private const val EXCHANGE_RATES_URL = "https://api.npoint.io/37777336cd64c13d7180"

internal class ExchangeRatesRepositoryImpl(
    private val httpClient: HttpClient,
) : ExchangeRatesRepository {

    override suspend fun getExchangeRates(): Result<ExchangeRates> = runCatchingSuspended {
        httpClient.get(EXCHANGE_RATES_URL).body<ExchangeRatesDto>().toDomain()
    }
}
