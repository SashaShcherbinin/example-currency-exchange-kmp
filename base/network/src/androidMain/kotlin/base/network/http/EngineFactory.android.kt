package base.network.http

import io.ktor.client.engine.okhttp.OkHttp

internal actual fun getEngineFactory(): EngineFactory = OkHttp
