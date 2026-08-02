package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CrochetProjectEntity
import com.example.model.CrochetTheme
import com.example.model.PresetPattern
import com.example.model.SamplePatterns
import com.example.util.SoundManager

@Composable
fun HubPanel(
    theme: CrochetTheme,
    projects: List<CrochetProjectEntity>,
    onOpenProject: (CrochetProjectEntity) -> Unit,
    onDeleteProject: (CrochetProjectEntity) -> Unit,
    onUpdateProjectStatus: (CrochetProjectEntity, String) -> Unit,
    onArchiveProject: (CrochetProjectEntity) -> Unit,
    onOpenFilePicker: () -> Unit,
    onAnalyzeVideo: (String) -> Unit,
    isAnalyzingVideo: Boolean = false,
    onOpenStitchDictionaryClick: () -> Unit,
    onChangeTheme: (CrochetTheme) -> Unit,
    onOpenSamplePattern: (PresetPattern) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Activos, 1 = Archivados
    var videoSearchUrl by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val view = LocalView.current

    val activeProjects = remember(projects) {
        projects.filter { it.status != "ARCHIVED" }
    }
    val archivedProjects = remember(projects) {
        projects.filter { it.status == "ARCHIVED" }
    }

    val displayProjects = if (selectedTab == 0) activeProjects else archivedProjects

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main Modern Glassy Panel Container
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = theme.panelBgColor.copy(alpha = 0.90f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.5.dp, theme.mainColor.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Section Title: Quick Actions Grid
                Text(
                    text = "✨ Reconocimiento de Patrones IA ✨",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = theme.deepColor
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 1. YouTube & TikTok Video Link Search Bar Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = theme.subBgColor.copy(alpha = 0.95f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, theme.deepColor, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(theme.mainColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OndemandVideo,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Pegar Enlace de Video (YouTube / TikTok)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = theme.deepColor
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = theme.deepColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "Reconocimiento multimodal de voz, pantalla y traducción al español",
                                    fontSize = 10.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Interactive Search Bar Input
                        OutlinedTextField(
                            value = videoSearchUrl,
                            onValueChange = { videoSearchUrl = it },
                            placeholder = { Text("Ej: https://youtube.com/watch?v=... o TikTok", fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = theme.deepColor
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        clipboardManager.getText()?.text?.let { pastedText ->
                                            if (pastedText.isNotBlank()) {
                                                videoSearchUrl = pastedText
                                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                                SoundManager.triggerHapticVibration(context, 15L)
                                                SoundManager.playCozyPop()
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentPaste,
                                        contentDescription = "Pegar Enlace",
                                        tint = theme.deepColor
                                    )
                                }
                            },
                            singleLine = true,
                            enabled = !isAnalyzingVideo,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.9f),
                                focusedBorderColor = theme.deepColor,
                                unfocusedBorderColor = theme.mainColor
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_video_search_url")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (isAnalyzingVideo) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = theme.deepColor,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Analizando audio, video y traduciendo... ✨",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.deepColor
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (videoSearchUrl.isNotBlank()) {
                                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                                        SoundManager.triggerHapticVibration(context, 30L)
                                        SoundManager.playConfirm()
                                        onAnalyzeVideo(videoSearchUrl)
                                    }
                                },
                                enabled = videoSearchUrl.isNotBlank(),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = theme.deepColor,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .testTag("btn_search_analyze_video")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Analizar Video con IA ⚡", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Open Local Video or Document PDF File Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.8.dp, theme.mainColor, RoundedCornerShape(20.dp))
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            SoundManager.triggerHapticVibration(context, 20L)
                            onOpenFilePicker()
                        }
                        .testTag("btn_select_file")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(theme.subBgColor, CircleShape)
                                .border(1.dp, theme.mainColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = theme.deepColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Abrir PDF o Video Local",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = theme.deepColor
                            )
                            Text(
                                text = "Importa archivos locales (.mp4, .pdf, .txt, imágenes)",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Presets sample carousel
                Text(
                    text = "🌸 Plantillas de Ejemplo Rápidas 🌸",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = theme.deepColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(SamplePatterns.samples) { sample ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .width(180.dp)
                                .border(1.8.dp, theme.mainColor, RoundedCornerShape(18.dp))
                                .clickable {
                                    val matchedProject = projects.find { it.title == sample.title }
                                    if (matchedProject != null) {
                                        onOpenProject(matchedProject)
                                    } else {
                                        onOpenSamplePattern(sample)
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = sample.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = theme.deepColor
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "🧶 ${sample.sections.size} Secciones",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Header section & Tabs for Active vs Archived Patterns
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💫 Mis Patrones 💫",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = theme.deepColor
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            label = { Text("Activos (${activeProjects.size})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = theme.mainColor,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            label = { Text("Archivados (${archivedProjects.size})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = theme.deepColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Swipe,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Desliza cualquier tarjeta para archivar/desarchivar rápido 👈👉",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (displayProjects.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, theme.mainColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (selectedTab == 0) "🧶 No hay patrones recientes o activos 🧶" else "📦 No hay patrones archivados",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = theme.deepColor
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (selectedTab == 0)
                                    "Tu sección de recientes está vacía. Pega un enlace de YouTube/TikTok arriba o abre un PDF para extraer tu primer patrón ✨"
                                else
                                    "Los patrones que decidas guardar o archivar aparecerán aquí.",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        displayProjects.forEachIndexed { index, item ->
                            val isMostRecent = index == 0 && selectedTab == 0
                            SwipeableProjectCard(
                                item = item,
                                isMostRecent = isMostRecent,
                                theme = theme,
                                onOpenProject = onOpenProject,
                                onDeleteProject = onDeleteProject,
                                onUpdateProjectStatus = onUpdateProjectStatus,
                                onArchiveProject = onArchiveProject
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Diccionario y Guia de Puntos moved to the VERY END
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.8.dp, theme.mainColor, RoundedCornerShape(20.dp))
                ) {
                    OutlinedButton(
                        onClick = onOpenStitchDictionaryClick,
                        shape = RoundedCornerShape(20.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(2.dp)
                            .testTag("btn_stitch_dictionary")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Book, contentDescription = "Guía", tint = theme.deepColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "📖 DICCIONARIO Y GUÍA DE PUNTOS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = theme.deepColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableProjectCard(
    item: CrochetProjectEntity,
    isMostRecent: Boolean,
    theme: CrochetTheme,
    onOpenProject: (CrochetProjectEntity) -> Unit,
    onDeleteProject: (CrochetProjectEntity) -> Unit,
    onUpdateProjectStatus: (CrochetProjectEntity, String) -> Unit,
    onArchiveProject: (CrochetProjectEntity) -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            if (dismissValue == SwipeToDismissBoxValue.EndToStart || dismissValue == SwipeToDismissBoxValue.StartToEnd) {
                if (item.status == "ARCHIVED") {
                    onUpdateProjectStatus(item, "IN_PROGRESS")
                } else {
                    onArchiveProject(item)
                }
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val isArchived = item.status == "ARCHIVED"
            val bgColor = if (isArchived) Color(0xFF4CAF50) else Color(0xFFFF9800)
            val textLabel = if (isArchived) "Desarchivar 🌟" else "Archivar 📦"
            val icon = if (isArchived) Icons.Default.Unarchive else Icons.Default.Archive

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor, RoundedCornerShape(18.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = textLabel,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }
        }
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isMostRecent) theme.subBgColor.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.9f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isMostRecent) 4.dp else 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isMostRecent) 2.2.dp else 1.2.dp,
                    color = if (isMostRecent) theme.deepColor else theme.mainColor,
                    shape = RoundedCornerShape(18.dp)
                )
                .clickable { onOpenProject(item) }
                .testTag("history_item_${item.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = theme.deepColor
                        )

                        if (isMostRecent) {
                            Box(
                                modifier = Modifier
                                    .background(theme.mainColor, CircleShape)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "RECIENTE ✨",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.sp,
                                    color = Color.White
                                )
                            }
                        }

                        // Interactive Status Label Badge
                        StatusLabelBadge(
                            currentStatus = item.status,
                            theme = theme,
                            onStatusSelected = { newStatus ->
                                onUpdateProjectStatus(item, newStatus)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "📄 ${item.sourceFileName} • Sección: ${item.activeSectionKey} • Puntos: ${item.savedStitchCount}",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                }

                IconButton(onClick = { onDeleteProject(item) }) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Eliminar",
                        tint = Color.Red.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusLabelBadge(
    currentStatus: String,
    theme: CrochetTheme,
    onStatusSelected: (String) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val (label, bgColor, textColor) = when (currentStatus) {
        "PAUSED" -> Triple("⏸️ Pausado", Color(0xFFFFF3E0), Color(0xFFE65100))
        "COMPLETED" -> Triple("✅ Completado", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        "ARCHIVED" -> Triple("📦 Archivado", Color(0xFFECEFF1), Color(0xFF455A64))
        else -> Triple("⏳ En Progreso", theme.subBgColor, theme.deepColor)
    }

    Box {
        Surface(
            shape = CircleShape,
            color = bgColor,
            border = BorderStroke(1.dp, textColor.copy(alpha = 0.5f)),
            modifier = Modifier
                .clickable { showMenu = true }
                .testTag("status_badge_${currentStatus}")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("⏳ En Progreso", fontSize = 12.sp) },
                onClick = {
                    showMenu = false
                    onStatusSelected("IN_PROGRESS")
                }
            )
            DropdownMenuItem(
                text = { Text("⏸️ Pausado", fontSize = 12.sp) },
                onClick = {
                    showMenu = false
                    onStatusSelected("PAUSED")
                }
            )
            DropdownMenuItem(
                text = { Text("✅ Completado", fontSize = 12.sp) },
                onClick = {
                    showMenu = false
                    onStatusSelected("COMPLETED")
                }
            )
            DropdownMenuItem(
                text = { Text("📦 Archivado", fontSize = 12.sp) },
                onClick = {
                    showMenu = false
                    onStatusSelected("ARCHIVED")
                }
            )
        }
    }
}
