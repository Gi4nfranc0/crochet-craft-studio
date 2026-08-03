package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.example.data.PatternRoundEntity
import com.example.data.PatternSectionEntity
import com.example.model.CrochetTheme
import com.example.util.SoundManager
import com.example.util.dashedBorder

@Composable
fun PatternRoundGrid(
    theme: CrochetTheme,
    sections: List<PatternSectionEntity>,
    activeSectionKey: String,
    rounds: List<PatternRoundEntity>,
    onSelectSection: (String) -> Unit,
    onToggleHighlight: (PatternRoundEntity) -> Unit,
    onToggleCompletion: (PatternRoundEntity) -> Unit,
    onOpenStitchGuide: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        // Section Tabs
        if (sections.isNotEmpty()) {
            ScrollableTabRow(
                selectedTabIndex = maxOf(0, sections.indexOfFirst { it.sectionKey == activeSectionKey }),
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                indicator = {},
                divider = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                sections.forEach { section ->
                    val isSelected = section.sectionKey == activeSectionKey
                    val bgColor by animateColorAsState(
                        if (isSelected) theme.deepColor else theme.panelBgColor,
                        label = "tab_bg"
                    )
                    val textColor = if (isSelected) Color.White else Color(0xFF5C2640)

                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                            .background(bgColor)
                            .border(
                                width = 3.dp,
                                color = if (isSelected) theme.deepColor else theme.mainColor,
                                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
                            )
                            .clickable { onSelectSection(section.sectionKey) }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = section.sectionTitle.uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = textColor
                        )
                    }
                }
            }
        }

        // Pattern Panel
        Card(
            shape = RoundedCornerShape(topStart = 0.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp),
            colors = CardDefaults.cardColors(containerColor = theme.panelBgColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .dashedBorder(
                    width = 2.dp,
                    color = theme.mainColor,
                    shape = RoundedCornerShape(topStart = 0.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp),
                    on = 6.dp,
                    off = 4.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (rounds.isEmpty()) {
                    Text(
                        text = "No hay rondas registradas en esta sección",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(20.dp)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 240.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                    ) {
                        itemsIndexed(rounds, key = { _, round -> round.id }) { index, round ->
                            val isHighlighted = round.isHighlighted
                            val isCompleted = round.isCompleted

                            val cardBg = when {
                                isHighlighted -> theme.subBgColor
                                isCompleted -> Color(0xFFE8F8F0)
                                else -> Color.White
                            }

                            val borderColor = when {
                                isHighlighted -> theme.deepColor
                                isCompleted -> Color(0xFF00B380)
                                else -> theme.mainColor
                            }

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .dashedBorder(1.5.dp, borderColor, RoundedCornerShape(16.dp), on = 4.dp, off = 3.dp)
                                    .clickable {
                                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                        SoundManager.triggerHapticVibration(context, 20L)
                                        SoundManager.playHover(context)
                                        onToggleHighlight(round)
                                    }
                                    .testTag("pattern_card_${round.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Top Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Ronda #${round.roundNumber}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = theme.deepColor
                                        )

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = if (isHighlighted) "✨" else "📍")

                                            Checkbox(
                                                checked = isCompleted,
                                                onCheckedChange = {
                                                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    SoundManager.triggerHapticVibration(context, 35L)
                                                    SoundManager.playConfirm()
                                                    onToggleCompletion(round)
                                                },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = theme.deepColor,
                                                    uncheckedColor = theme.mainColor
                                                ),
                                                modifier = Modifier.testTag("checkbox_round_${round.id}")
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Instruction Text
                                    Text(
                                        text = round.instructionText,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isCompleted) Color.Gray else Color(0xFF333333)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Button Guia Punto
                                    Button(
                                        onClick = { onOpenStitchGuide(round.stitchCode) },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = theme.mainColor,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .align(Alignment.End)
                                            .testTag("btn_guide_${round.id}")
                                    ) {
                                        Text(
                                            text = "Guía Punto",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
