package base.logger

import android.util.Log

internal actual fun createAppLog(): AppLog = AppLogImpl()

private class AppLogImpl : AppLog {
    override fun withTag(tag: String): TagLog = TagLogImpl(tag)
}

private class TagLogImpl(private val tag: String) : TagLog {

    override fun d(message: String) {
        Log.d(tag, message)
    }

    override fun i(message: String) {
        Log.i(tag, message)
    }

    override fun w(message: String) {
        Log.w(tag, message)
    }

    override fun e(message: String, e: Throwable) {
        Log.e(tag, "$message\n${e.stackTraceToString()}")
    }

    override fun e(e: Throwable) {
        Log.e(tag, e.stackTraceToString())
    }
}
