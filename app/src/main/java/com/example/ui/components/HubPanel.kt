package com.example.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CrochetProjectEntity
import com.example.model.CrochetTheme
import com.example.model.PresetPattern
import com.example.model.SamplePatterns
import com.example.util.SoundManager
import com.example.util.dashedBorder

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
    var showNewProjectDialog by remember { mutableStateOf(false) }

    val activeProjects = remember(projects) {
        projects.filter { it.status != "ARCHIVED" }
    }
    val archivedProjects = remember(projects) {
        projects.filter { it.status == "ARCHIVED" }
    }

    val displayProjects = if (selectedTab == 0) activeProjects else archivedProjects

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. Hero Logo Section (Centered in the upper space)
        item {
            Box(
                modifier = Modifier
                    .fillParentMaxHeight(0.38f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                HeroLogo(theme = theme)
            }
        }

        // 1. "Start New Project +" Button
        item {
            Button(
                onClick = { showNewProjectDialog = true },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.deepColor,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 16.dp)
                    .border(2.dp, Color.White, RoundedCornerShape(20.dp))
                    .testTag("btn_start_new_project")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome, 
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "EMPEZAR NUEVO PROYECTO +", 
                        fontWeight = FontWeight.ExtraBold, 
                        fontSize = 16.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // 2. Presets section
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                    items(SamplePatterns.samples, key = { it.title }) { sample ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .width(180.dp)
                                .dashedBorder(1.2.dp, theme.mainColor, RoundedCornerShape(18.dp), on = 3.dp, off = 3.dp)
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
            }
        }

        // 3. Tabs & Filters Header
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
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
            }
        }

        // 4. Projects List
        if (displayProjects.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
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
                                "Tu sección de recientes está vacía. ¡Empieza un nuevo proyecto arriba! ✨"
                            else
                                "Los patrones que decidas guardar o archivar aparecerán aquí.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            itemsIndexed(displayProjects, key = { _, item -> item.id }) { index, item ->
                val isMostRecent = index == 0 && selectedTab == 0
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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

        // 5. Dictionary Button
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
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

        // Extra padding at bottom
        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showNewProjectDialog) {
        NewProjectDialog(
            theme = theme,
            onDismiss = { showNewProjectDialog = false },
            onOpenFilePicker = { 
                showNewProjectDialog = false
                onOpenFilePicker() 
            },
            onAnalyzeVideo = { url ->
                showNewProjectDialog = false
                onAnalyzeVideo(url)
            }
        )
    }
}

@Composable
fun HeroLogo(theme: CrochetTheme) {
    val infiniteTransition = rememberInfiniteTransition(label = "hero_logo_anim")
    val floatAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_float"
    )

    val logoText = "Crochet Studio"
    val textStyle = TextStyle(
        fontFamily = FontFamily.Cursive,
        fontWeight = FontWeight.Black,
        fontSize = 46.sp,
        textAlign = TextAlign.Center
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer { translationY = floatAnim }
    ) {
        // Large contoured Flower
        Box(contentAlignment = Alignment.Center) {
            // Glow/Shadow layer
            Text(
                text = "🌸",
                fontSize = 110.sp,
                style = TextStyle(
                    shadow = Shadow(
                        color = theme.mainColor.copy(alpha = 0.4f),
                        blurRadius = 30f
                    )
                )
            )
            // Contour layer (8 directions for a thick outline)
            val contourOffset = 3.dp
            listOf(
                Offset(-1f, -1f), Offset(1f, -1f), Offset(-1f, 1f), Offset(1f, 1f),
                Offset(0f, -1f), Offset(0f, 1f), Offset(-1f, 0f), Offset(1f, 0f)
            ).forEach { offset ->
                Text(
                    text = "🌸",
                    fontSize = 106.sp,
                    color = Color.White,
                    modifier = Modifier.offset(
                        x = (offset.x * contourOffset.value).dp,
                        y = (offset.y * contourOffset.value).dp
                    )
                )
            }
            // Main emoji
            Text(text = "🌸", fontSize = 100.sp)
        }

        Spacer(modifier = Modifier.height(0.dp))

        // Contoured Text
        Box(contentAlignment = Alignment.Center) {
            // White outline contour (8 directions)
            val textContourOffset = 2.dp
            listOf(
                Offset(-1f, -1f), Offset(1f, -1f), Offset(-1f, 1f), Offset(1f, 1f),
                Offset(0f, -1f), Offset(0f, 1f), Offset(-1f, 0f), Offset(1f, 0f)
            ).forEach { offset ->
                Text(
                    text = logoText,
                    style = textStyle.copy(color = Color.White),
                    modifier = Modifier.offset(
                        x = (offset.x * textContourOffset.value).dp,
                        y = (offset.y * textContourOffset.value).dp
                    )
                )
            }
            
            // Main color text
            Text(
                text = logoText,
                style = textStyle.copy(
                    color = theme.deepColor,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.05f),
                        offset = Offset(0f, 4f),
                        blurRadius = 4f
                    )
                )
            )
        }
    }
}

@Composable
fun NewProjectDialog(
    theme: CrochetTheme,
    onDismiss: () -> Unit,
    onOpenFilePicker: () -> Unit,
    onAnalyzeVideo: (String) -> Unit
) {
    var videoSearchUrl by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = theme.panelBgColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(3.dp, theme.mainColor, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "✨ Nuevo Proyecto ✨",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = theme.deepColor,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(20.dp))

                // Option 1: File Picker
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenFilePicker() }
                        .border(1.5.dp, theme.mainColor.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = theme.deepColor)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Abrir Archivo Local", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("PDF, Imágenes, Video, TXT", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Text("— O PEGAR ENLACE —", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                
                Spacer(modifier = Modifier.height(12.dp))

                // Option 2: URL Input
                OutlinedTextField(
                    value = videoSearchUrl,
                    onValueChange = { videoSearchUrl = it },
                    placeholder = { Text("YouTube / TikTok / URL", fontSize = 12.sp) },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                clipboardManager.getText()?.text?.let { pastedText ->
                                    if (pastedText.isNotBlank()) {
                                        videoSearchUrl = pastedText
                                        SoundManager.playCozyPop()
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = "Pegar", tint = theme.deepColor)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = theme.deepColor,
                        unfocusedBorderColor = theme.mainColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { if (videoSearchUrl.isNotBlank()) onAnalyzeVideo(videoSearchUrl) },
                    enabled = videoSearchUrl.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.deepColor),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("ANALIZAR CON IA ⚡", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = Color.Gray, fontSize = 12.sp)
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
