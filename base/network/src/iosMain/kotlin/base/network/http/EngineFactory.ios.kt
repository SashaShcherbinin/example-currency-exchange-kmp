package base.network.http

import io.ktor.client.engine.darwin.Darwin

internal actual fun getEngineFactory(): EngineFactory = Darwin
