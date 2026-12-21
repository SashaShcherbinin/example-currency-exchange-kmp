package feature.account.domain.entity

/** All amounts are in minor units. [commission] is charged in [fromCurrency]. */
data class Transfer(
    val fromCurrency: String,
    val fromAmount: Long,
    val toCurrency: String,
    val toAmount: Long,
    val commission: Long,
)
