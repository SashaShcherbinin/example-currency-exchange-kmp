package feature.currency.domain.usecase

import feature.account.domain.usecase.GetTransferCountUseCase
import feature.currency.domain.commission.CommissionPolicy
import feature.currency.domain.entity.ExchangeRequest
import feature.currency.domain.entity.ExchangeResult
import feature.currency.domain.repository.CurrencyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

internal class ExchangeCurrencyUseCaseImpl(
    private val currencyRepository: CurrencyRepository,
    private val commissionPolicy: CommissionPolicy,
    private val getTransferCountUseCase: GetTransferCountUseCase,
) : ExchangeCurrencyUseCase {

    override fun invoke(request: ExchangeRequest): Flow<Result<ExchangeResult>> =
        currencyRepository.convert(request)
            .combine(getTransferCountUseCase()) { toAmountResult, transferCount ->
                toAmountResult.map { toAmount ->
                    ExchangeResult(
                        fromCurrency = request.fromCurrency,
                        toCurrency = request.toCurrency,
                        fromAmount = request.amount,
                        toAmount = toAmount,
                        commission = commissionPolicy.calculate(
                            amount = request.amount,
                            currency = request.fromCurrency,
                            conversionNumber = transferCount + 1,
                        ),
                    )
                }
            }
}

internal class GetCurrencyListUseCaseImpl(
    private val currencyRepository: CurrencyRepository,
) : GetCurrencyListUseCase {
    override fun invoke(): Flow<Result<List<String>>> = currencyRepository.getCurrencyList()
}

internal class RefreshRatesUseCaseImpl(
    private val currencyRepository: CurrencyRepository,
) : RefreshRatesUseCase {
    override suspend fun invoke(): Result<Unit> = currencyRepository.refresh()
}
