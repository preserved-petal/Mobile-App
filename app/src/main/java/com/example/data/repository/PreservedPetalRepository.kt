package com.example.data.repository

import com.example.R
import com.example.data.local.AppDao
import com.example.data.local.CartItemEntity
import com.example.data.local.CommissionOrderEntity
import com.example.data.local.FavoriteEntity
import com.example.data.model.CustomCommissionConfig
import com.example.data.model.FlowerCareItem
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import kotlinx.coroutines.flow.Flow

class PreservedPetalRepository(private val appDao: AppDao) {

    val cartItems: Flow<List<CartItemEntity>> = appDao.getAllCartItems()
    val commissions: Flow<List<CommissionOrderEntity>> = appDao.getAllCommissions()
    val favoriteIds: Flow<List<String>> = appDao.getAllFavoriteIds()

    suspend fun addToCart(product: Product, quantity: Int = 1, notes: String = "") {
        appDao.insertCartItem(
            CartItemEntity(
                productId = product.id,
                title = product.title,
                subtitle = product.category.displayName,
                unitPrice = product.price,
                quantity = quantity,
                imageRes = product.imageRes,
                customNotes = notes,
                isCommission = false
            )
        )
    }

    suspend fun addCommissionToCart(config: CustomCommissionConfig, totalPrice: Double) {
        appDao.insertCartItem(
            CartItemEntity(
                productId = "custom_${System.currentTimeMillis()}",
                title = "Custom: ${config.shape}",
                subtitle = "${config.occasion} • ${config.inclusion}",
                unitPrice = totalPrice,
                quantity = 1,
                imageRes = R.drawable.img_hero_bouquet,
                customNotes = "Engraving: \"${config.engravingText}\" (${config.fontStyle})\nNotes: ${config.notes}",
                isCommission = true
            )
        )
    }

    suspend fun updateCartItemQuantity(id: Long, newQuantity: Int) {
        if (newQuantity <= 0) {
            appDao.deleteCartItemById(id)
        }
    }

    suspend fun removeCartItem(id: Long) {
        appDao.deleteCartItemById(id)
    }

    suspend fun clearCart() {
        appDao.clearCart()
    }

    suspend fun createCommissionOrder(config: CustomCommissionConfig, totalPrice: Double): Long {
        val randomNum = (1000..9999).random()
        val orderNum = "PP-$randomNum"
        val tracking = "USPS-FLOR-${(100000..999999).random()}"
        return appDao.insertCommission(
            CommissionOrderEntity(
                orderNumber = orderNum,
                occasion = config.occasion,
                flowerStatus = config.flowerStatus,
                shape = config.shape,
                inclusion = config.inclusion,
                engravingText = config.engravingText,
                fontStyle = config.fontStyle,
                customerName = config.customerName,
                customerEmail = config.customerEmail,
                specialNotes = config.notes,
                totalPrice = totalPrice,
                statusStep = 3,
                statusDescription = "Silica Gel Dehydration phase (Day 4 of 14). Petals retaining vivid pigmentation.",
                trackingNumber = tracking
            )
        )
    }

