package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Home : Screen()
    data class ProductDetail(val productId: String) : Screen()
    data class ArtisanProfile(val artisanId: String) : Screen()
    object Cart : Screen()
    object Checkout : Screen()
    data class OrderConfirmation(val orderId: String) : Screen()
    object OrdersHistory : Screen()
    object Wishlist : Screen()
}

enum class SortOption(val title: String) {
    POPULAR("Most Popular"),
    RATING("Highest Rated"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

sealed class PaymentProcessingState {
    object Idle : PaymentProcessingState()
    data class Processing(val stepText: String, val progress: Float) : PaymentProcessingState()
    data class Success(val orderId: String) : PaymentProcessingState()
    data class Error(val message: String) : PaymentProcessingState()
}

class MarketViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    val repository = ProductRepository(
        reviewDao = database.reviewDao(),
        cartDao = database.cartDao(),
        wishlistDao = database.wishlistDao(),
        orderDao = database.orderDao()
    )

    // Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    // Catalog & Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedCategory: StateFlow<ProductCategory> = _selectedCategory.asStateFlow()

    private val _selectedSort = MutableStateFlow(SortOption.POPULAR)
    val selectedSort: StateFlow<SortOption> = _selectedSort.asStateFlow()

    private val _filterEcoOnly = MutableStateFlow(false)
    val filterEcoOnly: StateFlow<Boolean> = _filterEcoOnly.asStateFlow()

    private val _filterCustomizableOnly = MutableStateFlow(false)
    val filterCustomizableOnly: StateFlow<Boolean> = _filterCustomizableOnly.asStateFlow()

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setCategory(category: ProductCategory) { _selectedCategory.value = category }
    fun setSort(sort: SortOption) { _selectedSort.value = sort }
    fun toggleEcoFilter() { _filterEcoOnly.value = !_filterEcoOnly.value }
    fun toggleCustomizableFilter() { _filterCustomizableOnly.value = !_filterCustomizableOnly.value }

    // Clean, type-safe 6-flow combination
    val filteredProducts: StateFlow<List<Product>> = combine(
        combine(repository.getProducts(), searchQuery, selectedCategory) { products, query, category ->
            Triple(products, query, category)
        },
        combine(selectedSort, filterEcoOnly, filterCustomizableOnly) { sort, ecoOnly, customOnly ->
            Triple(sort, ecoOnly, customOnly)
        }
    ) { (products, query, category), (sort, ecoOnly, customOnly) ->
        var list = products

        if (category != ProductCategory.ALL) {
            list = list.filter { it.category == category }
        }

        if (query.isNotBlank()) {
            val q = query.lowercase().trim()
            list = list.filter { p ->
                p.title.lowercase().contains(q) ||
                p.subtitle.lowercase().contains(q) ||
                p.artisan.name.lowercase().contains(q) ||
                p.materials.any { m -> m.lowercase().contains(q) }
            }
        }

        if (ecoOnly) {
            list = list.filter { it.isEcoFriendly }
        }

        if (customOnly) {
            list = list.filter { it.isCustomizable }
        }

        when (sort) {
            SortOption.POPULAR -> list.sortedByDescending { it.reviewCount }
            SortOption.RATING -> list.sortedByDescending { it.rating }
            SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.price }
            SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.price }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart State
    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartSubtotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Promo Code
    private val _promoCode = MutableStateFlow("")
    val promoCode: StateFlow<String> = _promoCode.asStateFlow()

    private val _isPromoApplied = MutableStateFlow(false)
    val isPromoApplied: StateFlow<Boolean> = _isPromoApplied.asStateFlow()

    fun setPromoCode(code: String) {
        _promoCode.value = code
    }

    fun applyPromoCode(): Boolean {
        if (_promoCode.value.trim().equals("HANDMADE10", ignoreCase = true)) {
            _isPromoApplied.value = true
            return true
        }
        return false
    }

    // Cart Actions
    fun addToCart(product: Product, quantity: Int = 1, notes: String = "") {
        viewModelScope.launch {
            repository.addToCart(product, quantity, notes)
        }
    }

    fun updateCartQuantity(productId: String, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, newQty)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    // Wishlist
    val wishlistItems: StateFlow<List<WishlistEntity>> = repository.wishlist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun isWishlisted(productId: String): Flow<Boolean> = repository.isWishlisted(productId)

    fun toggleWishlist(productId: String, current: Boolean) {
        viewModelScope.launch {
            repository.toggleWishlist(productId, current)
        }
    }

    // Reviews Stream for Selected Product
    private val _activeProductIdForReviews = MutableStateFlow("prod_1")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeProductReviews: StateFlow<List<ReviewEntity>> = _activeProductIdForReviews
        .flatMapLatest { id ->
            repository.getReviewsForProduct(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadReviewsForProduct(productId: String) {
        _activeProductIdForReviews.value = productId
        viewModelScope.launch {
            repository.initDefaultReviewsIfNeeded(productId)
        }
    }

    fun submitReview(
        productId: String,
        userName: String,
        rating: Int,
        title: String,
        content: String,
        tags: List<String>
    ) {
        viewModelScope.launch {
            val newReview = ReviewEntity(
                productId = productId,
                userName = if (userName.isBlank()) "Verified Craft Buyer" else userName,
                rating = rating,
                date = "Just now",
                title = title,
                content = content,
                craftTags = tags.joinToString(","),
                isVerifiedPurchase = true,
                helpfulCount = 0
            )
            repository.addReview(newReview)
        }
    }

    // Checkout & Payment Gateway Simulator
    // Shipping Details
    val shippingName = MutableStateFlow("Eleanor Vance")
    val shippingAddress = MutableStateFlow("742 Evergreen Terrace")
    val shippingCity = MutableStateFlow("Portland")
    val shippingState = MutableStateFlow("OR")
    val shippingZip = MutableStateFlow("97201")

    // Card Payment Details
    val cardHolderName = MutableStateFlow("ELEANOR VANCE")
    val cardNumber = MutableStateFlow("4532 8901 2345 6789")
    val cardExpiry = MutableStateFlow("08/28")
    val cardCvv = MutableStateFlow("842")
    val useExpressWallet = MutableStateFlow(false)
    val requireBiometrics = MutableStateFlow(true)

    private val _paymentState = MutableStateFlow<PaymentProcessingState>(PaymentProcessingState.Idle)
    val paymentState: StateFlow<PaymentProcessingState> = _paymentState.asStateFlow()

    private val _lastPlacedOrder = MutableStateFlow<OrderEntity?>(null)
    val lastPlacedOrder: StateFlow<OrderEntity?> = _lastPlacedOrder.asStateFlow()

    val ordersList: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun processPaymentAndCheckout() {
        viewModelScope.launch {
            _paymentState.value = PaymentProcessingState.Processing("Securing 256-Bit SSL Connection...", 0.2f)
            delay(800)

            _paymentState.value = PaymentProcessingState.Processing("Verifying Card Issuer & Fraud Protection...", 0.5f)
            delay(1000)

            _paymentState.value = PaymentProcessingState.Processing("Authorizing Payment Gateway Token...", 0.85f)
            delay(800)

            // Calculate final order total
            val items = cartItems.value
            val subtotal = cartSubtotal.value
            val discount = if (isPromoApplied.value) subtotal * 0.10 else 0.0
            val shipping = 4.99
            val total = subtotal - discount + shipping

            val orderId = "ART-" + (100000..999999).random()
            val maskedCard = if (useExpressWallet.value) "Google Pay Wallet" else "Visa ending in " + cardNumber.value.takeLast(4)
            val fullAddr = "${shippingAddress.value}, ${shippingCity.value}, ${shippingState.value} ${shippingZip.value}"
            val itemsSummaryText = items.joinToString("; ") { "${it.quantity}x ${it.title}" }

            val order = OrderEntity(
                orderId = orderId,
                timestamp = System.currentTimeMillis(),
                totalAmount = total,
                itemCount = items.sumOf { it.quantity },
                status = "Handcrafting in Studio",
                shippingAddress = fullAddr,
                paymentMethodMasked = maskedCard,
                itemsSummary = itemsSummaryText
            )

            repository.placeOrder(order)
            _lastPlacedOrder.value = order
            _paymentState.value = PaymentProcessingState.Success(orderId)
            _isPromoApplied.value = false
            _promoCode.value = ""

            // Navigate to Order Confirmation
            navigateTo(Screen.OrderConfirmation(orderId))
        }
    }

    fun resetPaymentState() {
        _paymentState.value = PaymentProcessingState.Idle
    }
}
