package feature.dashboard.presentation

import base.logger.AppLog
import base.logger.TagLog
import feature.account.domain.entity.Account
import feature.account.domain.entity.Transfer
import feature.account.domain.exception.NotEnoughMoneyException
import feature.account.domain.usecase.TransferMoneyUseCase
import feature.currency.domain.entity.ExchangeRequest
import feature.currency.domain.entity.ExchangeResult
import feature.currency.domain.usecase.ExchangeCurrencyUseCase
import feature.currency.domain.usecase.RefreshRatesUseCase
import feature.dashboard.domain.entity.Dashboard
import feature.dashboard.domain.usecase.GetDashboardDataUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DashboardProcessorTest {

    private val transfers = mutableListOf<Transfer>()
    private var transferResult: Result<Unit> = Result.success(Unit)

    private val processor = DashboardProcessor(
        getDashboardDataUseCase = object : GetDashboardDataUseCase {
            override fun invoke(): Flow<Result<Dashboard>> = emptyFlow()
        },
        exchangeCurrencyUseCase = object : ExchangeCurrencyUseCase {
            override fun invoke(request: ExchangeRequest): Flow<Result<ExchangeResult>> = flowOf(
                Result.success(
                    ExchangeResult(
                        fromCurrency = request.fromCurrency,
                        toCurrency = request.toCurrency,
                        fromAmount = request.amount,
                        toAmount = request.amount * 11 / 10,
                        commission = 70,
                    ),
                ),
            )
        },
        transferMoneyUseCase = object : TransferMoneyUseCase {
            override suspend fun invoke(transfer: Transfer): Result<Unit> {
                transfers += transfer
                return transferResult
            }
        },
        refreshRatesUseCase = object : RefreshRatesUseCase {
            override suspend fun invoke(): Result<Unit> = Result.success(Unit)
        },
        appLog = object : AppLog {
            override fun withTag(tag: String): TagLog = object : TagLog {
                override fun d(message: String) = Unit
                override fun i(message: String) = Unit
                override fun w(message: String) = Unit
                override fun e(message: String, e: Throwable) = Unit
                override fun e(e: Throwable) = Unit
            }
        },
    )

    private val state = DashboardState(
        contentState = ContentState.Content,
        accountList = listOf(Account("EUR", 1000_00)),
        fromCurrency = "EUR",
        toCurrency = "USD",
        amountText = "100",
        amount = 100_00,
    )

    @Test
    fun typingAnAmountShowsTheQuote() = runTest {
        val effects = processor.process(DashboardIntent.ChangeAmount("100"), state).toList()

        assertEquals(
            listOf(
                DashboardEffect.UpdateAmount("100", 100_00),
                DashboardEffect.UpdateQuote(toAmount = 110_00, commission = 70),
            ),
            effects,
        )
    }

    @Test
    fun invalidInputIsIgnored() = runTest {
        assertTrue(processor.process(DashboardIntent.ChangeAmount("1.234"), state).toList().isEmpty())
    }

    @Test
    fun submitTransfersTheMoneyAndShowsTheMessage() = runTest {
        val effects = processor.process(DashboardIntent.Exchange, state).toList()

        assertEquals(listOf(Transfer("EUR", 100_00, "USD", 110_00, 70)), transfers)
        val success = effects.filterIsInstance<DashboardEffect.ExchangeSucceed>().single()
        assertEquals(
            DashboardEvent.ShowMessage(
                "You have converted 100.00 EUR to 110.00 USD. Commission Fee - 0.70 EUR.",
            ),
            DashboardPublisher().publish(success),
        )
    }

    @Test
    fun submitWithoutEnoughMoneyShowsAnError() = runTest {
        transferResult = Result.failure(NotEnoughMoneyException())

        val effects = processor.process(DashboardIntent.Exchange, state).toList()

        val error = effects.filterIsInstance<DashboardEffect.ShowError>().single()
        assertTrue(error.message.startsWith("Not enough money"))
    }

    @Test
    fun submitWithoutAnAmountDoesNotTransfer() = runTest {
        val effects = processor.process(DashboardIntent.Exchange, state.copy(amountText = "", amount = 0)).toList()

        assertTrue(transfers.isEmpty())
        assertEquals(listOf(DashboardEffect.ShowError("Enter the amount you want to sell")), effects)
    }

    @Test
    fun submitWithTheSameCurrencyDoesNotTransfer() = runTest {
        processor.process(DashboardIntent.Exchange, state.copy(toCurrency = "EUR")).toList()

        assertTrue(transfers.isEmpty())
    }
}
