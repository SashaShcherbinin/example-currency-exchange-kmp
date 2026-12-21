package feature.currency.domain.commission

/** The first [freeConversions] conversions are free, then [feePerMille] / 1000 of the sold amount is charged. */
internal class FreeFirstConversionsCommissionPolicy(
    private val freeConversions: Int = 5,
    private val feePerMille: Long = 7,
) : CommissionPolicy {

    override fun calculate(amount: Long, currency: String, conversionNumber: Int): Long =
        if (conversionNumber <= freeConversions) {
            0
        } else {
            // Rounded half up to a whole cent.
            (amount * feePerMille + 500) / 1000
        }
}
