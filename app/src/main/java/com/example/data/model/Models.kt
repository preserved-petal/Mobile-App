package com.example.data.model

import androidx.annotation.DrawableRes

enum class ProductCategory(val displayName: String) {
    ALL("All Creations"),
    BOUQUET_BLOCKS("Bouquet Blocks"),
    BOTANICAL_JEWELRY("Botanical Jewelry"),
    PRESSED_FRAMES("Pressed Frames"),
    HOME_DECOR("Home & Coasters")
}

data class Product(
    val id: String,
    val title: String,
    val category: ProductCategory,
    val price: Double,
    val rating: Double,
    val reviewsCount: Int,
    val shortDescription: String,
    val fullDescription: String,
    val dimensions: String,
    val flowersIncluded: List<String>,
    val turnaroundTime: String,
    @DrawableRes val imageRes: Int,
    val isBestseller: Boolean = false,
    val isCustomizable: Boolean = true
)

data class FlowerCareItem(
    val id: String,
    val name: String,
    val botanicalName: String,
    val preservationSuitability: String, // "Excellent", "Good", "Moderate"
    val colorShiftNotes: String,
    val dryingMethod: String,
    val tips: String,
    val tags: List<String>
)

data class CustomCommissionConfig(
    val occasion: String = "Wedding Bouquet",
    val flowerStatus: String = "Fresh Bouquet (We ship box)",
    val shape: String = "Grand Arch Block (8x10\")",
    val shapePrice: Double = 220.0,
    val inclusion: String = "24k Gold Leaf Flecks",
    val inclusionPrice: Double = 25.0,
    val engravingText: String = "A & E • Oct 14, 2024",
    val fontStyle: String = "Calligraphy Script",
    val notes: String = "Include white garden roses and eucalyptus prominently",
    val customerName: String = "Emma Watson",
    val customerEmail: String = "emma.preserved@example.com"
)

data class BouquetPhoto(
    val id: String = System.currentTimeMillis().toString(),
    val uriString: String,
    val caption: String = "Full Bouquet View",
    val isCameraCapture: Boolean = true,
    val capturedAt: Long = System.currentTimeMillis()
)

data class CommissionRequestFormState(
    val occasion: String = "Wedding Bouquet",
    val eventDate: String = "Upcoming (Next 30 Days)",
    val flowerStatus: String = "Fresh Bouquet (Cold Kit Needed)",
    val selectedFlowerTypes: List<String> = listOf("Garden Roses", "Peonies", "Eucalyptus"),
    val customFlowerNames: String = "",
    val preservationNeedsDescription: String = "",
    val selectedKeepsakeItems: List<String> = listOf("Grand Arch Resin Block (8x10\")"),
    val inclusion: String = "24k Gold Leaf Flecks",
    val engravingText: String = "",
    val fontStyle: String = "Calligraphy Script",
    val encaseSentiments: List<String> = listOf("Bouquet Ribbon Wrap"),
    val clientName: String = "",
    val clientEmail: String = "",
    val clientPhone: String = "",
    val shippingCityState: String = "",
    val urgencyLevel: String = "Standard Artisan (6-8 Weeks)",
    val uploadedPhotos: List<BouquetPhoto> = emptyList(),
    val isSubmitting: Boolean = false
)

