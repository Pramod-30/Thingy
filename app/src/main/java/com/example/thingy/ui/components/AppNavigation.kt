package com.example.thingy.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thingy.data.OrderStatus
import com.example.thingy.data.UserRole
import com.example.thingy.ui.ThingyViewModel
import com.example.thingy.ui.auth.ThingyAuthScreen
import com.example.thingy.ui.customer.CartAndCheckoutScreen
import com.example.thingy.ui.customer.CustomerHomeScreen
import com.example.thingy.ui.customer.CustomerOrderTrackingScreen
import com.example.thingy.ui.delivery.DeliveryPartnerDashboardScreen
import com.example.thingy.ui.shopkeeper.ShopkeeperDashboardScreen
import com.example.thingy.ui.shopkeeper.ShopkeeperInventoryScreen
import com.example.thingy.ui.theme.ThingyColors

enum class CustomerTab(val label: String, val icon: String) {
    HOME("Explore", "🏠"),
    CART("Cart", "🛒"),
    TRACKING("Orders", "📍")
}

enum class ShopkeeperTab(val label: String, val icon: String) {
    ORDERS("Orders", "📦"),
    INVENTORY("Inventory", "📋")
}

@Composable
fun ThingyMainApp(viewModel: ThingyViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()

    Crossfade(targetState = currentUser, label = "AuthGateCrossfade") { user ->
        if (user == null) {
            ThingyAuthScreen(viewModel = viewModel)
        } else {
            AuthenticatedThingyApp(
                viewModel = viewModel,
                userId = user.id,
                userName = user.name,
                role = user.role,
                shopId = user.shopId
            )
        }
    }
}

@Composable
private fun AuthenticatedThingyApp(
    viewModel: ThingyViewModel,
    userId: String,
    userName: String,
    role: UserRole,
    shopId: String?
) {
    val cartTotalCount by viewModel.cartTotalItemCount.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val availableUpdate by viewModel.availableUpdate.collectAsState()

    var customerTab by remember(userId) { mutableStateOf(CustomerTab.HOME) }
    var shopkeeperTab by remember(userId) { mutableStateOf(ShopkeeperTab.ORDERS) }

    val shopPendingCount = remember(orders, shopId) {
        if (shopId == null) 0 else orders.count { it.shopId == shopId && it.status == OrderStatus.PLACED }
    }
    val activeCustomerOrdersCount = remember(orders, userId) {
        orders.count { it.customerId == userId && it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ThingyColors.Background)
                    .statusBarsPadding()
            ) {
                availableUpdate?.let { update ->
                    val context = LocalContext.current
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ThingyColors.Primary.copy(alpha = 0.25f))
                            .border(1.dp, ThingyColors.Cyan, RoundedCornerShape(12.dp))
                            .clickable { viewModel.downloadAndInstallUpdate(context, update.apkUrl) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🚀 New Version v${update.versionName} Available!",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThingyColors.Cyan
                            )
                            Text(
                                text = update.releaseNotes.ifBlank { "Tap to download and update instantly." },
                                fontSize = 10.sp,
                                color = ThingyColors.TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ThingyColors.Primary)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Update",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ThingyLogoMark(size = 38.dp)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Thingy",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    brush = Brush.horizontalGradient(
                                        listOf(ThingyColors.Cyan, ThingyColors.PrimaryLight, ThingyColors.Pink)
                                    )
                                )
                            )
                            Text(
                                text = "${role.icon} $userName • ${role.label}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ThingyColors.TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ThingyColors.SurfaceElevated)
                            .border(1.dp, ThingyColors.Danger.copy(alpha = 0.6f), RoundedCornerShape(50))
                            .clickable { viewModel.logout() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Logout",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThingyColors.Danger
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (role == UserRole.CUSTOMER) {
                NavigationBar(
                    containerColor = ThingyColors.Surface,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    CustomerTab.entries.forEach { tab ->
                        val isSelected = tab == customerTab
                        val label = when {
                            tab == CustomerTab.CART && cartTotalCount > 0 -> "${tab.label} ($cartTotalCount)"
                            tab == CustomerTab.TRACKING && activeCustomerOrdersCount > 0 -> "${tab.label} ($activeCustomerOrdersCount)"
                            else -> tab.label
                        }
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { customerTab = tab },
                            icon = { Text(text = tab.icon, fontSize = 18.sp) },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = ThingyColors.Primary.copy(alpha = 0.3f),
                                selectedIconColor = ThingyColors.Cyan,
                                selectedTextColor = ThingyColors.Cyan,
                                unselectedIconColor = ThingyColors.TextMuted,
                                unselectedTextColor = ThingyColors.TextMuted
                            )
                        )
                    }
                }
            } else if (role == UserRole.SHOPKEEPER) {
                NavigationBar(
                    containerColor = ThingyColors.Surface,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    ShopkeeperTab.entries.forEach { tab ->
                        val isSelected = tab == shopkeeperTab
                        val label = if (tab == ShopkeeperTab.ORDERS && shopPendingCount > 0) {
                            "${tab.label} ($shopPendingCount)"
                        } else {
                            tab.label
                        }
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { shopkeeperTab = tab },
                            icon = { Text(text = tab.icon, fontSize = 18.sp) },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = ThingyColors.Primary.copy(alpha = 0.3f),
                                selectedIconColor = ThingyColors.Cyan,
                                selectedTextColor = ThingyColors.Cyan,
                                unselectedIconColor = ThingyColors.TextMuted,
                                unselectedTextColor = ThingyColors.TextMuted
                            )
                        )
                    }
                }
            }
        },
        containerColor = ThingyColors.Background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (role) {
                UserRole.CUSTOMER -> {
                    when (customerTab) {
                        CustomerTab.HOME -> CustomerHomeScreen(
                            viewModel = viewModel,
                            onNavigateToCart = { customerTab = CustomerTab.CART }
                        )
                        CustomerTab.CART -> CartAndCheckoutScreen(
                            viewModel = viewModel,
                            onBrowseShops = { customerTab = CustomerTab.HOME },
                            onOrderPlacedSuccess = { customerTab = CustomerTab.TRACKING }
                        )
                        CustomerTab.TRACKING -> CustomerOrderTrackingScreen(
                            viewModel = viewModel,
                            onBrowseShops = { customerTab = CustomerTab.HOME }
                        )
                    }
                }
                UserRole.SHOPKEEPER -> {
                    when (shopkeeperTab) {
                        ShopkeeperTab.ORDERS -> ShopkeeperDashboardScreen(viewModel = viewModel)
                        ShopkeeperTab.INVENTORY -> ShopkeeperInventoryScreen(viewModel = viewModel)
                    }
                }
                UserRole.DELIVERY_PARTNER -> {
                    DeliveryPartnerDashboardScreen(viewModel = viewModel)
                }
            }
        }
    }
}
