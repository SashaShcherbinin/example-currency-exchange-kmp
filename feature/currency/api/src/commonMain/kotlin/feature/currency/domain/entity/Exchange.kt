package feature.currency.domain.entity

/** @param amount amount to sell, in minor units */
data class ExchangeRequest(
    val fromCurrency: String,
    val toCurrency: String,
    val amount: Long,
)

/** All amounts are in minor units. [commission] is charged in [fromCurrency]. */
data class ExchangeResult(
    val fromCurrency: String,
    val toCurrency: String,
    val fromAmount: Long,
    val toAmount: Long,
    val commission: Long,
)
