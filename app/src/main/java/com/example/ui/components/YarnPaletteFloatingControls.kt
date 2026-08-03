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
    showPaletteCard: Boolean, // Kept for API compatibility but will likely be hidden or simplified
    onTogglePalette: () -> Unit,
    onToggleCounter: () -> Unit,
    onChangeTheme: (CrochetTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier
    ) {
        // Simplified Floating Counter/Calculator Button
        FloatingActionButton(
            onClick = onToggleCounter,
            shape = CircleShape,
            containerColor = currentTheme.mainColor,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(6.dp),
            modifier = Modifier
                .size(60.dp)
                .border(3.dp, currentTheme.deepColor, CircleShape)
                .testTag("fab_toggle_counter")
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🪡", fontSize = 24.sp)
                Text(text = "CALC", fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
