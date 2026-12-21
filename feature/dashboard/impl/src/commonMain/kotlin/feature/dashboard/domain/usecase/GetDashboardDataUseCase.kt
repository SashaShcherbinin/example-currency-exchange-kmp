package feature.dashboard.domain.usecase

import feature.account.domain.usecase.GetAccountListUseCase
import feature.currency.domain.usecase.GetCurrencyListUseCase
import feature.dashboard.domain.entity.Dashboard
import kmp.result.combineResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

interface GetDashboardDataUseCase : () -> Flow<Result<Dashboard>>

internal class GetDashboardDataUseCaseImpl(
    private val getCurrencyListUseCase: GetCurrencyListUseCase,
    private val getAccountListUseCase: GetAccountListUseCase,
) : GetDashboardDataUseCase {

    override fun invoke(): Flow<Result<Dashboard>> =
        getAccountListUseCase().combine(getCurrencyListUseCase()) { accountListResult, currencyListResult ->
            combineResult(accountListResult, currencyListResult) { accountList, currencyList ->
                Dashboard(accountList = accountList, currencyList = currencyList)
            }
        }
}
