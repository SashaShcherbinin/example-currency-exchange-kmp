package feature.currency.domain.repository

import feature.currency.domain.entity.ExchangeRequest
import kotlinx.coroutines.flow.Flow

internal interface CurrencyRepository {

    /** Amount of [ExchangeRequest.toCurrency] the user gets, re-emitted on every rate sync. */
    fun convert(request: ExchangeRequest): Flow<Result<Long>>

    fun getCurrencyList(): Flow<Result<List<String>>>

    suspend fun refresh(): Result<Unit>
}
