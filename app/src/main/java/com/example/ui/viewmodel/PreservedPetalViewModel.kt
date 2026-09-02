package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CartItemEntity
import com.example.data.local.CommissionOrderEntity
import com.example.data.model.CustomCommissionConfig
import com.example.data.model.FlowerCareItem
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.repository.PreservedPetalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    SHOP,
    CUSTOM_STUDIO,
    AI_CONCIERGE,
    FLOWER_GUIDE,
    ORDERS_TRACKER
}

enum class StudioMode {
    COMMISSION_FORM,
    INTERACTIVE_3D_STUDIO
}

data class PetalSandboxElement(
    val id: String,
    val name: String,
    val colorHex: Long,
    val x: Float, // 0..1 relative position
    val y: Float,
    val rotation: Float,
    val scale: Float
)

class PreservedPetalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PreservedPetalRepository
    val catalogProducts: List<Product>
    val flowerCareList: List<FlowerCareItem>

    init {
        val db = AppDatabase.getInstance(application)
        repository = PreservedPetalRepository(db.appDao())
        catalogProducts = repository.getCatalogProducts()
        flowerCareList = repository.getFlowerCareItems()
    }

    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _selectedShopCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedShopCategory: StateFlow<ProductCategory> = _selectedShopCategory.asStateFlow()

    private val _shopSearchQuery = MutableStateFlow("")
    val shopSearchQuery: StateFlow<String> = _shopSearchQuery.asStateFlow()

    private val _flowerSearchQuery = MutableStateFlow("")
    val flowerSearchQuery: StateFlow<String> = _flowerSearchQuery.asStateFlow()

    private val _selectedProductDetail = MutableStateFlow<Product?>(null)
    val selectedProductDetail: StateFlow<Product?> = _selectedProductDetail.asStateFlow()

    private val _isCartSheetOpen = MutableStateFlow(false)
    val isCartSheetOpen: StateFlow<Boolean> = _isCartSheetOpen.asStateFlow()

    private val _isWishlistSheetOpen = MutableStateFlow(false)
    val isWishlistSheetOpen: StateFlow<Boolean> = _isWishlistSheetOpen.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<String?>(null)
    val appliedCoupon: StateFlow<String?> = _appliedCoupon.asStateFlow()

    // Custom Commission Builder State
    private val _commissionConfig = MutableStateFlow(CustomCommissionConfig())
    val commissionConfig: StateFlow<CustomCommissionConfig> = _commissionConfig.asStateFlow()

    // Studio Screen Active Mode (Form vs 3D Interactive Builder)
    private val _studioMode = MutableStateFlow(StudioMode.COMMISSION_FORM)
    val studioMode: StateFlow<StudioMode> = _studioMode.asStateFlow()

    // Commission Request Form State
    private val _requestFormState = MutableStateFlow(com.example.data.model.CommissionRequestFormState())
    val requestFormState: StateFlow<com.example.data.model.CommissionRequestFormState> = _requestFormState.asStateFlow()

    // Petal Sandbox Visualizer Elements
    private val _sandboxElements = MutableStateFlow(
        listOf(
            PetalSandboxElement("1", "Blush Garden Rose", 0xFFE89A98, 0.45f, 0.40f, 15f, 1.3f),
            PetalSandboxElement("2", "White Peony", 0xFFFDFBF7, 0.35f, 0.60f, -20f, 1.1f),
            PetalSandboxElement("3", "Eucalyptus Sprig", 0xFF6B8E7B, 0.65f, 0.35f, 45f, 0.9f),
            PetalSandboxElement("4", "Baby's Breath", 0xFFFFF9E6, 0.25f, 0.30f, 0f, 0.8f),
            PetalSandboxElement("5", "24k Gold Leaf Accent", 0xFFE5B958, 0.70f, 0.65f, 30f, 0.7f)
        )
    )
    val sandboxElements: StateFlow<List<PetalSandboxElement>> = _sandboxElements.asStateFlow()

    // Gemini Chatbot State & Engine
    private val geminiChatRepository = com.example.data.gemini.GeminiChatRepository()
    val chatPersonas = com.example.data.gemini.ChatPersonas.ALL

    private val _selectedPersona = MutableStateFlow(com.example.data.gemini.ChatPersonas.GENERAL_CONCIERGE)
    val selectedPersona: StateFlow<com.example.data.gemini.ChatPersona> = _selectedPersona.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<com.example.data.gemini.ChatMessage>>(
        listOf(
            com.example.data.gemini.ChatMessage(
                sender = com.example.data.gemini.ChatSender.ASSISTANT,
                text = "Welcome to Preserved Petal! 🌿 I am your AI Floral & Botanical Preservation Concierge. How can I assist you with your wedding bouquet, memorial blooms, or custom resin keepsake today?",
                personaName = "Floral Concierge",
                modelName = "gemini-3.5-flash"
            )
        )
    )
    val chatMessages: StateFlow<List<com.example.data.gemini.ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    // Room reactive streams
    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val commissions: StateFlow<List<CommissionOrderEntity>> = repository.commissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<List<String>> = repository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredShopProducts: StateFlow<List<Product>> = combine(
        _selectedShopCategory,
        _shopSearchQuery
    ) { category, query ->
        catalogProducts.filter { product ->
            val matchCat = category == ProductCategory.ALL || product.category == category
            val matchQuery = query.isBlank() ||
                    product.title.contains(query, ignoreCase = true) ||
                    product.shortDescription.contains(query, ignoreCase = true) ||
                    product.flowersIncluded.any { it.contains(query, ignoreCase = true) }
            matchCat && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), catalogProducts)

    val filteredFlowers: StateFlow<List<FlowerCareItem>> = _flowerSearchQuery.combine(_flowerSearchQuery) { q, _ ->
        if (q.isBlank()) flowerCareList
        else flowerCareList.filter {
            it.name.contains(q, ignoreCase = true) ||
                    it.botanicalName.contains(q, ignoreCase = true) ||
                    it.tips.contains(q, ignoreCase = true) ||
                    it.tags.any { tag -> tag.contains(q, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), flowerCareList)

    fun setTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun setShopCategory(category: ProductCategory) {
        _selectedShopCategory.value = category
    }

    fun setShopSearchQuery(query: String) {
        _shopSearchQuery.value = query
    }

    fun setFlowerSearchQuery(query: String) {
        _flowerSearchQuery.value = query
    }

    fun openProductDetail(product: Product) {
        _selectedProductDetail.value = product
    }

    fun closeProductDetail() {
        _selectedProductDetail.value = null
    }

    fun openCart() {
        _isCartSheetOpen.value = true
    }

    fun closeCart() {
        _isCartSheetOpen.value = false
    }

    fun openWishlist() {
        _isWishlistSheetOpen.value = true
    }

    fun closeWishlist() {
        _isWishlistSheetOpen.value = false
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            val isFav = favoriteIds.value.contains(productId)
            repository.toggleFavorite(productId, isFav)
            _userMessage.value = if (isFav) "Removed from saved heirlooms" else "Added to saved heirlooms ♡"
        }
    }

    fun addToCart(product: Product, quantity: Int = 1, notes: String = "") {
        viewModelScope.launch {
            repository.addToCart(product, quantity, notes)
            _userMessage.value = "Added \"${product.title}\" to cart!"
        }
    }

    fun removeCartItem(id: Long) {
        viewModelScope.launch {
            repository.removeCartItem(id)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun applyCoupon(code: String) {
        if (code.trim().equals("PETAL10", ignoreCase = true)) {
            _appliedCoupon.value = "PETAL10"
            _userMessage.value = "Coupon PETAL10 applied! 10% discount added."
        } else if (code.trim().equals("BRIDAL15", ignoreCase = true)) {
            _appliedCoupon.value = "BRIDAL15"
            _userMessage.value = "Coupon BRIDAL15 applied! 15% bridal commission savings."
        } else {
            _userMessage.value = "Invalid coupon code. Try PETAL10 or BRIDAL15"
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    // Commission Builder Mutators
    fun updateOccasion(occasion: String) {
        _commissionConfig.value = _commissionConfig.value.copy(occasion = occasion)
    }

    fun updateFlowerStatus(status: String) {
        _commissionConfig.value = _commissionConfig.value.copy(flowerStatus = status)
    }

    fun updateShape(shapeName: String, price: Double) {
        _commissionConfig.value = _commissionConfig.value.copy(shape = shapeName, shapePrice = price)
    }

    fun updateInclusion(inclusionName: String, price: Double) {
        _commissionConfig.value = _commissionConfig.value.copy(inclusion = inclusionName, inclusionPrice = price)
    }

    fun updateEngraving(text: String, font: String) {
        _commissionConfig.value = _commissionConfig.value.copy(engravingText = text, fontStyle = font)
    }

    fun updateCustomerDetails(name: String, email: String, notes: String) {
        _commissionConfig.value = _commissionConfig.value.copy(
            customerName = name,
            customerEmail = email,
            notes = notes
        )
    }

    fun calculateCommissionTotal(): Double {
        val base = _commissionConfig.value.shapePrice + _commissionConfig.value.inclusionPrice
        return base
    }

    fun addCustomCommissionToCart() {
        viewModelScope.launch {
            val config = _commissionConfig.value
            val total = calculateCommissionTotal()
            repository.addCommissionToCart(config, total)
            _userMessage.value = "Custom preservation design added to your cart!"
            _isCartSheetOpen.value = true
        }
    }

    fun bookCommissionDirectly() {
        viewModelScope.launch {
            val config = _commissionConfig.value
            val total = calculateCommissionTotal()
            repository.createCommissionOrder(config, total)
            _userMessage.value = "Commission Booked! Preservation Kit is being dispatched."
            _currentTab.value = MainTab.ORDERS_TRACKER
        }
    }

    fun checkoutCart(address: String, paymentMethod: String) {
        viewModelScope.launch {
            val items = cartItems.value
            if (items.isEmpty()) return@launch

            // If there were custom commissions in cart, log them to orders
            items.filter { it.isCommission }.forEach { item ->
                repository.createCommissionOrder(
                    CustomCommissionConfig(
                        occasion = "Bespoke Order",
                        shape = item.title,
                        inclusion = item.subtitle,
                        notes = item.customNotes,
                        customerName = "Preserved Petal Collector"
                    ),
                    totalPrice = item.unitPrice * item.quantity
                )
            }

            repository.clearCart()
            _isCartSheetOpen.value = false
            _appliedCoupon.value = null
            _userMessage.value = "Order placed successfully! Confirmation sent to your email."
            _currentTab.value = MainTab.ORDERS_TRACKER
        }
    }

    fun setStudioMode(mode: StudioMode) {
        _studioMode.value = mode
    }

    // Commission Request Form Mutators
    fun updateRequestOccasion(occasion: String) {
        _requestFormState.value = _requestFormState.value.copy(occasion = occasion)
    }

    fun updateRequestEventDate(date: String) {
        _requestFormState.value = _requestFormState.value.copy(eventDate = date)
    }

    fun updateRequestFlowerStatus(status: String) {
        _requestFormState.value = _requestFormState.value.copy(flowerStatus = status)
    }

    fun toggleRequestFlowerType(flowerName: String) {
        val current = _requestFormState.value.selectedFlowerTypes
        val updated = if (current.contains(flowerName)) current - flowerName else current + flowerName
        _requestFormState.value = _requestFormState.value.copy(selectedFlowerTypes = updated)
    }

    fun updateRequestCustomFlowerNames(custom: String) {
        _requestFormState.value = _requestFormState.value.copy(customFlowerNames = custom)
    }

    fun updateRequestPreservationNeeds(needs: String) {
        _requestFormState.value = _requestFormState.value.copy(preservationNeedsDescription = needs)
    }

    fun toggleRequestKeepsakeItem(itemTitle: String) {
        val current = _requestFormState.value.selectedKeepsakeItems
        val updated = if (current.contains(itemTitle)) {
            if (current.size > 1) current - itemTitle else current // keep at least 1
        } else {
            current + itemTitle
        }
        _requestFormState.value = _requestFormState.value.copy(selectedKeepsakeItems = updated)
    }

    fun updateRequestInclusion(inclusion: String) {
        _requestFormState.value = _requestFormState.value.copy(inclusion = inclusion)
    }

    fun updateRequestEngraving(text: String, font: String) {
        _requestFormState.value = _requestFormState.value.copy(engravingText = text, fontStyle = font)
    }

    fun toggleRequestSentiment(sentiment: String) {
        val current = _requestFormState.value.encaseSentiments
        val updated = if (current.contains(sentiment)) current - sentiment else current + sentiment
        _requestFormState.value = _requestFormState.value.copy(encaseSentiments = updated)
    }

    fun updateRequestClientDetails(name: String, email: String, phone: String, cityState: String) {
        _requestFormState.value = _requestFormState.value.copy(
            clientName = name,
            clientEmail = email,
            clientPhone = phone,
            shippingCityState = cityState
        )
    }

    fun updateRequestUrgency(urgency: String) {
        _requestFormState.value = _requestFormState.value.copy(urgencyLevel = urgency)
    }

    // Photo Management (Camera & Gallery)
    fun addBouquetPhotoFromBitmap(bitmap: android.graphics.Bitmap, caption: String = "Live Bouquet Camera Shot") {
        try {
            val context = getApplication<Application>()
            val filename = "bouquet_cam_${System.currentTimeMillis()}.jpg"
            val file = java.io.File(context.cacheDir, filename)
            java.io.FileOutputStream(file).use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, out)
            }
            val newPhoto = com.example.data.model.BouquetPhoto(
                id = "photo_${System.currentTimeMillis()}",
                uriString = file.absolutePath,
                caption = caption,
                isCameraCapture = true
            )
            _requestFormState.value = _requestFormState.value.copy(
                uploadedPhotos = _requestFormState.value.uploadedPhotos + newPhoto
            )
            _userMessage.value = "Bouquet photo captured via camera successfully!"
        } catch (e: Exception) {
            _userMessage.value = "Error saving camera photo: ${e.localizedMessage}"
        }
    }

    fun addBouquetPhotoFromUri(uriString: String, caption: String = "Bouquet Photo", isCamera: Boolean = false) {
        val newPhoto = com.example.data.model.BouquetPhoto(
            id = "photo_${System.currentTimeMillis()}",
            uriString = uriString,
            caption = caption,
            isCameraCapture = isCamera
        )
        _requestFormState.value = _requestFormState.value.copy(
            uploadedPhotos = _requestFormState.value.uploadedPhotos + newPhoto
        )
        _userMessage.value = "Bouquet photo added!"
    }

    fun removeBouquetPhoto(photoId: String) {
        _requestFormState.value = _requestFormState.value.copy(
            uploadedPhotos = _requestFormState.value.uploadedPhotos.filterNot { it.id == photoId }
        )
        _userMessage.value = "Photo removed"
    }

    fun updateBouquetPhotoCaption(photoId: String, newCaption: String) {
        val updated = _requestFormState.value.uploadedPhotos.map {
            if (it.id == photoId) it.copy(caption = newCaption) else it
        }
        _requestFormState.value = _requestFormState.value.copy(uploadedPhotos = updated)
    }

    fun calculateRequestFormTotal(): Double {
        val form = _requestFormState.value
        var total = 0.0

        // Base price calculation based on selected keepsakes
        form.selectedKeepsakeItems.forEach { item ->
            total += when {
                item.contains("Arch Block", ignoreCase = true) -> 240.0
                item.contains("Shadowbox", ignoreCase = true) -> 295.0
                item.contains("Hexagon", ignoreCase = true) -> 175.0
                item.contains("Floating Glass", ignoreCase = true) -> 140.0
                item.contains("Coasters", ignoreCase = true) -> 68.0
                item.contains("Ring Cone", ignoreCase = true) -> 54.0
                item.contains("Pendant", ignoreCase = true) || item.contains("Jewelry", ignoreCase = true) -> 85.0
                item.contains("Ornament", ignoreCase = true) -> 45.0
                else -> 120.0
            }
        }

        // Inclusions
        if (form.inclusion.contains("Gold", ignoreCase = true)) total += 25.0
        else if (form.inclusion.contains("Silver", ignoreCase = true)) total += 20.0
        else if (form.inclusion.contains("Pearl", ignoreCase = true)) total += 15.0

        // Urgency
        if (form.urgencyLevel.contains("Express", ignoreCase = true)) total += 50.0
        else if (form.urgencyLevel.contains("Emergency", ignoreCase = true) || form.urgencyLevel.contains("Rescue", ignoreCase = true)) total += 75.0

        return if (total == 0.0) 220.0 else total
    }

    fun submitCommissionRequestForm(onSuccess: (orderId: Long) -> Unit = {}) {
        val form = _requestFormState.value
        if (form.clientName.isBlank() && form.clientEmail.isBlank()) {
            _requestFormState.value = form.copy(
                clientName = form.clientName.ifBlank { "Preserved Petal Client" },
                clientEmail = form.clientEmail.ifBlank { "client@example.com" }
            )
        }

        viewModelScope.launch {
            val total = calculateRequestFormTotal()
            val orderId = repository.submitFullCommissionRequest(_requestFormState.value, total)
            _userMessage.value = "Commission Request Submitted! Our floral artisan is preparing your cold shipping box."
            _currentTab.value = MainTab.ORDERS_TRACKER
            onSuccess(orderId)
        }
    }

    // Sandbox manipulation
    fun addFlowerToSandbox(name: String, colorHex: Long) {
        val newElem = PetalSandboxElement(
            id = System.currentTimeMillis().toString(),
            name = name,
            colorHex = colorHex,
            x = (30..70).random() / 100f,
            y = (30..70).random() / 100f,
            rotation = (-45..45).random().toFloat(),
            scale = (8..12).random() / 10f
        )
        _sandboxElements.value = _sandboxElements.value + newElem
    }

    fun clearSandbox() {
        _sandboxElements.value = emptyList()
    }

    fun resetSandboxDefault() {
        _sandboxElements.value = listOf(
            PetalSandboxElement("1", "Blush Garden Rose", 0xFFE89A98, 0.45f, 0.40f, 15f, 1.3f),
            PetalSandboxElement("2", "White Peony", 0xFFFDFBF7, 0.35f, 0.60f, -20f, 1.1f),
            PetalSandboxElement("3", "Eucalyptus Sprig", 0xFF6B8E7B, 0.65f, 0.35f, 45f, 0.9f),
            PetalSandboxElement("4", "Baby's Breath", 0xFFFFF9E6, 0.25f, 0.30f, 0f, 0.8f),
            PetalSandboxElement("5", "24k Gold Leaf Accent", 0xFFE5B958, 0.70f, 0.65f, 30f, 0.7f)
        )
    }

    // Gemini Chatbot Operations
    fun selectChatPersona(persona: com.example.data.gemini.ChatPersona) {
        _selectedPersona.value = persona
    }

    fun sendChatMessage(userText: String) {
        if (userText.isBlank()) return
        val persona = _selectedPersona.value

        val userMessage = com.example.data.gemini.ChatMessage(
            sender = com.example.data.gemini.ChatSender.USER,
            text = userText,
            personaName = "You",
            modelName = persona.modelId
        )

        val currentList = _chatMessages.value + userMessage
        _chatMessages.value = currentList
        _isChatLoading.value = true
        _chatError.value = null

        viewModelScope.launch {
            val result = geminiChatRepository.sendMessage(
                history = currentList,
                userMessageText = userText,
                persona = persona
            )

            _isChatLoading.value = false
            result.onSuccess { reply ->
                val assistantMessage = com.example.data.gemini.ChatMessage(
                    sender = com.example.data.gemini.ChatSender.ASSISTANT,
                    text = reply,
                    personaName = persona.name,
                    modelName = persona.modelId
                )
                _chatMessages.value = _chatMessages.value + assistantMessage
            }.onFailure { error ->
                _chatError.value = error.message
                val errorMessage = com.example.data.gemini.ChatMessage(
                    sender = com.example.data.gemini.ChatSender.ASSISTANT,
                    text = "I encountered an error reaching the atelier servers (${error.message}). Please try asking again.",
                    personaName = persona.name,
                    modelName = persona.modelId,
                    status = com.example.data.gemini.MessageStatus.ERROR
                )
                _chatMessages.value = _chatMessages.value + errorMessage
            }
        }
    }

    fun clearChatHistory() {
        val persona = _selectedPersona.value
        _chatMessages.value = listOf(
            com.example.data.gemini.ChatMessage(
                sender = com.example.data.gemini.ChatSender.ASSISTANT,
                text = "Welcome back! How can ${persona.name} assist you with your flower preservation today?",
                personaName = persona.name,
                modelName = persona.modelId
            )
        )
    }

    fun openConciergeWithPrompt(prompt: String) {
        _currentTab.value = MainTab.AI_CONCIERGE
        sendChatMessage(prompt)
    }
}
