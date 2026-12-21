package base.network.di

import base.logger.AppLog
import base.network.http.createHttpClient
import base.network.http.getEngineFactory
import io.ktor.client.HttpClient
import io.ktor.client.plugins.logging.LogLevel
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.dsl.module

fun networkModule(isDebug: Boolean): Module = module {
    single<Json> {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }
    single<HttpClient> {
        createHttpClient(
            engineFactory = getEngineFactory(),
            json = get(),
            log = get<AppLog>().withTag("HttpClient"),
            logLevel = if (isDebug) LogLevel.ALL else LogLevel.NONE,
        )
    }
}
