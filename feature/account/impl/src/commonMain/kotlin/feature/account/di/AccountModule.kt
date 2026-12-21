package feature.account.di

import feature.account.data.repository.AccountRepositoryImpl
import feature.account.domain.repository.AccountRepository
import feature.account.domain.usecase.GetAccountListUseCase
import feature.account.domain.usecase.GetAccountListUseCaseImpl
import feature.account.domain.usecase.GetTransferCountUseCase
import feature.account.domain.usecase.GetTransferCountUseCaseImpl
import feature.account.domain.usecase.TransferMoneyUseCase
import feature.account.domain.usecase.TransferMoneyUseCaseImpl
import kmp.koin.factoryCastOf
import org.koin.core.module.Module
import org.koin.dsl.module

fun featureAccountModule(): Module = module {
    single<AccountRepository> { AccountRepositoryImpl() }
    factoryCastOf(::GetAccountListUseCaseImpl, GetAccountListUseCase::class)
    factoryCastOf(::TransferMoneyUseCaseImpl, TransferMoneyUseCase::class)
    factoryCastOf(::GetTransferCountUseCaseImpl, GetTransferCountUseCase::class)
}
