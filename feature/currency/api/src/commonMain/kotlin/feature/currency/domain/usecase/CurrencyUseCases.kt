package feature.currency.domain.usecase

import feature.currency.domain.entity.ExchangeRequest
import feature.currency.domain.entity.ExchangeResult
import kotlinx.coroutines.flow.Flow

/** Emits a new result every time the rates or the number of conversions change. */
interface ExchangeCurrencyUseCase : (ExchangeRequest) -> Flow<Result<ExchangeResult>>

interface GetCurrencyListUseCase : () -> Flow<Result<List<String>>>

/** Loads the rates now instead of waiting for the next automatic sync. */
interface RefreshRatesUseCase : suspend () -> Result<Unit>
