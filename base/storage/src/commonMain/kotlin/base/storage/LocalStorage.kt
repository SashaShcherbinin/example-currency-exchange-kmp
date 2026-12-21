@file:OptIn(ExperimentalCoroutinesApi::class)

package base.storage

import base.storage.cache.CachePolicy
import base.storage.cache.CachedEntry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.cancellation.CancellationException

/**
 * Caches values loaded from the network in memory and, optionally, in a permanent storage.
 * @param maxElements when the cache grows past it, the oldest entry is dropped
 * @param network loads the value for a key
 * @param permanentStorage optional database to read, write and remove values
 * @param onIgnoredError receives refresh failures that are hidden because a cached value exists
 */
class LocalStorage<K : Any, E>(
    private val maxElements: Int,
    private val cachePolicy: CachePolicy,
    private val network: suspend (K) -> E,
    private val permanentStorage: PermanentStorage<K, E>? = null,
    private val onIgnoredError: (Throwable) -> Unit = {},
) {

    private val updateChannel = Channel<Unit>(Channel.CONFLATED)
    private val cache: MutableMap<K, CachedEntry<E>> = mutableMapOf()
    private val mutex = Mutex()

    fun get(key: K): Flow<Result<E>> {
        val flow: Flow<Result<E>> = flow {
            val cachedEntry = mutex.withLock { cache[key] }
            if (cachedEntry != null) {
                emit(Result.success(cachedEntry.entry))
                if (cachePolicy.isExpired(cachedEntry)) {
                    ignoreError { fetchData(key) }
                }
            } else {
                val permanentEntry = permanentStorage?.read(key)
                if (permanentEntry != null) {
                    mutex.withLock { addNewValue(key, permanentEntry) }
                    emit(Result.success(permanentEntry))
                    ignoreError { fetchData(key) }
                } else {
                    // Nothing cached yet: a failed first load must reach the caller, or it waits forever.
                    try {
                        fetchData(key)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        emit(Result.failure(e))
                    }
                }
            }
        }
        return merge(flowOf(Unit), updateChannel.receiveAsFlow())
            .flatMapLatest { flow }
    }

    suspend fun update(key: K, onUpdate: (E) -> E) {
        val oldEntry = mutex.withLock { cache[key]?.entry } ?: permanentStorage?.read(key) ?: return
        val newEntry = onUpdate(oldEntry)
        permanentStorage?.insertOrUpdate(key, newEntry)
        mutex.withLock { addNewValue(key, newEntry) }
        updateChannel.trySend(Unit)
    }

    suspend fun refresh(key: K) {
        fetchData(key)
    }

    suspend fun clean(key: K) {
        mutex.withLock { cache.remove(key) }
        permanentStorage?.remove(key)
        updateChannel.trySend(Unit)
    }

    suspend fun clean() {
        mutex.withLock { cache.keys.toList() }.forEach { clean(it) }
    }

    private fun addNewValue(key: K, value: E) {
        cache[key] = CachePolicy.createEntry(value)
        while (cache.size > maxElements) {
            val oldestKey = cache.minBy { it.value.createdAt }.key
            cache.remove(oldestKey)
        }
    }

    private suspend fun ignoreError(function: suspend () -> Unit) {
        try {
            function()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onIgnoredError(e)
        }
    }

    private suspend fun fetchData(key: K) {
        val value = network(key)
        mutex.withLock { addNewValue(key, value) }
        permanentStorage?.insertOrUpdate(key, value)
        updateChannel.trySend(Unit)
    }

    interface PermanentStorage<K, E> {
        suspend fun read(key: K): E?
        suspend fun remove(key: K)
        suspend fun insertOrUpdate(key: K, entity: E)
    }
}
