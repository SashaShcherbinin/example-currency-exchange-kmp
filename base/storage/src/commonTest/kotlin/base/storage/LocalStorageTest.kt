package base.storage

import base.storage.cache.CachePolicy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.seconds

class LocalStorageTest {

    private class TestException : Exception("404 Not Found")

    @Test
    fun emitsTheFailureWhenTheFirstLoadFails() = runTest {
        val storage = LocalStorage<Unit, String>(
            maxElements = 1,
            cachePolicy = CachePolicy.create(10.seconds),
            network = { throw TestException() },
        )

        val result = storage.get(Unit).first()

        assertIs<TestException>(result.exceptionOrNull())
    }

    @Test
    fun emitsTheValueWhenTheFirstLoadSucceeds() = runTest {
        val storage = LocalStorage<Unit, String>(
            maxElements = 1,
            cachePolicy = CachePolicy.create(10.seconds),
            network = { "rates" },
        )

        val result = storage.get(Unit).first()

        assertEquals("rates", result.getOrNull())
    }

    @Test
    fun emitsTheNewValueAfterRefresh() = runTest {
        var version = 0
        val storage = LocalStorage<Unit, Int>(
            maxElements = 1,
            cachePolicy = CachePolicy.create(10.seconds),
            network = { ++version },
        )
        val values = mutableListOf<Int>()

        val job = launch { storage.get(Unit).take(2).toList().mapTo(values) { it.getOrThrow() } }
        testScheduler.advanceUntilIdle()
        storage.refresh(Unit)
        job.join()

        assertEquals(listOf(1, 2), values)
    }

    @Test
    fun keepsTheCachedValueWhenARefreshFails() = runTest {
        var fail = false
        val ignored = mutableListOf<Throwable>()
        val storage = LocalStorage<Unit, String>(
            maxElements = 1,
            cachePolicy = CachePolicy.create(0.seconds),
            network = { if (fail) throw TestException() else "rates" },
            onIgnoredError = { ignored += it },
        )
        storage.get(Unit).first()
        fail = true

        val result = storage.get(Unit).first()

        assertEquals("rates", result.getOrNull())
    }
}
