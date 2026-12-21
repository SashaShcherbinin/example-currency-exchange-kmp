package base.logger

private const val MASK = "***"
private const val NONE = "none"
private const val VISIBLE_SUFFIX_LENGTH = 4

fun maskEmail(email: String?): String {
    val at = email?.lastIndexOf('@') ?: -1
    return when {
        email.isNullOrBlank() -> NONE
        at <= 0 -> MASK
        else -> email.first() + MASK + email.substring(at)
    }
}

fun maskSecret(secret: String?): String = when {
    secret.isNullOrBlank() -> NONE
    secret.length <= VISIBLE_SUFFIX_LENGTH * 2 -> MASK
    else -> MASK + secret.takeLast(VISIBLE_SUFFIX_LENGTH)
}
