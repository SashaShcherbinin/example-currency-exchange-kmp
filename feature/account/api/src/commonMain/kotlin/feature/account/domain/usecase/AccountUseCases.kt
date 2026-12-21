package feature.account.domain.usecase

import feature.account.domain.entity.Account
import feature.account.domain.entity.Transfer
import kotlinx.coroutines.flow.Flow

interface GetAccountListUseCase : () -> Flow<Result<List<Account>>>

interface TransferMoneyUseCase : suspend (Transfer) -> Result<Unit>

/** How many conversions the user has already made. */
interface GetTransferCountUseCase : () -> Flow<Int>
