package base.logger.di

import base.logger.AppLog
import base.logger.createAppLog
import org.koin.core.module.Module
import org.koin.dsl.module

fun loggerModule(): Module = module {
    single<AppLog> { createAppLog() }
}