    suspend fun submitFullCommissionRequest(form: com.example.data.model.CommissionRequestFormState, calculatedPrice: Double): Long {
        val randomNum = (1000..9999).random()
        val orderNum = "REQ-$randomNum"
        val tracking = "FLOR-KIT-${(100000..999999).random()}"
        val photoListString = form.uploadedPhotos.joinToString(separator = "|") { it.uriString }
        val keepsakesString = form.selectedKeepsakeItems.joinToString(", ")
        val flowerListString = (form.selectedFlowerTypes + if (form.customFlowerNames.isNotBlank()) listOf(form.customFlowerNames) else emptyList()).joinToString(", ")
        val sentimentsString = if (form.encaseSentiments.isNotEmpty()) "Sentiments: ${form.encaseSentiments.joinToString(", ")}" else ""
        val fullSpecialNotes = buildString {
            if (form.eventDate.isNotBlank()) append("Event Date: ${form.eventDate}\n")
            if (form.shippingCityState.isNotBlank()) append("Destination: ${form.shippingCityState}\n")
            if (sentimentsString.isNotBlank()) append("$sentimentsString\n")
            if (form.preservationNeedsDescription.isNotBlank()) append("Client Notes: ${form.preservationNeedsDescription}")
        }

        return appDao.insertCommission(
            CommissionOrderEntity(
                orderNumber = orderNum,
                occasion = form.occasion,
                flowerStatus = form.flowerStatus,
                shape = keepsakesString.ifBlank { "Custom Bouquet Preservation Suite" },
                inclusion = form.inclusion,
                engravingText = form.engravingText,
                fontStyle = form.fontStyle,
                customerName = form.clientName.ifBlank { "Preserved Petal Client" },
                customerEmail = form.clientEmail.ifBlank { "client@example.com" },
                customerPhone = form.clientPhone,
                specialNotes = fullSpecialNotes,
                preservationNeeds = form.preservationNeedsDescription,
                flowerTypes = flowerListString,
                photoUris = photoListString,
                totalPrice = calculatedPrice,
                urgencyLevel = form.urgencyLevel,
                statusStep = 1,
                statusDescription = "Commission Request Received with ${form.uploadedPhotos.size} uploaded photo(s). Floral preservationist reviewing flower condition and sending cold shipping kit.",
                trackingNumber = tracking
            )
        )
    }

    suspend fun toggleFavorite(productId: String, isFav: Boolean) {
        if (isFav) {
            appDao.deleteFavorite(productId)
        } else {
            appDao.insertFavorite(FavoriteEntity(productId = productId))
        }
    }

    suspend fun seedInitialDataIfEmpty() {
        // We can pre-seed a sample ongoing commission so the user sees real live tracking right away
    }

