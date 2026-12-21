package feature.home.di

import feature.home.data.repository.ExchangeRatesRepositoryImpl
import feature.home.domain.repository.ExchangeRatesRepository
import feature.home.presentation.HomeProcessor
import feature.home.presentation.HomeReducer
import feature.home.presentation.HomeViewModel
import kmp.koin.factoryCastOf
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

fun featureHomeModule(): Module = module {
    factoryCastOf(::ExchangeRatesRepositoryImpl, ExchangeRatesRepository::class)
    factoryOf(::HomeProcessor)
    factoryOf(::HomeReducer)
    viewModelOf(::HomeViewModel)
}
