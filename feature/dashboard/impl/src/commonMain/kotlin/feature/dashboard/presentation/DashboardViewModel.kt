package feature.dashboard.presentation

import base.compose.mvi.MviViewModel
import base.compose.mvi.Processor
import base.compose.mvi.Publisher
import base.compose.mvi.Reducer
import base.compose.mvi.Repeater
import base.logger.AppLog
import feature.account.domain.entity.Transfer
import feature.account.domain.exception.NotEnoughMoneyException
import feature.account.domain.usecase.TransferMoneyUseCase
import feature.currency.domain.entity.ExchangeRequest
import feature.currency.domain.entity.ExchangeResult
import feature.currency.domain.usecase.ExchangeCurrencyUseCase
import feature.currency.domain.usecase.RefreshRatesUseCase
import feature.dashboard.domain.usecase.GetDashboardDataUseCase
import kmp.exception.ConnectionException
import kmp.exception.ServerApiException
import kmp.exception.ServerException
import kmp.money.formatMoney
import kmp.money.parseMoneyOrNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class DashboardViewModel(
    processor: DashboardProcessor,
    reducer: DashboardReducer,
    publisher: DashboardPublisher,
    repeater: DashboardRepeater,
) : MviViewModel<DashboardIntent, DashboardEffect, DashboardEvent, DashboardState>(
    defaultState = DashboardState(),
    processor = processor,
    reducer = reducer,
    publisher = publisher,
    repeater = repeater,
) {
    init {
        process(DashboardIntent.Init)
    }
}

class DashboardProcessor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val exchangeCurrencyUseCase: ExchangeCurrencyUseCase,
    private val transferMoneyUseCase: TransferMoneyUseCase,
    private val refreshRatesUseCase: RefreshRatesUseCase,
    appLog: AppLog,
) : Processor<DashboardIntent, DashboardEffect, DashboardState> {

    private val log = appLog.withTag("DashboardProcessor")

    override fun process(intent: DashboardIntent, state: DashboardState): Flow<DashboardEffect> =
        when (intent) {
            DashboardIntent.Init -> observeData()
            DashboardIntent.Retry -> retry()
            is DashboardIntent.ChangeAmount -> changeAmount(intent.amount, state)
            is DashboardIntent.ChangeFromCurrency -> flowOf(DashboardEffect.UpdateFromCurrency(intent.currency))
            is DashboardIntent.ChangeToCurrency -> flowOf(DashboardEffect.UpdateToCurrency(intent.currency))
            DashboardIntent.SwapCurrencies -> swapCurrencies(state)
            DashboardIntent.Exchange -> exchange(state)
        }

    private fun observeData(): Flow<DashboardEffect> = flow {
        emit(DashboardEffect.UpdateContentState(ContentState.Loading))
        getDashboardDataUseCase().collect { result ->
            result.fold(
                onSuccess = {
                    emit(DashboardEffect.DataLoaded(it))
                    emit(DashboardEffect.UpdateContentState(ContentState.Content))
                },
                onFailure = {
                    log.e("Dashboard data is not loaded", it)
                    emit(DashboardEffect.UpdateContentState(ContentState.Error(it.toMessage())))
                },
            )
        }
    }

    private fun retry(): Flow<DashboardEffect> = flow {
        emit(DashboardEffect.UpdateContentState(ContentState.Loading))
        // On success the running Init observation receives the new rates and shows the content.
        refreshRatesUseCase().onFailure {
            emit(DashboardEffect.UpdateContentState(ContentState.Error(it.toMessage())))
        }
    }

    private fun changeAmount(text: String, state: DashboardState): Flow<DashboardEffect> {
        val amount = text.parseMoneyOrNull() ?: return emptyFlow() // ignore keys that make the text invalid
        val updateAmount = DashboardEffect.UpdateAmount(text, amount)
        val from = state.fromCurrency
        val to = state.toCurrency
        if (amount == 0L || from == null || to == null) {
            return flowOf(updateAmount, DashboardEffect.UpdateQuote(toAmount = 0, commission = 0))
        }
        return exchangeCurrencyUseCase(ExchangeRequest(from, to, amount))
            .map<Result<ExchangeResult>, DashboardEffect> { result ->
                result.fold(
                    onSuccess = { DashboardEffect.UpdateQuote(it.toAmount, it.commission) },
                    onFailure = {
                        log.e("Conversion is not calculated", it)
                        DashboardEffect.UpdateQuote(toAmount = 0, commission = 0)
                    },
                )
            }
            .onStart { emit(updateAmount) }
    }

    private fun swapCurrencies(state: DashboardState): Flow<DashboardEffect> {
        val from = state.fromCurrency ?: return emptyFlow()
        val to = state.toCurrency ?: return emptyFlow()
        return flowOf(DashboardEffect.UpdateFromCurrency(to), DashboardEffect.UpdateToCurrency(from))
    }

    private fun exchange(state: DashboardState): Flow<DashboardEffect> = flow {
        val from = state.fromCurrency
        val to = state.toCurrency
        when {
            from == null || to == null -> return@flow
            state.amount <= 0 -> {
                emit(DashboardEffect.ShowError("Enter the amount you want to sell"))
                return@flow
            }

            from == to -> {
                emit(DashboardEffect.ShowError("Choose two different currencies"))
                return@flow
            }
        }
        emit(DashboardEffect.UpdateExchanging(true))
        // Use the latest rate and fee, not the one shown a moment ago.
        val quote = exchangeCurrencyUseCase(ExchangeRequest(from!!, to!!, state.amount)).first()
        val result = quote.mapCatching { exchange ->
            transferMoneyUseCase(
                Transfer(
                    fromCurrency = exchange.fromCurrency,
                    fromAmount = exchange.fromAmount,
                    toCurrency = exchange.toCurrency,
                    toAmount = exchange.toAmount,
                    commission = exchange.commission,
                ),
            ).getOrThrow()
            exchange
        }
        emit(DashboardEffect.UpdateExchanging(false))
        result.fold(
            onSuccess = {
                emit(
                    DashboardEffect.ExchangeSucceed(
                        fromCurrency = it.fromCurrency,
                        toCurrency = it.toCurrency,
                        fromAmount = it.fromAmount,
                        toAmount = it.toAmount,
                        commission = it.commission,
                    ),
                )
            },
            onFailure = {
                log.e("Exchange failed", it)
                emit(DashboardEffect.ShowError(it.toMessage()))
            },
        )
    }

    private fun Throwable.toMessage(): String = when (this) {
        is NotEnoughMoneyException -> "Not enough money. The balance can't fall below zero, including the commission fee."
        is ConnectionException -> "No internet connection"
        is ServerApiException -> "The server can not return exchange rates ($code)"
        is ServerException -> "The server is not available, try again later"
        else -> message ?: "Something went wrong"
    }
}

