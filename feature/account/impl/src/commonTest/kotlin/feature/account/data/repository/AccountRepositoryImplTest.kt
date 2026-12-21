package feature.account.data.repository

import feature.account.domain.entity.Account
import feature.account.domain.entity.Transfer
import feature.account.domain.exception.NotEnoughMoneyException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AccountRepositoryImplTest {

    private val repository = AccountRepositoryImpl()

    private suspend fun accounts() = repository.getAccountList().first().getOrThrow()

    @Test
    fun startsWithOneThousandEuros() = runTest {
        assertEquals(listOf(Account("EUR", 1000_00)), accounts())
    }

    @Test
    fun transferMovesMoneyAndChargesTheCommissionFromTheSoldCurrency() = runTest {
        val result = repository.transfer(Transfer("EUR", 100_00, "USD", 110_30, commission = 70))

        assertTrue(result.isSuccess)
        assertEquals(listOf(Account("EUR", 899_30), Account("USD", 110_30)), accounts())
        assertEquals(1, repository.getTransferCount().first())
    }

    @Test
    fun balanceCanReachExactlyZero() = runTest {
        val result = repository.transfer(Transfer("EUR", 1000_00, "USD", 1103_00, commission = 0))

        assertTrue(result.isSuccess)
        assertEquals(listOf(Account("EUR", 0), Account("USD", 1103_00)), accounts())
    }

    @Test
    fun balanceCanNotBecomeNegative() = runTest {
        val result = repository.transfer(Transfer("EUR", 1000_00, "USD", 1103_00, commission = 1))

        assertIs<NotEnoughMoneyException>(result.exceptionOrNull())
        assertEquals(listOf(Account("EUR", 1000_00)), accounts())
        assertEquals(0, repository.getTransferCount().first())
    }

    @Test
    fun sellingACurrencyWithoutBalanceFails() = runTest {
        val result = repository.transfer(Transfer("USD", 1_00, "EUR", 90, commission = 0))

        assertIs<NotEnoughMoneyException>(result.exceptionOrNull())
    }
}
