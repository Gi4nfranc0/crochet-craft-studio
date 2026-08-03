package com.example.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrochetTheme
import kotlinx.coroutines.delay

@Composable
fun IntroScreen(
    theme: CrochetTheme,
    onDismiss: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "intro_infinite")

    // Auto-dismiss after 1.3 seconds
    LaunchedEffect(Unit) {
        delay(1300)
        onDismiss()
    }
    
    // Bouncing animation for the emoji
    val bounce by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emoji_bounce"
    )

    // Animated background colors
    val bgColor1 by infiniteTransition.animateColor(
        initialValue = Color(0xFFFFE6F0),
        targetValue = Color(0xFFE8E8FF),
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_color_1"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgColor1, Color(0xFFFCE4EC), Color(0xFFE8E8FF))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🌸",
                fontSize = 80.sp,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = bounce
                        scaleY = bounce
                    }
                    .padding(bottom = 20.dp)
            )
            
            Text(
                text = "Crochet Craft Studio",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = theme.deepColor,
                textAlign = TextAlign.Center,
                lineHeight = 42.sp
            )
        }
    }
}
