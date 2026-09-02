package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Product
import com.example.ui.components.BottomNavBar
import com.example.ui.components.CartBottomSheet
import com.example.ui.components.ProductDetailSheet
import com.example.ui.components.TopNavBar
import com.example.ui.components.WishlistBottomSheet
import com.example.ui.screens.CustomStudioScreen
import com.example.ui.screens.FlowerGuideScreen
import com.example.ui.screens.GeminiChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.PreservedPetalViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: PreservedPetalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                PreservedPetalApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun PreservedPetalApp(
    viewModel: PreservedPetalViewModel,
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val shopCategory by viewModel.selectedShopCategory.collectAsStateWithLifecycle()
    val shopSearchQuery by viewModel.shopSearchQuery.collectAsStateWithLifecycle()
    val flowerSearchQuery by viewModel.flowerSearchQuery.collectAsStateWithLifecycle()
    val selectedProductDetail by viewModel.selectedProductDetail.collectAsStateWithLifecycle()
    val isCartOpen by viewModel.isCartSheetOpen.collectAsStateWithLifecycle()
    val isWishlistOpen by viewModel.isWishlistSheetOpen.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()
    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
    val commissionConfig by viewModel.commissionConfig.collectAsStateWithLifecycle()
    val sandboxElements by viewModel.sandboxElements.collectAsStateWithLifecycle()
    val studioMode by viewModel.studioMode.collectAsStateWithLifecycle()
    val requestFormState by viewModel.requestFormState.collectAsStateWithLifecycle()

    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val commissions by viewModel.commissions.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val filteredShopProducts by viewModel.filteredShopProducts.collectAsStateWithLifecycle()
    val filteredFlowers by viewModel.filteredFlowers.collectAsStateWithLifecycle()

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val selectedPersona by viewModel.selectedPersona.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()

    val favoriteProducts = remember(favoriteIds, viewModel.catalogProducts) {
        viewModel.catalogProducts.filter { favoriteIds.contains(it.id) }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUserMessage()
        }
    }

    val totalCommissionPrice = viewModel.calculateCommissionTotal()
    val requestFormTotalPrice = viewModel.calculateRequestFormTotal()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopNavBar(
                cartCount = cartItems.sumOf { it.quantity },
                wishlistCount = favoriteIds.size,
                onCartClick = { viewModel.openCart() },
                onWishlistClick = { viewModel.openWishlist() }
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedTab = currentTab,
                onTabSelected = { viewModel.setTab(it) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                when (tab) {
                    MainTab.HOME -> {
                        HomeScreen(
                            featuredProducts = viewModel.catalogProducts,
                            favoriteIds = favoriteIds,
                            onProductClick = { viewModel.openProductDetail(it) },
                            onAddToCart = { viewModel.addToCart(it) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onNavigateToTab = { viewModel.setTab(it) },
                            onSelectCategory = { viewModel.setShopCategory(it) }
                        )
                    }

                    MainTab.SHOP -> {
                        ShopScreen(
                            products = filteredShopProducts,
                            selectedCategory = shopCategory,
                            searchQuery = shopSearchQuery,
                            favoriteIds = favoriteIds,
                            onSelectCategory = { viewModel.setShopCategory(it) },
                            onSearchQueryChange = { viewModel.setShopSearchQuery(it) },
                            onProductClick = { viewModel.openProductDetail(it) },
                            onAddToCart = { viewModel.addToCart(it) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) }
                        )
                    }

                    MainTab.CUSTOM_STUDIO -> {
                        CustomStudioScreen(
                            studioMode = studioMode,
                            onSetStudioMode = { viewModel.setStudioMode(it) },
                            config = commissionConfig,
                            sandboxElements = sandboxElements,
                            totalPrice = totalCommissionPrice,
                            requestFormState = requestFormState,
                            requestFormTotalPrice = requestFormTotalPrice,
                            onUpdateOccasion = {
                                viewModel.updateOccasion(it)
                                viewModel.updateRequestOccasion(it)
                            },
                            onUpdateEventDate = { viewModel.updateRequestEventDate(it) },
                            onUpdateFlowerStatus = {
                                viewModel.updateFlowerStatus(it)
                                viewModel.updateRequestFlowerStatus(it)
                            },
                            onToggleFlowerType = { viewModel.toggleRequestFlowerType(it) },
                            onUpdateCustomFlowerNames = { viewModel.updateRequestCustomFlowerNames(it) },
                            onUpdatePreservationNeeds = { viewModel.updateRequestPreservationNeeds(it) },
                            onToggleKeepsakeItem = { viewModel.toggleRequestKeepsakeItem(it) },
                            onUpdateInclusion = { viewModel.updateRequestInclusion(it) },
                            onUpdateEngraving = { text, font ->
                                viewModel.updateEngraving(text, font)
                                viewModel.updateRequestEngraving(text, font)
                            },
                            onToggleSentiment = { viewModel.toggleRequestSentiment(it) },
                            onUpdateClientDetails = { name, email, phone, city ->
                                viewModel.updateRequestClientDetails(name, email, phone, city)
                            },
                            onUpdateUrgency = { viewModel.updateRequestUrgency(it) },
                            onAddCameraPhoto = { bitmap -> viewModel.addBouquetPhotoFromBitmap(bitmap) },
                            onAddGalleryPhoto = { uri -> viewModel.addBouquetPhotoFromUri(uri) },
                            onRemovePhoto = { id -> viewModel.removeBouquetPhoto(id) },
                            onUpdatePhotoCaption = { id, caption -> viewModel.updateBouquetPhotoCaption(id, caption) },
                            onSubmitCommissionRequest = { viewModel.submitCommissionRequestForm() },
                            onUpdateShape = { name, price -> viewModel.updateShape(name, price) },
                            onUpdateStudioInclusion = { name, price -> viewModel.updateInclusion(name, price) },
                            onUpdateCustomerDetails = { name, email, notes ->
                                viewModel.updateCustomerDetails(name, email, notes)
                            },
                            onAddFlowerToSandbox = { name, colorHex ->
                                viewModel.addFlowerToSandbox(name, colorHex)
                            },
                            onResetSandbox = { viewModel.resetSandboxDefault() },
                            onClearSandbox = { viewModel.clearSandbox() },
                            onAddToCart = { viewModel.addCustomCommissionToCart() },
                            onBookCommission = { viewModel.bookCommissionDirectly() }
                        )
                    }

                    MainTab.AI_CONCIERGE -> {
                        GeminiChatScreen(
                            messages = chatMessages,
                            selectedPersona = selectedPersona,
                            personas = viewModel.chatPersonas,
                            isLoading = isChatLoading,
                            onSelectPersona = { viewModel.selectChatPersona(it) },
                            onSendMessage = { viewModel.sendChatMessage(it) },
                            onClearHistory = { viewModel.clearChatHistory() },
                            onNavigateToStudio = { viewModel.setTab(MainTab.CUSTOM_STUDIO) }
                        )
                    }

                    MainTab.FLOWER_GUIDE -> {
                        FlowerGuideScreen(
                            flowers = filteredFlowers,
                            searchQuery = flowerSearchQuery,
                            onSearchChange = { viewModel.setFlowerSearchQuery(it) }
                        )
                    }

                    MainTab.ORDERS_TRACKER -> {
                        OrdersScreen(
                            commissions = commissions,
                            onNavigateToStudio = { viewModel.setTab(MainTab.CUSTOM_STUDIO) }
                        )
                    }
                }
            }
        }
    }

    // Product Detail Bottom Sheet
    ProductDetailSheet(
        product = selectedProductDetail,
        isFavorite = selectedProductDetail?.let { favoriteIds.contains(it.id) } ?: false,
        onDismiss = { viewModel.closeProductDetail() },
        onAddToCart = { prod, qty, notes -> viewModel.addToCart(prod, qty, notes) },
        onToggleFavorite = { viewModel.toggleFavorite(it) }
    )

    // Cart Bottom Sheet
    CartBottomSheet(
        isOpen = isCartOpen,
        cartItems = cartItems,
        appliedCoupon = appliedCoupon,
        onDismiss = { viewModel.closeCart() },
        onRemoveItem = { viewModel.removeCartItem(it) },
        onApplyCoupon = { viewModel.applyCoupon(it) },
        onRemoveCoupon = { viewModel.removeCoupon() },
        onCheckout = { addr, payMethod -> viewModel.checkoutCart(addr, payMethod) }
    )

    // Wishlist Bottom Sheet
    WishlistBottomSheet(
        isOpen = isWishlistOpen,
        favoriteProducts = favoriteProducts,
        onDismiss = { viewModel.closeWishlist() },
        onProductClick = { prod ->
            viewModel.closeWishlist()
            viewModel.openProductDetail(prod)
        },
        onAddToCart = { prod -> viewModel.addToCart(prod) },
        onRemoveFavorite = { viewModel.toggleFavorite(it) }
    )
}
