package base.storage.cache

import kotlin.time.Duration
import kotlin.time.TimeSource

class CachedEntry<E> internal constructor(
    val entry: E,
    internal val createdAt: TimeSource.Monotonic.ValueTimeMark,
)

class CachePolicy private constructor(private val lifetime: Duration) {

    fun isExpired(entry: CachedEntry<*>): Boolean = entry.createdAt.elapsedNow() > lifetime

    companion object {

        fun create(lifetime: Duration): CachePolicy = CachePolicy(lifetime)

        fun infinite(): CachePolicy = CachePolicy(Duration.INFINITE)

        internal fun <T> createEntry(value: T): CachedEntry<T> =
            CachedEntry(value, TimeSource.Monotonic.markNow())
    }
}
