package base.logger

import platform.Foundation.NSLog

internal actual fun createAppLog(): AppLog = AppLogImpl()

private class AppLogImpl : AppLog {
    override fun withTag(tag: String): TagLog = TagLogImpl(tag)
}

private class TagLogImpl(private val tag: String) : TagLog {

    override fun d(message: String) = log("DEBUG", message)

    override fun i(message: String) = log("INFO", message)

    override fun w(message: String) = log("WARN", message)

    override fun e(message: String, e: Throwable) = log("ERROR", "$message\n${e.stackTraceToString()}")

    override fun e(e: Throwable) = log("ERROR", e.stackTraceToString())

    private fun log(level: String, message: String) {
        NSLog("$level: $tag - $message".replace("%", "%%"))
    }
}
