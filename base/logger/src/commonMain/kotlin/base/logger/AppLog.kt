package base.logger

interface AppLog {
    fun withTag(tag: String): TagLog
}

interface TagLog {
    fun d(message: String)

    fun i(message: String)

    fun w(message: String)

    fun e(message: String, e: Throwable)

    fun e(e: Throwable)
}

internal expect fun createAppLog(): AppLog
