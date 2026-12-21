package base.network.error

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kmp.exception.ConnectionException
import kmp.exception.ServerApiException
import kmp.exception.ServerException
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class NetworkErrorsTest {

    private fun client(engine: MockEngine) = HttpClient(engine) { installNetworkErrors() }

    @Test
    fun clientErrorBecomesServerApiException() = runTest {
        val client = client(MockEngine { respond("missing", HttpStatusCode.NotFound) })

        val error = assertFailsWith<ServerApiException> { client.get("https://example.com/rates") }

        assertEquals(404, error.code)
        assertEquals("Not Found", error.userMessage)
    }

    @Test
    fun serverErrorBecomesServerException() = runTest {
        val client = client(MockEngine { respond("down", HttpStatusCode.InternalServerError) })

        assertFailsWith<ServerException> { client.get("https://example.com/rates") }
    }

    @Test
    fun unreachableServerBecomesConnectionException() = runTest {
        val client = client(MockEngine { throw IOException("Unable to resolve host") })

        assertFailsWith<ConnectionException> { client.get("https://example.com/rates") }
    }

    @Test
    fun successfulResponseIsReturned() = runTest {
        val client = client(MockEngine { respond("ok", HttpStatusCode.OK) })

        assertEquals("ok", client.get("https://example.com/rates").bodyAsText())
    }
}
