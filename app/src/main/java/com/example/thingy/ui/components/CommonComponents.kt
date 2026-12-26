package com.example.thingy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thingy.R
import com.example.thingy.data.OrderStatus
import com.example.thingy.ui.theme.ThingyColors
import java.util.Locale

@Composable
fun ThingyLogoMark(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.thingy_logo_mark),
        contentDescription = "Thingy logo",
        modifier = modifier.size(size)
    )
}

fun formatRupees(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        "₹${amount.toInt()}"
    } else {
        "₹${String.format(Locale.US, "%.2f", amount)}"
    }
}

fun categoryEmoji(category: String): String {
    val c = category.lowercase(Locale.US)
    return when {
        c.contains("vegetable") -> "🥦"
        c.contains("fruit") -> "🍎"
        c.contains("dairy") || c.contains("milk") -> "🥛"
        c.contains("medicine") || c.contains("pharmacy") -> "💊"
        c.contains("health") || c.contains("first aid") -> "🩹"
        c.contains("electron") || c.contains("gadget") -> "🔌"
        c.contains("accessor") -> "🎧"
        c.contains("station") || c.contains("book") -> "📓"
        c.contains("grocer") || c.contains("essential") -> "🛍️"
        c.contains("bakery") || c.contains("snack") -> "🥐"
        else -> "📦"
    }
}

fun categoryAccentColor(category: String): Color {
    val c = category.lowercase(Locale.US)
    return when {
        c.contains("vegetable") || c.contains("fruit") -> Color(0xFF00C896)
        c.contains("dairy") -> Color(0xFF56CCF2)
        c.contains("medicine") || c.contains("health") || c.contains("first aid") -> Color(0xFFFF6B8B)
        c.contains("electron") || c.contains("accessor") || c.contains("gadget") -> Color(0xFF7B61FF)
        c.contains("station") || c.contains("book") -> Color(0xFFFFC14D)
        else -> Color(0xFF00E5FF)
    }
}

fun statusColor(status: OrderStatus): Color = when (status) {
    OrderStatus.PLACED -> ThingyColors.Amber
    OrderStatus.ACCEPTED_BY_SHOP -> ThingyColors.PrimaryLight
    OrderStatus.ASSIGNED_TO_RIDER -> ThingyColors.Cyan
    OrderStatus.PICKED_UP -> ThingyColors.Pink
    OrderStatus.DELIVERED -> ThingyColors.EmeraldLight
    OrderStatus.CANCELLED -> ThingyColors.Danger
}

@Composable
fun ThingyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        placeholder = placeholder?.let { { Text(it, color = ThingyColors.TextMuted, fontSize = 13.sp) } },
        modifier = modifier,
        singleLine = singleLine,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ThingyColors.Cyan,
            unfocusedBorderColor = ThingyColors.BorderBright,
            errorBorderColor = ThingyColors.Danger,
            focusedContainerColor = ThingyColors.SurfaceDeep,
            unfocusedContainerColor = ThingyColors.SurfaceDeep,
            focusedTextColor = ThingyColors.TextPrimary,
            unfocusedTextColor = ThingyColors.TextPrimary,
            focusedLabelColor = ThingyColors.Cyan,
            unfocusedLabelColor = ThingyColors.TextMuted,
            cursorColor = ThingyColors.Cyan
        )
    )
}

@Composable
fun CategoryAvatar(
    category: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val accent = categoryAccentColor(category)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.25f), accent.copy(alpha = 0.08f))
                )
            )
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = categoryEmoji(category), fontSize = (size.value * 0.45f).sp)
    }
}

@Composable
fun StatusPill(status: OrderStatus, modifier: Modifier = Modifier) {
    val color = statusColor(status)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.displayTitle,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FeedbackBanner(
    message: String,
    isError: Boolean = false,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (isError) ThingyColors.Danger else ThingyColors.EmeraldLight
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isError) Color(0xFF3A1A26) else Color(0xFF142D2E)
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.5f))),
            width = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = accent,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onDismiss,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text("OK", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun OrderStepTracker(
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    if (status == OrderStatus.CANCELLED) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ThingyColors.Danger.copy(alpha = 0.14f))
                .border(1.dp, ThingyColors.Danger.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Order was cancelled",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ThingyColors.Danger
            )
        }
        return
    }

    val steps = listOf(
        "Placed",
        "Accepted",
        "Assigned",
        "Picked Up",
        "Delivered"
    )
    val currentStep = status.stepIndex

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        steps.forEachIndexed { index, label ->
            val reached = index <= currentStep
            val isCurrent = index == currentStep
            val dotColor = when {
                reached && status == OrderStatus.DELIVERED -> ThingyColors.Emerald
                isCurrent -> ThingyColors.Cyan
                reached -> ThingyColors.PrimaryLight
                else -> ThingyColors.BorderBright
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (index == 0) Color.Transparent
                                else if (index <= currentStep) ThingyColors.Cyan.copy(alpha = 0.8f)
                                else ThingyColors.Border
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(if (isCurrent) 14.dp else 10.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .border(
                                width = if (isCurrent) 2.dp else 0.dp,
                                color = if (isCurrent) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (index == steps.lastIndex) Color.Transparent
                                else if (index < currentStep) ThingyColors.Cyan.copy(alpha = 0.8f)
                                else ThingyColors.Border
                            )
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    color = if (reached) ThingyColors.TextPrimary else ThingyColors.TextMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ThingyColors.SurfaceElevated)
            .border(1.dp, ThingyColors.Primary.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clickable { onDecrease() },
            contentAlignment = Alignment.Center
        ) {
            Text("−", color = ThingyColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Text(
            text = "$quantity",
            color = ThingyColors.Cyan,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(ThingyColors.Primary)
                .clickable { onIncrease() },
            contentAlignment = Alignment.Center
        ) {
            Text("+", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
fun EmptyStateCard(
    emoji: String,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ThingyColors.Surface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(ThingyColors.Border, ThingyColors.Border)),
            width = 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 36.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ThingyColors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = ThingyColors.TextMuted,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Primary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun OtpInputRow(
    otp: String,
    onOtpChange: (String) -> Unit,
    placeholder: String,
    buttonLabel: String,
    buttonColor: Color,
    onVerify: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = otp,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(4)
                onOtpChange(digits)
            },
            placeholder = { Text(placeholder, fontSize = 12.sp, color = ThingyColors.TextMuted) },
            modifier = Modifier.weight(1f),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ThingyColors.Cyan,
                unfocusedBorderColor = ThingyColors.BorderBright,
                focusedContainerColor = ThingyColors.SurfaceDeep,
                unfocusedContainerColor = ThingyColors.SurfaceDeep,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = ThingyColors.Cyan
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = onVerify,
            enabled = otp.length == 4,
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonColor,
                disabledContainerColor = ThingyColors.Border
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(buttonLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun PorterComingSoonCard(
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ThingyColors.SurfaceElevated),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(ThingyColors.Primary, ThingyColors.Pink)),
            width = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ThingyColors.Primary.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "📦", fontSize = 20.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Porter Local Courier",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThingyColors.TextPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ThingyColors.Amber.copy(alpha = 0.18f))
                            .border(1.dp, ThingyColors.Amber.copy(alpha = 0.6f), RoundedCornerShape(50))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "COMING SOON",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ThingyColors.Amber
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = ThingyColors.TextSecondary,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

