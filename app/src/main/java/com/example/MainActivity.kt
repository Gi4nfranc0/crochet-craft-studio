package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.model.CrochetTheme
import com.example.ui.CrochetViewModel
import com.example.ui.components.AnalyzeVideoDialog
import com.example.ui.components.CreatePatternDialog
import com.example.ui.components.HubPanel
import com.example.ui.components.KawaiiHeader
import com.example.ui.components.StitchDictionaryModal
import com.example.ui.components.StitchGuideDialog
import com.example.ui.components.WorkspaceHUD
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                CrochetApp()
            }
        }
    }
}

@Composable
fun CrochetApp(viewModel: CrochetViewModel = viewModel()) {
    val activeState by viewModel.activeProjectState.collectAsStateWithLifecycle()
    val allProjects by viewModel.allProjects.collectAsStateWithLifecycle()
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val stitchCount by viewModel.stitchCount.collectAsStateWithLifecycle()
    val showCounterHUD by viewModel.showStitchCounterHUD.collectAsStateWithLifecycle()
    val showPaletteCard by viewModel.showPaletteCard.collectAsStateWithLifecycle()
    val selectedStitchGuide by viewModel.selectedStitchGuide.collectAsStateWithLifecycle()
    val showCreateDialog by viewModel.showCreateDialog.collectAsStateWithLifecycle()
    val showAnalyzeVideoDialog by viewModel.showAnalyzeVideoDialog.collectAsStateWithLifecycle()
    val isAnalyzingVideo by viewModel.isAnalyzingVideo.collectAsStateWithLifecycle()
    val showStitchDictionary by viewModel.showStitchDictionary.collectAsStateWithLifecycle()
    val statusNotification by viewModel.statusNotification.collectAsStateWithLifecycle()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importPatternFromUri(it) }
    }

    val bgBrush = Brush.linearGradient(
        colors = listOf(
            currentTheme.panelBgColor,
            currentTheme.subBgColor,
            Color(0xFFEDE3FA),
            Color(0xFFE3E6FC)
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Kawaii Header
                KawaiiHeader(
                    theme = currentTheme,
                    onClickTitle = { viewModel.returnToPrepScreen() },
                    onChangeTheme = { viewModel.changeTheme(it) }
                )

                Crossfade(targetState = activeState != null, label = "screen_crossfade") { inWorkspace ->
                    if (inWorkspace && activeState != null) {
                        WorkspaceHUD(
                            activeState = activeState!!,
                            stitchCount = stitchCount,
                            showCounterHUD = showCounterHUD,
                            showPaletteCard = showPaletteCard,
                            onReturnToPrep = { viewModel.returnToPrepScreen() },
                            onSelectSection = { viewModel.selectSectionTab(it) },
                            onToggleHighlight = { viewModel.toggleRoundHighlight(it) },
                            onToggleCompletion = { viewModel.toggleRoundCompletion(it) },
                            onOpenStitchGuide = { viewModel.openStitchGuide(it) },
                            onAddMaterial = { viewModel.addMaterialItem(it) },
                            onUpdateCounter = { viewModel.updateStitchCounter(it) },
                            onSaveToMemory = { viewModel.saveProgressToMemory() },
                            onTogglePalette = { viewModel.togglePaletteCard() },
                            onToggleCounter = { viewModel.toggleStitchCounterHUD() },
                            onChangeTheme = { viewModel.changeTheme(it) }
                        )
                    } else {
                        HubPanel(
                            theme = currentTheme,
                            projects = allProjects,
                            onOpenProject = { viewModel.openProject(it) },
                            onDeleteProject = { viewModel.deleteProject(it) },
                            onUpdateProjectStatus = { project, newStatus -> viewModel.updateProjectStatus(project, newStatus) },
                            onArchiveProject = { project -> viewModel.archiveProject(project) },
                            onOpenFilePicker = { filePickerLauncher.launch(arrayOf("*/*")) },
                            onAnalyzeVideo = { videoUrl -> viewModel.analyzeVideoAndCreatePattern(videoUrl, "") },
                            isAnalyzingVideo = isAnalyzingVideo,
                            onOpenStitchDictionaryClick = { viewModel.setShowStitchDictionary(true) },
                            onChangeTheme = { viewModel.changeTheme(it) },
                            onOpenSamplePattern = { viewModel.openSamplePattern(it) }
                        )
                    }
                }
            }

            // Notification Banner Popup
            AnimatedVisibility(
                visible = statusNotification != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            ) {
                statusNotification?.let { msg ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = currentTheme.deepColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .testTag("status_notification_toast")
                    ) {
                        Text(
                            text = msg,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Modals
            selectedStitchGuide?.let { guide ->
                StitchGuideDialog(
                    theme = currentTheme,
                    stitchInfo = guide,
                    onDismiss = { viewModel.closeStitchGuide() }
                )
            }

            if (showCreateDialog) {
                CreatePatternDialog(
                    theme = currentTheme,
                    onCreatePattern = { title, text, materials ->
                        viewModel.createNewPattern(title, text, materials)
                    },
                    onDismiss = { viewModel.setShowCreateDialog(false) }
                )
            }

            if (showAnalyzeVideoDialog) {
                AnalyzeVideoDialog(
                    theme = currentTheme,
                    isAnalyzing = isAnalyzingVideo,
                    onAnalyzeVideo = { videoUrlOrText, notes ->
                        viewModel.analyzeVideoAndCreatePattern(videoUrlOrText, notes)
                    },
                    onDismiss = { viewModel.setShowAnalyzeVideoDialog(false) }
                )
            }

            if (showStitchDictionary) {
                StitchDictionaryModal(
                    theme = currentTheme,
                    onSelectStitch = { stitch ->
                        viewModel.setShowStitchDictionary(false)
                        viewModel.openStitchGuide(stitch.code)
                    },
                    onDismiss = { viewModel.setShowStitchDictionary(false) }
                )
            }
        }
    }
}
