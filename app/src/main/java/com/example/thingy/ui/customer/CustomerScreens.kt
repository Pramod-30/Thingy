package com.example.thingy.ui.customer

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thingy.data.CartItem
import com.example.thingy.data.Order
import com.example.thingy.data.OrderStatus
import com.example.thingy.data.PlatformFeeMode
import com.example.thingy.data.Product
import com.example.thingy.data.Shop
import com.example.thingy.ui.ThingyViewModel
import com.example.thingy.ui.components.CategoryAvatar
import com.example.thingy.ui.components.EmptyStateCard
import com.example.thingy.ui.components.FeedbackBanner
import com.example.thingy.ui.components.OrderStepTracker
import com.example.thingy.ui.components.PorterComingSoonCard
import com.example.thingy.ui.components.QuantityStepper
import com.example.thingy.ui.components.StatusPill
import com.example.thingy.ui.components.ThingyTextField
import com.example.thingy.ui.components.categoryEmoji
import com.example.thingy.ui.components.formatRupees
import com.example.thingy.ui.theme.ThingyColors

@Composable
fun CustomerHomeScreen(
    viewModel: ThingyViewModel,
    onNavigateToCart: () -> Unit
) {
    val shops by viewModel.shops.collectAsState()
    val products by viewModel.filteredProducts.collectAsState()
    val allProducts by viewModel.products.collectAsState()
    val selectedShopId by viewModel.selectedShopId.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val feeConfig by viewModel.feeConfig.collectAsState()
    val feedback by viewModel.feedback.collectAsState()
    val conflictPair by viewModel.pendingCartConflictProduct.collectAsState()

    var inspectedProduct by remember { mutableStateOf<Product?>(null) }

    val cartQtyMap = remember(cartItems) {
        cartItems.associate { it.product.id to it.quantity }
    }
    val shopOpenMap = remember(shops) {
        shops.associate { it.id to it.isOpen }
    }

    val categories = listOf(
        "All" to "✨",
        "Groceries" to "🛍️",
        "Vegetables" to "🥦",
        "Medicines" to "💊",
        "Electronics" to "🔌",
        "Stationary" to "📓"
    )

    conflictPair?.let { (incomingProduct, existingShopName) ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissCartConflict() },
            containerColor = ThingyColors.Surface,
            title = {
                Text("Replace cart items?", fontWeight = FontWeight.Bold, color = ThingyColors.TextPrimary)
            },
            text = {
                Text(
                    "Your cart has items from $existingShopName. Switch to ${incomingProduct.shopName} to avoid paying two delivery fees?",
                    color = ThingyColors.TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmReplaceCart() },
                    colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Primary)
                ) {
                    Text("Replace Cart", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissCartConflict() }) {
                    Text("Keep Current", color = ThingyColors.TextSecondary)
                }
            }
        )
    }

    inspectedProduct?.let { product ->
        val shop = shops.find { it.id == product.shopId }
        val inCartQty = cartQtyMap[product.id] ?: 0
        val canOrder = product.inStock && (shop?.isOpen != false)
        AlertDialog(
            onDismissRequest = { inspectedProduct = null },
            containerColor = ThingyColors.Surface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CategoryAvatar(category = product.category, size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThingyColors.TextPrimary
                        )
                        Text(
                            text = "${product.shopName} • ${shop?.address ?: ""}",
                            fontSize = 11.sp,
                            color = ThingyColors.Cyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = product.description.ifBlank { "Listed directly by ${product.shopName}." },
                        fontSize = 13.sp,
                        color = ThingyColors.TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatRupees(product.price)} / ${product.unit}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ThingyColors.EmeraldLight
                        )
                        Text(
                            text = when {
                                shop?.isOpen == false -> "Shop Closed"
                                !product.inStock -> "Out of Stock"
                                else -> "${product.stockQuantity} in stock"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canOrder) ThingyColors.Amber else ThingyColors.Danger
                        )
                    }
                    Text(
                        text = "Delivery: ${feeConfig.feeSummaryLabel()} • Dual-OTP verified handoff",
                        fontSize = 11.sp,
                        color = ThingyColors.TextMuted
                    )
                }
            },
            confirmButton = {
                if (inCartQty > 0) {
                    QuantityStepper(
                        quantity = inCartQty,
                        onIncrease = { viewModel.updateCartQuantity(product.id, inCartQty + 1) },
                        onDecrease = { viewModel.updateCartQuantity(product.id, inCartQty - 1) }
                    )
                } else {
                    Button(
                        onClick = {
                            viewModel.addToCart(product, 1)
                            inspectedProduct = null
                        },
                        enabled = canOrder,
                        colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Primary)
                    ) {
                        Text(if (canOrder) "Add to Cart" else "Unavailable", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { inspectedProduct = null }) {
                    Text("Close", color = ThingyColors.TextSecondary)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            feedback?.let {
                FeedbackBanner(
                    message = it.message,
                    isError = it.isError,
                    onDismiss = { viewModel.clearFeedback() },
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            // Porter Coming Soon banner for Customers
            PorterComingSoonCard(
                subtitle = "Send keys, documents & packages within city limits — launching soon.",
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = {
                    Text("Search local items or shops...", color = ThingyColors.TextMuted, fontSize = 13.sp)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        Text(
                            text = "✕",
                            color = ThingyColors.TextSecondary,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clickable { viewModel.setSearchQuery("") }
                                .padding(horizontal = 12.dp)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ThingyColors.Cyan,
                    unfocusedBorderColor = ThingyColors.Border,
                    focusedContainerColor = ThingyColors.Surface,
                    unfocusedContainerColor = ThingyColors.Surface,
                    focusedTextColor = ThingyColors.TextPrimary,
                    unfocusedTextColor = ThingyColors.TextPrimary,
                    cursorColor = ThingyColors.Cyan
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 6.dp)
            ) {
                items(categories) { (cat, emoji) ->
                    val isSelected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSelected) Brush.linearGradient(listOf(ThingyColors.Primary, ThingyColors.PrimaryLight))
                                else Brush.linearGradient(listOf(ThingyColors.SurfaceElevated, ThingyColors.SurfaceElevated))
                            )
                            .border(
                                1.dp,
                                if (isSelected) ThingyColors.Cyan.copy(alpha = 0.5f) else ThingyColors.Border,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.selectCategory(cat) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "$emoji $cat",
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else ThingyColors.TextSecondary
                        )
                    }
                }
            }

            if (shops.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Registered Local Shops (${shops.size})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThingyColors.TextPrimary
                    )
                    if (selectedShopId != null) {
                        Text(
                            text = "Show All ✕",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ThingyColors.Cyan,
                            modifier = Modifier.clickable { viewModel.selectShop(null) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(shops, key = { it.id }) { shop ->
                        ShopCardItem(
                            shop = shop,
                            isSelected = shop.id == selectedShopId,
                            onSelect = {
                                if (selectedShopId == shop.id) viewModel.selectShop(null)
                                else viewModel.selectShop(shop.id)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val activeShop = shops.find { it.id == selectedShopId }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activeShop?.name ?: "Available Locally (${products.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ThingyColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = feeConfig.feeSummaryLabel(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ThingyColors.EmeraldLight
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (allProducts.isEmpty()) {
                EmptyStateCard(
                    emoji = "🏪",
                    title = "No local products listed yet",
                    subtitle = "Products will appear here live as soon as nearby shopkeepers register, log in, and list their stock."
                )
            } else if (products.isEmpty()) {
                EmptyStateCard(
                    emoji = "🔍",
                    title = "No matching items",
                    subtitle = "Try clearing your search or selecting another local shop.",
                    actionLabel = "Reset Filters",
                    onAction = {
                        viewModel.setSearchQuery("")
                        viewModel.selectCategory("All")
                        viewModel.selectShop(null)
                    }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = if (cartItems.isNotEmpty()) 96.dp else 20.dp)
                ) {
                    items(products, key = { it.id }) { product ->
                        val isShopOpen = shopOpenMap[product.shopId] ?: true
                        ProductGridItem(
                            product = product,
                            isShopOpen = isShopOpen,
                            quantityInCart = cartQtyMap[product.id] ?: 0,
                            onCardClick = { inspectedProduct = product },
                            onAddToCart = { viewModel.addToCart(product, 1) },
                            onIncrease = {
                                viewModel.updateCartQuantity(product.id, (cartQtyMap[product.id] ?: 0) + 1)
                            },
                            onDecrease = {
                                viewModel.updateCartQuantity(product.id, (cartQtyMap[product.id] ?: 0) - 1)
                            }
                        )
                    }
                }
            }
        }

        if (cartItems.isNotEmpty()) {
            val totalCount = cartItems.sumOf { it.quantity }
            val subtotal = cartItems.sumOf { it.product.price * it.quantity }
            val fee = feeConfig.calculatePlatformFee(subtotal)
            val shopName = cartItems.first().product.shopName

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(22.dp),
                color = ThingyColors.Primary,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToCart() }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$totalCount item${if (totalCount > 1) "s" else ""} • $shopName",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE7E4FF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatRupees(subtotal + fee)} (incl. ${formatRupees(fee)} fee)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ThingyColors.Emerald)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "View Cart →",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF04261C)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShopCardItem(
    shop: Shop,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(196.dp)
            .clickable { onSelect() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF2B2754) else ThingyColors.Surface
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = if (isSelected) Brush.horizontalGradient(listOf(ThingyColors.Cyan, ThingyColors.Primary))
            else Brush.horizontalGradient(listOf(ThingyColors.Border, ThingyColors.Border)),
            width = if (isSelected) 1.5.dp else 1.dp
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = categoryEmoji(shop.category), fontSize = 18.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (shop.isOpen) ThingyColors.Emerald.copy(alpha = 0.16f)
                            else ThingyColors.Danger.copy(alpha = 0.16f)
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (shop.isOpen) "OPEN" else "CLOSED",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (shop.isOpen) ThingyColors.EmeraldLight else ThingyColors.Danger
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = shop.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ThingyColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = shop.category,
                fontSize = 10.sp,
                color = ThingyColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "📍 ${shop.address}",
                fontSize = 10.sp,
                color = ThingyColors.Cyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProductGridItem(
    product: Product,
    isShopOpen: Boolean,
    quantityInCart: Int,
    onCardClick: () -> Unit,
    onAddToCart: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    val available = product.inStock && isShopOpen
    Card(
        modifier = Modifier.clickable { onCardClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ThingyColors.Surface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(listOf(ThingyColors.Border, ThingyColors.Border)),
            width = 1.dp
        )
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                CategoryAvatar(category = product.category, size = 44.dp)
                if (!isShopOpen) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ThingyColors.Danger.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("CLOSED", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = ThingyColors.Danger)
                    }
                } else if (!product.inStock) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ThingyColors.Danger.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("OUT", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = ThingyColors.Danger)
                    }
                } else if (product.stockQuantity <= 5) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ThingyColors.Amber.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("${product.stockQuantity} left", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = ThingyColors.Amber)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (available) ThingyColors.TextPrimary else ThingyColors.TextMuted,
                maxLines = 2,
                minLines = 2,
                lineHeight = 16.sp,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.shopName,
                fontSize = 10.sp,
                color = ThingyColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.unit,
                fontSize = 10.sp,
                color = ThingyColors.PrimaryLight
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatRupees(product.price),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ThingyColors.EmeraldLight
                )

                if (quantityInCart > 0) {
                    QuantityStepper(
                        quantity = quantityInCart,
                        onIncrease = onIncrease,
                        onDecrease = onDecrease
                    )
                } else {
                    Button(
                        onClick = onAddToCart,
                        enabled = available,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThingyColors.Primary,
                            disabledContainerColor = ThingyColors.Border
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = if (available) "+ Add" else "N/A",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartAndCheckoutScreen(
    viewModel: ThingyViewModel,
    onBrowseShops: () -> Unit,
    onOrderPlacedSuccess: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val feeConfig by viewModel.feeConfig.collectAsState()
    val feedback by viewModel.feedback.collectAsState()

    var name by remember(currentUser?.id) { mutableStateOf(currentUser?.name ?: "") }
    var phone by remember(currentUser?.id) { mutableStateOf(currentUser?.phone ?: "") }
    var address by remember(currentUser?.id) { mutableStateOf(currentUser?.address ?: "") }

    val itemsSubtotal = cartItems.sumOf { it.product.price * it.quantity }
    val platformFee = feeConfig.calculatePlatformFee(itemsSubtotal)
    val riderShare = feeConfig.calculateRiderPayout(platformFee)
    val totalAmount = itemsSubtotal + platformFee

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
                Text(
                    text = "Your Cart",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ThingyColors.TextPrimary
                )
                if (cartItems.isNotEmpty()) {
                    TextButton(onClick = { viewModel.clearCart() }) {
                        Text("Clear All", color = ThingyColors.Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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

        if (cartItems.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "🛒",
                    title = "Your cart is empty",
                    subtitle = "Add products from local shops and confirm your order with dual-OTP safety.",
                    actionLabel = "Browse Local Shops",
                    onAction = onBrowseShops
                )
            }
        } else {
            item {
                val shopName = cartItems.first().product.shopName
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ThingyColors.SurfaceElevated)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🏪 Fulfilled by $shopName",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThingyColors.Cyan
                        )
                        Text(
                            text = "${cartItems.sumOf { it.quantity }} items",
                            fontSize = 11.sp,
                            color = ThingyColors.TextSecondary
                        )
                    }
                }
            }

            items(cartItems, key = { it.product.id }) { item ->
                CartItemRow(
                    cartItem = item,
                    onIncrease = { viewModel.updateCartQuantity(item.product.id, item.quantity + 1) },
                    onDecrease = { viewModel.updateCartQuantity(item.product.id, item.quantity - 1) }
                )
            }

            item {
                Text(
                    text = "Delivery Details",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ThingyColors.TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThingyTextField(name, { name = it }, "Full Name", modifier = Modifier.fillMaxWidth())
                    ThingyTextField(phone, { phone = it }, "Mobile Number", keyboardType = KeyboardType.Phone, modifier = Modifier.fillMaxWidth())
                    ThingyTextField(address, { address = it }, "Delivery Address", singleLine = false, modifier = Modifier.fillMaxWidth())
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ThingyColors.Surface),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(ThingyColors.Primary, ThingyColors.Cyan)),
                        width = 1.dp
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Bill Summary",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThingyColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PlatformFeeMode.entries.forEach { mode ->
                                val selected = mode == feeConfig.mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (selected) ThingyColors.Primary.copy(alpha = 0.25f)
                                            else ThingyColors.SurfaceDeep
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) ThingyColors.Cyan else ThingyColors.Border,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { viewModel.setPlatformFeeMode(mode) }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) ThingyColors.Cyan else ThingyColors.TextMuted
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Items Subtotal", color = ThingyColors.TextSecondary, fontSize = 13.sp)
                            Text(formatRupees(itemsSubtotal), color = ThingyColors.TextPrimary, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Platform & Delivery Fee (${feeConfig.mode.label})", color = ThingyColors.TextSecondary, fontSize = 13.sp)
                                Text("40% (${formatRupees(riderShare)}) goes to Delivery Partner's monthly account", color = ThingyColors.EmeraldLight, fontSize = 10.sp)
                            }
                            Text(formatRupees(platformFee), color = ThingyColors.TextPrimary, fontSize = 13.sp)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = ThingyColors.Border)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Grand Total", fontWeight = FontWeight.Bold, color = ThingyColors.TextPrimary, fontSize = 16.sp)
                            Text(formatRupees(totalAmount), fontWeight = FontWeight.ExtraBold, color = ThingyColors.Cyan, fontSize = 18.sp)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val order = viewModel.placeOrder(name, phone, address)
                        if (order != null) {
                            onOrderPlacedSuccess()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Emerald),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        text = "Confirm Order • ${formatRupees(totalAmount)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF04261C)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun CartItemRow(
    cartItem: CartItem,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryAvatar(category = cartItem.product.category, size = 44.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cartItem.product.name,
                    fontWeight = FontWeight.Bold,
                    color = ThingyColors.TextPrimary,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatRupees(cartItem.product.price)} × ${cartItem.quantity} = ${formatRupees(cartItem.product.price * cartItem.quantity)}",
                    fontWeight = FontWeight.SemiBold,
                    color = ThingyColors.EmeraldLight,
                    fontSize = 12.sp
                )
            }
            QuantityStepper(
                quantity = cartItem.quantity,
                onIncrease = onIncrease,
                onDecrease = onDecrease
            )
        }
    }
}

