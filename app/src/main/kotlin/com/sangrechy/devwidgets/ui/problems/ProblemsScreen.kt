package com.sangrechy.devwidgets.ui.problems

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.view.MotionEvent
import android.view.View
import android.webkit.MimeTypeMap
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.sangrechy.devwidgets.data.model.CustomNote
import com.sangrechy.devwidgets.data.model.LeetCodeSearchResult
import com.sangrechy.devwidgets.data.model.OfflineProblem
import com.sangrechy.devwidgets.data.model.ProblemDifficultyFilter
import com.sangrechy.devwidgets.data.model.ProblemsPlatform
import com.sangrechy.devwidgets.data.model.ProblemsSubTab
import com.sangrechy.devwidgets.ui.component.GoogleCard
import com.sangrechy.devwidgets.ui.component.GoogleSearchBar
import com.sangrechy.devwidgets.ui.component.googleGroupedShape
import com.sangrechy.devwidgets.ui.component.googleOutlinedTextFieldColors
import com.sangrechy.devwidgets.ui.theme.GoogleGreen
import com.sangrechy.devwidgets.ui.theme.GoogleGreenContainer
import com.sangrechy.devwidgets.ui.theme.GoogleOnGreenContainer
import com.sangrechy.devwidgets.ui.theme.GoogleOnRedContainer
import com.sangrechy.devwidgets.ui.theme.GoogleOnYellowContainer
import com.sangrechy.devwidgets.ui.theme.GoogleRed
import com.sangrechy.devwidgets.ui.theme.GoogleRedContainer
import com.sangrechy.devwidgets.ui.theme.GoogleYellow
import com.sangrechy.devwidgets.ui.theme.GoogleYellowContainer
import java.io.File

