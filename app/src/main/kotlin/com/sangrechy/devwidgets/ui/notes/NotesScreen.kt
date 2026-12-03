package com.sangrechy.devwidgets.ui.notes

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.sangrechy.devwidgets.data.model.NoteFileType
import com.sangrechy.devwidgets.data.model.NoteTreeEntry
import com.sangrechy.devwidgets.data.model.OpenedNoteFile
import com.sangrechy.devwidgets.ui.component.GoogleCard
import com.sangrechy.devwidgets.ui.component.GoogleSearchBar
import com.sangrechy.devwidgets.ui.component.GoogleSectionHeader
import com.sangrechy.devwidgets.ui.component.googleGroupedShape
import com.sangrechy.devwidgets.ui.component.googleOutlinedTextFieldColors
import com.sangrechy.devwidgets.ui.theme.GoogleGreen
import com.sangrechy.devwidgets.ui.theme.GoogleGreenContainer
import com.sangrechy.devwidgets.ui.theme.GoogleOnGreenContainer
import com.sangrechy.devwidgets.ui.theme.GoogleOnRedContainer
import com.sangrechy.devwidgets.ui.theme.GoogleOnYellowContainer
import com.sangrechy.devwidgets.ui.theme.GoogleRedContainer
import com.sangrechy.devwidgets.ui.theme.GoogleYellow
import com.sangrechy.devwidgets.ui.theme.GoogleYellowContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private data class TonalPair(val container: Color, val content: Color)

