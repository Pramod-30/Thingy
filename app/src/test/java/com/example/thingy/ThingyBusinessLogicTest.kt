package com.example.thingy

import com.example.thingy.data.OrderStatus
import com.example.thingy.data.PlatformFeeConfig
import com.example.thingy.data.PlatformFeeMode
import com.example.thingy.data.ThingyRepository
import com.example.thingy.data.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ThingyBusinessLogicTest {

    @Before
    fun setup() {
        ThingyRepository.resetForTesting()
    }

    @Test
    fun repositoryStartsCompletelyEmptyWithNoDummyData() {
        assertTrue(ThingyRepository.users.value.isEmpty())
        assertTrue(ThingyRepository.shops.value.isEmpty())
        assertTrue(ThingyRepository.products.value.isEmpty())
        assertTrue(ThingyRepository.orders.value.isEmpty())
        assertNull(ThingyRepository.currentUser.value)
    }

    @Test
    fun flatAndPercentageFeesCalculateCorrectRiderShare() {
        val flat = PlatformFeeConfig(mode = PlatformFeeMode.FLAT, flatFee = 50.0, riderSharePercent = 40.0)
        assertEquals(50.0, flat.calculatePlatformFee(300.0), 0.001)
        assertEquals(20.0, flat.calculateRiderPayout(50.0), 0.001)
        assertEquals(240.0, flat.calculateRiderPayout(50.0) * 12, 0.001)

        val pct = PlatformFeeConfig(mode = PlatformFeeMode.PERCENTAGE, percentageFee = 15.0, riderSharePercent = 40.0)
        assertEquals(60.0, pct.calculatePlatformFee(400.0), 0.001)
        assertEquals(24.0, pct.calculateRiderPayout(60.0), 0.001)
    }

    @Test
    fun endToEndThreeRoleAuthAndDualOtpOrderFlow() {
        // 1. Shopkeeper registers and lists a product
        val shopUser = ThingyRepository.registerShopkeeper(
            ownerName = "Ramesh",
            phone = "9876500001",
            password = "1234",
            shopName = "Corner Mart",
            category = "Groceries",
            shopAddress = "Main Street 1"
        ).getOrThrow()
        assertNotNull(shopUser.shopId)

        val product = ThingyRepository.addProduct(
            shopId = shopUser.shopId!!,
            name = "Rice 1kg",
            category = "Groceries",
            price = 80.0,
            unit = "1 kg",
            stockQuantity = 10,
            description = "Basmati rice"
        )!!
        ThingyRepository.logout()

        // 2. Customer registers, adds item, and places order
        ThingyRepository.registerCustomer("Ankit", "9876500002", "1234", "Flat 101").getOrThrow()
        ThingyRepository.addToCart(product, 2)
        val order = ThingyRepository.placeOrder("Ankit", "9876500002", "Flat 101")!!
        assertEquals(OrderStatus.PLACED, order.status)
        assertEquals(160.0, order.itemsSubtotal, 0.001)
        assertEquals(50.0, order.platformFee, 0.001)
        assertEquals(20.0, order.riderPayout, 0.001)
        assertEquals(8, ThingyRepository.products.value.first().stockQuantity)
        ThingyRepository.logout()

        // 3. Shopkeeper logs in and accepts order
        assertTrue(ThingyRepository.login("9876500001", "wrong", UserRole.SHOPKEEPER).isFailure)
        assertTrue(ThingyRepository.login("9876500001", "1234", UserRole.SHOPKEEPER).isSuccess)
        ThingyRepository.acceptOrderByShopkeeper(order.id)
        ThingyRepository.logout()

        // 4. Delivery partner registers, accepts order, verifies both OTPs, and receives ₹20 payout
        val rider = ThingyRepository.registerDeliveryPartner("Vikram", "9876500003", "1234", "Two-Wheeler").getOrThrow()
        assertEquals(0.0, rider.stats.monthlyEarnings, 0.001)

        ThingyRepository.acceptOrderByRider(order.id)
        assertFalse(ThingyRepository.verifyPickupOtp(order.id, "0000"))
        assertTrue(ThingyRepository.verifyPickupOtp(order.id, order.pickupOtp))

        assertNull(ThingyRepository.verifyDeliveryOtp(order.id, "0000"))
        val earned = ThingyRepository.verifyDeliveryOtp(order.id, order.deliveryOtp)
        assertEquals(20.0, earned!!, 0.001)

        val updatedRider = ThingyRepository.currentUser.value!!
        assertEquals(1, updatedRider.stats.todayCompletedOrders)
        assertEquals(20.0, updatedRider.stats.monthlyEarnings, 0.001)
        assertEquals(OrderStatus.DELIVERED, ThingyRepository.orders.value.first().status)
    }

    @Test
    fun duplicatePhoneWithinSameRoleIsRejected() {
        assertTrue(ThingyRepository.registerCustomer("A", "9000011111", "1234", "Addr 1").isSuccess)
        assertTrue(ThingyRepository.registerCustomer("B", "9000011111", "5678", "Addr 2").isFailure)
    }
}
