package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class FridayViewModel(
    application: Application,
    private val repository: FridayRepository
) : AndroidViewModel(application) {

    // --- State Streams ---
    val notes = repository.allNotes.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val tasks = repository.allTasks.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val extensions = repository.allExtensions.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val chatHistory = repository.chatHistory.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // --- Live Telemetry Variables for Scifi Console ---
    private val _cpuLoad = MutableStateFlow(12.4f)
    val cpuLoad: StateFlow<Float> = _cpuLoad.asStateFlow()

    private val _memoryAlloc = MutableStateFlow(4.2f)
    val memoryAlloc: StateFlow<Float> = _memoryAlloc.asStateFlow()

    private val _coreTemp = MutableStateFlow(42)
    val coreTemp: StateFlow<Int> = _coreTemp.asStateFlow()

    private val _neuralLatency = MutableStateFlow(12)
    val neuralLatency: StateFlow<Int> = _neuralLatency.asStateFlow()

    private val _uptimeString = MutableStateFlow("742:12:04")
    val uptimeString: StateFlow<String> = _uptimeString.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    // --- Configurable Preferences ---
    private val _persona = MutableStateFlow("FRIDAY") // "JARVIS" or "FRIDAY"
    val persona: StateFlow<String> = _persona.asStateFlow()

    private val _cloudSyncEnabled = MutableStateFlow(true)
    val cloudSyncEnabled: StateFlow<Boolean> = _cloudSyncEnabled.asStateFlow()

    private val _dataAnonymizationEnabled = MutableStateFlow(true)
    val dataAnonymizationEnabled: StateFlow<Boolean> = _dataAnonymizationEnabled.asStateFlow()

    // --- Main Initializer ---
    init {
        viewModelScope.launch {
            repository.prePopulateIfEmpty()
            // Load saved settings
            _persona.value = repository.getSetting("persona", "FRIDAY")
            _cloudSyncEnabled.value = repository.getSetting("cloud_sync", "true").toBoolean()
            _dataAnonymizationEnabled.value = repository.getSetting("anonymization", "true").toBoolean()

            // Run active telemetry simulation loop
            launchDiagnosticsLoop()
        }
    }

    // --- Diagnostics Simulator ---
    private fun launchDiagnosticsLoop() {
        viewModelScope.launch(Dispatchers.Default) {
            var uptimeSeconds = 742 * 3600 + 12 * 60 + 4
            while (true) {
                delay(2000)
                _cpuLoad.value = 10f + Random.nextFloat() * 8f // 10% to 18%
                _memoryAlloc.value = 4.1f + Random.nextFloat() * 0.4f // 4.1 to 4.5 GB
                _coreTemp.value = 38 + Random.nextInt(8) // 38 to 46 °C
                _neuralLatency.value = 8 + Random.nextInt(7) // 8 to 15 ms

                uptimeSeconds++
                val h = uptimeSeconds / 3600
                val m = (uptimeSeconds % 3600) / 60
                val s = uptimeSeconds % 60
                _uptimeString.value = String.format("%03d:%02d:%02d", h, m, s)
            }
        }
    }

    // --- Persona Config Switcher ---
    fun setPersona(newPersona: String) {
        viewModelScope.launch {
            _persona.value = newPersona
            repository.saveSetting("persona", newPersona)
        }
    }

    fun setCloudSync(enabled: Boolean) {
        viewModelScope.launch {
            _cloudSyncEnabled.value = enabled
            repository.saveSetting("cloud_sync", enabled.toString())
        }
    }

    fun setDataAnonymization(enabled: Boolean) {
        viewModelScope.launch {
            _dataAnonymizationEnabled.value = enabled
            repository.saveSetting("anonymization", enabled.toString())
        }
    }

    // --- Assistant Commands ---
    fun toggleListening() {
        _isListening.value = !_isListening.value
    }

    fun stopListening() {
        _isListening.value = false
    }

    fun addChatMessage(role: String, content: String) {
        viewModelScope.launch {
            repository.addChatMessage(ChatMessageEntity(role = role, content = content))
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun runSystemCommand(prompt: String) {
        if (prompt.isBlank()) return

        // 1. Add user message
        addChatMessage("user", prompt)

        viewModelScope.launch {
            _isGenerating.value = true

            // Local Assistant routing (Offline features if internet or cloud sync is false, or matches basic commands)
            val lowerPrompt = prompt.lowercase().trim()
            var offlineResponse: String? = null

            // Command trigger checks for local utilities
            when {
                lowerPrompt.startsWith("add note") -> {
                    val raw = prompt.substringAfter("add note").trim()
                    val title = raw.substringBefore(":").trim()
                    val text = raw.substringAfter(":").trim()
                    if (title.isNotEmpty() && text.isNotEmpty()) {
                        repository.insertNote(NoteEntity(title = title, content = text, tags = "#neural_os, #user"))
                        offlineResponse = "Acknowledged. Added Note '$title' to your Obsidian workspace databank."
                    }
                }
                lowerPrompt.startsWith("add task") -> {
                    val raw = prompt.substringAfter("add task").trim()
                    val title = raw.substringBefore(":").trim()
                    val desc = if (raw.contains(":")) raw.substringAfter(":").trim() else "Added by voice"
                    if (title.isNotEmpty()) {
                        repository.insertTask(TaskEntity(title = title, description = desc, category = "USER", status = "PENDING", priority = "NORMAL"))
                        offlineResponse = "Directive queued. Set task '$title' in your active Kanban matrix."
                    }
                }
                lowerPrompt.contains("flashlight") -> {
                    offlineResponse = "Toggling interface photon emitter (flashlights initialized)."
                }
                lowerPrompt.contains("wifi") || lowerPrompt.contains("wireless") -> {
                    offlineResponse = "Wireless routing links are currently bound in nominal telemetry."
                }
                lowerPrompt.contains("clear workspace") -> {
                    clearChat()
                    offlineResponse = "Session storage scrub complete. Command line reset."
                }
            }

            if (offlineResponse != null) {
                delay(800) // Simulated realistic processing
                addChatMessage("model", offlineResponse)
                _isGenerating.value = false
                return@launch
            }

            // Execute online model request with Retrofit (Option B)
            val targetPersonaSystemInstruction = if (_persona.value == "JARVIS") {
                "You are J.A.R.V.I.S., a high-tech, analytical, formal male digital assistant. Respond like Tony Stark's assistant with absolute scientific rigor, polite elegance, and technical diagnostic language."
            } else {
                "You are F.R.I.D.A.Y., a dynamic, responsive, witty female digital assistant. Respond with intuitive warmth, occasional humor, and high-tech elegance."
            }

            val finalSystemInstruction = "$targetPersonaSystemInstruction Always prefix code snippets with clear metadata. Keep explanations relatively brief and rich in terminal-like style."
            
            val response = repository.executeGeminiPrompt(prompt, systemInstruction = finalSystemInstruction)
            addChatMessage("model", response)
            _isGenerating.value = false
        }
    }

    // --- Notes Management ---
    private val _isProcessingNote = MutableStateFlow(false)
    val isProcessingNote: StateFlow<Boolean> = _isProcessingNote.asStateFlow()

    private val _voiceRecordingState = MutableStateFlow(false) // false = Idle, true = Recording
    val voiceRecordingState: StateFlow<Boolean> = _voiceRecordingState.asStateFlow()

    fun createNote(title: String, content: String, tags: String, folder: String = "General") {
        viewModelScope.launch {
            repository.insertNote(
                NoteEntity(
                    title = title,
                    content = content,
                    tags = tags,
                    folder = if (folder.isBlank()) "General" else folder
                )
            )
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note)
        }
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch {
            repository.deleteNote(id)
        }
    }

    fun startVoiceRecording() {
        _voiceRecordingState.value = true
    }

    fun stopAndTranscribeVoiceRecording(presetSpeechSample: String? = null) {
        if (!_voiceRecordingState.value) return
        _voiceRecordingState.value = false
        
        viewModelScope.launch {
            _isGenerating.value = true
            // Grab a speech sample
            val speech = presetSpeechSample ?: listOf(
                "Integrate quantum state controllers into the neural memory banks on thread twenty-four",
                "Review flight navigation coordinates for sector seven biometric sync check",
                "Verify security keyhashes inside AndroidManifest and compile telemetry buffers",
                "Refactor network routing layers to reduce packet latency inside the Retrofit client"
            ).random()

            val prompt = """
                The user just dictated a holographic speech instruction inside our operating system:
                "$speech"

                Task: Design a very rich, highly technical markdown note based on this spoken prompt.
                1. Make the Title exciting and futuristic (e.g. "Core-Path Thermal Diagnostics").
                2. Elaborate on the detail of the markdown body content with scifi telemetry, bullet lists, and a formatted python or kotlin code mockup or config if relevant.
                3. Propose appropriate custom tags (comma separated, starting with #) and a matching 1-word Folder Category (e.g. "Diagnostics", "Telemetry", "Algorithms").

                Format your answer EXACTLY using this template structure:
                TITLE: <Futuristic note title>
                FOLDER: <1-word Folder Name>
                TAGS: <comma-separated hashtags>
                CONTENT:
                <Highly detailed multiline scifi technical markdown body>
            """.trimIndent()

            val response = repository.executeGeminiPrompt(
                prompt = prompt,
                systemInstruction = "You are F.R.I.D.A.Y./J.A.R.V.I.S., Tony Stark's advanced AI operating core. Compose a detailed technical note based on dictated verbal speech."
            )

            var parsedTitle = "Voice Memo (${java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(java.util.Date())})"
            var parsedFolder = "Voice-Memos"
            var parsedTags = "#voice_memo, #neural_sync"
            var parsedContent = "Transcription analysis completed successfully."

            if (response.contains("TITLE:") && response.contains("CONTENT:")) {
                try {
                    val titleLine = response.lines().firstOrNull { it.trim().startsWith("TITLE:") }
                    val folderLine = response.lines().firstOrNull { it.trim().startsWith("FOLDER:") }
                    val tagsLine = response.lines().firstOrNull { it.trim().startsWith("TAGS:") }
                    
                    if (titleLine != null) {
                        parsedTitle = titleLine.substringAfter("TITLE:").trim()
                    }
                    if (folderLine != null) {
                        parsedFolder = folderLine.substringAfter("FOLDER:").trim()
                    }
                    if (tagsLine != null) {
                        parsedTags = tagsLine.substringAfter("TAGS:").trim()
                    }

                    val contentIndex = response.indexOf("CONTENT:")
                    if (contentIndex != -1) {
                        parsedContent = response.substring(contentIndex + "CONTENT:".length).trim()
                    }
                } catch (e: Exception) {
                    parsedContent = response
                }
            } else {
                parsedContent = "### Dictated Transcript:\n* \"$speech\"\n\n\n### System Refined Spec:\n$response"
            }

            repository.insertNote(
                NoteEntity(
                    title = parsedTitle,
                    content = parsedContent,
                    tags = parsedTags,
                    folder = parsedFolder,
                    summary = speech
                )
            )
            _isGenerating.value = false
        }
    }

    fun selectNoteAndGenerateAISync(note: NoteEntity) {
        viewModelScope.launch {
            _isProcessingNote.value = true
            _isGenerating.value = true
            try {
                val prompt = """
                    You are J.A.R.V.I.S./F.R.I.D.A.Y neural core. Analyze the following knowledge node:
                    Title: "${note.title}"
                    Content: "${note.content}"

                    Based on this content, execute three directives:
                    1. Formulate 3 to 5 extremely precise, specific terrestrial hashtags/tags (comma-separated, prefix with #, e.g. "#quantum, #astrophysics").
                    2. Categorize this note into a super relevant high-level Folder (1 or 2 words maximum, e.g. "Protocols", "Diagnostics", "Research").
                    3. Write a high-density, 1-sentence analytical executive summary.

                    Format your response EXACTLY using this template (no headers, no markdown blocks, no bolding on keys):
                    TAGS: <your csv hashtags>
                    FOLDER: <your 1-2 word folder category>
                    SUMMARY: <your 1-sentence executive summary>
                """.trimIndent()

                val result = repository.executeGeminiPrompt(
                    prompt = prompt,
                    systemInstruction = "You are a highly analytical AI system processor interface. Break down the text. Respond EXACTLY with the template."
                )

                var parsedTags = note.tags
                var parsedFolder = note.folder
                var parsedSummary = note.summary

                result.lines().forEach { line ->
                    val trimmed = line.trim()
                    when {
                        trimmed.startsWith("TAGS:", ignoreCase = true) -> {
                            parsedTags = line.substringAfter(":").trim()
                        }
                        trimmed.startsWith("FOLDER:", ignoreCase = true) -> {
                            parsedFolder = line.substringAfter(":").trim()
                        }
                        trimmed.startsWith("SUMMARY:", ignoreCase = true) -> {
                            parsedSummary = line.substringAfter(":").trim()
                        }
                    }
                }

                if (parsedTags.isBlank()) parsedTags = "#ai_sync"

                val updatedNote = note.copy(
                    tags = parsedTags,
                    folder = parsedFolder,
                    summary = parsedSummary
                )
                repository.updateNote(updatedNote)
            } catch (e: Exception) {
                // Ignore and log
            } finally {
                _isProcessingNote.value = false
                _isGenerating.value = false
            }
        }
    }

    // --- Tasks Management ---
    fun createTask(title: String, description: String, category: String, priority: String) {
        viewModelScope.launch {
            repository.insertTask(
                TaskEntity(
                    title = title,
                    description = description,
                    category = category,
                    status = "PENDING",
                    priority = priority
                )
            )
        }
    }

    fun updateTaskStatus(task: TaskEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateTask(task.copy(status = newStatus))
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    // --- Extension Toggler ---
    fun toggleExtensionInstallation(entity: ExtensionEntity) {
        viewModelScope.launch {
            val updated = entity.copy(isInstalled = !entity.isInstalled)
            repository.updateExtension(updated)
        }
    }
}

class FridayViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val database = Room.databaseBuilder(
            application.applicationContext,
            FridayDatabase::class.java,
            "friday_db"
        ).fallbackToDestructiveMigration().build()
        val dao = database.fridayDao()
        val repository = FridayRepository(dao)
        return FridayViewModel(application, repository) as T
    }
}
