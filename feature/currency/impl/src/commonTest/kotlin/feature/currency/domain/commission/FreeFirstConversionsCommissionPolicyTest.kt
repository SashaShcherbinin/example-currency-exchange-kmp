package feature.currency.domain.commission

import kotlin.test.Test
import kotlin.test.assertEquals

class FreeFirstConversionsCommissionPolicyTest {

    private val policy = FreeFirstConversionsCommissionPolicy()

    @Test
    fun firstFiveConversionsAreFree() {
        (1..5).forEach { number ->
            assertEquals(0, policy.calculate(100_00, "EUR", conversionNumber = number))
        }
    }

    @Test
    fun sixthConversionCostsZeroPointSevenPercent() {
        assertEquals(70, policy.calculate(100_00, "EUR", conversionNumber = 6))
    }

    @Test
    fun feeIsRoundedHalfUpToACent() {
        // 0.7% of 0.50 = 0.0035 -> 0.00, of 1.00 = 0.007 -> 0.01
        assertEquals(0, policy.calculate(50, "EUR", conversionNumber = 6))
        assertEquals(1, policy.calculate(1_00, "EUR", conversionNumber = 6))
    }
}
