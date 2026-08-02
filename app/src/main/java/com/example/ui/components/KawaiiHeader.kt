package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrochetTheme

@Composable
fun KawaiiHeader(
    theme: CrochetTheme,
    onClickTitle: () -> Unit,
    onChangeTheme: ((CrochetTheme) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showThemeMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Complete Logo Banner Card (matching image style)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFF0F5) // Soft pink pastel background
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .border(2.dp, Color(0xFFFFB6C1), RoundedCornerShape(16.dp))
                .clickable { onClickTitle() }
                .testTag("app_logo_header")
        ) {
            Box(
                modifier = Modifier
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFF5F8), Color(0xFFFFE4E1))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Crochet Craft Studio",
                            style = TextStyle(
                                fontFamily = FontFamily.Cursive,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 23.sp,
                                color = Color(0xFFFF1493), // Hot pink text like in photo
                                shadow = Shadow(
                                    color = Color.White,
                                    blurRadius = 8f
                                )
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "🌸", // Sakura blossom from photo
                            fontSize = 20.sp
                        )
                    }
                    
                    // Decorative bottom line from image
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.95f)
                            .height(2.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFFFB6C1).copy(alpha = 0.2f),
                                        Color(0xFFFF69B4),
                                        Color(0xFFFFB6C1).copy(alpha = 0.2f)
                                    )
                                )
                            )
                    )
                }
            }
        }

        if (onChangeTheme != null) {
            Box {
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .border(1.8.dp, theme.mainColor, CircleShape)
                        .clickable { showThemeMenu = !showThemeMenu }
                        .testTag("btn_theme_toggle_header")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(theme.mainColor, CircleShape)
                                .border(1.dp, theme.deepColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Temas",
                            tint = theme.deepColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (showThemeMenu) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .padding(top = 40.dp)
                            .border(2.dp, theme.mainColor, RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CrochetTheme.entries.forEach { t ->
                                val isSelected = t == theme
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(t.mainColor, CircleShape)
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) t.deepColor else Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            onChangeTheme(t)
                                            showThemeMenu = false
                                        }
                                        .testTag("header_theme_${t.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

