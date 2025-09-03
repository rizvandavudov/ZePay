// ui/components/ErrorHandlingComponents.kt
package com.example.zepay.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class MessageType {
    SUCCESS, ERROR, WARNING, INFO
}

@Composable
fun ErrorMessage(
    message: String?,
    messageType: MessageType = MessageType.ERROR,
    modifier: Modifier = Modifier,
    isVisible: Boolean = message != null,
    onDismiss: () -> Unit = {},
    autoDismissAfter: Long? = null
) {
    LaunchedEffect(isVisible, autoDismissAfter) {
        if (isVisible && autoDismissAfter != null) {
            delay(autoDismissAfter)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(300)) + expandVertically(animationSpec = tween(300)),
        exit = fadeOut(animationSpec = tween(300)) + shrinkVertically(animationSpec = tween(300)),
        modifier = modifier
    ) {
        if (message != null) {
            MessageCard(
                message = message,
                messageType = messageType,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun MessageCard(
    message: String,
    messageType: MessageType,
    onDismiss: () -> Unit
) {
    val (backgroundColor, contentColor, icon) = when (messageType) {
        MessageType.SUCCESS -> Triple(
            Color(0xFF4CAF50).copy(alpha = 0.1f),
            Color(0xFF2E7D32),
            Icons.Default.Info
        )
        MessageType.ERROR -> Triple(
            Color(0xFFD32F2F).copy(alpha = 0.1f),
            Color(0xFFD32F2F),
            Icons.Default.Error
        )
        MessageType.WARNING -> Triple(
            Color(0xFFFF9800).copy(alpha = 0.1f),
            Color(0xFFE65100),
            Icons.Default.Warning
        )
        MessageType.INFO -> Triple(
            Color(0xFF2196F3).copy(alpha = 0.1f),
            Color(0xFF1976D2),
            Icons.Default.Info
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = message,
                color = contentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(24.dp)
            ) {
                Text(
                    text = "×",
                    color = contentColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Loading Overlay Component
@Composable
fun LoadingOverlay(
    isLoading: Boolean,
    message: String = "Yüklənir...",
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isLoading,
        enter = fadeIn(animationSpec = tween(300)),
        exit = fadeOut(animationSpec = tween(300)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    CircularProgressIndicator(
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = message,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

// Success/Error Toast Component  
@Composable
fun Toast(
    message: String?,
    messageType: MessageType = MessageType.SUCCESS,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(message) {
        if (message != null) {
            delay(2000) // Auto dismiss after 2 seconds
        }
    }

    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        if (message != null) {
            val backgroundColor = when (messageType) {
                MessageType.SUCCESS -> Color(0xFF4CAF50)
                MessageType.ERROR -> Color(0xFFD32F2F)
                MessageType.WARNING -> Color(0xFFFF9800)
                MessageType.INFO -> Color(0xFF2196F3)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = backgroundColor),
                    elevation = CardDefaults.cardElevation(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

// Usage in Screens
@Composable
fun ScreenWithErrorHandling(
    isLoading: Boolean,
    error: String?,
    onErrorDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        content()

        // Error message at top
        ErrorMessage(
            message = error,
            messageType = MessageType.ERROR,
            isVisible = error != null,
            onDismiss = onErrorDismiss,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Loading overlay
        LoadingOverlay(
            isLoading = isLoading,
            modifier = Modifier.fillMaxSize()
        )
    }
}