    fun getCatalogProducts(): List<Product> = listOf(
        Product(
            id = "prod_arch_01",
            title = "Grand Bridal Arch Resin Block",
            category = ProductCategory.BOUQUET_BLOCKS,
            price = 240.0,
            rating = 4.95,
            reviewsCount = 128,
            shortDescription = "3D cast crystal resin arch featuring your full wedding bouquet blooms and foliage.",
            fullDescription = "Our signature statement piece. Hand-poured in 4 crystal clear optical grade resin layers over 3 weeks. Retains the original three-dimensional form of your roses, peonies, ranunculus, and eucalyptus with high UV inhibitors preventing yellowing.",
            dimensions = "8.5\" W x 10\" H x 3\" D",
            flowersIncluded = listOf("English Roses", "Peonies", "Silver Dollar Eucalyptus", "Baby's Breath"),
            turnaroundTime = "6-8 Weeks",
            imageRes = R.drawable.img_hero_bouquet,
            isBestseller = true
        ),
        Product(
            id = "prod_shadowbox_01",
            title = "Heirloom Walnut Shadowbox Frame",
            category = ProductCategory.PRESSED_FRAMES,
            price = 295.0,
            rating = 4.98,
            reviewsCount = 94,
            shortDescription = "Deep solid walnut shadowbox encasing 3D preserved blooms with hand-lettered vows plaque.",
            fullDescription = "Handcrafted from solid American Walnut with museum-grade UV conservation glass. Your bouquet is freeze-dried and arranged with architectural depth, floating gracefully beside an etched brass or calligraphy vow plaque.",
            dimensions = "12\" x 16\" x 3.5\" Deep",
            flowersIncluded = listOf("White Garden Roses", "Dusty Miller", "Delphinium", "Ruscus"),
            turnaroundTime = "5-7 Weeks",
            imageRes = R.drawable.img_shadowbox_art,
            isBestseller = true
        ),
        Product(
            id = "prod_coasters_01",
            title = "Hexagon Wildflower Resin Coasters (Set of 4)",
            category = ProductCategory.HOME_DECOR,
            price = 68.0,
            rating = 4.92,
            reviewsCount = 210,
            shortDescription = "Set of 4 hexagonal coasters embedded with real pressed petals and 24k gold leaf foil.",
            fullDescription = "Cast with heat-resistant, scratch-resistant eco-resin. Each coaster highlights delicate real flower petals, fern sprigs, and shimmering gold leaf edges. Cork backing protects wooden tabletops.",
            dimensions = "4.2\" diameter each",
            flowersIncluded = listOf("Pressed Chamomile", "Hydrangea Petals", "Forget-me-nots", "Gold Foil"),
            turnaroundTime = "Ready to ship / 2 weeks custom",
            imageRes = R.drawable.img_botanical_coasters,
            isBestseller = true
        ),
        Product(
            id = "prod_jewelry_01",
            title = "Rose Petal 18k Gold Bezel Locket & Earrings",
            category = ProductCategory.BOTANICAL_JEWELRY,
            price = 85.0,
            rating = 4.89,
            reviewsCount = 76,
            shortDescription = "Real preserved red rose petal encased in hypoallergenic 18k gold vermeil jewelry duo.",
            fullDescription = "A wearable memory piece. We preserve micro petals from your special flower and seal them inside crystal clear waterproof jewelry-grade resin bezels on an 18-inch 18k gold dipped chain.",
            dimensions = "Pendant 18mm, Chain 18\", Earrings 12mm",
            flowersIncluded = listOf("Preserved Red Rose Petals", "Baby's Breath buds"),
            turnaroundTime = "1-2 Weeks",
            imageRes = R.drawable.img_resin_jewelry,
            isBestseller = false
        ),
        Product(
            id = "prod_dome_01",
            title = "Glowing Enchanted Botanical Dome",
            category = ProductCategory.HOME_DECOR,
            price = 115.0,
            rating = 4.91,
            reviewsCount = 53,
            shortDescription = "Glass cloche dome with preserved eternal rose, moss, and warm micro fairy lights.",
            fullDescription = "Inspired by vintage Parisian bell jars. Houses a preserved eternal rose that stays soft for 3-5 years, nestled on preserved forest moss and accented with warm LED fairy lights on a solid beechwood base.",
            dimensions = "5.5\" D x 8.5\" H",
            flowersIncluded = listOf("Eternal Rose", "Reindeer Moss", "Dried Lavender", "Statice"),
            turnaroundTime = "3-5 Business Days",
            imageRes = R.drawable.img_app_icon,
            isBestseller = false
        ),
        Product(
            id = "prod_ringholder_01",
            title = "Floral Ring Holder Ring Cone & Dish Duo",
            category = ProductCategory.BOTANICAL_JEWELRY,
            price = 54.0,
            rating = 4.88,
            reviewsCount = 142,
            shortDescription = "Faceted crystal resin ring cone with matching botanical trinket dish for wedding bands.",
            fullDescription = "A favorite companion piece for brides. Perfect bedside or sinkside organizer preserving individual petals from the bridal party bouquets with subtle pearl shimmer.",
            dimensions = "Cone 3\" H, Dish 3.8\" W",
            flowersIncluded = listOf("Orchid Petals", "Hydrangeas", "Foil flakes"),
            turnaroundTime = "2 Weeks",
            imageRes = R.drawable.img_botanical_coasters,
            isBestseller = false
        )
    )

