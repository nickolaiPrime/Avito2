package com.example.avito2.domain.model
private val PHONE_REGEX = Regex("""^\+?\d{7,15}$""")

data class Ad(
    val id: Long,
    val title: String,
    val description: String,
    val price: Long,
    val category: String,
    val imageUrls: List<String>,
    val location: String,
    val createdAt: String,
    val sellerPhone: String? = null
)

fun String?.validSellerPhoneOrNull() : String?{
    val trimmed = this?.trim() ?: return null
    return trimmed.takeIf { it.matches(PHONE_REGEX) }
}