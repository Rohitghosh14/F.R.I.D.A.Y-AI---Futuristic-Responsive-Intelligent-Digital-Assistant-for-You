package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FridayRepository(private val dao: FridayDao) {

    // --- Notes ---
    val allNotes: Flow<List<NoteEntity>> = dao.getAllNotes()

    suspend fun insertNote(note: NoteEntity) = dao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = dao.updateNote(note)
    suspend fun deleteNote(id: Int) = dao.deleteNoteById(id)

    // --- Tasks ---
    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()

    suspend fun insertTask(task: TaskEntity) = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun deleteTask(id: Int) = dao.deleteTaskById(id)

    // --- Extensions ---
    val allExtensions: Flow<List<ExtensionEntity>> = dao.getAllExtensions()

    suspend fun updateExtension(extension: ExtensionEntity) = dao.updateExtension(extension)

    // --- Chat messages ---
    val chatHistory: Flow<List<ChatMessageEntity>> = dao.getAllChatMessages()

    suspend fun addChatMessage(message: ChatMessageEntity) = dao.insertChatMessage(message)
    suspend fun clearChatHistory() = dao.clearChatHistory()

    // --- Settings ---
    suspend fun getSetting(key: String, defaultValue: String): String {
        return dao.getSetting(key)?.value ?: defaultValue
    }

    suspend fun saveSetting(key: String, value: String) {
        dao.insertSetting(SettingEntity(key, value))
    }

    // --- Populate Initial Data on First Run ---
    suspend fun prePopulateIfEmpty() = withContext(Dispatchers.IO) {
        val existingNotes = allNotes.firstOrNull() ?: emptyList()
        if (existingNotes.isEmpty()) {
            // Sample Notes
            dao.insertNote(
                NoteEntity(
                    title = "Architecture Specs",
                    content = """The A.E.G.I.S. protocol dictates a distributed microservices approach with a centralized neural routing mesh.

### System Topology
Initial boot sequence requires synchronization across all peripheral nodes before engaging the core reasoning engine.

```python
def initialize_mesh(nodes: list) -> bool:
    # Establish quantum link with peripheral nodes
    for node in nodes:
        status = node.ping(timeout=0.5)
        if not status.active:
            raise ConnectionError(f"Node {node.id} offline")
    
    return True
```

### Phase 2 Deployment
* Initialize vector database connections.
* Load pre-trained models into VRAM.
* Verify cryptographic signatures of all incoming telemetry.""",
                    tags = "#architecture, #draft",
                    created = 1715675400000L, // 2024-05-14T08:30:00Z
                    folder = "Core-AI",
                    summary = "System specs defining the decentralized microservices architecture and connection flow for the peripheral nodes."
                )
            )

            dao.insertNote(
                NoteEntity(
                    title = "VRAM Matrix Refactoring",
                    content = """Voice note dictation on high-speed async core loops.
Need to investigate potential VRAM thread scheduling overhead when the model candidate generation exceeds 2.0s.

### Directives:
* Optimize floating point representation inside Retrofit client.
* Move tensor coefficient calculations to secondary GPU matrix.
* Enable persistent key-value metadata cache in localized Room entities.""",
                    tags = "#neural_os, #voice_memo",
                    created = System.currentTimeMillis() - 7200000L, // 2 hours ago
                    folder = "Voice-Memos",
                    summary = "Voice memo on refactoring VRAM core reasoning loops to decrease response latency under heavy load."
                )
            )

            // Sample Tasks
            dao.insertTask(
                TaskEntity(
                    title = "Analyze System Logs",
                    description = "Analyze the incoming error sequences and database connection pools for query latency optimization.",
                    category = "DIAGNOSTICS",
                    status = "PENDING",
                    priority = "NORMAL"
                )
            )
            dao.insertTask(
                TaskEntity(
                    title = "Patch Security Vulnerability",
                    description = "Apply kernel signature updates and re-key biometric verification tokens.",
                    category = "CRITICAL",
                    status = "PENDING",
                    priority = "CRITICAL"
                )
            )
            dao.insertTask(
                TaskEntity(
                    title = "Compile Neural Net Weights",
                    description = "Optimize floating point representation and load tensor coefficients on local GPU kernel.",
                    category = "ACTIVE",
                    status = "PROCESSING",
                    priority = "HIGH"
                )
            )
            dao.insertTask(
                TaskEntity(
                    title = "Initialize Core Protocols",
                    description = "Verify integrity signatures and synchronize local clock variables.",
                    category = "SYSTEM",
                    status = "RESOLVED",
                    priority = "NORMAL"
                )
            )

            // Sample Extensions
            val defaultExtensions = listOf(
                ExtensionEntity("weather", "Global Weather Sync", "partly_cloudy_day", "Real-time meteorological data stream with predictive modeling integration.", true, "Productivity", "v2.4.1"),
                ExtensionEntity("copilot", "Neural Copilot", "terminal", "Advanced syntax prediction, code refactoring, and AST analysis protocols.", true, "Developer", "v4.0.0"),
                ExtensionEntity("vault", "Krypton Vault", "lock", "Zero-knowledge encryption layer for credentials and sensitive environment variables.", true, "Security", "v1.8.2"),
                ExtensionEntity("scanner", "Optic Decode", "qr_code_scanner", "High-speed QR and barcode processing matrix.", false, "Productivity", "v1.0.0"),
                ExtensionEntity("translator", "Babel Core", "translate", "Neural machine translation engine supporting 120+ terrestrial languages.", true, "Productivity", "v3.1.0"),
                ExtensionEntity("calc", "Quantum Calc", "calculate", "Advanced mathematical solver and equation visualizer module.", true, "Productivity", "v1.0.5"),
                ExtensionEntity("clipboard", "Buffer Array", "content_paste", "Multi-slot clipboard history and formatting pipeline.", false, "Productivity", "v1.2.0"),
                ExtensionEntity("news", "Data Stream", "newspaper", "Aggregated global telemetry and event monitoring feed.", false, "Productivity", "v1.0.1")
            )
            dao.insertExtensions(defaultExtensions)
        }
    }

    // --- Gemini Call Execution ---
    suspend fun executeGeminiPrompt(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: Gemini API Key is unconfigured. Please enter it securely in the AI Studio Secrets panel."
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = systemInstruction?.let { Content(parts = listOf(Part(text = it))) }
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Query complete, but F.R.I.D.A.Y. was unable to interpret the reply envelope."
        } catch (e: Exception) {
            "Core response failure: ${e.localizedMessage ?: "Connection reset by peer"}"
        }
    }
}