class DashboardReducer : Reducer<DashboardEffect, DashboardState> {
    override fun reduce(effect: DashboardEffect, state: DashboardState): DashboardState? = when (effect) {
        is DashboardEffect.UpdateContentState -> state.copy(contentState = effect.contentState)
        is DashboardEffect.DataLoaded -> mapToState(state, effect)
        is DashboardEffect.UpdateAmount -> state.copy(amountText = effect.text, amount = effect.amount)
        is DashboardEffect.UpdateQuote -> state.copy(toAmount = effect.toAmount, commission = effect.commission)
        is DashboardEffect.UpdateFromCurrency -> state.copy(fromCurrency = effect.currency)
        is DashboardEffect.UpdateToCurrency -> state.copy(toCurrency = effect.currency)
        is DashboardEffect.UpdateExchanging -> state.copy(isExchanging = effect.isExchanging)
        is DashboardEffect.ShowError,
        is DashboardEffect.ExchangeSucceed,
        -> null
    }

    private fun mapToState(state: DashboardState, effect: DashboardEffect.DataLoaded): DashboardState {
        val accountCurrencies = effect.dashboard.accountList.map { it.currency }
        val currencies = effect.dashboard.currencyList
        val fromCurrency = state.fromCurrency?.takeIf { it in accountCurrencies } ?: accountCurrencies.firstOrNull()
        val toCurrency = state.toCurrency?.takeIf { it in currencies }
            ?: DEFAULT_TO_CURRENCY.takeIf { it in currencies && it != fromCurrency }
            ?: currencies.firstOrNull { it != fromCurrency }
        return state.copy(
            accountList = effect.dashboard.accountList,
            fromCurrencyList = accountCurrencies,
            toCurrencyList = currencies,
            fromCurrency = fromCurrency,
            toCurrency = toCurrency,
        )
    }

    private companion object {
        const val DEFAULT_TO_CURRENCY = "USD"
    }
}

class DashboardPublisher : Publisher<DashboardEffect, DashboardEvent> {
    override fun publish(effect: DashboardEffect): DashboardEvent? = when (effect) {
        is DashboardEffect.ExchangeSucceed -> DashboardEvent.ShowMessage(
            "You have converted ${effect.fromAmount.formatMoney(effect.fromCurrency)} to " +
                "${effect.toAmount.formatMoney(effect.toCurrency)}. " +
                "Commission Fee - ${effect.commission.formatMoney(effect.fromCurrency)}.",
        )

        is DashboardEffect.ShowError -> DashboardEvent.ShowMessage(effect.message)
        else -> null
    }
}

class DashboardRepeater : Repeater<DashboardEffect, DashboardIntent, DashboardState> {
    override fun repeat(
        effect: DashboardEffect,
        oldState: DashboardState,
        newState: DashboardState,
    ): DashboardIntent? = when (effect) {
        // Recalculate the quote for the new pair.
        is DashboardEffect.UpdateFromCurrency,
        is DashboardEffect.UpdateToCurrency,
        -> DashboardIntent.ChangeAmount(newState.amountText)

        // The first load picks the currencies; quote what the user may already have typed.
        is DashboardEffect.DataLoaded ->
            if (oldState.fromCurrency != newState.fromCurrency || oldState.toCurrency != newState.toCurrency) {
                DashboardIntent.ChangeAmount(newState.amountText)
            } else {
                null
            }

        is DashboardEffect.ExchangeSucceed -> DashboardIntent.ChangeAmount("")
        else -> null
    }
}
