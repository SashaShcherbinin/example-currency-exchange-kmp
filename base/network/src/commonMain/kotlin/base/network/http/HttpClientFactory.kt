package base.network.http

import base.logger.TagLog
import base.network.error.installNetworkErrors
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val TIMEOUT_MILLIS: Long = 15_000L

internal fun createHttpClient(
    engineFactory: EngineFactory,
    json: Json,
    log: TagLog,
    logLevel: LogLevel,
): HttpClient = HttpClient(engineFactory) {
    installNetworkErrors()
    install(ContentNegotiation) {
        json(json)
    }
    install(HttpTimeout) {
        requestTimeoutMillis = TIMEOUT_MILLIS
        connectTimeoutMillis = TIMEOUT_MILLIS
        socketTimeoutMillis = TIMEOUT_MILLIS
    }
    install(Logging) {
        logger = object : Logger {
            override fun log(message: String) {
                log.d(message)
            }
        }
        level = logLevel
        sanitizeHeader { header -> header == HttpHeaders.Authorization || header == HttpHeaders.Cookie }
    }
}
