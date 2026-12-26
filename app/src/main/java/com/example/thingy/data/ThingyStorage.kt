package com.example.thingy.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PersistedThingyState(
    val users: List<UserAccount>,
    val currentUserId: String?,
    val shops: List<Shop>,
    val products: List<Product>,
    val orders: List<Order>,
    val feeConfig: PlatformFeeConfig
)

object ThingyStorage {
    private const val PREFS_NAME = "thingy_local_state"
    private const val KEY_STATE = "state_json_v2"

    fun save(context: Context, state: PersistedThingyState) {
        val root = JSONObject().apply {
            put("users", JSONArray().apply { state.users.forEach { put(it.toJson()) } })
            put("currentUserId", state.currentUserId ?: JSONObject.NULL)
            put("shops", JSONArray().apply { state.shops.forEach { put(it.toJson()) } })
            put("products", JSONArray().apply { state.products.forEach { put(it.toJson()) } })
            put("orders", JSONArray().apply { state.orders.forEach { put(it.toJson()) } })
            put("feeConfig", state.feeConfig.toJson())
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STATE, root.toString())
            .apply()
    }

    fun load(context: Context): PersistedThingyState? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_STATE, null) ?: return null
        return runCatching {
            val root = JSONObject(raw)
            val users = root.optJSONArray("users")?.toList { it.toUserAccount() } ?: emptyList()
            val currentUserId = if (root.isNull("currentUserId")) null else root.optString("currentUserId")
            val shops = root.optJSONArray("shops")?.toList { it.toShop() } ?: emptyList()
            val products = root.optJSONArray("products")?.toList { it.toProduct() } ?: emptyList()
            val orders = root.optJSONArray("orders")?.toList { it.toOrder() } ?: emptyList()
            val feeConfig = root.optJSONObject("feeConfig")?.toFeeConfig() ?: PlatformFeeConfig()

            PersistedThingyState(
                users = users,
                currentUserId = currentUserId,
                shops = shops,
                products = products,
                orders = orders,
                feeConfig = feeConfig
            )
        }.getOrNull()
    }

    private fun <T> JSONArray.toList(mapper: (JSONObject) -> T): List<T> {
        val result = ArrayList<T>(length())
        for (i in 0 until length()) {
            result.add(mapper(getJSONObject(i)))
        }
        return result
    }

    private fun UserAccount.toJson() = JSONObject().apply {
        put("id", id)
        put("role", role.name)
        put("name", name)
        put("phone", phone)
        put("password", password)
        put("address", address)
        put("shopId", shopId ?: JSONObject.NULL)
        put("vehicleType", vehicleType)
        put("isOnline", isOnline)
        put("stats", stats.toJson())
    }

    private fun JSONObject.toUserAccount() = UserAccount(
        id = getString("id"),
        role = runCatching { UserRole.valueOf(getString("role")) }.getOrDefault(UserRole.CUSTOMER),
        name = getString("name"),
        phone = getString("phone"),
        password = getString("password"),
        address = optString("address", ""),
        shopId = if (isNull("shopId")) null else optString("shopId"),
        vehicleType = optString("vehicleType", "Two-Wheeler"),
        isOnline = optBoolean("isOnline", true),
        stats = optJSONObject("stats")?.toRiderStats() ?: DeliveryPartnerStats()
    )

    private fun Shop.toJson() = JSONObject().apply {
        put("id", id)
        put("ownerId", ownerId)
        put("name", name)
        put("category", category)
        put("address", address)
        put("rating", rating)
        put("distanceKm", distanceKm)
        put("isOpen", isOpen)
        put("phone", phone)
        put("ownerName", ownerName)
    }

    private fun JSONObject.toShop() = Shop(
        id = getString("id"),
        ownerId = optString("ownerId", ""),
        name = getString("name"),
        category = getString("category"),
        address = getString("address"),
        rating = optDouble("rating", 0.0),
        distanceKm = optDouble("distanceKm", 0.0),
        isOpen = optBoolean("isOpen", true),
        phone = optString("phone", ""),
        ownerName = optString("ownerName", "")
    )

    private fun Product.toJson() = JSONObject().apply {
        put("id", id)
        put("shopId", shopId)
        put("shopName", shopName)
        put("name", name)
        put("category", category)
        put("price", price)
        put("unit", unit)
        put("inStock", inStock)
        put("stockQuantity", stockQuantity)
        put("description", description)
    }

    private fun JSONObject.toProduct() = Product(
        id = getString("id"),
        shopId = getString("shopId"),
        shopName = getString("shopName"),
        name = getString("name"),
        category = getString("category"),
        price = getDouble("price"),
        unit = getString("unit"),
        inStock = optBoolean("inStock", true),
        stockQuantity = optInt("stockQuantity", 0),
        description = optString("description", "")
    )

    private fun CartItem.toJson() = JSONObject().apply {
        put("product", product.toJson())
        put("quantity", quantity)
    }

    private fun JSONObject.toCartItem() = CartItem(
        product = getJSONObject("product").toProduct(),
        quantity = getInt("quantity")
    )

    private fun Order.toJson() = JSONObject().apply {
        put("id", id)
        put("customerId", customerId)
        put("customerName", customerName)
        put("customerPhone", customerPhone)
        put("customerAddress", customerAddress)
        put("shopId", shopId)
        put("shopName", shopName)
        put("shopAddress", shopAddress)
        put("items", JSONArray().apply { items.forEach { put(it.toJson()) } })
        put("itemsSubtotal", itemsSubtotal)
        put("platformFee", platformFee)
        put("totalAmount", totalAmount)
        put("riderPayout", riderPayout)
        put("status", status.name)
        put("pickupOtp", pickupOtp)
        put("deliveryOtp", deliveryOtp)
        put("timestamp", timestamp)
        put("deliveryPartnerId", deliveryPartnerId ?: JSONObject.NULL)
        put("deliveryPartnerName", deliveryPartnerName ?: JSONObject.NULL)
    }

    private fun JSONObject.toOrder() = Order(
        id = getString("id"),
        customerId = getString("customerId"),
        customerName = getString("customerName"),
        customerPhone = getString("customerPhone"),
        customerAddress = getString("customerAddress"),
        shopId = getString("shopId"),
        shopName = getString("shopName"),
        shopAddress = getString("shopAddress"),
        items = getJSONArray("items").toList { it.toCartItem() },
        itemsSubtotal = getDouble("itemsSubtotal"),
        platformFee = getDouble("platformFee"),
        totalAmount = getDouble("totalAmount"),
        riderPayout = getDouble("riderPayout"),
        status = runCatching { OrderStatus.valueOf(getString("status")) }.getOrDefault(OrderStatus.PLACED),
        pickupOtp = getString("pickupOtp"),
        deliveryOtp = getString("deliveryOtp"),
        timestamp = optLong("timestamp", System.currentTimeMillis()),
        deliveryPartnerId = if (isNull("deliveryPartnerId")) null else optString("deliveryPartnerId"),
        deliveryPartnerName = if (isNull("deliveryPartnerName")) null else optString("deliveryPartnerName")
    )

    private fun DeliveryPartnerStats.toJson() = JSONObject().apply {
        put("totalCompletedOrders", totalCompletedOrders)
        put("todayCompletedOrders", todayCompletedOrders)
        put("monthlyCompletedOrders", monthlyCompletedOrders)
        put("todayEarnings", todayEarnings)
        put("monthlyEarnings", monthlyEarnings)
        put("totalEarnings", totalEarnings)
        put("payoutPercentage", payoutPercentage)
    }

    private fun JSONObject.toRiderStats() = DeliveryPartnerStats(
        totalCompletedOrders = optInt("totalCompletedOrders", 0),
        todayCompletedOrders = optInt("todayCompletedOrders", 0),
        monthlyCompletedOrders = optInt("monthlyCompletedOrders", 0),
        todayEarnings = optDouble("todayEarnings", 0.0),
        monthlyEarnings = optDouble("monthlyEarnings", 0.0),
        totalEarnings = optDouble("totalEarnings", 0.0),
        payoutPercentage = optDouble("payoutPercentage", 40.0)
    )

    private fun PlatformFeeConfig.toJson() = JSONObject().apply {
        put("mode", mode.name)
        put("flatFee", flatFee)
        put("percentageFee", percentageFee)
        put("riderSharePercent", riderSharePercent)
    }

    private fun JSONObject.toFeeConfig() = PlatformFeeConfig(
        mode = runCatching { PlatformFeeMode.valueOf(optString("mode", PlatformFeeMode.FLAT.name)) }
            .getOrDefault(PlatformFeeMode.FLAT),
        flatFee = optDouble("flatFee", 50.0),
        percentageFee = optDouble("percentageFee", 15.0),
        riderSharePercent = optDouble("riderSharePercent", 40.0)
    )
}
