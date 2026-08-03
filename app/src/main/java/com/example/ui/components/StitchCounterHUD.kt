package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrochetTheme
import com.example.util.SoundManager

@Composable
fun StitchCounterHUD(
    theme: CrochetTheme,
    stitchCount: Int,
    onUpdateCounter: (Any) -> Unit,
    onSaveToMemory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF23232D)),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        modifier = modifier
            .width(280.dp)
            .border(4.dp, Color(0xFF181820), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // LED Counter Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clipShapeAndBorder()
                    .background(Color(0xFF9EBB7A))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = stitchCount.toString().padStart(2, '0'),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = Color(0xFF223311)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Counter Pad Grid with Haptic Vibration Feedback
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CalcButton(
                        text = "+1",
                        bgColor = theme.deepColor,
                        vibrationMs = 20L,
                        onClick = {
                            SoundManager.playCounterClick(context)
                            onUpdateCounter(1)
                        },
                        modifier = Modifier.weight(1f).testTag("btn_count_plus_1")
                    )
                    CalcButton(
                        text = "+10",
                        bgColor = theme.deepColor,
                        vibrationMs = 35L,
                        onClick = {
                            SoundManager.playCounterClick(context)
                            onUpdateCounter(10)
                        },
                        modifier = Modifier.weight(1f).testTag("btn_count_plus_10")
                    )
                    CalcButton(
                        text = "RESET",
                        bgColor = Color(0xFFFF9F1A),
                        vibrationMs = 45L,
                        onClick = {
                            SoundManager.playConfirm(context)
                            onUpdateCounter("R")
                        },
                        modifier = Modifier.weight(1f).testTag("btn_count_reset")
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CalcButton(
                        text = "-1",
                        bgColor = Color(0xFF4A4A5A),
                        vibrationMs = 18L,
                        onClick = {
                            SoundManager.playSoftYarnSound()
                            onUpdateCounter(-1)
                        },
                        modifier = Modifier.weight(1f).testTag("btn_count_minus_1")
                    )
                    CalcButton(
                        text = "-10",
                        bgColor = Color(0xFF4A4A5A),
                        vibrationMs = 30L,
                        onClick = {
                            SoundManager.playSoftYarnSound()
                            onUpdateCounter(-10)
                        },
                        modifier = Modifier.weight(1f).testTag("btn_count_minus_10")
                    )
                    CalcButton(
                        text = "M+",
                        bgColor = Color(0xFF8E33FF),
                        vibrationMs = 50L,
                        onClick = {
                            SoundManager.playConfirm(context)
                            onSaveToMemory()
                        },
                        modifier = Modifier.weight(1f).testTag("btn_count_save_memory")
                    )
                }
            }
        }
    }
}

@Composable
private fun CalcButton(
    text: String,
    bgColor: Color,
    vibrationMs: Long = 25L,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    Button(
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            SoundManager.triggerHapticVibration(context, durationMs = vibrationMs)
            onClick()
        },
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = Color.White),
        modifier = modifier.height(38.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

private fun Modifier.clipShapeAndBorder(): Modifier = this.border(
    width = 3.dp,
    color = Color(0xFF556633),
    shape = RoundedCornerShape(8.dp)
)
