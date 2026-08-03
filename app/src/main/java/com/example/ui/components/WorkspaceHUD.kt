package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    onToggleMaterial: (Int) -> Unit,
    onUpdateCounter: (Any) -> Unit,
    onSaveToMemory: () -> Unit,
    onTogglePalette: () -> Unit,
    onToggleCounter: () -> Unit,
    onChangeTheme: (CrochetTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = activeState.theme
    val context = LocalContext.current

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

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = "PROYECTO: ${activeState.project.title}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = theme.deepColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clickable {
                                if (activeState.project.sourceFileUri.isNotBlank()) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            data = Uri.parse(activeState.project.sourceFileUri)
                                            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        }
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        // Fallback if no app found or error
                                    }
                                }
                            }
                            .background(theme.subBgColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(40.dp)) // Equalize back button width approx
            }

            // Materials Grid section
            MaterialsGrid(
                theme = theme,
                materials = activeState.materials,
                checkedMaterials = activeState.checkedMaterials,
                onToggleMaterial = onToggleMaterial,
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
