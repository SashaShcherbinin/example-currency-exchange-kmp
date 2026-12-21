package feature.home.domain.entity

data class ExchangeRates(
    val base: String,
    val date: String,
    val rates: List<Rate>,
)

data class Rate(
    val currency: String,
    val value: Double,
)
