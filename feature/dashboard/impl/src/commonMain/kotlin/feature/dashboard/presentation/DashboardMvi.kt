package feature.dashboard.presentation

import base.compose.mvi.Effect
import base.compose.mvi.Event
import base.compose.mvi.Intent
import base.compose.mvi.State
import base.compose.mvi.UninterruptibleIntent
import feature.account.domain.entity.Account
import feature.dashboard.domain.entity.Dashboard

data class DashboardState(
    val contentState: ContentState = ContentState.Loading,
    val accountList: List<Account> = emptyList(),
    val fromCurrencyList: List<String> = emptyList(),
    val toCurrencyList: List<String> = emptyList(),
    val fromCurrency: String? = null,
    val toCurrency: String? = null,
    /** What the user typed; amounts below are in minor units. */
    val amountText: String = "",
    val amount: Long = 0,
    val toAmount: Long = 0,
    val commission: Long = 0,
    val isExchanging: Boolean = false,
) : State

sealed interface ContentState {
    data object Loading : ContentState
    data object Content : ContentState
    data class Error(val message: String) : ContentState
}

sealed interface DashboardIntent : Intent {
    data object Init : DashboardIntent
    data object Retry : DashboardIntent
    data object Exchange : DashboardIntent, UninterruptibleIntent
    data class ChangeAmount(val amount: String) : DashboardIntent
    data class ChangeFromCurrency(val currency: String) : DashboardIntent
    data class ChangeToCurrency(val currency: String) : DashboardIntent
    data object SwapCurrencies : DashboardIntent
}

sealed interface DashboardEffect : Effect {
    data class UpdateContentState(val contentState: ContentState) : DashboardEffect
    data class DataLoaded(val dashboard: Dashboard) : DashboardEffect
    data class UpdateAmount(val text: String, val amount: Long) : DashboardEffect
    data class UpdateQuote(val toAmount: Long, val commission: Long) : DashboardEffect
    data class UpdateFromCurrency(val currency: String) : DashboardEffect
    data class UpdateToCurrency(val currency: String) : DashboardEffect
    data class UpdateExchanging(val isExchanging: Boolean) : DashboardEffect
    data class ExchangeSucceed(
        val fromCurrency: String,
        val toCurrency: String,
        val fromAmount: Long,
        val toAmount: Long,
        val commission: Long,
    ) : DashboardEffect

    data class ShowError(val message: String) : DashboardEffect
}

sealed interface DashboardEvent : Event {
    data class ShowMessage(val message: String) : DashboardEvent
}
