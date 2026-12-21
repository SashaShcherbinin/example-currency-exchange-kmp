package feature.account.domain.repository

import feature.account.domain.entity.Account
import feature.account.domain.entity.Transfer
import kotlinx.coroutines.flow.Flow

internal interface AccountRepository {

    fun getAccountList(): Flow<Result<List<Account>>>

    fun getTransferCount(): Flow<Int>

    /** Moves money between balances atomically; fails if the sold balance would go below zero. */
    suspend fun transfer(transfer: Transfer): Result<Unit>
}
