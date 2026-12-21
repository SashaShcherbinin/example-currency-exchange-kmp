package feature.account.domain.entity

/** @param amount balance in minor units (cents) */
data class Account(
    val currency: String,
    val amount: Long,
)
