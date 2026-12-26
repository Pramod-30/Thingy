package com.example.thingy.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale
import kotlin.random.Random

object ThingyRepository {

    private var appContext: Context? = null
    private val db by lazy { FirebaseFirestore.getInstance() }

    private val _users = MutableStateFlow<List<UserAccount>>(emptyList())
    val users: StateFlow<List<UserAccount>> = _users.asStateFlow()

    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    private val _shops = MutableStateFlow<List<Shop>>(emptyList())
    val shops: StateFlow<List<Shop>> = _shops.asStateFlow()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _feeConfig = MutableStateFlow(PlatformFeeConfig())
    val feeConfig: StateFlow<PlatformFeeConfig> = _feeConfig.asStateFlow()

    fun init(context: Context) {
        appContext = context.applicationContext
        val saved = appContext?.let { ThingyStorage.load(it) }
        if (saved != null) {
            _users.value = saved.users
            _currentUser.value = saved.currentUserId?.let { id -> saved.users.find { it.id == id } }
            _shops.value = saved.shops
            _products.value = saved.products
            _orders.value = saved.orders
            _feeConfig.value = saved.feeConfig
        }

        try {
            db.collection("users").addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(UserAccount::class.java) } catch (_: Exception) { null }
                    }
                    if (list.isNotEmpty()) _users.value = list
                }
            }
            db.collection("shops").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(Shop::class.java) } catch (_: Exception) { null }
                    }
                    if (list.isNotEmpty()) _shops.value = list
                }
            }
            db.collection("products").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(Product::class.java) } catch (_: Exception) { null }
                    }
                    _products.value = list
                }
            }
            db.collection("orders").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(Order::class.java) } catch (_: Exception) { null }
                    }
                    _orders.value = list
                }
            }
        } catch (_: Exception) {}
    }

    /** Clears all in-memory state (used by unit tests). */
    fun resetForTesting() {
        _users.value = emptyList()
        _currentUser.value = null
        _shops.value = emptyList()
        _products.value = emptyList()
        _cartItems.value = emptyList()
        _orders.value = emptyList()
        _feeConfig.value = PlatformFeeConfig()
    }

    private fun persist() {
        val ctx = appContext ?: return
        ThingyStorage.save(
            ctx,
            PersistedThingyState(
                users = _users.value,
                currentUserId = _currentUser.value?.id,
                shops = _shops.value,
                products = _products.value,
                orders = _orders.value,
                feeConfig = _feeConfig.value
            )
        )
        pushToFirestore()
    }

    private fun pushToFirestore() {
        try {
            _users.value.forEach { db.collection("users").document(it.id).set(it) }
            _shops.value.forEach { db.collection("shops").document(it.id).set(it) }
            _products.value.forEach { db.collection("products").document(it.id).set(it) }
            _orders.value.forEach { db.collection("orders").document(it.id).set(it) }
            db.collection("config").document("feeConfig").set(_feeConfig.value)
        } catch (_: Exception) {}
    }

    private fun normalizePhone(phone: String): String =
        phone.filter { it.isDigit() || it == '+' }.trim()

    private fun generateOtp(): String =
        String.format(Locale.US, "%04d", Random.nextInt(1000, 10000))

    fun refreshFromCloud() {
        try {
            db.collection("users").get().addOnSuccessListener { snapshot ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(UserAccount::class.java) } catch (_: Exception) { null }
                    }
                    if (list.isNotEmpty()) _users.value = list
                }
            }
            db.collection("shops").get().addOnSuccessListener { snapshot ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(Shop::class.java) } catch (_: Exception) { null }
                    }
                    if (list.isNotEmpty()) _shops.value = list
                }
            }
            db.collection("products").get().addOnSuccessListener { snapshot ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(Product::class.java) } catch (_: Exception) { null }
                    }
                    _products.value = list
                }
            }
            db.collection("orders").get().addOnSuccessListener { snapshot ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try { doc.toObject(Order::class.java) } catch (_: Exception) { null }
                    }
                    _orders.value = list
                }
            }
        } catch (_: Exception) {}
    }

    fun checkForAppUpdate(onResult: (AppVersionInfo?) -> Unit) {
        try {
            db.collection("config").document("appVersion").get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        val info = doc.toObject(AppVersionInfo::class.java)
                        onResult(info)
                    } else {
                        onResult(null)
                    }
                }
                .addOnFailureListener { onResult(null) }
        } catch (_: Exception) {
            onResult(null)
        }
    }

    // ---- Authentication ----

    fun registerCustomer(
        name: String,
        phone: String,
        password: String,
        address: String
    ): Result<UserAccount> {
        val cleanPhone = normalizePhone(phone)
        if (_users.value.any { normalizePhone(it.phone) == cleanPhone && it.role == UserRole.CUSTOMER }) {
            return Result.failure(IllegalArgumentException("A customer account already exists with this phone number."))
        }
        val account = UserAccount(
            id = "cust_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            role = UserRole.CUSTOMER,
            name = name.trim(),
            phone = cleanPhone,
            password = password,
            address = address.trim()
        )
        _users.update { it + account }
        _currentUser.value = account
        _cartItems.value = emptyList()
        persist()
        return Result.success(account)
    }

    fun registerShopkeeper(
        ownerName: String,
        phone: String,
        password: String,
        shopName: String,
        category: String,
        shopAddress: String
    ): Result<UserAccount> {
        val cleanPhone = normalizePhone(phone)
        if (_users.value.any { normalizePhone(it.phone) == cleanPhone && it.role == UserRole.SHOPKEEPER }) {
            return Result.failure(IllegalArgumentException("A shopkeeper account already exists with this phone number."))
        }
        val ownerId = "shop_owner_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
        val shopId = "shop_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"

        val shop = Shop(
            id = shopId,
            ownerId = ownerId,
            name = shopName.trim(),
            category = category.trim().ifBlank { "Groceries & Essentials" },
            address = shopAddress.trim(),
            isOpen = true,
            phone = cleanPhone,
            ownerName = ownerName.trim()
        )
        val account = UserAccount(
            id = ownerId,
            role = UserRole.SHOPKEEPER,
            name = ownerName.trim(),
            phone = cleanPhone,
            password = password,
            address = shopAddress.trim(),
            shopId = shopId
        )

        _shops.update { it + shop }
        _users.update { it + account }
        _currentUser.value = account
        _cartItems.value = emptyList()
        persist()
        return Result.success(account)
    }

    fun registerDeliveryPartner(
        name: String,
        phone: String,
        password: String,
        vehicleType: String
    ): Result<UserAccount> {
        val cleanPhone = normalizePhone(phone)
        if (_users.value.any { normalizePhone(it.phone) == cleanPhone && it.role == UserRole.DELIVERY_PARTNER }) {
            return Result.failure(IllegalArgumentException("A delivery partner account already exists with this phone number."))
        }
        val account = UserAccount(
            id = "rider_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            role = UserRole.DELIVERY_PARTNER,
            name = name.trim(),
            phone = cleanPhone,
            password = password,
            vehicleType = vehicleType.trim().ifBlank { "Two-Wheeler" },
            isOnline = true,
            stats = DeliveryPartnerStats(payoutPercentage = _feeConfig.value.riderSharePercent)
        )
        _users.update { it + account }
        _currentUser.value = account
        _cartItems.value = emptyList()
        persist()
        return Result.success(account)
    }

    fun login(phone: String, password: String, role: UserRole): Result<UserAccount> {
        val cleanPhone = normalizePhone(phone)
        val user = _users.value.find {
            it.role == role && normalizePhone(it.phone) == cleanPhone
        } ?: return Result.failure(IllegalArgumentException("No ${role.label} account found with this phone number."))

        if (user.password != password) {
            return Result.failure(IllegalArgumentException("Incorrect password / PIN."))
        }

        _currentUser.value = user
        _cartItems.value = emptyList()
        persist()
        return Result.success(user)
    }

    fun logout() {
        _currentUser.value = null
        _cartItems.value = emptyList()
        persist()
    }

    private fun updateCurrentUser(transform: (UserAccount) -> UserAccount) {
        val current = _currentUser.value ?: return
        val updated = transform(current)
        _currentUser.value = updated
        _users.update { list -> list.map { if (it.id == updated.id) updated else it } }
        persist()
    }

    // ---- Cart ----

    fun checkCartShopConflict(product: Product): String? {
        val current = _cartItems.value
        if (current.isEmpty()) return null
        val existingShopId = current.first().product.shopId
        return if (existingShopId != product.shopId) current.first().product.shopName else null
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        if (!product.inStock) return
        _cartItems.update { current ->
            val existing = current.find { it.product.id == product.id }
            if (existing != null) {
                current.map {
                    if (it.product.id == product.id) {
                        it.copy(quantity = (it.quantity + quantity).coerceAtMost(maxOf(1, product.stockQuantity)))
                    } else it
                }
            } else {
                current + CartItem(product, quantity.coerceAtLeast(1))
            }
        }
    }

    fun replaceCartWithProduct(product: Product, quantity: Int = 1) {
        if (!product.inStock) return
        _cartItems.value = listOf(CartItem(product, quantity.coerceAtLeast(1)))
    }

    fun updateCartQuantity(productId: String, newQuantity: Int) {
        _cartItems.update { current ->
            if (newQuantity <= 0) {
                current.filterNot { it.product.id == productId }
            } else {
                current.map {
                    if (it.product.id == productId) {
                        it.copy(quantity = newQuantity.coerceAtMost(maxOf(1, it.product.stockQuantity)))
                    } else it
                }
            }
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    // ---- Orders ----

    fun placeOrder(
        customerName: String,
        customerPhone: String,
        customerAddress: String
    ): Order? {
        val customer = _currentUser.value ?: return null
        val currentCart = _cartItems.value
        if (currentCart.isEmpty()) return null

        val firstShopId = currentCart.first().product.shopId
        val shop = _shops.value.find { it.id == firstShopId } ?: return null

        val config = _feeConfig.value
        val subtotal = currentCart.sumOf { it.product.price * it.quantity }
        val platformFee = config.calculatePlatformFee(subtotal)
        val total = subtotal + platformFee
        val riderPayout = config.calculateRiderPayout(platformFee)

        val newOrder = Order(
            id = "THG-${Random.nextInt(1000, 9999)}",
            customerId = customer.id,
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            customerAddress = customerAddress.trim(),
            shopId = shop.id,
            shopName = shop.name,
            shopAddress = shop.address,
            items = currentCart,
            itemsSubtotal = subtotal,
            platformFee = platformFee,
            totalAmount = total,
            riderPayout = riderPayout,
            status = OrderStatus.PLACED,
            pickupOtp = generateOtp(),
            deliveryOtp = generateOtp()
        )

        val orderedQuantities = currentCart.associate { it.product.id to it.quantity }
        _products.update { list ->
            list.map { p ->
                val dec = orderedQuantities[p.id] ?: return@map p
                val remaining = (p.stockQuantity - dec).coerceAtLeast(0)
                p.copy(stockQuantity = remaining, inStock = remaining > 0)
            }
        }

        _orders.update { listOf(newOrder) + it }
        clearCart()
        persist()
        return newOrder
    }

    fun acceptOrderByShopkeeper(orderId: String) {
        _orders.update { list ->
            list.map { order ->
                if (order.id == orderId && order.status == OrderStatus.PLACED) {
                    order.copy(status = OrderStatus.ACCEPTED_BY_SHOP)
                } else order
            }
        }
        persist()
    }

    fun cancelOrder(orderId: String) {
        _orders.update { list ->
            list.map { order ->
                if (order.id == orderId && (order.status == OrderStatus.PLACED || order.status == OrderStatus.ACCEPTED_BY_SHOP)) {
                    order.copy(status = OrderStatus.CANCELLED)
                } else order
            }
        }
        persist()
    }

    fun acceptOrderByRider(orderId: String) {
        val rider = _currentUser.value ?: return
        if (rider.role != UserRole.DELIVERY_PARTNER) return
        _orders.update { list ->
            list.map { order ->
                if (order.id == orderId && (order.status == OrderStatus.ACCEPTED_BY_SHOP || order.status == OrderStatus.PLACED)) {
                    order.copy(
                        status = OrderStatus.ASSIGNED_TO_RIDER,
                        deliveryPartnerId = rider.id,
                        deliveryPartnerName = rider.name
                    )
                } else order
            }
        }
        persist()
    }

    fun verifyPickupOtp(orderId: String, enteredOtp: String): Boolean {
        val clean = enteredOtp.filter { it.isDigit() }.trim()
        var success = false
        val actor = _currentUser.value
        var updatedOrder: Order? = null

        _orders.update { list ->
            list.map { order ->
                val validStatus = order.status == OrderStatus.ACCEPTED_BY_SHOP || 
                                  order.status == OrderStatus.ASSIGNED_TO_RIDER || 
                                  order.status == OrderStatus.PLACED
                if (order.id == orderId && validStatus && order.pickupOtp.filter { it.isDigit() }.trim() == clean) {
                    success = true
                    val newOrder = order.copy(
                        status = OrderStatus.PICKED_UP,
                        deliveryPartnerId = order.deliveryPartnerId ?: if (actor?.role == UserRole.DELIVERY_PARTNER) actor.id else null,
                        deliveryPartnerName = order.deliveryPartnerName ?: if (actor?.role == UserRole.DELIVERY_PARTNER) actor.name else null
                    )
                    updatedOrder = newOrder
                    newOrder
                } else order
            }
        }

        if (success) {
            persist()
            updatedOrder?.let { ord ->
                try {
                    db.collection("orders").document(ord.id).set(ord)
                } catch (_: Exception) {}
            }
        }
        return success
    }

    fun verifyDeliveryOtp(orderId: String, enteredOtp: String): Double? {
        val clean = enteredOtp.filter { it.isDigit() }.trim()
        var payoutEarned: Double? = null
        var assignedRiderId: String? = null
        var updatedOrder: Order? = null

        _orders.update { list ->
            list.map { order ->
                val validStatus = order.status == OrderStatus.PICKED_UP || 
                                  order.status == OrderStatus.ASSIGNED_TO_RIDER || 
                                  order.status == OrderStatus.ACCEPTED_BY_SHOP
                if (order.id == orderId && validStatus && order.deliveryOtp.filter { it.isDigit() }.trim() == clean) {
                    payoutEarned = order.riderPayout
                    assignedRiderId = order.deliveryPartnerId ?: _currentUser.value?.id
                    val newOrder = order.copy(status = OrderStatus.DELIVERED)
                    updatedOrder = newOrder
                    newOrder
                } else order
            }
        }

        val earned = payoutEarned
        val riderId = assignedRiderId
        if (earned != null && riderId != null) {
            _users.update { list ->
                list.map { user ->
                    if (user.id == riderId) {
                        val s = user.stats
                        val updatedStats = s.copy(
                            todayCompletedOrders = s.todayCompletedOrders + 1,
                            monthlyCompletedOrders = s.monthlyCompletedOrders + 1,
                            totalCompletedOrders = s.totalCompletedOrders + 1,
                            todayEarnings = s.todayEarnings + earned,
                            monthlyEarnings = s.monthlyEarnings + earned,
                            totalEarnings = s.totalEarnings + earned
                        )
                        val updated = user.copy(stats = updatedStats)
                        if (_currentUser.value?.id == riderId) {
                            _currentUser.value = updated
                        }
                        updated
                    } else user
                }
            }
            persist()
            updatedOrder?.let { ord ->
                try {
                    db.collection("orders").document(ord.id).set(ord)
                } catch (_: Exception) {}
            }
        }

        return payoutEarned
    }

    // ---- Shopkeeper Products & Shop ----

    fun toggleShopOpen(shopId: String) {
        _shops.update { list ->
            list.map { if (it.id == shopId) it.copy(isOpen = !it.isOpen) else it }
        }
        persist()
    }

    fun addProduct(
        shopId: String,
        name: String,
        category: String,
        price: Double,
        unit: String,
        stockQuantity: Int,
        description: String
    ): Product? {
        var shop = _shops.value.find { it.id == shopId }
        if (shop == null) {
            shop = _shops.value.firstOrNull()
            if (shop == null) {
                val newShopId = "shop_${System.currentTimeMillis()}"
                shop = Shop(
                    id = newShopId,
                    ownerId = _currentUser.value?.id ?: "owner_fallback",
                    name = _currentUser.value?.name?.let { "$it's Store" } ?: "My Store",
                    category = category.ifBlank { "Groceries" },
                    address = _currentUser.value?.address ?: "Local Address",
                    isOpen = true,
                    phone = _currentUser.value?.phone ?: "",
                    ownerName = _currentUser.value?.name ?: "Shopkeeper"
                )
                _shops.update { it + shop }
            }
        }
        val qty = stockQuantity.coerceAtLeast(0)
        val product = Product(
            id = "p_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            shopId = shop.id,
            shopName = shop.name,
            name = name.trim(),
            category = category.trim().ifBlank { "Groceries" },
            price = price,
            unit = unit.trim().ifBlank { "1 Unit" },
            inStock = qty > 0,
            stockQuantity = qty,
            description = description.trim()
        )
        _products.update { listOf(product) + it }
        persist()
        return product
    }

    fun updateProduct(
        productId: String,
        name: String,
        price: Double,
        unit: String,
        stockQuantity: Int,
        description: String
    ) {
        val qty = stockQuantity.coerceAtLeast(0)
        _products.update { list ->
            list.map { p ->
                if (p.id == productId) {
                    p.copy(
                        name = name.trim().ifBlank { p.name },
                        price = price,
                        unit = unit.trim().ifBlank { p.unit },
                        stockQuantity = qty,
                        inStock = qty > 0,
                        description = description.trim()
                    )
                } else p
            }
        }
        persist()
    }

    fun deleteProduct(productId: String) {
        _products.update { list -> list.filterNot { it.id == productId } }
        _cartItems.update { list -> list.filterNot { it.product.id == productId } }
        persist()
    }

    fun toggleProductStock(productId: String) {
        _products.update { list ->
            list.map { p ->
                if (p.id == productId) {
                    val newInStock = !p.inStock
                    val newQty = if (newInStock && p.stockQuantity == 0) 1 else p.stockQuantity
                    p.copy(inStock = newInStock, stockQuantity = newQty)
                } else p
            }
        }
        persist()
    }

    // ---- Config & Profile ----

    fun updateFeeConfig(config: PlatformFeeConfig) {
        _feeConfig.value = config
        persist()
    }

    fun toggleRiderOnline() {
        updateCurrentUser { it.copy(isOnline = !it.isOnline) }
    }

    fun updateRiderProfile(name: String, phone: String, vehicleType: String) {
        updateCurrentUser {
            it.copy(
                name = name.trim().ifBlank { it.name },
                phone = phone.trim().ifBlank { it.phone },
                vehicleType = vehicleType.trim().ifBlank { it.vehicleType }
            )
        }
    }
}