@Composable
fun CustomerOrderTrackingScreen(
    viewModel: ThingyViewModel,
    onBrowseShops: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allOrders by viewModel.orders.collectAsState()
    val feedback by viewModel.feedback.collectAsState()

    val myOrders = remember(allOrders, currentUser?.id) {
        allOrders.filter { it.customerId == currentUser?.id }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Your Orders",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ThingyColors.TextPrimary
            )
            Text(
                text = "Share your Delivery OTP only when your items arrive.",
                fontSize = 12.sp,
                color = ThingyColors.TextMuted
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

        if (myOrders.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "📍",
                    title = "No orders placed yet",
                    subtitle = "Once you place an order from a local shop, you can track progress and view your Delivery OTP here.",
                    actionLabel = "Explore Shops",
                    onAction = onBrowseShops
                )
            }
        } else {
            items(myOrders, key = { it.id }) { order ->
                CustomerOrderCard(
                    order = order,
                    onCancel = { viewModel.cancelOrder(order.id) }
                )
            }
        }
    }
}

@Composable
fun CustomerOrderCard(
    order: Order,
    onCancel: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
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
                    fontSize = 16.sp,
                    color = ThingyColors.TextPrimary
                )
                StatusPill(status = order.status)
            }

            Spacer(modifier = Modifier.height(12.dp))
            OrderStepTracker(status = order.status)
            Spacer(modifier = Modifier.height(12.dp))

            Text("🏪 ${order.shopName}", color = ThingyColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("📍 ${order.shopAddress}", color = ThingyColors.TextMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text("🏠 Deliver to: ${order.customerAddress}", color = ThingyColors.TextSecondary, fontSize = 12.sp)
            order.deliveryPartnerName?.let { rider ->
                Text("🛵 Delivery Partner: $rider", color = ThingyColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ThingyColors.Border)

            order.items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.quantity}× ${item.product.name}",
                        fontSize = 12.sp,
                        color = ThingyColors.TextSecondary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatRupees(item.product.price * item.quantity),
                        fontSize = 12.sp,
                        color = ThingyColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total (incl. ${formatRupees(order.platformFee)} fee)", fontSize = 12.sp, color = ThingyColors.TextMuted)
                Text(formatRupees(order.totalAmount), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = ThingyColors.EmeraldLight)
            }

            Spacer(modifier = Modifier.height(10.dp))

            val pickupDone = order.status == OrderStatus.PICKED_UP || order.status == OrderStatus.DELIVERED
            if (order.status != OrderStatus.CANCELLED) {
                Text(
                    text = if (pickupDone) "✅ Pickup OTP verified between Shopkeeper & Rider"
                    else "⏳ Waiting for Shopkeeper & Rider to verify Pickup OTP",
                    fontSize = 11.sp,
                    color = if (pickupDone) ThingyColors.EmeraldLight else ThingyColors.Amber,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            when (order.status) {
                OrderStatus.DELIVERED -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ThingyColors.Emerald.copy(alpha = 0.16f))
                            .border(1.dp, ThingyColors.Emerald.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎉 Delivered & Verified with OTP!",
                            fontWeight = FontWeight.Bold,
                            color = ThingyColors.EmeraldLight,
                            fontSize = 13.sp
                        )
                    }
                }
                OrderStatus.CANCELLED -> Unit
                else -> {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ThingyColors.SurfaceDeep),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.horizontalGradient(listOf(ThingyColors.Cyan, ThingyColors.Pink)),
                            width = 1.5.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🔐 YOUR DELIVERY OTP",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThingyColors.Cyan,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = order.deliveryOtp,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 6.sp
                            )
                            Text(
                                text = "Share only when your items arrive at your doorstep",
                                fontSize = 10.sp,
                                color = ThingyColors.TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (order.status == OrderStatus.PLACED || order.status == OrderStatus.ACCEPTED_BY_SHOP) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(ThingyColors.Danger, ThingyColors.Danger))
                    )
                ) {
                    Text("Cancel Order", color = ThingyColors.Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
