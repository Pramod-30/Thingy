package com.example.thingy.ui.shopkeeper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.thingy.data.Shop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thingy.data.Order
import com.example.thingy.data.OrderStatus
import com.example.thingy.data.Product
import com.example.thingy.ui.ThingyViewModel
import com.example.thingy.ui.components.CategoryAvatar
import com.example.thingy.ui.components.EmptyStateCard
import com.example.thingy.ui.components.FeedbackBanner
import com.example.thingy.ui.components.OrderStepTracker
import com.example.thingy.ui.components.OtpInputRow
import com.example.thingy.ui.components.StatusPill
import com.example.thingy.ui.components.ThingyTextField
import com.example.thingy.ui.components.formatRupees
import com.example.thingy.ui.theme.ThingyColors

@Composable
fun ShopkeeperDashboardScreen(viewModel: ThingyViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val shops by viewModel.shops.collectAsState()
    val allOrders by viewModel.orders.collectAsState()
    val allProducts by viewModel.products.collectAsState()
    val feedback by viewModel.feedback.collectAsState()

    val myShop = remember(shops, currentUser?.shopId) {
        shops.find { it.id == currentUser?.shopId }
    }
    val shopOrders = remember(allOrders, myShop?.id) {
        if (myShop == null) emptyList() else allOrders.filter { it.shopId == myShop.id }
    }
    val shopProducts = remember(allProducts, myShop?.id) {
        if (myShop == null) emptyList() else allProducts.filter { it.shopId == myShop.id }
    }

    val pendingCount = shopOrders.count { it.status == OrderStatus.PLACED }
    val awaitingOtpCount = shopOrders.count {
        it.status == OrderStatus.ACCEPTED_BY_SHOP || it.status == OrderStatus.ASSIGNED_TO_RIDER
    }
    val completedSales = shopOrders.filter { it.status == OrderStatus.DELIVERED }.sumOf { it.itemsSubtotal }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (myShop != null) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ThingyColors.SurfaceElevated),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(ThingyColors.Primary, ThingyColors.Cyan)),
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
                                    text = myShop.name,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ThingyColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${myShop.ownerName} • ${myShop.address}",
                                    fontSize = 11.sp,
                                    color = ThingyColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Switch(
                                    checked = myShop.isOpen,
                                    onCheckedChange = { viewModel.toggleShopOpen(myShop.id) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = ThingyColors.Emerald
                                    )
                                )
                                Text(
                                    text = if (myShop.isOpen) "OPEN" else "CLOSED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (myShop.isOpen) ThingyColors.EmeraldLight else ThingyColors.Danger
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MetricBadge("Pending", "$pendingCount", ThingyColors.Amber)
                            MetricBadge("Awaiting OTP", "$awaitingOtpCount", ThingyColors.Cyan)
                            MetricBadge("Listed Items", "${shopProducts.size}", ThingyColors.PrimaryLight)
                            MetricBadge("Sales Done", formatRupees(completedSales), ThingyColors.EmeraldLight)
                        }
                    }
                }
            }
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

        item {
            Text(
                text = "Incoming & Active Orders (${shopOrders.size})",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = ThingyColors.TextPrimary
            )
        }

        if (shopOrders.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "📦",
                    title = "No orders yet",
                    subtitle = if (shopProducts.isEmpty()) {
                        "Go to the Inventory tab to list your products so nearby customers can order from your shop."
                    } else {
                        "Customer orders for ${myShop?.name ?: "your shop"} will appear here live."
                    }
                )
            }
        } else {
            items(shopOrders, key = { it.id }) { order ->
                ShopkeeperOrderCard(
                    order = order,
                    onAccept = { viewModel.acceptOrderByShopkeeper(order.id) },
                    onReject = { viewModel.cancelOrder(order.id) },
                    onVerifyPickupOtp = { otp -> viewModel.verifyPickupOtp(order.id, otp) }
                )
            }
        }
    }
}

