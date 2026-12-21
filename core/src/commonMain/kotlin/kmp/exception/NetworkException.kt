package kmp.exception

sealed class NetworkException(message: String?, cause: Throwable?) : Exception(message, cause)

class ConnectionException(
    message: String? = null,
    cause: Throwable? = null,
) : NetworkException(message, cause)

class ServerApiException(
    val code: Int,
    val userMessage: String,
    message: String,
    cause: Throwable? = null,
) : NetworkException(message, cause)

class ServerException(
    message: String,
    cause: Throwable? = null,
) : NetworkException(message, cause)
