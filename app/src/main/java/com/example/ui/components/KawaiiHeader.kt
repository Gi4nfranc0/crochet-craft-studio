package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.CrochetTheme

@Composable
fun KawaiiHeader(
    theme: CrochetTheme,
    onClickTitle: () -> Unit,
    onChangeTheme: ((CrochetTheme) -> Unit)? = null,
    showLogo: Boolean = true,
    modifier: Modifier = Modifier
) {
    var isThemePickerVisible by remember { mutableStateOf(false) }
    var logoClickCount by remember { mutableStateOf(0) }
    var showEasterEgg by remember { mutableStateOf(false) }
    
    val easterEggMessages = listOf(
        "Monserrat Te Amo para Siempre",
        "Monserrat, eres la luz de mi vida 💖",
        "Monserrat, por un futuro juntos ✨",
        "Monserrat, eres mi tejedora favorita 🧶"
    )
    val currentEggMessage = remember(showEasterEgg) { easterEggMessages.random() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Theme Picker on the LEFT (Retractable)
        if (onChangeTheme != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                    .border(1.5.dp, theme.mainColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                // Toggle Button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(theme.mainColor, CircleShape)
                        .clip(CircleShape)
                        .clickable { isThemePickerVisible = !isThemePickerVisible },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Temas",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(
                    visible = isThemePickerVisible,
                    enter = fadeIn() + expandHorizontally(),
                    exit = fadeOut() + shrinkHorizontally()
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CrochetTheme.entries.forEach { t ->
                            val isSelected = t == theme
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(t.mainColor, CircleShape)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) t.deepColor else Color.White.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    )
                                    .clip(CircleShape)
                                    .clickable { 
                                        onChangeTheme(t)
                                        isThemePickerVisible = false
                                    }
                            )
                        }
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.width(40.dp))
        }

        if (showLogo) {
            Spacer(modifier = Modifier.width(8.dp))

            // Logo with Easter Egg Detection
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.subBgColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .border(2.dp, theme.mainColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .clickable { 
                        logoClickCount++
                        if (logoClickCount >= 6) {
                            showEasterEgg = true
                            logoClickCount = 0
                        }
                        onClickTitle() 
                    }
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(theme.panelBgColor, theme.subBgColor)
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Crochet Studio",
                            style = TextStyle(
                                fontFamily = FontFamily.Cursive,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = theme.deepColor,
                                shadow = Shadow(
                                    color = Color.White,
                                    blurRadius = 4f
                                )
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "🌸",
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }

    if (showEasterEgg) {
        HeartMessageDialog(
            message = currentEggMessage,
            onDismiss = { showEasterEgg = false }
        )
    }
}

@Composable
fun HeartMessageDialog(message: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .size(300.dp)
                .clip(HeartShape),
            color = Color(0xFFFF4D6D) // Deep romantic pink
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(32.dp)
            ) {
                Text(
                    text = message,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontFamily = FontFamily.Cursive
                )
            }
        }
    }
}

val HeartShape = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    
    moveTo(width / 2f, height / 4f)
    cubicTo(width / 4f, 0f, 0f, height / 4f, 0f, height / 2f)
    cubicTo(0f, 3f * height / 4f, width / 2f, height, width / 2f, height)
    cubicTo(width / 2f, height, width, 3f * height / 4f, width, height / 2f)
    cubicTo(width, height / 4f, 3f * width / 4f, 0f, width / 2f, height / 4f)
    close()
}
