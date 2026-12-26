package com.example.thingy.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thingy.data.UserRole
import com.example.thingy.ui.ThingyViewModel
import com.example.thingy.ui.components.FeedbackBanner
import com.example.thingy.ui.components.ThingyLogoMark
import com.example.thingy.ui.components.ThingyTextField
import com.example.thingy.ui.theme.ThingyColors

@Composable
fun ThingyAuthScreen(viewModel: ThingyViewModel) {
    val feedback by viewModel.feedback.collectAsState()
    var selectedRole by remember { mutableStateOf(UserRole.CUSTOMER) }
    var isRegisterMode by remember { mutableStateOf(false) }

    // Shared Login / Register fields
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    // Shopkeeper fields
    var shopName by remember { mutableStateOf("") }
    var shopCategory by remember { mutableStateOf("Groceries") }

    // Delivery partner fields
    var vehicleType by remember { mutableStateOf("Two-Wheeler") }

    val shopCategories = listOf("Groceries", "Vegetables", "Medicines", "Electronics", "Stationary", "Other")
    val vehicleOptions = listOf("Two-Wheeler", "EV Scooter", "Bicycle")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ThingyColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ThingyLogoMark(size = 76.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Thingy",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        brush = Brush.horizontalGradient(
                            listOf(ThingyColors.Cyan, ThingyColors.PrimaryLight, ThingyColors.Pink)
                        )
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "You Think, We Deliver • Local Shops & Dual-OTP Safety",
                    fontSize = 12.sp,
                    color = ThingyColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Role Picker (3 distinct logins)
        item {
            Text(
                text = "SELECT LOGIN TYPE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ThingyColors.TextMuted,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UserRole.entries.forEach { role ->
                    val selected = role == selectedRole
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedRole = role
                                viewModel.clearFeedback()
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) Color(0xFF282452) else ThingyColors.Surface
                        ),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = if (selected) Brush.horizontalGradient(listOf(ThingyColors.Cyan, ThingyColors.Primary))
                            else Brush.horizontalGradient(listOf(ThingyColors.Border, ThingyColors.Border)),
                            width = if (selected) 1.5.dp else 1.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = role.icon, fontSize = 22.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (role == UserRole.DELIVERY_PARTNER) "Rider" else role.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) ThingyColors.Cyan else ThingyColors.TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = role.subtitle,
                                fontSize = 9.sp,
                                color = ThingyColors.TextMuted,
                                textAlign = TextAlign.Center,
                                lineHeight = 11.sp,
                                maxLines = 2
                            )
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

        // Auth Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ThingyColors.Surface),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.horizontalGradient(listOf(ThingyColors.BorderBright, ThingyColors.Border)),
                    width = 1.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Login / Register segmented toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ThingyColors.SurfaceDeep)
                            .padding(4.dp)
                    ) {
                        listOf(false to "Sign In", true to "Create Account").forEach { (register, label) ->
                            val selected = isRegisterMode == register
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) ThingyColors.Primary else Color.Transparent)
                                    .clickable {
                                        isRegisterMode = register
                                        viewModel.clearFeedback()
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else ThingyColors.TextSecondary
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isRegisterMode) "Register as ${selectedRole.label}"
                        else "${selectedRole.label} Login",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ThingyColors.TextPrimary
                    )

                    AnimatedContent(
                        targetState = Triple(selectedRole, isRegisterMode, Unit),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "AuthFormFields"
                    ) { (role, register, _) ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (register) {
                                ThingyTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = if (role == UserRole.SHOPKEEPER) "Owner Full Name *" else "Full Name *",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            ThingyTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = "Mobile Number *",
                                keyboardType = KeyboardType.Phone,
                                placeholder = "e.g. 9876543210",
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password / PIN *", fontSize = 12.sp) },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ThingyColors.Cyan,
                                    unfocusedBorderColor = ThingyColors.BorderBright,
                                    focusedContainerColor = ThingyColors.SurfaceDeep,
                                    unfocusedContainerColor = ThingyColors.SurfaceDeep,
                                    focusedTextColor = ThingyColors.TextPrimary,
                                    unfocusedTextColor = ThingyColors.TextPrimary,
                                    focusedLabelColor = ThingyColors.Cyan,
                                    unfocusedLabelColor = ThingyColors.TextMuted,
                                    cursorColor = ThingyColors.Cyan
                                )
                            )

                            if (register) {
                                when (role) {
                                    UserRole.CUSTOMER -> {
                                        ThingyTextField(
                                            value = address,
                                            onValueChange = { address = it },
                                            label = "Default Delivery Address *",
                                            singleLine = false,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    UserRole.SHOPKEEPER -> {
                                        ThingyTextField(
                                            value = shopName,
                                            onValueChange = { shopName = it },
                                            label = "Shop Name *",
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = "Shop Category",
                                            fontSize = 11.sp,
                                            color = ThingyColors.TextMuted
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(shopCategories) { cat ->
                                                val chosen = cat == shopCategory
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (chosen) ThingyColors.Primary else ThingyColors.SurfaceDeep)
                                                        .border(
                                                            1.dp,
                                                            if (chosen) ThingyColors.Cyan else ThingyColors.Border,
                                                            RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable { shopCategory = cat }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(cat, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                        ThingyTextField(
                                            value = address,
                                            onValueChange = { address = it },
                                            label = "Shop Address / Location *",
                                            singleLine = false,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    UserRole.DELIVERY_PARTNER -> {
                                        Text(
                                            text = "Vehicle Type",
                                            fontSize = 11.sp,
                                            color = ThingyColors.TextMuted
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            vehicleOptions.forEach { v ->
                                                val chosen = v == vehicleType
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (chosen) ThingyColors.Primary else ThingyColors.SurfaceDeep)
                                                        .border(
                                                            1.dp,
                                                            if (chosen) ThingyColors.Cyan else ThingyColors.Border,
                                                            RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable { vehicleType = v }
                                                        .padding(vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(v, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Earn 40% of every platform fee (₹20 per order on flat ₹50 fee), credited monthly.",
                                            fontSize = 11.sp,
                                            color = ThingyColors.EmeraldLight
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                when (selectedRole) {
                                    UserRole.CUSTOMER -> viewModel.registerCustomer(name, phone, password, address)
                                    UserRole.SHOPKEEPER -> viewModel.registerShopkeeper(name, phone, password, shopName, shopCategory, address)
                                    UserRole.DELIVERY_PARTNER -> viewModel.registerDeliveryPartner(name, phone, password, vehicleType)
                                }
                            } else {
                                viewModel.login(phone, password, selectedRole)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Emerald),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (isRegisterMode) "Create ${selectedRole.label} Account →"
                            else "Sign In as ${selectedRole.label} →",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF04261C)
                        )
                    }
                }
            }
        }

        // Info note
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ThingyColors.SurfaceDeep)
                    .border(1.dp, ThingyColors.Border, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "💡 Accounts & orders are saved locally on this device with no preloaded dummy data. Register a Shopkeeper first to list products, then switch via Logout to test Customer and Rider flows.",
                    fontSize = 11.sp,
                    color = ThingyColors.TextMuted,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
