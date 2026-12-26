package com.example.thingy.data

import kotlin.math.roundToInt

enum class UserRole(val label: String, val icon: String, val subtitle: String) {
    CUSTOMER("Customer", "🛒", "Order from local shops"),
    SHOPKEEPER("Shopkeeper", "🏪", "List stock & manage orders"),
    DELIVERY_PARTNER("Delivery Partner", "🛵", "Deliver & earn 40% share")
}

data class UserAccount(
    val id: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val name: String = "",
    val phone: String = "",
    val password: String = "",
    val address: String = "",
    val shopId: String? = null,
    val vehicleType: String = "Two-Wheeler",
    val isOnline: Boolean = true,
    val stats: DeliveryPartnerStats = DeliveryPartnerStats()
)

enum class PlatformFeeMode(val label: String) {
    FLAT("Flat ₹50"),
    PERCENTAGE("15% of Order")
}

data class PlatformFeeConfig(
    val mode: PlatformFeeMode = PlatformFeeMode.FLAT,
    val flatFee: Double = 50.0,
    val percentageFee: Double = 15.0,
    val riderSharePercent: Double = 40.0
) {
    fun calculatePlatformFee(itemsSubtotal: Double): Double {
        if (itemsSubtotal <= 0.0) return 0.0
        return when (mode) {
            PlatformFeeMode.FLAT -> flatFee
            PlatformFeeMode.PERCENTAGE -> ((itemsSubtotal * percentageFee / 100.0) * 100.0).roundToInt() / 100.0
        }
    }

    fun calculateRiderPayout(platformFee: Double): Double {
        return ((platformFee * riderSharePercent / 100.0) * 100.0).roundToInt() / 100.0
    }

    fun feeSummaryLabel(): String = when (mode) {
        PlatformFeeMode.FLAT -> "Flat ₹${flatFee.toInt()} fee"
        PlatformFeeMode.PERCENTAGE -> "${percentageFee.toInt()}% of order"
    }
}

data class Shop(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val category: String = "",
    val address: String = "",
    val rating: Double = 0.0,
    val distanceKm: Double = 0.0,
    val isOpen: Boolean = true,
    val phone: String = "",
    val ownerName: String = ""
)

data class Product(
    val id: String = "",
    val shopId: String = "",
    val shopName: String = "",
    val name: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val unit: String = "",
    val inStock: Boolean = true,
    val stockQuantity: Int = 0,
    val description: String = ""
)

data class CartItem(
    val product: Product = Product(),
    val quantity: Int = 1
)

enum class OrderStatus(val displayTitle: String, val stepIndex: Int) {
    PLACED("Order Placed", 0),
    ACCEPTED_BY_SHOP("Accepted by Shop", 1),
    ASSIGNED_TO_RIDER("Rider Assigned", 2),
    PICKED_UP("Picked Up", 3),
    DELIVERED("Delivered", 4),
    CANCELLED("Cancelled", -1)
}

data class Order(
    val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerAddress: String = "",
    val shopId: String = "",
    val shopName: String = "",
    val shopAddress: String = "",
    val items: List<CartItem> = emptyList(),
    val itemsSubtotal: Double = 0.0,
    val platformFee: Double = 0.0,
    val totalAmount: Double = 0.0,
    val riderPayout: Double = 0.0,
    val status: OrderStatus = OrderStatus.PLACED,
    val pickupOtp: String = "",
    val deliveryOtp: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val deliveryPartnerId: String? = null,
    val deliveryPartnerName: String? = null
)

data class DeliveryPartnerStats(
    val totalCompletedOrders: Int = 0,
    val todayCompletedOrders: Int = 0,
    val monthlyCompletedOrders: Int = 0,
    val todayEarnings: Double = 0.0,
    val monthlyEarnings: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val payoutPercentage: Double = 40.0
)

data class UiFeedback(
    val message: String,
    val isError: Boolean = false
)

data class AppVersionInfo(
    val versionCode: Int = 2,
    val versionName: String = "1.1",
    val apkUrl: String = "",
    val releaseNotes: String = ""
)
