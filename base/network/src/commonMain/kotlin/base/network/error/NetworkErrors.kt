package base.network.error

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.ServerResponseException
import kmp.exception.ConnectionException
import kmp.exception.NetworkException
import kmp.exception.ServerApiException
import kmp.exception.ServerException
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException

fun HttpClientConfig<*>.installNetworkErrors() {
    expectSuccess = true
    HttpResponseValidator {
        handleResponseExceptionWithRequest { cause, _ ->
            throw cause.toNetworkException()
        }
    }
}

internal fun Throwable.toNetworkException(): Throwable = when (this) {
    is NetworkException, is CancellationException -> this
    is ClientRequestException -> ServerApiException(
        code = response.status.value,
        userMessage = response.status.description,
        message = message,
        cause = this,
    )

    is ServerResponseException -> ServerException(message = message, cause = this)
    is IOException -> ConnectionException(message = message, cause = this)
    else -> this
}