@Composable
fun ShopkeeperOrderCard(
    order: Order,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onVerifyPickupOtp: (String) -> Boolean
) {
    var enteredOtp by remember(order.id) { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ThingyColors.Surface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(ThingyColors.BorderBright, ThingyColors.Border)),
            width = 1.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order #${order.id}",
                    fontWeight = FontWeight.ExtraBold,
                    color = ThingyColors.TextPrimary,
                    fontSize = 15.sp
                )
                StatusPill(status = order.status)
            }

            Spacer(modifier = Modifier.height(10.dp))
            OrderStepTracker(status = order.status)
            Spacer(modifier = Modifier.height(10.dp))

            Text("Customer: ${order.customerName} • ${order.customerPhone}", fontSize = 12.sp, color = ThingyColors.TextSecondary)
            Text("Drop Address: ${order.customerAddress}", fontSize = 11.sp, color = ThingyColors.TextMuted)
            order.deliveryPartnerName?.let {
                Text("🛵 Rider Assigned: $it", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ThingyColors.Cyan)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ThingyColors.Border)

            order.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "• ${item.product.name} ×${item.quantity}",
                        fontSize = 12.sp,
                        color = ThingyColors.TextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatRupees(item.product.price * item.quantity),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ThingyColors.EmeraldLight
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Shop Payout: ${formatRupees(order.itemsSubtotal)}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ThingyColors.EmeraldLight
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (order.status) {
                OrderStatus.PLACED -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onReject,
                            modifier = Modifier.weight(0.4f),
                            shape = RoundedCornerShape(14.dp),
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = Brush.horizontalGradient(listOf(ThingyColors.Danger, ThingyColors.Danger))
                            )
                        ) {
                            Text("Reject", color = ThingyColors.Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onAccept,
                            modifier = Modifier.weight(0.6f),
                            colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Emerald),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Accept Order →", color = Color(0xFF04261C), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                    }
                }
                OrderStatus.ACCEPTED_BY_SHOP, OrderStatus.ASSIGNED_TO_RIDER -> {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ThingyColors.SurfaceDeep),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.horizontalGradient(listOf(ThingyColors.Cyan, ThingyColors.Primary)),
                            width = 1.dp
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "🔐 PICKUP OTP HANDOFF",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThingyColors.Cyan,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Pickup OTP: ${order.pickupOtp}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "Confirm this 4-digit OTP with the Delivery Partner before handing over the order.",
                                fontSize = 10.sp,
                                color = ThingyColors.TextMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OtpInputRow(
                                otp = enteredOtp,
                                onOtpChange = { enteredOtp = it },
                                placeholder = "Enter Pickup OTP",
                                buttonLabel = "Confirm",
                                buttonColor = ThingyColors.Primary,
                                onVerify = {
                                    if (onVerifyPickupOtp(enteredOtp)) enteredOtp = ""
                                }
                            )
                        }
                    }
                }
                OrderStatus.PICKED_UP -> {
                    Text(
                        text = "✅ Handed over to ${order.deliveryPartnerName ?: "Rider"} • Out for customer delivery",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThingyColors.Cyan
                    )
                }
                OrderStatus.DELIVERED -> {
                    Text(
                        text = "🎉 Delivered & Customer OTP verified",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThingyColors.EmeraldLight
                    )
                }
                OrderStatus.CANCELLED -> {
                    Text(
                        text = "Cancelled",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThingyColors.Danger
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductEditorDialog(
    initialProduct: Product?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, price: String, unit: String, stock: String, desc: String) -> Boolean
) {
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var category by remember { mutableStateOf(initialProduct?.category ?: "Groceries") }
    var price by remember { mutableStateOf(initialProduct?.price?.toString()?.removeSuffix(".0") ?: "") }
    var unit by remember { mutableStateOf(initialProduct?.unit ?: "1 Pack") }
    var stock by remember { mutableStateOf(initialProduct?.stockQuantity?.toString() ?: "10") }
    var description by remember { mutableStateOf(initialProduct?.description ?: "") }

    val quickCategories = listOf("Groceries", "Vegetables", "Dairy", "Medicines", "Electronics", "Stationary")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ThingyColors.Surface,
        title = {
            Text(
                text = if (initialProduct == null) "List New Product" else "Edit Product",
                fontWeight = FontWeight.Bold,
                color = ThingyColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ThingyTextField(name, { name = it }, "Product Name *", modifier = Modifier.fillMaxWidth())
                if (initialProduct == null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickCategories) { cat ->
                            val selected = cat.equals(category, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) ThingyColors.Primary else ThingyColors.SurfaceDeep)
                                    .border(1.dp, if (selected) ThingyColors.Cyan else ThingyColors.Border, RoundedCornerShape(10.dp))
                                    .clickable { category = cat }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(cat, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThingyTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = "Price (₹) *",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                    ThingyTextField(
                        value = stock,
                        onValueChange = { stock = it.filter { ch -> ch.isDigit() } },
                        label = "Stock Qty",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
                ThingyTextField(unit, { unit = it }, "Unit (e.g. 1 kg, 500ml)", modifier = Modifier.fillMaxWidth())
                ThingyTextField(description, { description = it }, "Description", singleLine = false, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { if (onSave(name, category, price, unit, stock, description)) onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Emerald)
            ) {
                Text(
                    text = if (initialProduct == null) "List Item" else "Save",
                    color = Color(0xFF04261C),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ThingyColors.TextSecondary)
            }
        }
    )
}

@Composable
fun ShopkeeperInventoryScreen(viewModel: ThingyViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val shops by viewModel.shops.collectAsState()
    val allProducts by viewModel.products.collectAsState()
    val feedback by viewModel.feedback.collectAsState()

    var showAddProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }

    val activeShop = remember(shops, currentUser?.shopId, currentUser) {
        shops.find { it.id == currentUser?.shopId } ?: shops.firstOrNull() ?: Shop(
            id = "shop_fallback_${currentUser?.id ?: "default"}",
            ownerId = currentUser?.id ?: "owner",
            name = currentUser?.name?.let { "$it's Store" } ?: "My Store",
            category = "Groceries",
            address = currentUser?.address ?: "Local Address",
            isOpen = true,
            phone = currentUser?.phone ?: "",
            ownerName = currentUser?.name ?: "Shopkeeper"
        )
    }
    val shopProducts = remember(allProducts, activeShop.id) {
        allProducts.filter { it.shopId == activeShop.id }
    }
    val stockValue = shopProducts.sumOf { it.price * it.stockQuantity }

    if (showAddProductDialog) {
        ProductEditorDialog(
            initialProduct = null,
            onDismiss = { showAddProductDialog = false },
            onSave = { name, cat, price, unit, stock, desc ->
                viewModel.addProduct(activeShop.id, name, cat, price, unit, stock, desc)
            }
        )
    }

    editingProduct?.let { target ->
        ProductEditorDialog(
            initialProduct = target,
            onDismiss = { editingProduct = null },
            onSave = { name, _, price, unit, stock, desc ->
                viewModel.updateProduct(target.id, name, price, unit, stock, desc)
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Inventory • ${activeShop.name}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ThingyColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${shopProducts.size} items • Stock value ${formatRupees(stockValue)}",
                        fontSize = 11.sp,
                        color = ThingyColors.EmeraldLight
                    )
                }
                Button(
                    onClick = { showAddProductDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Primary),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("+ Add Item", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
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

        if (shopProducts.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "📋",
                    title = "No products listed yet",
                    subtitle = "Add your shop's products so local customers can browse and place orders.",
                    actionLabel = "Add First Product",
                    onAction = { showAddProductDialog = true }
                )
            }
        } else {
            items(shopProducts, key = { it.id }) { product ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ThingyColors.Surface),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(ThingyColors.Border, ThingyColors.Border)),
                        width = 1.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryAvatar(category = product.category, size = 46.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                fontWeight = FontWeight.Bold,
                                color = ThingyColors.TextPrimary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatRupees(product.price)} / ${product.unit}",
                                color = ThingyColors.EmeraldLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (product.inStock) "${product.stockQuantity} in stock" else "Out of stock",
                                    fontSize = 10.sp,
                                    color = if (product.inStock) ThingyColors.Cyan else ThingyColors.Danger,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Edit",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ThingyColors.PrimaryLight,
                                    modifier = Modifier.clickable { editingProduct = product }
                                )
                                Text(
                                    text = "Remove",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ThingyColors.Danger,
                                    modifier = Modifier.clickable {
                                        viewModel.deleteProduct(product.id, product.name)
                                    }
                                )
                            }
                        }

                        Switch(
                            checked = product.inStock,
                            onCheckedChange = { viewModel.toggleProductStock(product.id) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ThingyColors.Emerald
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(text = label, fontSize = 9.sp, color = ThingyColors.TextSecondary)
    }
}