@Composable
fun ProblemsScreenContent(
    platform: ProblemsPlatform,
    subTab: ProblemsSubTab,
    searchQuery: String,
    difficultyFilter: ProblemDifficultyFilter,
    problems: List<OfflineProblem>,
    isLoadingProblems: Boolean,
    selectedProblemDetail: OfflineProblem?,
    activeProblemNoteIndex: Int,
    generalNotes: List<CustomNote>,
    selectedGeneralNote: CustomNote?,
    backupRepoInput: String,
    isSyncingBackupRepo: Boolean,
    onPlatformSelected: (ProblemsPlatform) -> Unit,
    onSubTabSelected: (ProblemsSubTab) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onDifficultyFilterSelected: (ProblemDifficultyFilter) -> Unit,
    onSelectProblem: (OfflineProblem?) -> Unit,
    onActiveProblemNoteIndexChanged: (Int) -> Unit,
    onDownloadProblemOffline: (folderName: String, titleSlug: String) -> Unit,
    onDeleteProblemOffline: (folderName: String) -> Unit,
    onSaveProblemNote: (folderName: String, filename: String, content: String) -> Unit,
    onDeleteProblemNote: (folderName: String, filename: String) -> Unit,
    onBackupRepoChanged: (String) -> Unit,
    onSaveBackupRepo: (String) -> Unit,
    onSyncFromGitHubBackup: () -> Unit,
    onSelectGeneralNote: (CustomNote?) -> Unit,
    onSaveGeneralNote: (CustomNote) -> Unit,
    onDeleteGeneralNote: (String) -> Unit,
    leetCodeSearchResults: List<LeetCodeSearchResult> = emptyList(),
    isSearchingLeetCode: Boolean = false,
    isAddingProblem: Boolean = false,
    onSearchLeetCode: (String) -> Unit = {},
    onClearLeetCodeSearch: () -> Unit = {},
    onAddProblemFromLeetCode: (String, (Boolean) -> Unit) -> Unit = { _, _ -> },
    onAddMultipleProblemsFromLeetCode: (List<String>, (Boolean) -> Unit) -> Unit = { list, cb ->
        if (list.isNotEmpty()) onAddProblemFromLeetCode(list.first(), cb) else cb(false)
    },
    onUploadProblemDocument: (folderName: String, filename: String, bytes: ByteArray) -> Unit = { _, _, _ -> },
    onUploadGeneralDocument: (filename: String, bytes: ByteArray) -> Unit = { _, _ -> },
    onBulkDeleteProblems: (List<String>) -> Unit = { list -> list.forEach(onDeleteProblemOffline) },
    onBulkDeleteGeneralNotes: (List<String>) -> Unit = { list -> list.forEach(onDeleteGeneralNote) },
    modifier: Modifier = Modifier
) {
    val filteredProblems = remember(problems, leetCodeSearchResults, searchQuery, difficultyFilter) {
        val list = mutableListOf<OfflineProblem>()
        val existingSlugs = HashSet<String>()
        val existingFids = HashSet<String>()

        problems.forEach { problem ->
            val matchesSearch = searchQuery.isBlank() ||
                problem.title.contains(searchQuery, ignoreCase = true) ||
                problem.frontendId.contains(searchQuery) ||
                problem.titleSlug.contains(searchQuery, ignoreCase = true) ||
                problem.topicTags.any { it.contains(searchQuery, ignoreCase = true) }

            val matchesDifficulty = when (difficultyFilter) {
                ProblemDifficultyFilter.ALL -> true
                ProblemDifficultyFilter.EASY -> problem.difficulty.equals("Easy", ignoreCase = true)
                ProblemDifficultyFilter.MEDIUM -> problem.difficulty.equals("Medium", ignoreCase = true)
                ProblemDifficultyFilter.HARD -> problem.difficulty.equals("Hard", ignoreCase = true)
                ProblemDifficultyFilter.DOWNLOADED -> problem.isDownloadedOffline
            }

            if (matchesSearch && matchesDifficulty) {
                list.add(problem)
                existingSlugs.add(problem.titleSlug.lowercase())
                if (problem.frontendId.isNotBlank()) existingFids.add(problem.frontendId)
            }
        }

        if (searchQuery.isNotBlank() && difficultyFilter != ProblemDifficultyFilter.DOWNLOADED) {
            leetCodeSearchResults.forEach { res ->
                val sSlug = res.titleSlug.lowercase()
                if (!existingSlugs.contains(sSlug) && !existingFids.contains(res.frontendId)) {
                    val matchesDifficulty = when (difficultyFilter) {
                        ProblemDifficultyFilter.ALL -> true
                        ProblemDifficultyFilter.EASY -> res.difficulty.equals("Easy", ignoreCase = true)
                        ProblemDifficultyFilter.MEDIUM -> res.difficulty.equals("Medium", ignoreCase = true)
                        ProblemDifficultyFilter.HARD -> res.difficulty.equals("Hard", ignoreCase = true)
                        ProblemDifficultyFilter.DOWNLOADED -> false
                    }
                    if (matchesDifficulty) {
                        val num = res.frontendId.toIntOrNull()
                        val folderName = if (num != null) "%04d-%s".format(num, res.titleSlug) else res.titleSlug
                        list.add(
                            OfflineProblem(
                                folderName = folderName,
                                frontendId = res.frontendId,
                                title = res.title,
                                titleSlug = res.titleSlug,
                                difficulty = res.difficulty,
                                topicTags = res.topicTags,
                                isDownloadedOffline = false
                            )
                        )
                        existingSlugs.add(sSlug)
                        if (res.frontendId.isNotBlank()) existingFids.add(res.frontendId)
                    }
                }
            }
        }
        list
    }

    val offlineCount = remember(problems) { problems.count { it.isDownloadedOffline } }
    var isMultiSelectMode by remember { mutableStateOf(false) }
    var selectedProblemFolders by remember { mutableStateOf(setOf<String>()) }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
    ) {
        item(key = "problems_search_bar") {
            GoogleSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChanged,
                placeholder = "Search problems, IDs, or tags",
                onSearch = { if (searchQuery.isNotBlank()) onSearchLeetCode(searchQuery) },
                trailingActions = {
                    IconButton(
                        onClick = onSyncFromGitHubBackup,
                        enabled = !isSyncingBackupRepo
                    ) {
                        if (isSyncingBackupRepo) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = "Sync problems repository",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        item(key = "problems_filter_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProblemDifficultyFilter.entries.forEach { filter ->
                    val selected = filter == difficultyFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onDifficultyFilterSelected(filter) },
                        label = { Text(filter.label) },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        item(key = "problems_summary_or_selection") {
            if (isMultiSelectMode) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    isMultiSelectMode = false
                                    selectedProblemFolders = emptySet()
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cancel selection")
                            }
                            Text(
                                text = "${selectedProblemFolders.size} selected",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    selectedProblemFolders =
                                        if (selectedProblemFolders.size == filteredProblems.size) emptySet()
                                        else filteredProblems.map { it.folderName }.toSet()
                                }
                            ) {
                                Text(
                                    if (selectedProblemFolders.size == filteredProblems.size) "Clear"
                                    else "Select all"
                                )
                            }
                            if (selectedProblemFolders.isNotEmpty()) {
                                Button(
                                    onClick = { showBulkDeleteConfirm = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredProblems.size} problems • $offlineCount offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onSyncFromGitHubBackup,
                        enabled = !isSyncingBackupRepo,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isSyncingBackupRepo) "Syncing..." else "Sync Git")
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (isLoadingProblems) {
            item(key = "problems_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (filteredProblems.isEmpty()) {
            item(key = "problems_empty") {
                GoogleCard(contentPadding = PaddingValues(28.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No matching problems",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sync your Problems repository in Settings or adjust your filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                items = filteredProblems,
                key = { _, item -> item.folderName }
            ) { index, problem ->
                val isSelected = selectedProblemFolders.contains(problem.folderName)
                val shape = googleGroupedShape(index = index, count = filteredProblems.size)
                Column {
                    ProblemGroupedRow(
                        problem = problem,
                        shape = shape,
                        isMultiSelectMode = isMultiSelectMode,
                        isSelected = isSelected,
                        onClick = {
                            if (isMultiSelectMode) {
                                selectedProblemFolders = if (isSelected) {
                                    selectedProblemFolders - problem.folderName
                                } else {
                                    selectedProblemFolders + problem.folderName
                                }
                            } else if (problem.isDownloadedOffline) {
                                onSelectProblem(problem)
                            } else {
                                onDownloadProblemOffline(problem.folderName, problem.titleSlug)
                            }
                        },
                        onLongClick = {
                            if (!isMultiSelectMode) {
                                isMultiSelectMode = true
                                selectedProblemFolders = setOf(problem.folderName)
                            }
                        },
                        onDownloadOffline = {
                            onDownloadProblemOffline(problem.folderName, problem.titleSlug)
                        }
                    )
                    if (index < filteredProblems.lastIndex) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }
    }

    if (showBulkDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteConfirm = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = "Delete ${selectedProblemFolders.size} offline problem${if (selectedProblemFolders.size > 1) "s" else ""}?",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = "Cached offline statements and local files for the selected problems will be removed from this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val folders = selectedProblemFolders.toList()
                        showBulkDeleteConfirm = false
                        isMultiSelectMode = false
                        selectedProblemFolders = emptySet()
                        onBulkDeleteProblems(folders)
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
                TextButton(onClick = { showBulkDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProblemGroupedRow(
    problem: OfflineProblem,
    shape: androidx.compose.ui.graphics.Shape,
    isMultiSelectMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDownloadOffline: () -> Unit
) {
    val (diffBg, diffFg, diffAccent) = difficultyPalette(problem.difficulty)

    Surface(
        shape = shape,
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isMultiSelectMode) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(40.dp)
                        .clip(CircleShape)
                        .background(diffAccent)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (problem.frontendId.isNotBlank()) {
                            "${problem.frontendId}. ${problem.title}"
                        } else {
                            problem.title
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = CircleShape,
                        color = diffBg
                    ) {
                        Text(
                            text = problem.difficulty.ifBlank { "Medium" },
                            style = MaterialTheme.typography.labelSmall,
                            color = diffFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tags = problem.topicTags.take(2)
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (problem.topicTags.size > 2) {
                            Text(
                                text = "+${problem.topicTags.size - 2}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (problem.solutionLanguage.isNotBlank()) {
                            Text(
                                text = problem.solutionLanguage,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (problem.isDownloadedOffline) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Available offline",
                                tint = GoogleGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            IconButton(
                                onClick = onDownloadOffline,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = "Download offline",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (problem.notes.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${problem.notes.size} note${if (problem.notes.size > 1) "s" else ""} • ${problem.notes.joinToString { it.title }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun difficultyPalette(difficulty: String): Triple<Color, Color, Color> {
    return when (difficulty.lowercase()) {
        "easy" -> Triple(GoogleGreenContainer, GoogleOnGreenContainer, GoogleGreen)
        "hard" -> Triple(GoogleRedContainer, GoogleOnRedContainer, GoogleRed)
        else -> Triple(GoogleYellowContainer, GoogleOnYellowContainer, GoogleYellow)
    }
}

// =============================================================================
// Full-Page Material 3 Problem Detail View
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LeetCodeProblemDetailView(
    problem: OfflineProblem,
    activeNoteIndex: Int,
    onDismiss: () -> Unit,
    onActiveNoteIndexChanged: (Int) -> Unit,
    onDownloadOffline: () -> Unit,
    onDeleteOffline: () -> Unit,
    onSaveNote: (filename: String, content: String) -> Unit,
    onDeleteNote: (filename: String) -> Unit,
    onUploadNoteDocument: (filename: String, bytes: ByteArray) -> Unit = { _, _ -> },
    onSyncFromGit: (() -> Unit)? = null,
    isSyncingFromGit: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddNoteOptionsDialog by remember { mutableStateOf(false) }
    var showNewNoteModal by remember { mutableStateOf(false) }
    var newNoteFilename by remember { mutableStateOf("") }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 2) {
            onSyncFromGit?.invoke()
        }
    }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            var displayName = "document_${System.currentTimeMillis()}"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1 && cursor.moveToFirst()) {
                    val name = cursor.getString(nameIndex)
                    if (!name.isNullOrBlank()) displayName = name
                }
            }
            val bytes = try {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (_: Exception) {
                null
            }
            if (bytes != null) {
                onUploadNoteDocument(displayName, bytes)
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    title = {
                        Text(
                            text = if (problem.frontendId.isNotBlank()) {
                                "${problem.frontendId}. ${problem.title}"
                            } else {
                                problem.title
                            },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        if (onSyncFromGit != null) {
                            IconButton(
                                onClick = onSyncFromGit,
                                enabled = !isSyncingFromGit
                            ) {
                                if (isSyncingFromGit) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = "Sync from Git"
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                val url = problem.problemUrl.ifBlank {
                                    "https://leetcode.com/problems/${problem.titleSlug}/"
                                }
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open in browser"
                            )
                        }

                        if (problem.isDownloadedOffline) {
                            IconButton(onClick = { showDeleteConfirmation = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove offline problem",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        } else {
                            IconButton(onClick = onDownloadOffline) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = "Download offline"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )

                val tabs = listOf("Description", "Solution", "Notes (${problem.notes.size})")
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> LeetCodeDescriptionTab(problem = problem)
                1 -> LeetCodeCodeTab(
                    problem = problem,
                    onSyncCode = onSyncFromGit,
                    isSyncingCode = isSyncingFromGit
                )
                2 -> LeetCodeNotesTab(
                    problem = problem,
                    activeNoteIndex = activeNoteIndex,
                    onActiveNoteIndexChanged = onActiveNoteIndexChanged,
                    onSaveNote = onSaveNote,
                    onDeleteNote = onDeleteNote,
                    onAddNewNote = { showAddNoteOptionsDialog = true },
                    onSyncNotes = onSyncFromGit,
                    isSyncingNotes = isSyncingFromGit
                )
            }
        }
    }

    if (showAddNoteOptionsDialog) {
        AlertDialog(
            onDismissRequest = { showAddNoteOptionsDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text("Add to problem notes", style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GoogleCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        onClick = {
                            showAddNoteOptionsDialog = false
                            showNewNoteModal = true
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text("Write note", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Create a Markdown or text note",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    GoogleCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        onClick = {
                            showAddNoteOptionsDialog = false
                            docPickerLauncher.launch("*/*")
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = GoogleGreen
                            )
                            Column {
                                Text("Attach file", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Upload PDF, image, or document",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAddNoteOptionsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showNewNoteModal) {
        AlertDialog(
            onDismissRequest = { showNewNoteModal = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("New note", style = MaterialTheme.typography.headlineSmall) },
            text = {
                OutlinedTextField(
                    value = newNoteFilename,
                    onValueChange = { newNoteFilename = it },
                    label = { Text("File name") },
                    placeholder = { Text("intuition.md") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = googleOutlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val name = newNoteFilename.trim().ifBlank { "notes_${System.currentTimeMillis()}.md" }
                        onSaveNote(name, "# ${name.substringBeforeLast('.')}\n\n- ")
                        newNoteFilename = ""
                        showNewNoteModal = false
                    },
                    shape = CircleShape
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewNoteModal = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Remove offline copy?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "Remove #${problem.frontendId} ${problem.title} from offline storage?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmation = false
                        onDeleteOffline()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = CircleShape
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeetCodeDescriptionTab(problem: OfflineProblem) {
    val scrollState = rememberScrollState()
    var expandedHintIndex by remember { mutableIntStateOf(-1) }
    val (diffBg, diffFg, _) = difficultyPalette(problem.difficulty)

    val htmlContent = remember(problem.contentHtml, problem.title) {
        val raw = problem.contentHtml.ifBlank {
            """
            <p><strong>${problem.title}</strong></p>
            <p>Tap the download button in the top bar to fetch the full offline problem statement.</p>
            """.trimIndent()
        }
        """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>
          body {
            background-color: #111318;
            color: #E2E2E9;
            font-family: sans-serif;
            font-size: 14.5px;
            line-height: 1.65;
            padding: 4px 2px 16px 2px;
            margin: 0;
          }
          code {
            background-color: #282A2F;
            color: #D3E3FD;
            padding: 2px 6px;
            border-radius: 6px;
            font-family: monospace;
            font-size: 13px;
          }
          pre {
            background-color: #191C20;
            border-radius: 14px;
            padding: 14px;
            overflow-x: auto;
            font-family: monospace;
            font-size: 13px;
            color: #E2E2E9;
            line-height: 1.55;
          }
          strong { color: #FFFFFF; font-weight: 600; }
          a { color: #A8C7FA; text-decoration: none; }
          ul, ol { padding-left: 20px; }
          li { margin-bottom: 6px; }
          img { max-width: 100%; height: auto; border-radius: 12px; margin: 8px 0; }
          table { border-collapse: collapse; width: 100%; margin: 10px 0; }
          th, td { border: 1px solid #44474E; padding: 8px 10px; text-align: left; }
          th { background-color: #1D2024; }
        </style>
        </head>
        <body>$raw</body>
        </html>
        """.trimIndent()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(shape = CircleShape, color = diffBg) {
                Text(
                    text = problem.difficulty.ifBlank { "Medium" },
                    style = MaterialTheme.typography.labelMedium,
                    color = diffFg,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            problem.topicTags.forEach { tag ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        AndroidView(
            factory = { ctx ->
                object : WebView(ctx) {
                    override fun onTouchEvent(event: MotionEvent?): Boolean {
                        if (event?.actionMasked == MotionEvent.ACTION_DOWN) {
                            parent?.requestDisallowInterceptTouchEvent(false)
                        }
                        return super.onTouchEvent(event)
                    }
                }.apply {
                    setBackgroundColor(android.graphics.Color.parseColor("#111318"))
                    webViewClient = WebViewClient()
                    isNestedScrollingEnabled = true
                    overScrollMode = View.OVER_SCROLL_NEVER
                    settings.javaScriptEnabled = false
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = false
                }
            },
            update = { webView ->
                webView.loadDataWithBaseURL("https://leetcode.com", htmlContent, "text/html", "UTF-8", null)
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp, max = 1400.dp)
        )

        if (problem.hints.isNotEmpty()) {
            Text(
                text = "Hints",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            problem.hints.forEachIndexed { index, hint ->
                val expanded = expandedHintIndex == index
                GoogleCard(
                    onClick = { expandedHintIndex = if (expanded) -1 else index },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = GoogleYellow,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Hint ${index + 1}",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (expanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeetCodeCodeTab(
    problem: OfflineProblem,
    onSyncCode: (() -> Unit)? = null,
    isSyncingCode: Boolean = false
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = problem.solutionLanguage.ifBlank { "Code" }.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                if (problem.runtime.isNotBlank()) {
                    Text(
                        text = buildString {
                            append(problem.runtime)
                            if (problem.runtimePercentile.isNotBlank()) {
                                append(" (${problem.runtimePercentile})")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = GoogleGreen
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onSyncCode != null) {
                    OutlinedButton(
                        onClick = onSyncCode,
                        enabled = !isSyncingCode,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sync")
                    }
                }
                FilledTonalButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Solution", problem.solutionCode))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy")
                }
            }
        }

        val trimmedCode = problem.solutionCode.trim()
        val isStub = (trimmedCode.startsWith("# LeetCode #") || trimmedCode.startsWith("// LeetCode #")) &&
            (trimmedCode.endsWith("pass") || trimmedCode.lines().size <= 10)
        if (isStub) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GoogleYellowContainer.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Showing starter template. Tap Sync to pull your backed-up solution from GitHub.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoogleOnYellowContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(14.dp)
            ) {
                val lines = problem.solutionCode
                    .ifBlank { "# No backed-up solution found for this problem." }
                    .lines()
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(end = 14.dp)) {
                        lines.indices.forEach { index ->
                            Text(
                                text = "${index + 1}",
                                color = MaterialTheme.colorScheme.outline,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 19.sp
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState())
                    ) {
                        lines.forEach { line ->
                            Text(
                                text = line,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.5.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeetCodeNotesTab(
    problem: OfflineProblem,
    activeNoteIndex: Int,
    onActiveNoteIndexChanged: (Int) -> Unit,
    onSaveNote: (filename: String, content: String) -> Unit,
    onDeleteNote: (filename: String) -> Unit,
    onAddNewNote: () -> Unit,
    onSyncNotes: (() -> Unit)? = null,
    isSyncingNotes: Boolean = false
) {
    val context = LocalContext.current
    val notes = problem.notes
    val currentNote = notes.getOrNull(activeNoteIndex) ?: notes.firstOrNull()
    var noteContent by remember(currentNote?.filename, currentNote?.content) {
        mutableStateOf(currentNote?.content ?: "")
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            notes.forEachIndexed { index, note ->
                val selected = index == activeNoteIndex
                FilterChip(
                    selected = selected,
                    onClick = { onActiveNoteIndexChanged(index) },
                    label = { Text(note.filename) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (note.isBinaryDoc) Icons.Outlined.Description else Icons.Outlined.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            AssistChip(
                onClick = onAddNewNote,
                label = { Text("New note") },
                leadingIcon = {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            )

            if (onSyncNotes != null) {
                IconButton(onClick = onSyncNotes, enabled = !isSyncingNotes) {
                    if (isSyncingNotes) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Sync, contentDescription = "Sync notes")
                    }
                }
            }
        }

        if (currentNote != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentNote.filename,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete note",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                    if (!currentNote.isBinaryDoc) {
                        Button(
                            onClick = { onSaveNote(currentNote.filename, noteContent) },
                            shape = CircleShape
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save")
                        }
                    }
                }
            }

            if (currentNote.isBinaryDoc) {
                GoogleCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(currentNote.filename, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentNote.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val file = File(currentNote.localFilePath)
                                if (file.exists()) {
                                    try {
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            file
                                        )
                                        val mime = MimeTypeMap.getSingleton()
                                            .getMimeTypeFromExtension(file.extension.lowercase()) ?: "*/*"
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(uri, mime)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                        )
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "No app found to open this file", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(context, "File not cached locally", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = CircleShape
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open file")
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = noteContent,
                    onValueChange = { noteContent = it },
                    placeholder = { Text("Write intuition, complexity, and edge cases...") },
                    shape = RoundedCornerShape(16.dp),
                    colors = googleOutlinedTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        } else {
            GoogleCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No notes for this problem yet",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    FilledTonalButton(onClick = onAddNewNote, shape = CircleShape) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add note")
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && currentNote != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Delete note?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "Delete \"${currentNote.filename}\" from this problem?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteNote(currentNote.filename)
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
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun GeneralNoteEditorView(
    note: CustomNote,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (CustomNote) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf(note.title) }
    var content by remember { mutableStateOf(note.content) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isNew) "New note" else "Edit note",
                    style = MaterialTheme.typography.titleLarge
                )
                Row {
                    if (!isNew) {
                        IconButton(onClick = { onDelete(note.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = googleOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Content") },
                shape = RoundedCornerShape(16.dp),
                colors = googleOutlinedTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Button(
                onClick = {
                    onSave(
                        note.copy(
                            title = title.trim().ifBlank { "Untitled note" },
                            content = content,
                            lastModifiedMillis = System.currentTimeMillis()
                        )
                    )
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save", fontWeight = FontWeight.Medium)
            }
        }
    }
}