    fun getFlowerCareItems(): List<FlowerCareItem> = listOf(
        FlowerCareItem(
            id = "flower_rose",
            name = "Garden & English Roses",
            botanicalName = "Rosa gallica / David Austin",
            preservationSuitability = "Excellent (★ 5/5)",
            colorShiftNotes = "Red roses darken to deep romantic burgundy/wine; white roses may take on antique ivory or cream tone; pinks preserve very vibrantly.",
            dryingMethod = "Silica Gel Dehydration (12-14 Days) or 3D Freeze Dry",
            tips = "Keep stems in water until shipping day. Avoid spraying petals with water directly. Thick petaled roses hold structure flawlessly in 3D resin blocks.",
            tags = listOf("Bridal Bouquet", "3D Block", "Resin Jewelry", "Classic")
        ),
        FlowerCareItem(
            id = "flower_peony",
            name = "Peonies",
            botanicalName = "Paeonia lactiflora",
            preservationSuitability = "Excellent (★ 5/5)",
            colorShiftNotes = "Coral peonies undergo fascinating natural shifts to warm blush peach; white and magenta peonies preserve with dramatic petal volume.",
            dryingMethod = "Specialized Silica Chamber with Petal Padding",
            tips = "Peonies need to be preserved right at peak bloom before petals begin dropping. We reinforce delicate center stamens during resin casting.",
            tags = listOf("Statement Bloom", "Spring Wedding", "Arch Block")
        ),
        FlowerCareItem(
            id = "flower_hydrangea",
            name = "Hydrangeas",
            botanicalName = "Hydrangea macrophylla",
            preservationSuitability = "High (★ 4.8/5)",
            colorShiftNotes = "Blues and purples remain dazzling; whites dry to soft vintage parchment; greens stay crisp.",
            dryingMethod = "Fast-drying silica or flat pressing for glass frames",
            tips = "Separating into individual florets yields breathtaking floating galaxy effects in resin trays, coasters, and earrings.",
            tags = listOf("Coasters", "Pressed Glass", "Jewelry")
        ),
        FlowerCareItem(
            id = "flower_eucalyptus",
            name = "Silver Dollar Eucalyptus & Ruscus",
            botanicalName = "Eucalyptus cinerea",
            preservationSuitability = "Flawless (★ 5/5)",
            colorShiftNotes = "Maintains beautiful silvery sage green foliage color with zero fading.",
            dryingMethod = "Glycerin infused or silica dehydrated",
            tips = "Adds indispensable natural architecture, contrast, and organic movement to preserved resin blocks and shadow boxes.",
            tags = listOf("Greenery", "Architectural", "Long-lasting")
        ),
        FlowerCareItem(
            id = "flower_babys_breath",
            name = "Baby's Breath",
            botanicalName = "Gypsophila paniculata",
            preservationSuitability = "Flawless (★ 5/5)",
            colorShiftNotes = "Dries snow white with delicate star-like cluster textures.",
            dryingMethod = "Air drying or silica gel",
            tips = "Creates heavenly ethereal snow / starry sky depth around larger focal blooms in multi-layer resin castings.",
            tags = listOf("Filler", "Ethereal", "Earrings", "All Shapes")
        ),
        FlowerCareItem(
            id = "flower_ranunculus",
            name = "Ranunculus & Anemones",
            botanicalName = "Ranunculus asiaticus",
            preservationSuitability = "High (★ 4.7/5)",
            colorShiftNotes = "Dark centers of anemones create striking contrast; layered spiral petals of ranunculus maintain mesmerizing geometry.",
            dryingMethod = "Deep micro-silica immersion",
            tips = "Handle gently prior to preservation. Their hollow stems require careful support during resin positioning.",
            tags = listOf("Bridal Favorite", "Romantic", "Shadowbox")
        ),
        FlowerCareItem(
            id = "flower_sunflower",
            name = "Sunflowers & Daisies",
            botanicalName = "Helianthus annuus",
            preservationSuitability = "Good (★ 4.5/5)",
            colorShiftNotes = "Golden yellow petals retain vivid cheerfulness; dark seed centers preserve richly.",
            dryingMethod = "Silica support or weighted flower press",
            tips = "Large sunflower heads look spectacular in grand 10\" square resin blocks or framed pressed glass.",
            tags = listOf("Rustic", "Summer", "Bright")
        ),
        FlowerCareItem(
            id = "flower_lily",
            name = "Calla Lilies & Asiatic Lilies",
            botanicalName = "Zantedeschia / Lilium",
            preservationSuitability = "Moderate (★ 4.0/5)",
            colorShiftNotes = "High moisture content petals become translucent if not treated; our specialized dehydration prevents petal bruising.",
            dryingMethod = "Slow temperature-controlled dehydration",
            tips = "Pollen stamens should be gently removed before shipping to prevent yellow staining on white petals.",
            tags = listOf("Modern", "Elegant", "Special Care")
        )
    )
}
