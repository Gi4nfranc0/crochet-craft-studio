package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrochetTheme

@Composable
fun YarnPaletteFloatingControls(
    currentTheme: CrochetTheme,
    showPaletteCard: Boolean,
    onTogglePalette: () -> Unit,
    onToggleCounter: () -> Unit,
    onChangeTheme: (CrochetTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier
    ) {
        // Mini Palette Card Popup
        AnimatedVisibility(
            visible = showPaletteCard,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = currentTheme.panelBgColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .width(260.dp)
                    .padding(bottom = 10.dp)
                    .border(3.dp, currentTheme.mainColor, RoundedCornerShape(16.dp))
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    CrochetTheme.entries.forEach { themeItem ->
                        val isSelected = themeItem == currentTheme
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(themeItem.mainColor)
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) themeItem.deepColor else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onChangeTheme(themeItem) }
                                .padding(vertical = 10.dp)
                                .testTag("theme_button_${themeItem.name.lowercase()}")
                        ) {
                            Text(
                                text = themeItem.displayName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hook Button (Stitch Counter)
            FloatingActionButton(
                onClick = onToggleCounter,
                shape = RoundedCornerShape(14.dp),
                containerColor = Color(0xCC181820),
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier
                    .size(50.dp)
                    .border(3.dp, currentTheme.mainColor, RoundedCornerShape(14.dp))
                    .testTag("fab_toggle_counter")
            ) {
                Text(text = "🪡", fontSize = 22.sp)
            }

            // Palette Button
            FloatingActionButton(
                onClick = onTogglePalette,
                shape = RoundedCornerShape(14.dp),
                containerColor = Color(0xCC181820),
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier
                    .size(50.dp)
                    .border(3.dp, currentTheme.mainColor, RoundedCornerShape(14.dp))
                    .testTag("fab_toggle_palette")
            ) {
                Text(text = "🎨", fontSize = 22.sp)
            }
        }
    }
}
