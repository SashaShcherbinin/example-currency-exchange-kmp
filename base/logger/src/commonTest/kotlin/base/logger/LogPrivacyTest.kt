package base.logger

import kotlin.test.Test
import kotlin.test.assertEquals

class LogPrivacyTest {

    @Test
    fun maskEmailKeepsTheFirstLetterAndTheDomain() {
        assertEquals("o***@gmail.com", maskEmail("oleg@gmail.com"))
    }

    @Test
    fun maskEmailHidesAValueWithoutAName() {
        assertEquals("***", maskEmail("@gmail.com"))
        assertEquals("***", maskEmail("not-an-email"))
    }

    @Test
    fun maskEmailShowsNoneForAnEmptyValue() {
        assertEquals("none", maskEmail(null))
        assertEquals("none", maskEmail(" "))
    }

    @Test
    fun maskSecretKeepsOnlyTheLastFourCharacters() {
        assertEquals("***7890", maskSecret("1234567890"))
    }

    @Test
    fun maskSecretHidesAShortValueCompletely() {
        assertEquals("***", maskSecret("12345678"))
        assertEquals("none", maskSecret(null))
    }
}
