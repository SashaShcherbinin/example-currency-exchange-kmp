package feature.account.domain.usecase

import feature.account.domain.entity.Account
import feature.account.domain.entity.Transfer
import feature.account.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow

internal class GetAccountListUseCaseImpl(
    private val accountRepository: AccountRepository,
) : GetAccountListUseCase {
    override fun invoke(): Flow<Result<List<Account>>> = accountRepository.getAccountList()
}

internal class TransferMoneyUseCaseImpl(
    private val accountRepository: AccountRepository,
) : TransferMoneyUseCase {
    override suspend fun invoke(transfer: Transfer): Result<Unit> = accountRepository.transfer(transfer)
}

internal class GetTransferCountUseCaseImpl(
    private val accountRepository: AccountRepository,
) : GetTransferCountUseCase {
    override fun invoke(): Flow<Int> = accountRepository.getTransferCount()
}