@Composable
fun NotesScreenContent(
    gitHubUsername: String,
    notesRepoInput: String,
    notesTokenInput: String,
    currentPath: String,
    entries: List<NoteTreeEntry>,
    searchQuery: String,
    isSyncing: Boolean,
    isLoadingFile: Boolean,
    onNotesRepoChanged: (String) -> Unit,
    onNotesTokenChanged: (String) -> Unit,
    onSaveNotesConfig: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onNavigateTo: (String) -> Unit,
    onNavigateUp: () -> Unit,
    onSyncNotes: () -> Unit,
    onOpenFile: (NoteTreeEntry) -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateMarkdownNote: (String, String) -> Unit,
    onUploadDocument: (String, ByteArray) -> Unit,
    onDeleteEntry: (NoteTreeEntry) -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showConfigPanel by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showCreateNoteDialog by remember { mutableStateOf(false) }
    var entryPendingDelete by remember { mutableStateOf<NoteTreeEntry?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val displayName = queryDisplayName(context, uri) ?: "document_${System.currentTimeMillis()}"
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                            ?: error("Unable to read selected file")
                        displayName to bytes
                    }
                }
                result.onSuccess { (filename, bytes) ->
                    onUploadDocument(filename, bytes)
                }.onFailure { err ->
                    Toast.makeText(context, err.message ?: "Failed to read file", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val folders = remember(entries) { entries.filter { it.isFolder } }
    val files = remember(entries) { entries.filter { !it.isFolder } }
    val isRootGridMode = currentPath.isBlank() && searchQuery.isBlank()
    val folderPairs = remember(folders) { folders.chunked(2) }
    val repoDisplay = remember(gitHubUsername, notesRepoInput) {
        val repo = notesRepoInput.trim()
        when {
            repo.contains("/") -> repo
            gitHubUsername.isNotBlank() && repo.isNotBlank() -> "${gitHubUsername.trim()}/$repo"
            repo.isNotBlank() -> repo
            else -> "Not configured"
        }
    }

    val subjectPalettes = listOf(
        TonalPair(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer),
        TonalPair(GoogleGreenContainer, GoogleOnGreenContainer),
        TonalPair(GoogleYellowContainer, GoogleOnYellowContainer),
        TonalPair(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer),
        TonalPair(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
    ) {
        item(key = "notes_search_bar") {
            GoogleSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChanged,
                placeholder = "Search in Notes",
                trailingActions = {
                    IconButton(onClick = { showConfigPanel = !showConfigPanel }) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Repository settings",
                            tint = if (showConfigPanel) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onSyncNotes, enabled = !isSyncing) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Sync Notes",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (showConfigPanel || (notesRepoInput.isBlank() && entries.isEmpty())) {
            item(key = "notes_repo_config_card") {
                GoogleCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Notes repository",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Syncs folders and files under res/",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (gitHubUsername.isBlank()) {
                            TextButton(onClick = onNavigateToSettings) {
                                Text("Set username")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notesRepoInput,
                        onValueChange = onNotesRepoChanged,
                        label = { Text("Repository name") },
                        placeholder = { Text("notes or username/notes") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = googleOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notesTokenInput,
                        onValueChange = onNotesTokenChanged,
                        label = { Text("Personal access token (optional)") },
                        placeholder = { Text("ghp_...") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp),
                        colors = googleOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onSaveNotesConfig()
                                onSyncNotes()
                                showConfigPanel = false
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save & sync")
                        }
                        OutlinedButton(
                            onClick = onNavigateToSettings,
                            shape = CircleShape
                        ) {
                            Text("Settings")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        item(key = "notes_quick_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NotesQuickActionTile(
                    icon = Icons.Outlined.CreateNewFolder,
                    label = if (currentPath.isBlank()) "Subject" else "Folder",
                    onClick = { showCreateFolderDialog = true },
                    modifier = Modifier.weight(1f)
                )
                NotesQuickActionTile(
                    icon = Icons.AutoMirrored.Outlined.NoteAdd,
                    label = "Note",
                    onClick = { showCreateNoteDialog = true },
                    modifier = Modifier.weight(1f)
                )
                NotesQuickActionTile(
                    icon = Icons.Outlined.UploadFile,
                    label = "Upload",
                    onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (currentPath.isNotBlank()) {
            item(key = "notes_breadcrumbs") {
                NotesBreadcrumbBar(
                    currentPath = currentPath,
                    onNavigateUp = onNavigateUp,
                    onNavigateTo = onNavigateTo
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (isLoadingFile) {
            item(key = "notes_opening_banner") {
                GoogleCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Opening file...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (entries.isEmpty()) {
            item(key = "notes_empty_state") {
                EmptyNotesCard(
                    currentPath = currentPath,
                    isSearching = searchQuery.isNotBlank(),
                    onSync = onSyncNotes,
                    onCreateFolder = { showCreateFolderDialog = true },
                    onCreateNote = { showCreateNoteDialog = true }
                )
            }
        } else if (isRootGridMode) {
            if (folders.isNotEmpty()) {
                item(key = "subjects_header") {
                    GoogleSectionHeader(
                        title = "Subjects",
                        trailingText = "${folders.size} in res/"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(
                    items = folderPairs,
                    key = { pair -> pair.joinToString("|") { it.relativePath } }
                ) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { colIdx, folder ->
                            val globalIdx = folders.indexOf(folder).coerceAtLeast(colIdx)
                            val palette = subjectPalettes[globalIdx % subjectPalettes.size]
                            SubjectFolderCard(
                                entry = folder,
                                palette = palette,
                                onClick = { onNavigateTo(folder.relativePath) },
                                onDelete = { entryPendingDelete = folder },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (files.isNotEmpty()) {
                item(key = "root_files_header") {
                    Spacer(modifier = Modifier.height(4.dp))
                    GoogleSectionHeader(
                        title = "Files",
                        trailingText = "${files.size} items"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                itemsIndexed(
                    items = files,
                    key = { _, item -> item.relativePath }
                ) { index, fileEntry ->
                    Column {
                        NoteTreeGroupedRow(
                            entry = fileEntry,
                            shape = googleGroupedShape(index = index, count = files.size),
                            showParentPath = false,
                            onClick = { onOpenFile(fileEntry) },
                            onDelete = { entryPendingDelete = fileEntry }
                        )
                        if (index < files.lastIndex) {
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }
                }
            }
        } else {
            item(key = "folder_items_header") {
                GoogleSectionHeader(
                    title = if (searchQuery.isNotBlank()) "Search results"
                    else currentPath.substringAfterLast('/'),
                    trailingText = "${entries.size} items"
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            itemsIndexed(
                items = entries,
                key = { _, item -> item.relativePath }
            ) { index, entry ->
                Column {
                    NoteTreeGroupedRow(
                        entry = entry,
                        shape = googleGroupedShape(index = index, count = entries.size),
                        showParentPath = searchQuery.isNotBlank(),
                        onClick = {
                            if (entry.isFolder) onNavigateTo(entry.relativePath)
                            else onOpenFile(entry)
                        },
                        onDelete = { entryPendingDelete = entry }
                    )
                    if (index < entries.lastIndex) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }
    }

    if (showCreateFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = if (currentPath.isBlank()) "New subject" else "New folder",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (currentPath.isBlank()) "Created inside res/"
                        else "Created inside res/$currentPath/",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = folderName,
                        onValueChange = { folderName = it },
                        label = { Text("Folder name") },
                        placeholder = { Text("CS Fundamentals") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = googleOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (folderName.isNotBlank()) {
                            onCreateFolder(folderName.trim())
                            showCreateFolderDialog = false
                        }
                    },
                    shape = CircleShape
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showCreateNoteDialog) {
        var noteTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateNoteDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("New Markdown note", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Saved in res/${if (currentPath.isBlank()) "" else "$currentPath/"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("File name") },
                        placeholder = { Text("Operating_Systems.md") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = googleOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = noteTitle.trim()
                        if (trimmed.isNotBlank()) {
                            val displayTitle = trimmed.removeSuffix(".md").removeSuffix(".markdown")
                            val template = "# $displayTitle\n\n## Key Points\n- \n\n## Summary\n"
                            onCreateMarkdownNote(trimmed, template)
                            showCreateNoteDialog = false
                        }
                    },
                    shape = CircleShape
                ) {
                    Text("Create & open")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateNoteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    entryPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { entryPendingDelete = null },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = "Delete ${if (target.isFolder) "folder" else "file"}?",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = "Delete \"${target.name}\" from offline cache${if (notesTokenInput.isNotBlank()) " and GitHub repository" else ""}?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEntry(target)
                        entryPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = CircleShape
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { entryPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// =============================================================================
// Full-Page Material 3 Reader & Editor Overlay
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteFileViewerOverlay(
    openedFile: OpenedNoteFile,
    isSaving: Boolean,
    onClose: () -> Unit,
    onSaveText: (String) -> Unit,
    onResolveLocalAsset: (String) -> File? = { null },
    onFetchAuthenticatedUrl: (String) -> Pair<String, ByteArray>? = { null },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val entry = openedFile.entry
    val isEditable = entry.fileType.isTextEditable

    var isEditMode by remember(entry.relativePath) {
        mutableStateOf(isEditable && openedFile.textContent.isBlank())
    }
    var draftContent by remember(entry.relativePath, openedFile.textContent) {
        mutableStateOf(openedFile.textContent)
    }
    val hasUnsavedChanges = isEditable && draftContent != openedFile.textContent

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    title = {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = entry.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (hasUnsavedChanges) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(GoogleYellow)
                                    )
                                }
                            }
                            Text(
                                text = "res/${entry.relativePath}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        if (isEditable) {
                            FilledTonalIconButton(
                                onClick = { isEditMode = !isEditMode },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = if (isEditMode) Icons.Outlined.Visibility else Icons.Outlined.Edit,
                                    contentDescription = if (isEditMode) "Preview" else "Edit",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = { onSaveText(draftContent) },
                                enabled = !isSaving && (hasUnsavedChanges || isEditMode),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                if (isSaving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(15.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save")
                            }
                        } else {
                            FilledTonalButton(
                                onClick = { openFileExternally(context, openedFile.localFilePath, entry.name) },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )

                if (entry.fileType == NoteFileType.MARKDOWN && isEditMode) {
                    MarkdownFormatToolbar(
                        onInsert = { snippet ->
                            draftContent = if (draftContent.isEmpty() || draftContent.endsWith("\n")) {
                                draftContent + snippet
                            } else {
                                "$draftContent\n$snippet"
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (entry.fileType) {
                NoteFileType.MARKDOWN -> {
                    if (isEditMode) {
                        FullPageCodeEditor(
                            text = draftContent,
                            onTextChange = { draftContent = it },
                            placeholder = "Write GitHub-flavored Markdown (headings, tables, checklists, code blocks, images)...",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        FullPageMarkdownWebView(
                            markdown = draftContent,
                            relativeNotePath = entry.relativePath,
                            onResolveLocalAsset = onResolveLocalAsset,
                            onFetchAuthenticatedUrl = onFetchAuthenticatedUrl,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                NoteFileType.TEXT -> {
                    if (isEditMode) {
                        FullPageCodeEditor(
                            text = draftContent,
                            onTextChange = { draftContent = it },
                            placeholder = "Write code or plain text...",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        FullPageSourceCodeReader(
                            content = draftContent,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                NoteFileType.PDF -> {
                    LazyPdfDocumentViewer(
                        localFilePath = openedFile.localFilePath,
                        onOpenExternal = { openFileExternally(context, openedFile.localFilePath, entry.name) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                NoteFileType.DOCX -> {
                    FullPageDocxReader(
                        extractedText = openedFile.extractedDocText,
                        onOpenExternal = { openFileExternally(context, openedFile.localFilePath, entry.name) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                NoteFileType.IMAGE -> {
                    ZoomableFullPageImageViewer(
                        localFilePath = openedFile.localFilePath,
                        contentDescription = entry.name,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(52.dp)
                            )
                            Text(entry.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Cached offline (${formatFileSize(entry.sizeBytes)}).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { openFileExternally(context, openedFile.localFilePath, entry.name) },
                                shape = CircleShape
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open in external app")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarkdownFormatToolbar(onInsert: (String) -> Unit) {
    val snippets = remember {
        listOf(
            "H1" to "# ",
            "H2" to "## ",
            "Bold" to "**bold**",
            "Code" to "```\n\n```",
            "List" to "- ",
            "Checklist" to "- [ ] Task",
            "Image" to "![alt](./image.png)",
            "Table" to "| Col 1 | Col 2 |\n| --- | --- |\n| A | B |"
        )
    }
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(snippets, key = { it.first }) { (label, snippet) ->
            AssistChip(
                onClick = { onInsert(snippet) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun FullPageCodeEditor(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        if (text.isEmpty()) {
            Text(
                text = placeholder,
                color = MaterialTheme.colorScheme.outline,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
        }
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                lineHeight = 22.sp
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun FullPageSourceCodeReader(
    content: String,
    modifier: Modifier = Modifier
) {
    val lines = remember(content) { content.replace("\r\n", "\n").split("\n") }
    val hScroll = rememberScrollState()
    LazyColumn(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 12.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        items(lines.size, key = { it }) { idx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 1.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "${idx + 1}".padStart(4, ' '),
                    color = MaterialTheme.colorScheme.outline,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(end = 14.dp)
                )
                Text(
                    text = lines[idx],
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.horizontalScroll(hScroll)
                )
            }
        }
    }
}

@Composable
private fun FullPageDocxReader(
    extractedText: String,
    onOpenExternal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paragraphs = remember(extractedText) {
        extractedText.split("\n").filter { it.isNotBlank() }
    }
    LazyColumn(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item(key = "docx_callout") {
            GoogleCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Document preview", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Open in Google Docs or Office for full layout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalButton(onClick = onOpenExternal, shape = CircleShape) {
                        Text("Open app")
                    }
                }
            }
        }

        if (paragraphs.isEmpty()) {
            item(key = "docx_empty") {
                Text(
                    text = "No readable text found in this document.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(paragraphs.size, key = { it }) { idx ->
                Text(
                    text = paragraphs[idx],
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun LazyPdfDocumentViewer(
    localFilePath: String,
    onOpenExternal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pdfState by produceState<Result<Pair<ParcelFileDescriptor, PdfRenderer>>?>(
        initialValue = null,
        localFilePath
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(localFilePath)
                if (!file.exists()) error("PDF file not found locally")
                val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                fd to PdfRenderer(fd)
            }
        }
    }

    val renderMutex = remember(localFilePath) { Mutex() }

    DisposableEffect(pdfState) {
        onDispose {
            pdfState?.getOrNull()?.let { (fd, renderer) ->
                runCatching { renderer.close() }
                runCatching { fd.close() }
            }
        }
    }

    val result = pdfState
    when {
        result == null -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        result.isFailure -> {
            Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = result.exceptionOrNull()?.message ?: "Failed to open PDF",
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = onOpenExternal, shape = CircleShape) {
                        Text("Open in PDF viewer")
                    }
                }
            }
        }
        else -> {
            val renderer = result.getOrThrow().second
            val pageCount = renderer.pageCount
            LazyColumn(
                modifier = modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(pageCount, key = { it }) { pageIndex ->
                    PdfLazyPageItem(
                        renderer = renderer,
                        pageIndex = pageIndex,
                        totalPages = pageCount,
                        renderMutex = renderMutex
                    )
                }
            }
        }
    }
}

@Composable
private fun PdfLazyPageItem(
    renderer: PdfRenderer,
    pageIndex: Int,
    totalPages: Int,
    renderMutex: Mutex
) {
    val pageBitmap by produceState<Bitmap?>(initialValue = null, renderer, pageIndex) {
        value = withContext(Dispatchers.IO) {
            renderMutex.withLock {
                runCatching {
                    val page = renderer.openPage(pageIndex)
                    try {
                        val scale = 2
                        val w = (page.width * scale).coerceIn(480, 1440)
                        val h = (page.height * scale).coerceIn(480, 2200)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    } finally {
                        page.close()
                    }
                }.getOrNull()
            }
        }
    }

    DisposableEffect(pageBitmap) {
        onDispose {
            pageBitmap?.let { if (!it.isRecycled) it.recycle() }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Page ${pageIndex + 1} of $totalPages",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp)
        )
        val bmp = pageBitmap
        if (bmp != null && !bmp.isRecycled) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "PDF page ${pageIndex + 1}",
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.FillWidth
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            }
        }
    }
}

@Composable
private fun ZoomableFullPageImageViewer(
    localFilePath: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val imageBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = null,
        localFilePath
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching { BitmapFactory.decodeFile(localFilePath)?.asImageBitmap() }.getOrNull()
        }
    }

    var scale by remember(localFilePath) { mutableFloatStateOf(1f) }
    var offset by remember(localFilePath) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(localFilePath) {
                detectTapGestures(
                    onDoubleTap = {
                        scale = if (scale > 1.2f) 1f else 2.5f
                        offset = Offset.Zero
                    }
                )
            }
            .pointerInput(localFilePath) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 5f)
                    scale = newScale
                    offset = if (newScale > 1f) Offset(offset.x + pan.x, offset.y + pan.y) else Offset.Zero
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val bmp = imageBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            )
        } else {
            CircularProgressIndicator()
        }
    }
}

// =============================================================================
// Google Files / Google Keep Style Vault Components
// =============================================================================

@Composable
private fun NotesQuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun NotesBreadcrumbBar(
    currentPath: String,
    onNavigateUp: () -> Unit,
    onNavigateTo: (String) -> Unit
) {
    val segments = remember(currentPath) { currentPath.split('/').filter { it.isNotBlank() } }
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateUp,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Up",
                    modifier = Modifier.size(18.dp)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { onNavigateTo("") },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text("res")
                }

                segments.forEachIndexed { index, seg ->
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                    val targetPath = segments.take(index + 1).joinToString("/")
                    val isLast = index == segments.lastIndex
                    if (isLast) {
                        Text(
                            text = seg,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    } else {
                        TextButton(
                            onClick = { onNavigateTo(targetPath) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(seg)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectFolderCard(
    entry: NoteTreeEntry,
    palette: TonalPair,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.height(132.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = palette.content,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete subject",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.childCount} ${if (entry.childCount == 1) "item" else "items"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NoteTreeGroupedRow(
    entry: NoteTreeEntry,
    shape: androidx.compose.ui.graphics.Shape,
    showParentPath: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val (icon, containerColor, contentColor) = fileVisualFor(entry.fileType)

    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = entry.fileType.badge,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.fileType.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (entry.isFolder) {
                        Text(
                            text = "• ${entry.childCount} ${if (entry.childCount == 1) "item" else "items"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        if (entry.sizeBytes > 0L) {
                            Text(
                                text = "• ${formatFileSize(entry.sizeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (entry.isDownloaded) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Cached offline",
                                tint = GoogleGreen,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    if (showParentPath && entry.parentPath.isNotBlank()) {
                        Text(
                            text = "• ${entry.parentPath}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyNotesCard(
    currentPath: String,
    isSearching: Boolean,
    onSync: () -> Unit,
    onCreateFolder: () -> Unit,
    onCreateNote: () -> Unit
) {
    GoogleCard(contentPadding = PaddingValues(28.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Folder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = when {
                    isSearching -> "No matching files"
                    currentPath.isBlank() -> "Your Notes vault is empty"
                    else -> "This folder is empty"
                },
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = when {
                    isSearching -> "Try searching with a different keyword."
                    currentPath.isBlank() -> "Sync your Notes GitHub repository (reads res/) or create a subject folder."
                    else -> "Create a Markdown note, add a folder, or upload documents."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!isSearching) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onSync, shape = CircleShape) {
                        Text("Sync repo")
                    }
                    FilledTonalButton(
                        onClick = if (currentPath.isBlank()) onCreateFolder else onCreateNote,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (currentPath.isBlank()) "New subject" else "New note")
                    }
                }
            }
        }
    }
}

@Composable
private fun fileVisualFor(type: NoteFileType): Triple<ImageVector, Color, Color> = when (type) {
    NoteFileType.FOLDER -> Triple(Icons.Rounded.Folder, GoogleYellowContainer, GoogleOnYellowContainer)
    NoteFileType.MARKDOWN -> Triple(
        Icons.Outlined.Description,
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.onPrimaryContainer
    )
    NoteFileType.TEXT -> Triple(Icons.Outlined.Description, GoogleGreenContainer, GoogleOnGreenContainer)
    NoteFileType.PDF -> Triple(Icons.Outlined.PictureAsPdf, GoogleRedContainer, GoogleOnRedContainer)
    NoteFileType.DOCX -> Triple(
        Icons.Outlined.Description,
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.onSecondaryContainer
    )
    NoteFileType.IMAGE -> Triple(
        Icons.Outlined.Image,
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.onTertiaryContainer
    )
    NoteFileType.DOCUMENT -> Triple(Icons.AutoMirrored.Outlined.InsertDriveFile, GoogleYellowContainer, GoogleOnYellowContainer)
    NoteFileType.OTHER -> Triple(
        Icons.AutoMirrored.Outlined.InsertDriveFile,
        MaterialTheme.colorScheme.surfaceContainerHigh,
        MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    return context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }
}

private fun openFileExternally(context: Context, localFilePath: String, filename: String) {
    val file = File(localFilePath)
    if (!file.exists()) {
        Toast.makeText(context, "File not cached yet", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val ext = filename.substringAfterLast('.', "").lowercase(Locale.US)
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Open $filename"))
    } catch (_: Exception) {
        Toast.makeText(context, "No installed app can open $filename", Toast.LENGTH_SHORT).show()
    }
}
