package com.example.thingy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.thingy.data.AppVersionInfo
import com.example.thingy.data.CartItem
import com.example.thingy.data.Order
import com.example.thingy.data.PlatformFeeConfig
import com.example.thingy.data.PlatformFeeMode
import com.example.thingy.data.Product
import com.example.thingy.data.Shop
import com.example.thingy.data.ThingyRepository
import com.example.thingy.data.UiFeedback
import com.example.thingy.data.UserAccount
import com.example.thingy.data.UserRole
import com.example.thingy.ui.components.formatRupees
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ThingyViewModel : ViewModel() {

    private val repository = ThingyRepository

    val currentUser: StateFlow<UserAccount?> = repository.currentUser
    val shops: StateFlow<List<Shop>> = repository.shops
    val products: StateFlow<List<Product>> = repository.products
    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
    val orders: StateFlow<List<Order>> = repository.orders
    val feeConfig: StateFlow<PlatformFeeConfig> = repository.feeConfig

    private val _selectedShopId = MutableStateFlow<String?>(null)
    val selectedShopId: StateFlow<String?> = _selectedShopId.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _feedback = MutableStateFlow<UiFeedback?>(null)
    val feedback: StateFlow<UiFeedback?> = _feedback.asStateFlow()

    private val _pendingCartConflictProduct = MutableStateFlow<Pair<Product, String>?>(null)
    val pendingCartConflictProduct: StateFlow<Pair<Product, String>?> = _pendingCartConflictProduct.asStateFlow()

    val filteredProducts: StateFlow<List<Product>> = combine(
        products,
        _selectedShopId,
        _selectedCategory,
        _searchQuery
    ) { allProducts, shopId, category, query ->
        allProducts.filter { p ->
            val matchesShop = shopId == null || p.shopId == shopId
            val matchesCategory = matchesCategoryFilter(p.category, category)
            val matchesQuery = query.isBlank() ||
                p.name.contains(query, ignoreCase = true) ||
                p.shopName.contains(query, ignoreCase = true) ||
                p.category.contains(query, ignoreCase = true)
            matchesShop && matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.products.value)

    val cartTotalItemCount: StateFlow<Int> = cartItems
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private fun matchesCategoryFilter(productCategory: String, selectedFilter: String): Boolean {
        if (selectedFilter == "All") return true
        val cat = productCategory.lowercase()
        return when (selectedFilter.lowercase()) {
            "groceries" -> cat.contains("grocer") || cat.contains("dairy")
            "vegetables" -> cat.contains("vegetable") || cat.contains("fruit")
            "medicines" -> cat.contains("medicine") || cat.contains("health") || cat.contains("first aid")
            "electronics" -> cat.contains("electron") || cat.contains("accessor")
            "stationary" -> cat.contains("station") || cat.contains("book")
            else -> cat.contains(selectedFilter.lowercase())
        }
    }

    // ---- Auth ----

    fun login(phone: String, password: String, role: UserRole) {
        if (phone.isBlank() || password.isBlank()) {
            _feedback.value = UiFeedback("Enter your mobile number and password / PIN.", isError = true)
            return
        }
        val result = repository.login(phone, password, role)
        result.fold(
            onSuccess = {
                _selectedShopId.value = null
                _selectedCategory.value = "All"
                _searchQuery.value = ""
                _feedback.value = null
            },
            onFailure = { err ->
                _feedback.value = UiFeedback(err.message ?: "Login failed.", isError = true)
            }
        )
    }

    fun registerCustomer(name: String, phone: String, password: String, address: String) {
        if (name.isBlank() || phone.filter { it.isDigit() }.length < 6 || password.length < 4 || address.isBlank()) {
            _feedback.value = UiFeedback("Fill name, valid phone, PIN/password (4+ chars), and address.", isError = true)
            return
        }
        repository.registerCustomer(name, phone, password, address).fold(
            onSuccess = { _feedback.value = null },
            onFailure = { _feedback.value = UiFeedback(it.message ?: "Registration failed.", isError = true) }
        )
    }

    fun registerShopkeeper(
        ownerName: String,
        phone: String,
        password: String,
        shopName: String,
        category: String,
        shopAddress: String
    ) {
        if (ownerName.isBlank() || phone.filter { it.isDigit() }.length < 6 || password.length < 4 || shopName.isBlank() || shopAddress.isBlank()) {
            _feedback.value = UiFeedback("Fill owner name, phone, password (4+ chars), shop name, and address.", isError = true)
            return
        }
        repository.registerShopkeeper(ownerName, phone, password, shopName, category, shopAddress).fold(
            onSuccess = { _feedback.value = UiFeedback("$shopName is registered! Add your first product to start selling.") },
            onFailure = { _feedback.value = UiFeedback(it.message ?: "Registration failed.", isError = true) }
        )
    }

    fun registerDeliveryPartner(name: String, phone: String, password: String, vehicleType: String) {
        if (name.isBlank() || phone.filter { it.isDigit() }.length < 6 || password.length < 4) {
            _feedback.value = UiFeedback("Fill name, valid phone, and password (4+ chars).", isError = true)
            return
        }
        repository.registerDeliveryPartner(name, phone, password, vehicleType).fold(
            onSuccess = { _feedback.value = null },
            onFailure = { _feedback.value = UiFeedback(it.message ?: "Registration failed.", isError = true) }
        )
    }

    fun logout() {
        repository.logout()
        _selectedShopId.value = null
        _searchQuery.value = ""
        _feedback.value = null
    }

    // ---- Customer ----

    fun selectShop(shopId: String?) {
        _selectedShopId.value = shopId
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        if (!product.inStock) {
            _feedback.value = UiFeedback("${product.name} is currently out of stock.", isError = true)
            return
        }
        val conflictShop = repository.checkCartShopConflict(product)
        if (conflictShop != null) {
            _pendingCartConflictProduct.value = product to conflictShop
        } else {
            repository.addToCart(product, quantity)
        }
    }

    fun confirmReplaceCart() {
        val pending = _pendingCartConflictProduct.value ?: return
        repository.replaceCartWithProduct(pending.first, 1)
        _pendingCartConflictProduct.value = null
        _feedback.value = UiFeedback("Cart switched to ${pending.first.shopName}.")
    }

    fun dismissCartConflict() {
        _pendingCartConflictProduct.value = null
    }

    fun updateCartQuantity(productId: String, newQuantity: Int) {
        repository.updateCartQuantity(productId, newQuantity)
    }

    fun clearCart() {
        repository.clearCart()
    }

    fun placeOrder(name: String, phone: String, address: String): Order? {
        if (name.isBlank() || phone.isBlank() || address.isBlank()) {
            _feedback.value = UiFeedback("Please fill in your name, phone number, and delivery address.", isError = true)
            return null
        }
        val created = repository.placeOrder(name, phone, address)
        if (created != null) {
            _feedback.value = UiFeedback(
                "Order #${created.id} placed! Share Delivery OTP ${created.deliveryOtp} only when items arrive."
            )
        } else {
            _feedback.value = UiFeedback("Could not place order. Check your cart and try again.", isError = true)
        }
        return created
    }

    fun cancelOrder(orderId: String) {
        repository.cancelOrder(orderId)
        _feedback.value = UiFeedback("Order #$orderId has been cancelled.")
    }

    // ---- Shopkeeper ----

    fun toggleShopOpen(shopId: String) {
        repository.toggleShopOpen(shopId)
    }

    fun addProduct(
        shopId: String,
        name: String,
        category: String,
        priceText: String,
        unit: String,
        stockText: String,
        description: String
    ): Boolean {
        val price = priceText.toDoubleOrNull()
        val stock = stockText.toIntOrNull() ?: 0
        if (name.isBlank() || price == null || price <= 0.0) {
            _feedback.value = UiFeedback("Enter a valid product name and price.", isError = true)
            return false
        }
        repository.addProduct(shopId, name, category, price, unit, stock, description)
        _feedback.value = UiFeedback("$name listed for customers.")
        return true
    }

    fun updateProduct(
        productId: String,
        name: String,
        priceText: String,
        unit: String,
        stockText: String,
        description: String
    ): Boolean {
        val price = priceText.toDoubleOrNull()
        val stock = stockText.toIntOrNull() ?: 0
        if (name.isBlank() || price == null || price <= 0.0) {
            _feedback.value = UiFeedback("Enter a valid product name and price.", isError = true)
            return false
        }
        repository.updateProduct(productId, name, price, unit, stock, description)
        _feedback.value = UiFeedback("$name updated.")
        return true
    }

    fun deleteProduct(productId: String, productName: String) {
        repository.deleteProduct(productId)
        _feedback.value = UiFeedback("$productName removed from inventory.")
    }

    fun toggleProductStock(productId: String) {
        repository.toggleProductStock(productId)
    }

    fun acceptOrderByShopkeeper(orderId: String) {
        repository.acceptOrderByShopkeeper(orderId)
        _feedback.value = UiFeedback("Order #$orderId accepted! Ready for rider pickup.")
    }

    // ---- Delivery Partner ----

    fun acceptOrderByRider(orderId: String) {
        val user = currentUser.value ?: return
        if (!user.isOnline) {
            _feedback.value = UiFeedback("Go online first to accept delivery requests.", isError = true)
            return
        }
        repository.acceptOrderByRider(orderId)
        _feedback.value = UiFeedback("Order #$orderId assigned to you. Head to the shop and verify Pickup OTP.")
    }

    fun verifyPickupOtp(orderId: String, otp: String): Boolean {
        val success = repository.verifyPickupOtp(orderId, otp)
        _feedback.value = if (success) {
            UiFeedback("Pickup OTP verified! Order #$orderId is now out for delivery.")
        } else {
            UiFeedback("Invalid Pickup OTP for #$orderId. Confirm the 4-digit code with the shopkeeper.", isError = true)
        }
        return success
    }

    fun verifyDeliveryOtp(orderId: String, otp: String): Boolean {
        val earned = repository.verifyDeliveryOtp(orderId, otp)
        _feedback.value = if (earned != null) {
            UiFeedback("Delivery OTP verified! ${formatRupees(earned)} added to your monthly payout balance.")
        } else {
            UiFeedback("Invalid Delivery OTP for #$orderId. Ask the customer for the 4-digit code.", isError = true)
        }
        return earned != null
    }

    fun setPlatformFeeMode(mode: PlatformFeeMode) {
        repository.updateFeeConfig(feeConfig.value.copy(mode = mode))
        _feedback.value = UiFeedback("Platform fee model set to ${mode.label}.")
    }

    fun toggleRiderOnline() {
        repository.toggleRiderOnline()
    }

    fun updateRiderProfile(name: String, phone: String, vehicleType: String) {
        repository.updateRiderProfile(name, phone, vehicleType)
        _feedback.value = UiFeedback("Profile updated.")
    }

    private val _availableUpdate = MutableStateFlow<AppVersionInfo?>(null)
    val availableUpdate: StateFlow<AppVersionInfo?> = _availableUpdate.asStateFlow()

    init {
        checkForUpdates()
    }

    fun checkForUpdates() {
        repository.checkForAppUpdate { info ->
            if (info != null && info.versionCode > 2) {
                _availableUpdate.value = info
            }
        }
    }

    fun downloadAndInstallUpdate(context: android.content.Context, url: String) {
        if (url.isBlank()) {
            _feedback.value = UiFeedback("Update download link not configured.", isError = true)
            return
        }
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)).apply {
                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            _feedback.value = UiFeedback("Could not open update link: ${e.message}", isError = true)
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun refreshData() {
        repository.refreshFromCloud()
        _feedback.value = UiFeedback("Refreshed latest updates from cloud.")
    }
}
