package feature.account.data.repository

import feature.account.domain.entity.Account
import feature.account.domain.entity.Transfer
import feature.account.domain.exception.NotEnoughMoneyException
import feature.account.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal val INITIAL_ACCOUNTS = listOf(Account(currency = "EUR", amount = 1000_00))

internal class AccountRepositoryImpl(
    initialAccounts: List<Account> = INITIAL_ACCOUNTS,
) : AccountRepository {

    private val accounts = MutableStateFlow(initialAccounts)
    private val transferCount = MutableStateFlow(0)
    private val mutex = Mutex()

    override fun getAccountList(): Flow<Result<List<Account>>> = accounts.map { Result.success(it) }

    override fun getTransferCount(): Flow<Int> = transferCount

    override suspend fun transfer(transfer: Transfer): Result<Unit> = mutex.withLock {
        require(transfer.fromAmount > 0) { "Amount must be positive" }
        require(transfer.toAmount >= 0 && transfer.commission >= 0) { "Amounts can't be negative" }

        val current = accounts.value
        val balance = current.find { it.currency == transfer.fromCurrency }?.amount ?: 0
        val newBalance = balance - transfer.fromAmount - transfer.commission
        if (newBalance < 0) return Result.failure(NotEnoughMoneyException())

        accounts.value = current
            .changeBalance(transfer.fromCurrency) { newBalance }
            .changeBalance(transfer.toCurrency) { it + transfer.toAmount }
        transferCount.value += 1
        Result.success(Unit)
    }

    private fun List<Account>.changeBalance(currency: String, change: (Long) -> Long): List<Account> =
        if (any { it.currency == currency }) {
            map { if (it.currency == currency) it.copy(amount = change(it.amount)) else it }
        } else {
            this + Account(currency = currency, amount = change(0))
        }
}
