package feature.currency.data.repository

import base.logger.AppLog
import base.storage.LocalStorage
import base.storage.cache.CachePolicy
import feature.currency.data.dto.ExchangeRatesDto
import feature.currency.data.mapper.convert
import feature.currency.data.mapper.currencies
import feature.currency.domain.entity.ExchangeRequest
import feature.currency.domain.repository.CurrencyRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kmp.result.runCatchingSuspended
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal const val EXCHANGE_RATES_URL = "https://api.npoint.io/37777336cd64c13d7180"

/** The task requires rates to be synchronized every 5 seconds. */
internal val RATES_SYNC_INTERVAL = 5.seconds

internal class CurrencyRepositoryImpl(
    private val httpClient: HttpClient,
    appLog: AppLog,
    syncInterval: Duration = RATES_SYNC_INTERVAL,
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) : CurrencyRepository {

    private val log = appLog.withTag("CurrencyRepository")

    private val storage = LocalStorage<Unit, ExchangeRatesDto>(
        maxElements = 1,
        cachePolicy = CachePolicy.create(syncInterval),
        network = { httpClient.get(EXCHANGE_RATES_URL).body<ExchangeRatesDto>() },
        onIgnoredError = { log.e("Rates sync failed, showing the cached rates", it) },
    )

    /** Rates shared by every screen; while anyone listens they are re-loaded every [syncInterval]. */
    private val rates: SharedFlow<Result<ExchangeRatesDto>> = channelFlow {
        launch {
            while (isActive) {
                delay(syncInterval)
                refresh()
            }
        }
        storage.get(Unit).collect { send(it) }
    }.shareIn(scope, SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000), replay = 1)

    override fun convert(request: ExchangeRequest): Flow<Result<Long>> = rates
        .map { result ->
            result.mapCatching { dto -> dto.convert(request.fromCurrency, request.toCurrency, request.amount) }
        }
        .distinctUntilChanged()

    override fun getCurrencyList(): Flow<Result<List<String>>> = rates
        .map { result -> result.map { it.currencies() } }
        .distinctUntilChanged()

    override suspend fun refresh(): Result<Unit> = runCatchingSuspended { storage.refresh(Unit) }
        .onFailure { log.e("Rates are not loaded", it) }
}
