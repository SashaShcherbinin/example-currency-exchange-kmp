package feature.currency.di

import feature.currency.data.repository.CurrencyRepositoryImpl
import feature.currency.domain.commission.CommissionPolicy
import feature.currency.domain.commission.FreeFirstConversionsCommissionPolicy
import feature.currency.domain.repository.CurrencyRepository
import feature.currency.domain.usecase.ExchangeCurrencyUseCase
import feature.currency.domain.usecase.ExchangeCurrencyUseCaseImpl
import feature.currency.domain.usecase.GetCurrencyListUseCase
import feature.currency.domain.usecase.GetCurrencyListUseCaseImpl
import feature.currency.domain.usecase.RefreshRatesUseCase
import feature.currency.domain.usecase.RefreshRatesUseCaseImpl
import kmp.koin.factoryCastOf
import org.koin.core.module.Module
import org.koin.dsl.module

fun featureCurrencyModule(): Module = module {
    single<CurrencyRepository> { CurrencyRepositoryImpl(httpClient = get(), appLog = get()) }
    factory<CommissionPolicy> { FreeFirstConversionsCommissionPolicy() }
    factoryCastOf(::ExchangeCurrencyUseCaseImpl, ExchangeCurrencyUseCase::class)
    factoryCastOf(::GetCurrencyListUseCaseImpl, GetCurrencyListUseCase::class)
    factoryCastOf(::RefreshRatesUseCaseImpl, RefreshRatesUseCase::class)
}
