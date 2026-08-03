package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CrochetDatabase
import com.example.data.CrochetProjectEntity
import com.example.data.CrochetRepository
import com.example.data.PatternRoundEntity
import com.example.data.PatternSectionEntity
import com.example.model.CrochetTheme
import com.example.model.PatternParser
import com.example.model.SamplePatterns
import com.example.model.StitchGuide
import com.example.model.StitchInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import android.net.Uri
import android.provider.OpenableColumns
import com.example.util.SoundManager

data class ActiveProjectState(
    val project: CrochetProjectEntity,
    val sections: List<PatternSectionEntity>,
    val activeSectionKey: String,
    val rounds: List<PatternRoundEntity>,
    val materials: List<String>,
    val checkedMaterials: Set<Int>,
    val theme: CrochetTheme
)

class CrochetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CrochetRepository

    val allProjects: StateFlow<List<CrochetProjectEntity>>

    private val _activeProjectState = MutableStateFlow<ActiveProjectState?>(null)
    val activeProjectState: StateFlow<ActiveProjectState?> = _activeProjectState.asStateFlow()

    private val _currentTheme = MutableStateFlow(CrochetTheme.PINK)
    val currentTheme: StateFlow<CrochetTheme> = _currentTheme.asStateFlow()

    private val _stitchCount = MutableStateFlow(0)
    val stitchCount: StateFlow<Int> = _stitchCount.asStateFlow()

    private val _showStitchCounterHUD = MutableStateFlow(false)
    val showStitchCounterHUD: StateFlow<Boolean> = _showStitchCounterHUD.asStateFlow()

    private val _showPaletteCard = MutableStateFlow(false)
    val showPaletteCard: StateFlow<Boolean> = _showPaletteCard.asStateFlow()

    private val _selectedStitchGuide = MutableStateFlow<StitchInfo?>(null)
    val selectedStitchGuide: StateFlow<StitchInfo?> = _selectedStitchGuide.asStateFlow()

    private val _showCreateDialog = MutableStateFlow(false)
    val showCreateDialog: StateFlow<Boolean> = _showCreateDialog.asStateFlow()

    private val _showAnalyzeVideoDialog = MutableStateFlow(false)
    val showAnalyzeVideoDialog: StateFlow<Boolean> = _showAnalyzeVideoDialog.asStateFlow()

    private val _isAnalyzingVideo = MutableStateFlow(false)
    val isAnalyzingVideo: StateFlow<Boolean> = _isAnalyzingVideo.asStateFlow()

    private val _showStitchDictionary = MutableStateFlow(false)
    val showStitchDictionary: StateFlow<Boolean> = _showStitchDictionary.asStateFlow()

    private val _showIntro = MutableStateFlow(true)
    val showIntro: StateFlow<Boolean> = _showIntro.asStateFlow()

    private val _statusNotification = MutableStateFlow<String?>(null)
    val statusNotification: StateFlow<String?> = _statusNotification.asStateFlow()

    init {
        val dao = CrochetDatabase.getDatabase(application).crochetDao()
        repository = CrochetRepository(dao)

        allProjects = repository.allProjects.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun openSamplePattern(sample: com.example.model.PresetPattern) {
        viewModelScope.launch {
            val existing = allProjects.value.find { it.title == sample.title }
            if (existing != null) {
                openProject(existing)
            } else {
                val projectId = repository.createProject(
                    title = sample.title,
                    sourceFileName = sample.sourceName,
                    sourceFileUri = "",
                    themeName = sample.themeName,
                    materials = sample.materials,
                    sectionsMap = sample.sections
                )
                val newProj = repository.getProjectById(projectId)
                if (newProj != null) {
                    openProject(newProj)
                }
            }
        }
    }

    fun openProject(project: CrochetProjectEntity) {
        viewModelScope.launch {
            SoundManager.playConfirm(getApplication())
            repository.touchProjectLastOpened(project.id)
            val sections = repository.getSectionsForProject(project.id)
            val activeSectionKey = project.activeSectionKey.ifEmpty { sections.firstOrNull()?.sectionKey ?: "general" }
            val activeSectionEntity = sections.find { it.sectionKey == activeSectionKey } ?: sections.firstOrNull()

            val rounds = if (activeSectionEntity != null) {
                repository.getRoundsForSection(activeSectionEntity.id)
            } else emptyList()

            val materials = if (project.materialsJson.isNotEmpty()) {
                project.materialsJson.split(",")
            } else listOf("Ganchillo recomendado", "Lana base")

            val checkedMaterials = project.checkedMaterialsJson.split(",")
                .filter { it.isNotEmpty() }
                .mapNotNull { it.toIntOrNull() }
                .toSet()

            val theme = CrochetTheme.fromName(project.themeName)
            _currentTheme.value = theme
            _stitchCount.value = project.savedStitchCount

            _activeProjectState.value = ActiveProjectState(
                project = project,
                sections = sections,
                activeSectionKey = activeSectionKey,
                rounds = rounds,
                materials = materials,
                checkedMaterials = checkedMaterials,
                theme = theme
            )
        }
    }

    fun returnToPrepScreen() {
        SoundManager.playBack(getApplication())
        _activeProjectState.value = null
        _showStitchCounterHUD.value = false
        _showPaletteCard.value = false
    }

    fun dismissIntro() {
        SoundManager.playMarimbaIntro(getApplication())
        _showIntro.value = false
    }

    fun selectSectionTab(sectionKey: String) {
        val currentState = _activeProjectState.value ?: return
        viewModelScope.launch {
            val secEntity = currentState.sections.find { it.sectionKey == sectionKey }
            val newRounds = if (secEntity != null) {
                repository.getRoundsForSection(secEntity.id)
            } else emptyList()

            val updatedProject = currentState.project.copy(activeSectionKey = sectionKey)
            _activeProjectState.value = currentState.copy(
                project = updatedProject,
                activeSectionKey = sectionKey,
                rounds = newRounds
            )

            repository.updateProgress(currentState.project.id, _stitchCount.value, sectionKey)
        }
    }

    fun toggleRoundHighlight(round: PatternRoundEntity) {
        val currentState = _activeProjectState.value ?: return
        viewModelScope.launch {
            val newHighlightState = !round.isHighlighted
            repository.updateRoundState(round.id, round.isCompleted, newHighlightState)

            val updatedRounds = currentState.rounds.map { r ->
                if (r.id == round.id) r.copy(isHighlighted = newHighlightState) else r
            }
            _activeProjectState.value = currentState.copy(rounds = updatedRounds)
        }
    }

    fun toggleRoundCompletion(round: PatternRoundEntity) {
        val currentState = _activeProjectState.value ?: return
        viewModelScope.launch {
            val newCompletion = !round.isCompleted
            repository.updateRoundState(round.id, newCompletion, round.isHighlighted)

            val updatedRounds = currentState.rounds.map { r ->
                if (r.id == round.id) r.copy(isCompleted = newCompletion) else r
            }
            _activeProjectState.value = currentState.copy(rounds = updatedRounds)
        }
    }

    fun updateStitchCounter(deltaOrReset: Any) {
        when (deltaOrReset) {
            "R" -> {
                SoundManager.playCozyPop() // Kept as is or update to support context if needed
                _stitchCount.value = 0
            }
            10 -> {
                SoundManager.playSoftYarnSound()
                _stitchCount.value = _stitchCount.value + 10
            }
            else -> {
                SoundManager.playCounterClick(getApplication())
                val delta = if (deltaOrReset is Int) deltaOrReset else 1
                _stitchCount.value = maxOf(0, _stitchCount.value + delta)
            }
        }
    }

    fun saveProgressToMemory() {
        val currentState = _activeProjectState.value ?: return
        viewModelScope.launch {
            SoundManager.playPositive(getApplication())
            repository.updateProgress(
                projectId = currentState.project.id,
                count = _stitchCount.value,
                activeSectionKey = currentState.activeSectionKey
            )
            showNotification("✨ Progreso guardado: ${_stitchCount.value} puntos")
        }
    }

    fun importPatternFromUri(uri: Uri) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            var fileName = "Patrón_Importado"
            try {
                app.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        fileName = cursor.getString(nameIndex)
                    }
                }
            } catch (e: Exception) {
                fileName = uri.lastPathSegment ?: "Patrón_Importado"
            }

            val mimeType = app.contentResolver.getType(uri) ?: guessMimeTypeFromName(fileName)
            val titleClean = fileName.substringBeforeLast(".").replace("_", " ").replace("-", " ")
            _isAnalyzingVideo.value = true

            try {
                val result = if (mimeType.startsWith("text/") || mimeType == "application/octet-stream") {
                    // Plain text files: read as text and let Gemini analyze the real content.
                    val text = try {
                        app.contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() } ?: ""
                    } catch (e: Exception) { "" }

                    if (text.isBlank()) {
                        showNotification("❌ No se pudo leer el archivo $fileName")
                        return@launch
                    }
                    com.example.util.GeminiVideoAnalyzer.analyzeText(text, fileName, "")
                } else {
                    // Binary files (image, PDF, audio, video): read raw bytes — never as
                    // text, since that corrupts binary data — and send them to Gemini
                    // for real multimodal analysis (OCR / transcription / video analysis).
                    val bytes = try {
                        app.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    } catch (e: Exception) { null }

                    if (bytes == null || bytes.isEmpty()) {
                        showNotification("❌ No se pudo leer el archivo $fileName")
                        return@launch
                    }
                    com.example.util.GeminiVideoAnalyzer.analyzeFile(bytes, mimeType, fileName, "")
                }

                if (!result.success) {
                    showNotification("❌ ${result.errorMessage ?: "No se pudo extraer un patrón real de $fileName"}")
                    return@launch
                }

                val parsedSections = result.sections.mapValues { (_, instructions) ->
                    instructions.map { it.text to it.code }
                }
                val materials = result.materials

                val projectId = repository.createProject(
                    title = if (result.title.isNotBlank() && result.title != "Patrón Analizado") result.title else "📂 $titleClean",
                    sourceFileName = fileName,
                    sourceFileUri = uri.toString(),
                    themeName = _currentTheme.value.name,
                    materials = materials,
                    sectionsMap = parsedSections
                )

                val newProject = repository.getProjectById(projectId)
                if (newProject != null) {
                    SoundManager.playPositive(getApplication())
                    openProject(newProject)
                }
                showNotification("📂 Archivo importado y analizado: $fileName")
            } catch (e: Exception) {
                showNotification("❌ Error al importar $fileName: ${e.message}")
            } finally {
                _isAnalyzingVideo.value = false
            }
        }
    }

    private fun guessMimeTypeFromName(fileName: String): String {
        val ext = fileName.substringAfterLast(".", "").lowercase()
        return when (ext) {
            "txt" -> "text/plain"
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "mp3" -> "audio/mpeg"
            "wav" -> "audio/wav"
            "m4a" -> "audio/mp4"
            "mp4" -> "video/mp4"
            "mov" -> "video/quicktime"
            else -> "application/octet-stream"
        }
    }

    fun changeTheme(theme: CrochetTheme) {
        _currentTheme.value = theme
        val currentState = _activeProjectState.value ?: return
        _activeProjectState.value = currentState.copy(theme = theme)
        viewModelScope.launch {
            repository.updateTheme(currentState.project.id, theme.name)
        }
    }

    fun addMaterialItem(newMaterial: String) {
        val currentState = _activeProjectState.value ?: return
        if (newMaterial.isBlank()) return
        val updatedMaterials = currentState.materials + newMaterial.trim()
        _activeProjectState.value = currentState.copy(materials = updatedMaterials)
        viewModelScope.launch {
            repository.updateMaterials(currentState.project.id, updatedMaterials)
        }
    }

    fun toggleMaterialChecked(index: Int) {
        val currentState = _activeProjectState.value ?: return
        val currentChecked = currentState.checkedMaterials.toMutableSet()
        if (currentChecked.contains(index)) {
            currentChecked.remove(index)
        } else {
            currentChecked.add(index)
        }
        
        _activeProjectState.value = currentState.copy(checkedMaterials = currentChecked)
        
        viewModelScope.launch {
            repository.updateCheckedMaterials(
                currentState.project.id, 
                currentChecked.joinToString(",")
            )
        }
    }

    fun createNewPattern(title: String, rawPatternText: String, materialsText: String) {
        viewModelScope.launch {
            SoundManager.playPositive(getApplication())
            val parsedSections = PatternParser.parseRawText(rawPatternText)
            val materials = if (materialsText.isNotBlank()) {
                materialsText.split("\n", ",").map { it.trim() }.filter { it.isNotEmpty() }
            } else {
                PatternParser.extractMaterialsAndSpecs(rawPatternText)
            }

            val projectId = repository.createProject(
                title = title.ifBlank { "Nuevo Patrón ✨" },
                sourceFileName = "${title.lowercase().replace(" ", "_")}.pdf",
                sourceFileUri = "",
                themeName = _currentTheme.value.name,
                materials = materials,
                sectionsMap = parsedSections
            )

            val newProject = repository.getProjectById(projectId)
            if (newProject != null) {
                openProject(newProject)
            }
            _showCreateDialog.value = false
            showNotification("🌸 ¡Patrón creado exitosamente!")
        }
    }

    fun deleteProject(project: CrochetProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project.id)
            if (_activeProjectState.value?.project?.id == project.id) {
                returnToPrepScreen()
            }
            showNotification("🗑️ Patrón eliminado")
        }
    }

    fun updateProjectStatus(project: CrochetProjectEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateProjectStatus(project.id, newStatus)
            SoundManager.playConfirm(getApplication())
            val label = when (newStatus) {
                "PAUSED" -> "⏸️ Proyecto Pausado"
                "COMPLETED" -> "✅ ¡Proyecto Completado!"
                "ARCHIVED" -> "📦 Proyecto Archivado"
                else -> "⏳ En Progreso"
            }
            showNotification(label)
        }
    }

    fun archiveProject(project: CrochetProjectEntity) {
        updateProjectStatus(project, "ARCHIVED")
    }

    fun toggleStitchCounterHUD() {
        _showStitchCounterHUD.value = !_showStitchCounterHUD.value
    }

    fun togglePaletteCard() {
        _showPaletteCard.value = !_showPaletteCard.value
    }

    fun openStitchGuide(code: String) {
        _selectedStitchGuide.value = StitchGuide.getByCode(code)
    }

    fun closeStitchGuide() {
        _selectedStitchGuide.value = null
    }

    fun setShowCreateDialog(show: Boolean) {
        _showCreateDialog.value = show
    }

    fun setShowAnalyzeVideoDialog(show: Boolean) {
        _showAnalyzeVideoDialog.value = show
    }

    fun setShowStitchDictionary(show: Boolean) {
        _showStitchDictionary.value = show
    }

    fun analyzeVideoAndCreatePattern(videoUrlOrText: String, additionalNotes: String) {
        viewModelScope.launch {
            _isAnalyzingVideo.value = true
            SoundManager.playHover(getApplication())
            try {
                val result = com.example.util.GeminiVideoAnalyzer.analyzeVideoInput(videoUrlOrText, additionalNotes)

                if (!result.success) {
                    // Never create a project from a failed/empty analysis —
                    // that would look like a successful import with silently
                    // fabricated content. Tell the user honestly instead.
                    showNotification("❌ ${result.errorMessage ?: "No se pudo extraer un patrón real del contenido"}")
                    return@launch
                }

                val parsedSections = result.sections.mapValues { (_, instructions) ->
                    instructions.map { it.text to it.code }
                }
                val materials = result.materials

                val projectId = repository.createProject(
                    title = result.title,
                    sourceFileName = if (videoUrlOrText.contains("youtu", ignoreCase = true)) "YouTube_Video.mp4" else "Contenido_Analizado",
                    sourceFileUri = if (videoUrlOrText.startsWith("http")) videoUrlOrText else "",
                    themeName = _currentTheme.value.name,
                    materials = materials,
                    sectionsMap = parsedSections
                )

                val newProject = repository.getProjectById(projectId)
                if (newProject != null) {
                    SoundManager.playPositive(getApplication())
                    openProject(newProject)
                }
                _showAnalyzeVideoDialog.value = false
                showNotification("🎥 ¡Patrón extraído del video!")
            } catch (e: Exception) {
                showNotification("❌ Error al analizar video: ${e.message}")
            } finally {
                _isAnalyzingVideo.value = false
            }
        }
    }

    private fun showNotification(msg: String) {
        _statusNotification.value = msg
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000)
            if (_statusNotification.value == msg) {
                _statusNotification.value = null
            }
        }
    }
}
