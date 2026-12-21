package base.network.http

import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory

typealias EngineFactory = HttpClientEngineFactory<HttpClientEngineConfig>

internal expect fun getEngineFactory(): EngineFactory
