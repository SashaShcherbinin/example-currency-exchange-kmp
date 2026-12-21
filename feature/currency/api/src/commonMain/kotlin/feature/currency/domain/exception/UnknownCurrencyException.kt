package feature.currency.domain.exception

class UnknownCurrencyException(currency: String) : Exception("Rate for $currency is not available")
