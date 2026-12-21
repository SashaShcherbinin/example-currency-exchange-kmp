package feature.currency.domain.commission

/**
 * Decides the fee for a conversion. Implement it to add new rules,
 * for example "every tenth conversion is free" or "up to 200 EUR is free".
 */
fun interface CommissionPolicy {
    /**
     * @param amount amount being sold, in minor units
     * @param currency currency being sold; the fee is charged in it
     * @param conversionNumber 1 for the user's first conversion, 2 for the second, and so on
     * @return fee in minor units of [currency]
     */
    fun calculate(amount: Long, currency: String, conversionNumber: Int): Long
}
