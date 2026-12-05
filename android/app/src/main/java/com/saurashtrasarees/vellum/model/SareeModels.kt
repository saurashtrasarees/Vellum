package com.saurashtrasarees.vellum.model

import com.google.gson.annotations.SerializedName

data class SareeCatalog(
    val id: String = "",
    val code: String = "",
    val name: String = "",
    val category: String = "",
    val fabric: String = "",
    val work: String = "",
    val border: String = "",
    val pallu: String = "",
    val blouse: String = "",
    val length: String = "",
    val sareeLengthTotal: String = "",
    val weightApprox: String = "",
    val origin: String = "",
    val washCare: String = "",
    val idealOccasion: String = "",
    val jewelryTip: String = "",
    val editorialStory: String = "",
    val retailRate: Int = 999,
    val wholesaleRate: Int = 869,
    val resellerRate: Int = 799,
    val status: String = "Ready to dispatch",
    val shootType: String = "model",
    val has2mb: Boolean = false,
    val has000Cover: Boolean = false,
    val zeroCoverUrl: String? = null,
    val heroImageUrl: String = "",
    val driveFolderId: String = "",
    val driveFolderUrl: String = "",
    val skuCount: Int = 0,
    val hasVideo: Boolean = false,
    val videoUrl: String? = null,
    val designs: List<SareeDesign> = emptyList()
) {
    val viewTypeLabel: String
        get() = if (shootType.equals("model", ignoreCase = true) || has2mb) "Drape" else "Weave"

    val coverUrl: String
        get() = (if (has000Cover && !zeroCoverUrl.isNullOrBlank()) zeroCoverUrl else heroImageUrl)
            .ifBlank { designs.firstOrNull()?.heroImageUrl.orEmpty() }

    val colorways: List<SareeDesign>
        get() = designs.filter { !it.code.startsWith("000") }
}

data class SareeDesign(
    val code: String = "101",
    val series: Int = 1,
    val color: String = "Ruby Red",
    val colorHex: String = "#C41E3A",
    val heroImageUrl: String = "",
    val imageUrls: List<String> = emptyList(),
    val images: List<String> = emptyList(),
    val video: String? = null,
    val totalImages: Int = 1
) {
    val galleryUrls: List<String>
        get() = when {
            imageUrls.isNotEmpty() -> imageUrls
            images.isNotEmpty() -> images
            heroImageUrl.isNotBlank() -> listOf(heroImageUrl)
            else -> emptyList()
        }
}

data class CartItem(
    val catalogId: String,
    val catalogCode: String,
    val catalogName: String,
    val designCode: String,
    val sku: String,
    val color: String,
    val colorHex: String,
    val rate: Int,
    val imageUrl: String,
    val category: String,
    val qty: Int = 1
)

data class CustomerProfile(
    val name: String = "",
    val phone: String = "",
    val city: String = "",
    val firm: String = "",
    val address: String = ""
)

data class OrderRecord(
    val id: String,
    val date: String,
    val channel: String,
    val totalQty: Int,
    val totalAmount: Int,
    val itemsSummary: String,
    val status: String = "Sent"
)
