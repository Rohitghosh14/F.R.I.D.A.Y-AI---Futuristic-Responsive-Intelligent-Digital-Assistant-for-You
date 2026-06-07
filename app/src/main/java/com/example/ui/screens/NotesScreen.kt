package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoteEntity
import com.example.ui.FridayViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NotesScreen(
    viewModel: FridayViewModel,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    val notes by viewModel.notes.collectAsState()
    val isProcessingNote by viewModel.isProcessingNote.collectAsState()
    val voiceRecordingState by viewModel.voiceRecordingState.collectAsState()

    var selectedNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    // Navigation and searching filters
    var searchQuery by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("All") }

    // Dynamic folders parsed from actual notes (e.g. "Core-AI", "Voice-Memos" etc.)
    val folders = remember(notes) {
        val list = mutableListOf("All")
        notes.forEach { note ->
            if (note.folder.isNotBlank() && !list.contains(note.folder)) {
                list.add(note.folder)
            }
        }
        list
    }

    // Set first note as default choice
    LaunchedEffect(notes) {
        if (selectedNote == null && notes.isNotEmpty()) {
            selectedNote = notes.firstOrNull()
        }
    }

    // Editor field states for viewing / updating existing documents
    var isEditing by remember { mutableStateOf(false) }
    var editTitle by remember { mutableStateOf("") }
    var editContent by remember { mutableStateOf("") }
    var editTags by remember { mutableStateOf("") }
    var editFolder by remember { mutableStateOf("") }

    LaunchedEffect(selectedNote) {
        selectedNote?.let {
            editTitle = it.title
            editContent = it.content
            editTags = it.tags
            editFolder = it.folder
            isEditing = false
        }
    }

    // Secondary scratchpad locally cached memo state
    var scratchpadText by remember { mutableStateOf("") }

    // Dynamic filtering for search indexing
    val filteredNotes = remember(notes, selectedFolder, searchQuery) {
        notes.filter { note ->
            val matchFolder = if (selectedFolder == "All") true else note.folder.equals(selectedFolder, ignoreCase = true)
            val matchSearch = if (searchQuery.isBlank()) true else {
                note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true) ||
                note.tags.contains(searchQuery, ignoreCase = true)
            }
            matchFolder && matchSearch
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0510))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 70.dp) // height of nav bottom safe bar
        ) {
            
            // ==========================================
            // 1. SIDEBAR: Folders Filter list & Search
            // ==========================================
            Column(
                modifier = Modifier
                    .width(170.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF1C1B1F).copy(alpha = 0.5f))
                    .drawBehind {
                        drawLine(
                            color = Color(0x11FFFFFF),
                            start = Offset(size.width, 0f),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(8.dp)
            ) {
                // Search Input Matrix
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Nodes...", fontSize = 10.sp, color = Color.White.copy(alpha = 0.3f)) },
                    leadingIcon = { Icon(Icons.Default.Search, "Search", tint = themeColor, modifier = Modifier.size(12.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(14.dp)) {
                                Icon(Icons.Default.Close, "Clear", tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(10.dp))
                            }
                        }
                    },
                    textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedContainerColor = Color(0xFF0A0510),
                        unfocusedContainerColor = Color(0xFF0A0510)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FOLDERS",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Icon(
                        imageVector = Icons.Default.CreateNewFolder,
                        contentDescription = "New folder",
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier
                            .size(13.dp)
                            .clickable { showCreateDialog = true }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Folders Quick Filters list
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    folders.forEach { folderName ->
                        val isSelected = selectedFolder == folderName
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSelected) themeColor.copy(alpha = 0.12f) else Color.Transparent)
                                .clickable { selectedFolder = folderName }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.FolderOpen else Icons.Default.Folder,
                                contentDescription = "FolderIcon",
                                tint = if (isSelected) themeColor else Color.White.copy(alpha = 0.4f),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = folderName,
                                color = if (isSelected) themeColor else Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ACTIVE INDEX (${filteredNotes.size})",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // Notes items inside selected folder
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredNotes) { note ->
                        val isSelected = selectedNote?.id == note.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) themeColor.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { selectedNote = note }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Article,
                                    contentDescription = "Doc",
                                    tint = if (isSelected) themeColor else Color.White.copy(alpha = 0.4f),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = note.title,
                                    color = if (isSelected) themeColor else Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // 2. CENTER PANEL: Note Editor & Markdown preview
            // ==========================================
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp)
            ) {
                selectedNote?.let { note ->
                    // AI Scanning Status Header
                    AnimatedVisibility(
                        visible = isProcessingNote,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(themeColor.copy(alpha = 0.15f))
                                .border(1.dp, themeColor, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    color = themeColor,
                                    strokeWidth = 1.5.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "AI CORE RUNNING SEMANTIC STRUCTURING PROTOCOLS...",
                                    color = themeColor,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Rendered Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FOLDER: ${note.folder.uppercase()}",
                                color = themeColor.copy(alpha = 0.6f),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            if (!isEditing) {
                                Text(
                                    text = note.title,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                OutlinedTextField(
                                    value = editTitle,
                                    onValueChange = { editTitle = it },
                                    textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = themeColor, unfocusedBorderColor = Color.White.copy(0.1f)),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                            }
                        }

                        // Toolbar Editor Actions
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // AI Suggest Tags & Organize Folder Btn
                            IconButton(
                                onClick = { viewModel.selectNoteAndGenerateAISync(note) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(themeColor.copy(alpha = 0.15f))
                                    .border(1.dp, themeColor.copy(alpha = 0.4f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Optimize note",
                                    tint = themeColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            // Edit Note / Save Note Edit details
                            if (!isEditing) {
                                IconButton(onClick = { isEditing = true }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit note content",
                                        tint = Color.White.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        val updated = note.copy(
                                            title = editTitle,
                                            content = editContent,
                                            tags = editTags,
                                            folder = editFolder
                                        )
                                        viewModel.updateNote(updated)
                                        isEditing = false
                                        selectedNote = updated
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Save,
                                        contentDescription = "Save edit",
                                        tint = themeColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Delete Doc Node
                            IconButton(onClick = { viewModel.deleteNote(note.id); selectedNote = null }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete note",
                                    tint = Color.Red.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Frontmatter Metadata Strip
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0x0FFFFFFF), RoundedCornerShape(4.dp))
                            .background(Color(0x0CFFFFFF))
                            .padding(8.dp)
                    ) {
                        val dateFormatted = remember(note.created) {
                            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                            sdf.format(Date(note.created))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "CREATED: $dateFormatted UTC",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            if (isEditing) {
                                Text(
                                    text = "LIVE MODE: COMPILING EDITORS",
                                    color = themeColor,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text(
                                    text = "RENDERER: MARKDOWN SYSTEM active",
                                    color = Color.White.copy(alpha = 0.3f),
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        if (!isEditing) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "TAGS: ",
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                note.tags.split(",").forEach { tag ->
                                    val cleanTag = tag.trim()
                                    if (cleanTag.isNotEmpty()) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(themeColor.copy(alpha = 0.1f))
                                                .border(0.5.dp, themeColor.copy(alpha = 0.3f), RoundedCornerShape(3.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = cleanTag,
                                                color = themeColor,
                                                fontSize = 8.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = editTags,
                                    onValueChange = { editTags = it },
                                    label = { Text("Tags (csv)", fontSize = 8.sp, color = themeColor.copy(0.7f)) },
                                    textStyle = LocalTextStyle.current.copy(fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.White),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = themeColor, unfocusedBorderColor = Color.White.copy(0.1f)),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = editFolder,
                                    onValueChange = { editFolder = it },
                                    label = { Text("Folder Name", fontSize = 8.sp, color = themeColor.copy(0.7f)) },
                                    textStyle = LocalTextStyle.current.copy(fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.White),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = themeColor, unfocusedBorderColor = Color.White.copy(0.1f)),
                                    modifier = Modifier.weight(0.7f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Persistent AI-Generated Executive Summary panel (if present)
                    AnimatedVisibility(
                        visible = note.summary.isNotBlank() && !isEditing,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(themeColor.copy(alpha = 0.05f))
                                .border(1.dp, themeColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Summary Header",
                                    tint = themeColor,
                                    modifier = Modifier.size(13.dp).padding(top = 1.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "EXECUTIVE AI CONTEXT",
                                        color = themeColor,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = note.summary,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }

                    if (note.summary.isNotBlank() && !isEditing) {
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Markdown editor rendering body
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        if (!isEditing) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                MarkdownRenderer(content = note.content, themeColor = themeColor)
                            }
                        } else {
                            OutlinedTextField(
                                value = editContent,
                                onValueChange = { editContent = it },
                                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color.White),
                                placeholder = { Text("Compose rich markdown structure...", fontSize = 12.sp, color = Color.White.copy(0.3f)) },
                                modifier = Modifier.fillMaxSize(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColor,
                                    unfocusedBorderColor = Color.White.copy(0.1f),
                                    focusedContainerColor = Color(0x0AFFFFFF),
                                    unfocusedContainerColor = Color(0x0AFFFFFF)
                                )
                            )
                        }
                    }
                } ?: Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Article, "Empty Doc", tint = Color.White.copy(0.15f), modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NO KNOWLEDGE DATA STREAM SELECTED",
                            color = Color.White.copy(alpha = 0.3f),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            // ==========================================
            // 3. RIGHT PANEL: Scratchpad & Voice Recording
            // ==========================================
            Column(
                modifier = Modifier
                    .width(160.dp)
                    .fillMaxHeight()
                    .background(Color(0x0AFFFFFF))
                    .drawBehind {
                        drawLine(
                            color = Color(0x11FFFFFF),
                            start = Offset(0f, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(8.dp)
            ) {
                Text(
                    text = "SCRATCHPAD",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Scratchpad editor card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                        .padding(6.dp)
                ) {
                    TextField(
                        value = scratchpadText,
                        onValueChange = { scratchpadText = it },
                        modifier = Modifier.fillMaxSize(),
                        placeholder = {
                            Text(
                                text = "Quantum buffers draft...",
                                color = Color.White.copy(alpha = 0.2f),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "VOICE ENGINE",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Voice Recording Core Interface
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1C1B1F))
                        .border(1.dp, if (voiceRecordingState) themeColor else Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (!voiceRecordingState) {
                            Text(
                                text = "MICROPHONE DISENGAGED",
                                color = Color.White.copy(alpha = 0.3f),
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            IconButton(
                                onClick = { viewModel.startVoiceRecording() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(themeColor.copy(alpha = 0.1f), CircleShape)
                                    .border(1.dp, themeColor.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Icon(Icons.Default.Mic, "Record Voice Memo", tint = themeColor, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            // Recording active graphics
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color.Red, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SYS_RECORDING...",
                                    color = Color.Red,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            // Interactive preset vocal memo prompts
                            Text(
                                text = "Click preset dictation to mock speech:",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 8.sp,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            val speechPresets = listOf(
                                "Core-Grid heat spike in module 5",
                                "Quantum encryption routine check",
                                "Compile biometric scanner indexes"
                            )

                            speechPresets.forEach { preset ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White.copy(0.05f))
                                        .border(0.5.dp, themeColor.copy(0.15f))
                                        .clickable { viewModel.stopAndTranscribeVoiceRecording(preset) }
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = "\"$preset\"",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            
                            IconButton(
                                onClick = { viewModel.stopAndTranscribeVoiceRecording() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.Red.copy(alpha = 0.1f), CircleShape)
                                    .border(1.dp, Color.Red, CircleShape)
                            ) {
                                Icon(Icons.Default.Stop, "Stop Recording", tint = Color.Red, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Floating create note button
        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = themeColor,
            contentColor = Color.Black,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 86.dp, end = 16.dp)
                .testTag("create_note_button")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Create note")
        }

        // Dialogue setup for NEW nodes
        if (showCreateDialog) {
            var inputTitle by remember { mutableStateOf("") }
            var inputTags by remember { mutableStateOf("") }
            var inputFolder by remember { mutableStateOf("") }
            var inputContent by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                containerColor = Color(0xFF1D1B22),
                title = {
                    Text(
                        text = "NEW KNOWLEDGE NODE SETUP",
                        color = themeColor,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextField(
                            value = inputTitle,
                            onValueChange = { inputTitle = it },
                            placeholder = { Text("Title (e.g. Core System Setup)", color = Color.White.copy(alpha = 0.3f)) },
                            colors = TextFieldDefaults.colors(focusedIndicatorColor = themeColor),
                            textStyle = LocalTextStyle.current.copy(color = Color.White)
                        )
                        TextField(
                            value = inputTags,
                            onValueChange = { inputTags = it },
                            placeholder = { Text("Tags (e.g. #system, #protocols)", color = Color.White.copy(alpha = 0.3f)) },
                            colors = TextFieldDefaults.colors(focusedIndicatorColor = themeColor),
                            textStyle = LocalTextStyle.current.copy(color = Color.White)
                        )
                        TextField(
                            value = inputFolder,
                            onValueChange = { inputFolder = it },
                            placeholder = { Text("Folder (e.g. Core-AI, Diagnostics)", color = Color.White.copy(alpha = 0.3f)) },
                            colors = TextFieldDefaults.colors(focusedIndicatorColor = themeColor),
                            textStyle = LocalTextStyle.current.copy(color = Color.White)
                        )
                        TextField(
                            value = inputContent,
                            onValueChange = { inputContent = it },
                            placeholder = { Text("Markdown details structure...", color = Color.White.copy(alpha = 0.3f)) },
                            modifier = Modifier.height(100.dp),
                            maxLines = 5,
                            colors = TextFieldDefaults.colors(focusedIndicatorColor = themeColor),
                            textStyle = LocalTextStyle.current.copy(color = Color.White)
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (inputTitle.isNotBlank()) {
                                viewModel.createNote(
                                    title = inputTitle,
                                    content = inputContent,
                                    tags = if (inputTags.isBlank()) "#draft" else inputTags,
                                    folder = if (inputFolder.isBlank()) "General" else inputFolder
                                )
                                showCreateDialog = false
                            }
                        }
                    ) {
                        Text("INITIALIZE", color = themeColor)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDialog = false }) {
                        Text("ABORT", color = Color.White.copy(alpha = 0.5f))
                    }
                }
            )
        }
    }
}

@Composable
fun MarkdownRenderer(content: String, themeColor: Color) {
    val lines = content.lines()
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        var inCodeBlock = false
        var codeBlockContent = StringBuilder()

        lines.forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("```")) {
                if (inCodeBlock) {
                    inCodeBlock = false
                    CodeBlockCard(codeBlockContent.toString())
                    codeBlockContent = StringBuilder()
                } else {
                    inCodeBlock = true
                }
            } else if (inCodeBlock) {
                codeBlockContent.append(line).append("\n")
            } else {
                when {
                    trimmed.startsWith("###") -> {
                        Text(
                            text = trimmed.removePrefix("###").trim(),
                            color = themeColor,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    trimmed.startsWith("##") -> {
                        Text(
                            text = trimmed.removePrefix("##").trim(),
                            color = themeColor,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        )
                    }
                    trimmed.startsWith("#") -> {
                        Text(
                            text = trimmed.removePrefix("#").trim(),
                            color = themeColor,
                            fontSize = 17.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                        )
                    }
                    trimmed.startsWith("*") || trimmed.startsWith("-") -> {
                        val bulletText = if (trimmed.startsWith("*")) trimmed.removePrefix("*").trim() else trimmed.removePrefix("-").trim()
                        Row(
                            modifier = Modifier.padding(start = 8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(text = "• ", color = themeColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = bulletText,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    trimmed.isEmpty() -> {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    else -> {
                        Text(
                            text = line,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        if (inCodeBlock && codeBlockContent.isNotEmpty()) {
            CodeBlockCard(codeBlockContent.toString())
        }
    }
}

@Composable
fun CodeBlockCard(code: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0F0E13))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CODE_RAW_ENV",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = "Code",
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(10.dp)
                )
            }
            Text(
                text = code.trim(),
                color = Color(0xFFA5D6A7),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 14.sp
            )
        }
    }
}
