package feature.home.presentation

import base.compose.mvi.Effect
import base.compose.mvi.Event
import base.compose.mvi.Intent
import base.compose.mvi.MviViewModel
import base.compose.mvi.Processor
import base.compose.mvi.Reducer
import base.compose.mvi.State
import base.logger.AppLog
import feature.home.domain.entity.ExchangeRates
import feature.home.domain.repository.ExchangeRatesRepository
import kmp.exception.ConnectionException
import kmp.exception.ServerApiException
import kmp.exception.ServerException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

sealed interface HomeIntent : Intent {
    data object Load : HomeIntent
}

sealed interface HomeEffect : Effect {
    data object Loading : HomeEffect
    data class Loaded(val exchangeRates: ExchangeRates) : HomeEffect
    data class Failed(val message: String) : HomeEffect
}

sealed interface HomeEvent : Event

sealed interface HomeState : State {
    data object Loading : HomeState
    data class Content(val exchangeRates: ExchangeRates) : HomeState
    data class Error(val message: String) : HomeState
}

class HomeProcessor(
    private val repository: ExchangeRatesRepository,
    appLog: AppLog,
) : Processor<HomeIntent, HomeEffect, HomeState> {

    private val log = appLog.withTag("HomeProcessor")

    override fun process(intent: HomeIntent, state: HomeState): Flow<HomeEffect> = when (intent) {
        HomeIntent.Load -> flow {
            emit(HomeEffect.Loading)
            repository.getExchangeRates().fold(
                onSuccess = { emit(HomeEffect.Loaded(it)) },
                onFailure = {
                    log.e("Exchange rates are not loaded", it)
                    emit(HomeEffect.Failed(it.toMessage()))
                },
            )
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is ConnectionException -> "No internet connection"
        is ServerApiException -> "The server can not return exchange rates ($code)"
        is ServerException -> "The server is not available, try again later"
        else -> "Something went wrong"
    }
}

class HomeReducer : Reducer<HomeEffect, HomeState> {
    override fun reduce(effect: HomeEffect, state: HomeState): HomeState = when (effect) {
        HomeEffect.Loading -> HomeState.Loading
        is HomeEffect.Loaded -> HomeState.Content(effect.exchangeRates)
        is HomeEffect.Failed -> HomeState.Error(effect.message)
    }
}

class HomeViewModel(
    processor: HomeProcessor,
    reducer: HomeReducer,
) : MviViewModel<HomeIntent, HomeEffect, HomeEvent, HomeState>(
    defaultState = HomeState.Loading,
    processor = processor,
    reducer = reducer,
) {
    init {
        process(HomeIntent.Load)
    }
}
