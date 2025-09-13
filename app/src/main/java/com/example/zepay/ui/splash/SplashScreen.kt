package com.example.zepay.ui.splash

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutQuart
import androidx.compose.animation.core.EaseOutBounce
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController) {
    var animationPhase by remember { mutableStateOf(0) }

    // Top düşməsi
    val ballY = animateFloatAsState(
        targetValue = when (animationPhase) {
            0 -> -1500f
            else -> 0f
        },
        animationSpec = if (animationPhase == 1) {
            tween(durationMillis = 2500, easing = EaseOutBounce)
        } else {
            tween(0)
        }
    )

    // Top böyümə - 3 mərhələ
    val ballScale = animateFloatAsState(
        targetValue = when (animationPhase) {
            0 -> 1.5f    // Normal boyut
            1 -> 1.5f    // Düşüb dayananda normal qalır
            2 -> 2.7f    // Smooth böyümə başlayır
            3 -> 14f     // Tam böyüklük
            else -> 14f
        },
        animationSpec = tween(
            durationMillis = 1800,
            easing = EaseInOutQuart
        )
    )

    // ZePay yazısı - 1 ilə 2 arası çıxır və tam ölçüyə çatır
    val textOpacity = animateFloatAsState(
        targetValue = if (animationPhase >= 2) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = EaseOutCubic)
    )

    val textScale = animateFloatAsState(
        targetValue = when (animationPhase) {
            in 0..1 -> 0.1f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 1899, easing = EaseInOutQuart)
    )

    // Arxa plan mavi olur
    val backgroundColor by animateColorAsState(
        targetValue = if (animationPhase >= 3) Color(0xFF2196F3) else Color(0xFFF5F5F5),
        animationSpec = tween(durationMillis = 800)
    )

    // Panel qalxır
    val panelHeight = animateFloatAsState(
        targetValue = if (animationPhase >= 4) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, easing = EaseOutCubic)
    )

    val buttonOpacity = animateFloatAsState(
        targetValue = if (animationPhase >= 4) 1f else 0f,
        animationSpec = tween(durationMillis = 800, delayMillis = 300)
    )

    // Sloqanlar animasiyası - panel ilə paralel
    val slogansOpacity = animateFloatAsState(
        targetValue = if (animationPhase >= 4) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = EaseOutCubic)
    )

    // Animasiya ardıcıllığı
    LaunchedEffect(Unit) {
        delay(1200)
        animationPhase = 1
        delay(2800)
        animationPhase = 2
        delay(1800)
        animationPhase = 3
        delay(2000)
        animationPhase = 4
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Top çəkmə
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f + ballY.value
            val radius = 60f * ballScale.value

            if (animationPhase <= 3) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF42A5F5),
                            Color(0xFF2196F3),
                            Color(0xFF1976D2)
                        ),
                        radius = radius
                    ),
                    radius = radius,
                    center = androidx.compose.ui.geometry.Offset(centerX, centerY)
                )
            }
        }

        // ZePay yazısı - sabit yerdə qalır
        if (animationPhase >= 2) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ZePay",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-1.2).sp,
                    modifier = Modifier
                        .scale(textScale.value)
                        .alpha(textOpacity.value),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.displayMedium.copy(
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.3f),
                            offset = androidx.compose.ui.geometry.Offset(0f, 4f),
                            blurRadius = 12f
                        )
                    )
                )
            }
        }

        // Panel
        if (animationPhase >= 4) {
            val maxPanelHeight = 200.dp
            val currentHeight = maxPanelHeight * panelHeight.value

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(currentHeight)
                    .clip(
                        RoundedCornerShape(
                            topStart = 70.dp,
                            topEnd = 70.dp,
                            bottomStart = 0.dp,
                            bottomEnd = 0.dp
                        )
                    )
                    .background(Color.White.copy(alpha = 0.98f))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 18.dp)
                ) {
                    Spacer(modifier = Modifier.height(40.dp))

                    Button(
                        onClick = {
                            navController.navigate("main") {
                                popUpTo("splash") { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .alpha(buttonOpacity.value),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2196F3)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Continue",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }

        // Sloqanlar - mavi fonda, panel ilə paralel
        if (animationPhase >= 4) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 180.dp)
                    .alpha(slogansOpacity.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "\"One App Full Control\"",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Etibarlı və sürətli idarəetmə",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}