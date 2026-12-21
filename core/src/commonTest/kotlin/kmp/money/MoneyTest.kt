package kmp.money

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MoneyTest {

    @Test
    fun formatsMinorUnitsWithGroupingAndTwoDecimals() {
        assertEquals("0.00", 0L.formatMoney())
        assertEquals("0.07", 7L.formatMoney())
        assertEquals("1,234.56", 123456L.formatMoney())
        assertEquals("1,000,000.00 EUR", 100000000L.formatMoney("EUR"))
        assertEquals("-0.70", (-70L).formatMoney())
    }

    @Test
    fun parsesUserInput() {
        assertEquals(0L, "".parseMoneyOrNull())
        assertEquals(0L, ".".parseMoneyOrNull())
        assertEquals(10000L, "100".parseMoneyOrNull())
        assertEquals(10030L, "100.3".parseMoneyOrNull())
        assertEquals(10030L, "100,30".parseMoneyOrNull())
        assertEquals(50L, ".5".parseMoneyOrNull())
    }

    @Test
    fun rejectsInvalidInput() {
        assertNull("1.234".parseMoneyOrNull())
        assertNull("abc".parseMoneyOrNull())
        assertNull("-5".parseMoneyOrNull())
        assertNull("1.2.3".parseMoneyOrNull())
    }
}
