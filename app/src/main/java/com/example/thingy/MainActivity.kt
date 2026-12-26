package com.example.thingy

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thingy.data.ThingyRepository
import com.example.thingy.ui.ThingyViewModel
import com.example.thingy.ui.components.ThingyLogoMark
import com.example.thingy.ui.components.ThingyMainApp
import com.example.thingy.ui.theme.ThingyColors
import com.example.thingy.ui.theme.ThingyTheme
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    private val viewModel: ThingyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThingyRepository.init(applicationContext)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        setContent {
            ThingyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ThingyColors.Background
                ) {
                    var showIntro by remember { mutableStateOf(true) }

                    Crossfade(targetState = showIntro, label = "IntroToAppCrossfade") { intro ->
                        if (intro) {
                            ThingyIntroSplashScreen(
                                onGetStarted = { showIntro = false }
                            )
                        } else {
                            ThingyMainApp(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

private enum class IntroPhase {
    HI_USER,
    PROMISE
}

@Composable
fun ThingyIntroSplashScreen(onGetStarted: () -> Unit) {
    var phase by remember { mutableStateOf(IntroPhase.HI_USER) }

    LaunchedEffect(Unit) {
        delay(1300.milliseconds)
        phase = IntroPhase.PROMISE
        delay(2200.milliseconds)
        onGetStarted()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF281A52), ThingyColors.Background, Color(0xFF06060F)),
                    center = Offset(500f, 650f),
                    radius = 1200f
                )
            )
    ) {
        AnimatedBackgroundOrbs()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ThingyColors.SurfaceElevated.copy(alpha = 0.85f))
                    .border(1.dp, ThingyColors.BorderBright, RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "THINGY • HYPERLOCAL DELIVERY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ThingyColors.Cyan,
                    letterSpacing = 1.2.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                ThingyLogoMark(size = 104.dp)
                Spacer(modifier = Modifier.height(20.dp))
                AnimatedContent(
                    targetState = phase,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ) { it / 2 } + fadeIn(tween(400)))
                            .togetherWith(
                                slideOutVertically(tween(260)) { -it / 2 } + fadeOut(tween(260))
                            )
                    },
                    label = "IntroTextTransition"
                ) { current ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        when (current) {
                            IntroPhase.HI_USER -> {
                                Text(
                                    text = "Hi User 👋",
                                    style = TextStyle(
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.Black,
                                        brush = Brush.linearGradient(
                                            listOf(ThingyColors.Cyan, ThingyColors.PrimaryLight)
                                        ),
                                        shadow = Shadow(
                                            color = ThingyColors.Primary.copy(alpha = 0.55f),
                                            blurRadius = 28f
                                        )
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Your neighborhood shops, right at your doorstep.",
                                    fontSize = 14.sp,
                                    color = ThingyColors.TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            IntroPhase.PROMISE -> {
                                Text(
                                    text = "You Think\nWe Deliver ⚡",
                                    style = TextStyle(
                                        fontSize = 40.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 48.sp,
                                        brush = Brush.linearGradient(
                                            listOf(ThingyColors.Amber, ThingyColors.Pink, ThingyColors.Primary)
                                        ),
                                        shadow = Shadow(
                                            color = ThingyColors.Pink.copy(alpha = 0.5f),
                                            blurRadius = 30f
                                        )
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FeaturePill("🏪 Local Shops")
                                    FeaturePill("🔐 Dual OTP")
                                    FeaturePill("🛵 Earn ₹20/order")
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onGetStarted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ThingyColors.Primary),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "Get Started →",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun FeaturePill(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(ThingyColors.Surface.copy(alpha = 0.8f))
            .border(1.dp, ThingyColors.BorderBright, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = ThingyColors.TextPrimary
        )
    }
}

@Composable
private fun AnimatedBackgroundOrbs() {
    val infiniteTransition = rememberInfiniteTransition(label = "BackgroundOrbs")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "OrbPhase"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val x1 = w * 0.28f + sin(phase) * 110f
        val y1 = h * 0.30f + sin(phase * 1.4f) * 90f
        val x2 = w * 0.72f - sin(phase * 0.8f) * 130f
        val y2 = h * 0.68f + sin(phase * 1.2f) * 100f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ThingyColors.Primary.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(x1, y1),
                radius = 420f
            ),
            center = Offset(x1, y1),
            radius = 420f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ThingyColors.Pink.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(x2, y2),
                radius = 460f
            ),
            center = Offset(x2, y2),
            radius = 460f
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ThingyIntroPreview() {
    ThingyTheme {
        ThingyIntroSplashScreen(onGetStarted = {})
    }
}

@Preview(showBackground = true)
@Composable
fun ThingyMainAppPreview() {
    ThingyTheme {
        ThingyMainApp(viewModel = remember { ThingyViewModel() })
    }
}
