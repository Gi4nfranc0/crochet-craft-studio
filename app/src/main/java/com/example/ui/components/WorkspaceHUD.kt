package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PatternRoundEntity
import com.example.ui.ActiveProjectState
import com.example.model.CrochetTheme

@Composable
fun WorkspaceHUD(
    activeState: ActiveProjectState,
    stitchCount: Int,
    showCounterHUD: Boolean,
    showPaletteCard: Boolean,
    onReturnToPrep: () -> Unit,
    onSelectSection: (String) -> Unit,
    onToggleHighlight: (PatternRoundEntity) -> Unit,
    onToggleCompletion: (PatternRoundEntity) -> Unit,
    onOpenStitchGuide: (String) -> Unit,
    onAddMaterial: (String) -> Unit,
    onUpdateCounter: (Any) -> Unit,
    onSaveToMemory: () -> Unit,
    onTogglePalette: () -> Unit,
    onToggleCounter: () -> Unit,
    onChangeTheme: (CrochetTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = activeState.theme

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Workspace Nav Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onReturnToPrep,
                    shape = CircleShape,
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = theme.subBgColor),
                    modifier = Modifier.testTag("btn_back_to_prep")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = theme.deepColor
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Volver",
                            fontWeight = FontWeight.Bold,
                            color = theme.deepColor,
                            fontSize = 12.sp
                        )
                    }
                }

                Text(
                    text = "PROYECTO: ${activeState.project.title}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = theme.deepColor
                )
            }

            // Materials Grid section
            MaterialsGrid(
                theme = theme,
                materials = activeState.materials,
                onAddMaterial = onAddMaterial
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Main Pattern Grid
            PatternRoundGrid(
                theme = theme,
                sections = activeState.sections,
                activeSectionKey = activeState.activeSectionKey,
                rounds = activeState.rounds,
                onSelectSection = onSelectSection,
                onToggleHighlight = onToggleHighlight,
                onToggleCompletion = onToggleCompletion,
                onOpenStitchGuide = onOpenStitchGuide
            )

            Spacer(modifier = Modifier.height(80.dp)) // padding for floating tools
        }

        // Floating Counter HUD
        if (showCounterHUD) {
            StitchCounterHUD(
                theme = theme,
                stitchCount = stitchCount,
                onUpdateCounter = onUpdateCounter,
                onSaveToMemory = onSaveToMemory,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 70.dp, end = 10.dp)
            )
        }

        // Floating Palette Controls
        YarnPaletteFloatingControls(
            currentTheme = theme,
            showPaletteCard = showPaletteCard,
            onTogglePalette = onTogglePalette,
            onToggleCounter = onToggleCounter,
            onChangeTheme = onChangeTheme,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 10.dp)
        )
    }
}
