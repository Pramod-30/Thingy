package com.example.thingy.ui.delivery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thingy.data.DeliveryPartnerStats
import com.example.thingy.data.Order
import com.example.thingy.data.OrderStatus
import com.example.thingy.data.PlatformFeeMode
import com.example.thingy.ui.ThingyViewModel
import com.example.thingy.ui.components.EmptyStateCard
import com.example.thingy.ui.components.FeedbackBanner
import com.example.thingy.ui.components.OrderStepTracker
import com.example.thingy.ui.components.OtpInputRow
import com.example.thingy.ui.components.PorterComingSoonCard
import com.example.thingy.ui.components.StatusPill
import com.example.thingy.ui.components.ThingyTextField
import com.example.thingy.ui.components.formatRupees
import com.example.thingy.ui.theme.ThingyColors
import kotlin.math.roundToInt

@Composable
fun DeliveryPartnerDashboardScreen(viewModel: ThingyViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val feeConfig by viewModel.feeConfig.collectAsState()
    val feedback by viewModel.feedback.collectAsState()

    val riderStats = currentUser?.stats ?: DeliveryPartnerStats()
    val riderId = currentUser?.id

    var showProfileDialog by remember { mutableStateOf(false) }
    var projectedOrdersPerDay by remember { mutableFloatStateOf(12f) }

    val availableOrders = orders.filter {
        it.status == OrderStatus.ACCEPTED_BY_SHOP || it.status == OrderStatus.PLACED
    }
    val activeOrders = orders.filter {
        it.deliveryPartnerId == riderId &&
            (it.status == OrderStatus.ASSIGNED_TO_RIDER || it.status == OrderStatus.PICKED_UP)
    }
    val completedOrders = orders.filter {
        it.deliveryPartnerId == riderId && it.status == OrderStatus.DELIVERED
    }

    val samplePayoutPerOrder = when (feeConfig.mode) {
        PlatformFeeMode.FLAT -> feeConfig.calculateRiderPayout(feeConfig.flatFee)
        PlatformFeeMode.PERCENTAGE -> feeConfig.calculateRiderPayout(feeConfig.calculatePlatformFee(300.0))
    }

    if (showProfileDialog && currentUser != null) {
        var name by remember { mutableStateOf(currentUser?.name ?: "") }
        var phone by remember { mutableStateOf(currentUser?.phone ?: "") }
        var vehicle by remember { mutableStateOf(currentUser?.vehicleType ?: "") }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = ThingyColors.Surface,
            title = { Text("Delivery Partner Profile", fontWeight = FontWeight.Bold, color = ThingyColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThingyTextField(name, { name = it }, "Full Name", modifier = Modifier.fillMaxWidth())
                    ThingyTextField(phone, { phone = it }, "Phone Number", keyboardType = KeyboardType.Phone, modifier = Modifier.fillMaxWidth())
                    ThingyTextField(vehicle, { vehicle = it }, "Vehicle (Two-Wheeler / EV / Bicycle)", modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateRiderProfile(name, phone, vehicle)
                        showProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Emerald)
                ) {
                    Text("Save", color = Color(0xFF04261C), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Cancel", color = ThingyColors.TextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Rider Earnings & Online Banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ThingyColors.SurfaceElevated),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.horizontalGradient(listOf(ThingyColors.Emerald, ThingyColors.Cyan)),
                    width = 1.5.dp
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🛵 ${currentUser?.name ?: "Delivery Partner"}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ThingyColors.TextPrimary
                            )
                            Text(
                                text = "${currentUser?.vehicleType ?: "Two-Wheeler"} • Edit Profile",
                                fontSize = 11.sp,
                                color = ThingyColors.Cyan,
                                modifier = Modifier.clickable { showProfileDialog = true }
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Switch(
                                checked = currentUser?.isOnline ?: true,
                                onCheckedChange = { viewModel.toggleRiderOnline() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = ThingyColors.Emerald
                                )
                            )
                            Text(
                                text = if (currentUser?.isOnline == true) "ONLINE" else "OFFLINE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (currentUser?.isOnline == true) ThingyColors.EmeraldLight else ThingyColors.Danger
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        RiderStatTile("Today Orders", "${riderStats.todayCompletedOrders}", ThingyColors.Amber)
                        RiderStatTile("Today Earned", formatRupees(riderStats.todayEarnings), ThingyColors.Cyan)
                        RiderStatTile("Month Payout", formatRupees(riderStats.monthlyEarnings), ThingyColors.EmeraldLight)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ThingyColors.SurfaceDeep)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "💰 40% Rider Share • Credited to your account at month end (${riderStats.monthlyCompletedOrders} completed this month).",
                            fontSize = 11.sp,
                            color = ThingyColors.TextSecondary
                        )
                    }
                }
            }
        }

        // Earnings Estimator
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ThingyColors.Surface),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.horizontalGradient(listOf(ThingyColors.BorderBright, ThingyColors.Border)),
                    width = 1.dp
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val dailyOrders = projectedOrdersPerDay.roundToInt()
                    val dailyIncome = dailyOrders * samplePayoutPerOrder
                    val monthlyIncome = dailyIncome * 30

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Earnings Estimator", fontWeight = FontWeight.Bold, color = ThingyColors.TextPrimary, fontSize = 13.sp)
                        Text("$dailyOrders orders/day", fontWeight = FontWeight.ExtraBold, color = ThingyColors.Cyan, fontSize = 12.sp)
                    }

                    Slider(
                        value = projectedOrdersPerDay,
                        onValueChange = { projectedOrdersPerDay = it },
                        valueRange = 5f..25f,
                        steps = 19,
                        colors = SliderDefaults.colors(
                            thumbColor = ThingyColors.Cyan,
                            activeTrackColor = ThingyColors.Primary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Daily: ${formatRupees(dailyIncome)} (${formatRupees(samplePayoutPerOrder)}/order)",
                            fontSize = 11.sp,
                            color = ThingyColors.TextSecondary
                        )
                        Text(
                            text = "Monthly: ${formatRupees(monthlyIncome)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ThingyColors.EmeraldLight
                        )
                    }
                }
            }
        }

        // Porter Coming Soon Banner for Delivery Partner
        item {
            PorterComingSoonCard(
                subtitle = "Earn extra on point-to-point local parcel deliveries — launching soon."
            )
        }

        feedback?.let {
            item {
                FeedbackBanner(
                    message = it.message,
                    isError = it.isError,
                    onDismiss = { viewModel.clearFeedback() }
                )
            }
        }

        if (activeOrders.isNotEmpty()) {
            item {
                Text(
                    "Active Deliveries (${activeOrders.size})",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = ThingyColors.TextPrimary
                )
            }
            items(activeOrders, key = { "active_${it.id}" }) { order ->
                ActiveDeliveryRiderCard(
                    order = order,
                    onVerifyPickup = { otp -> viewModel.verifyPickupOtp(order.id, otp) },
                    onVerifyDelivery = { otp -> viewModel.verifyDeliveryOtp(order.id, otp) }
                )
            }
        }

        item {
            Text(
                "Available Shop Orders (${availableOrders.size})",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = ThingyColors.TextPrimary
            )
        }

        if (availableOrders.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "🛵",
                    title = "No open orders right now",
                    subtitle = "Stay online — when a customer places an order with a local shop, it will appear here immediately."
                )
            }
        } else {
            items(availableOrders, key = { "avail_${it.id}" }) { order ->
                AvailableOrderRiderCard(
                    order = order,
                    onAccept = { viewModel.acceptOrderByRider(order.id) }
                )
            }
        }

        if (completedOrders.isNotEmpty()) {
            item {
                Text(
                    "Completed Deliveries (${completedOrders.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ThingyColors.TextPrimary
                )
            }
            items(completedOrders, key = { "done_${it.id}" }) { order ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ThingyColors.SurfaceDeep),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(ThingyColors.Border, ThingyColors.Border)),
                        width = 1.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Order #${order.id}", fontWeight = FontWeight.Bold, color = ThingyColors.TextPrimary, fontSize = 13.sp)
                            Text("${order.shopName} → ${order.customerName}", color = ThingyColors.TextMuted, fontSize = 11.sp, maxLines = 1)
                        }
                        Text("+${formatRupees(order.riderPayout)}", fontWeight = FontWeight.ExtraBold, color = ThingyColors.EmeraldLight, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveDeliveryRiderCard(
    order: Order,
    onVerifyPickup: (String) -> Boolean,
    onVerifyDelivery: (String) -> Boolean
) {
    var pickupInputOtp by remember(order.id) { mutableStateOf("") }
    var deliveryInputOtp by remember(order.id) { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ThingyColors.Surface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(ThingyColors.Primary, ThingyColors.Cyan)),
            width = 1.5.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Order #${order.id}", fontWeight = FontWeight.ExtraBold, color = ThingyColors.TextPrimary, fontSize = 15.sp)
                Text("Earn ${formatRupees(order.riderPayout)}", fontWeight = FontWeight.ExtraBold, color = ThingyColors.EmeraldLight, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))
            OrderStepTracker(status = order.status)
            Spacer(modifier = Modifier.height(10.dp))

            Text("📍 Pickup: ${order.shopName} — ${order.shopAddress}", color = ThingyColors.Cyan, fontSize = 12.sp)
            Text("🏠 Drop: ${order.customerName} (${order.customerPhone}) — ${order.customerAddress}", color = ThingyColors.Pink, fontSize = 12.sp)

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ThingyColors.Border)

            if (order.status == OrderStatus.ASSIGNED_TO_RIDER) {
                Text("STEP 1: Verify Pickup OTP with Shopkeeper", fontWeight = FontWeight.Bold, color = ThingyColors.TextPrimary, fontSize = 12.sp)
                Text("Ask ${order.shopName} for the 4-digit Pickup OTP after inspecting the items.", fontSize = 10.sp, color = ThingyColors.TextMuted)
                Spacer(modifier = Modifier.height(8.dp))
                OtpInputRow(
                    otp = pickupInputOtp,
                    onOtpChange = { pickupInputOtp = it },
                    placeholder = "Enter Pickup OTP",
                    buttonLabel = "Pickup",
                    buttonColor = ThingyColors.Primary,
                    onVerify = { if (onVerifyPickup(pickupInputOtp)) pickupInputOtp = "" }
                )
            } else if (order.status == OrderStatus.PICKED_UP) {
                Text("STEP 2: Verify Delivery OTP with Customer", fontWeight = FontWeight.Bold, color = ThingyColors.TextPrimary, fontSize = 12.sp)
                Text("Ask ${order.customerName} for the 4-digit Delivery OTP upon handover.", fontSize = 10.sp, color = ThingyColors.TextMuted)
                Spacer(modifier = Modifier.height(8.dp))
                OtpInputRow(
                    otp = deliveryInputOtp,
                    onOtpChange = { deliveryInputOtp = it },
                    placeholder = "Enter Delivery OTP",
                    buttonLabel = "Deliver",
                    buttonColor = ThingyColors.Emerald,
                    onVerify = { if (onVerifyDelivery(deliveryInputOtp)) deliveryInputOtp = "" }
                )
            }
        }
    }
}

@Composable
fun AvailableOrderRiderCard(
    order: Order,
    onAccept: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ThingyColors.Surface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(ThingyColors.BorderBright, ThingyColors.Border)),
            width = 1.dp
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Order #${order.id}", fontWeight = FontWeight.Bold, color = ThingyColors.TextPrimary, fontSize = 14.sp)
                    StatusPill(status = order.status)
                }
                Text("Earn ${formatRupees(order.riderPayout)}", fontWeight = FontWeight.ExtraBold, color = ThingyColors.EmeraldLight, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("📍 Pickup: ${order.shopName} (${order.shopAddress})", color = ThingyColors.TextSecondary, fontSize = 12.sp)
            Text("🏠 Drop: ${order.customerAddress}", color = ThingyColors.TextMuted, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onAccept,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Primary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Accept Delivery Task →", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun RiderStatTile(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(text = label, fontSize = 10.sp, color = ThingyColors.TextSecondary)
    }
}
