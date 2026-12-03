package com.sangrechy.devwidgets.ui.main

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.sangrechy.devwidgets.data.DefaultDataRepository
import com.sangrechy.devwidgets.data.WallpaperManager
import com.sangrechy.devwidgets.data.model.AccountStatus
import com.sangrechy.devwidgets.ui.component.GoogleStatusPill
import com.sangrechy.devwidgets.ui.notes.NoteFileViewerOverlay
import com.sangrechy.devwidgets.ui.notes.NotesScreenContent
import com.sangrechy.devwidgets.ui.problems.LeetCodeProblemDetailView
import com.sangrechy.devwidgets.ui.problems.ProblemsScreenContent
import com.sangrechy.devwidgets.ui.theme.GoogleGreen
import com.sangrechy.devwidgets.ui.wallpaper.WallpaperScreenContent
import com.sangrechy.devwidgets.util.ChangelogParser
import com.sangrechy.devwidgets.widget.AutoRefreshScheduler
import com.sangrechy.devwidgets.widget.DevActivityWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

private data class NavDestination(
    val screen: AppScreen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewModel: MainScreenViewModel = viewModel {
        MainScreenViewModel(DefaultDataRepository(context.applicationContext))
    }

    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentHomeTab by viewModel.currentHomeTab.collectAsStateWithLifecycle()
    val feedLimit by viewModel.feedLimit.collectAsStateWithLifecycle()
    val selectedInterval by viewModel.selectedInterval.collectAsStateWithLifecycle()
    val heatmapOrientation by viewModel.heatmapOrientation.collectAsStateWithLifecycle()

    val leetCodeInput by viewModel.leetCodeInput.collectAsStateWithLifecycle()
    val gitHubInput by viewModel.gitHubInput.collectAsStateWithLifecycle()
    val tokenInput by viewModel.gitHubTokenInput.collectAsStateWithLifecycle()
    val problemsTokenInput by viewModel.problemsTokenInput.collectAsStateWithLifecycle()
    val notesRepoInput by viewModel.notesRepoInput.collectAsStateWithLifecycle()
    val notesTokenInput by viewModel.notesTokenInput.collectAsStateWithLifecycle()

    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val isVerifyingLc by viewModel.isVerifyingLeetCode.collectAsStateWithLifecycle()
    val isVerifyingGh by viewModel.isVerifyingGitHub.collectAsStateWithLifecycle()
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsStateWithLifecycle()

    val problemsPlatform by viewModel.problemsPlatform.collectAsStateWithLifecycle()
    val problemsSubTab by viewModel.problemsSubTab.collectAsStateWithLifecycle()
    val problemsSearchQuery by viewModel.problemsSearchQuery.collectAsStateWithLifecycle()
    val difficultyFilter by viewModel.difficultyFilter.collectAsStateWithLifecycle()
    val problemsList by viewModel.problemsList.collectAsStateWithLifecycle()
    val isLoadingProblems by viewModel.isLoadingProblems.collectAsStateWithLifecycle()
    val selectedProblemDetail by viewModel.selectedProblemDetail.collectAsStateWithLifecycle()
    val activeProblemNoteIndex by viewModel.activeProblemNoteIndex.collectAsStateWithLifecycle()
    val generalNotesList by viewModel.generalNotesList.collectAsStateWithLifecycle()
    val selectedGeneralNote by viewModel.selectedGeneralNote.collectAsStateWithLifecycle()
    val backupRepoInput by viewModel.backupRepoInput.collectAsStateWithLifecycle()
    val isSyncingBackupRepo by viewModel.isSyncingBackupRepo.collectAsStateWithLifecycle()
    val leetCodeSearchResults by viewModel.leetCodeSearchResults.collectAsStateWithLifecycle()
    val isSearchingLeetCode by viewModel.isSearchingLeetCode.collectAsStateWithLifecycle()
    val isAddingProblem by viewModel.isAddingProblem.collectAsStateWithLifecycle()

    val notesCurrentPath by viewModel.notesCurrentPath.collectAsStateWithLifecycle()
    val notesEntries by viewModel.notesEntries.collectAsStateWithLifecycle()
    val notesSearchQuery by viewModel.notesSearchQuery.collectAsStateWithLifecycle()
    val isSyncingNotes by viewModel.isSyncingNotes.collectAsStateWithLifecycle()
    val openedNoteFile by viewModel.openedNoteFile.collectAsStateWithLifecycle()
    val isLoadingNoteFile by viewModel.isLoadingNoteFile.collectAsStateWithLifecycle()
    val isSavingNoteFile by viewModel.isSavingNoteFile.collectAsStateWithLifecycle()

    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val dashboardData by viewModel.dashboardData.collectAsStateWithLifecycle()

    val showUpdateDialog by viewModel.showUpdateDialog.collectAsStateWithLifecycle()
    val updateInfo by viewModel.updateInfo.collectAsStateWithLifecycle()
    val showLogoutDialog by viewModel.showLogoutDialog.collectAsStateWithLifecycle()

    val appWallpaperType by viewModel.appWallpaperType.collectAsState()
    val appWallpaperPreset by viewModel.appWallpaperPreset.collectAsState()
    val appWallpaperCustomPath by viewModel.appWallpaperCustomPath.collectAsState()
    val appWallpaperDim by viewModel.appWallpaperDim.collectAsState()
    val widgetWallpaperType by viewModel.widgetWallpaperType.collectAsState()
    val widgetSpecificWallpapers by viewModel.widgetSpecificWallpapers.collectAsState()

    val wallpaperBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = null,
        appWallpaperType, appWallpaperPreset, appWallpaperCustomPath
    ) {
        value = withContext(Dispatchers.IO) {
            WallpaperManager.getAppWallpaperBitmap(context, 1080, 2400)?.asImageBitmap()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.syncSilently()
        viewModel.checkForUpdates(manual = false)
    }

    LaunchedEffect(selectedInterval) {
        val delayMs = AutoRefreshScheduler.parseIntervalToMillis(selectedInterval)
        while (isActive) {
            delay(delayMs)
            if (!isSyncing && (leetCodeInput.isNotBlank() || gitHubInput.isNotBlank())) {
                viewModel.syncSilently()
                DevActivityWidgetProvider.enqueueImmediateSync(context)
            }
        }
    }

    if (currentScreen == AppScreen.WALLPAPER) {
        BackHandler { viewModel.setScreen(AppScreen.SETTINGS) }
    }

    val destinations = remember {
        listOf(
            NavDestination(AppScreen.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavDestination(AppScreen.PROBLEMS, "Problems", Icons.Filled.Code, Icons.Outlined.Code),
            NavDestination(AppScreen.NOTES, "Notes", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
            NavDestination(AppScreen.WIDGETS, "Widgets", Icons.Filled.Widgets, Icons.Outlined.Widgets),
            NavDestination(AppScreen.SETTINGS, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val currentWallpaperBitmap = wallpaperBitmap
        if (appWallpaperType != "NONE" && currentWallpaperBitmap != null) {
            Image(
                bitmap = currentWallpaperBitmap,
                contentDescription = "App Wallpaper Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = appWallpaperDim))
            )
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        if (currentScreen == AppScreen.WALLPAPER) {
                            IconButton(onClick = { viewModel.setScreen(AppScreen.SETTINGS) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to Settings"
                                )
                            }
                        }
                    },
                    title = {
                        Text(
                            text = when (currentScreen) {
                                AppScreen.HOME -> "Dev Life"
                                AppScreen.PROBLEMS -> "Problems"
                                AppScreen.NOTES -> "Notes"
                                AppScreen.WIDGETS -> "Widgets"
                                AppScreen.WALLPAPER -> "Wallpaper & style"
                                AppScreen.SETTINGS -> "Settings"
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        if (currentScreen != AppScreen.WALLPAPER) {
                            IconButton(onClick = { viewModel.setScreen(AppScreen.WALLPAPER) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Palette,
                                    contentDescription = "Wallpaper & style",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        val busy = isSyncing || (currentScreen == AppScreen.NOTES && isSyncingNotes)
                        FilledTonalIconButton(
                            onClick = {
                                if (currentScreen == AppScreen.NOTES) {
                                    viewModel.syncNotesFromGitHub()
                                } else {
                                    viewModel.refreshCurrentScreen()
                                    DevActivityWidgetProvider.enqueueImmediateSync(context)
                                }
                            },
                            enabled = !busy,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(38.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            if (busy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Sync",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 0.dp
                ) {
                    destinations.forEach { dest ->
                        val isSelected = currentScreen == dest.screen ||
                            (currentScreen == AppScreen.WALLPAPER && dest.screen == AppScreen.SETTINGS)
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.setScreen(dest.screen) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = {
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Crossfade(
                    targetState = currentScreen,
                    animationSpec = tween(durationMillis = 180),
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreenContent(
                            dashboardData = dashboardData,
                            currentTab = currentHomeTab,
                            feedLimit = feedLimit,
                            onTabSelected = viewModel::setHomeTab,
                            onFeedLimitSelected = viewModel::setFeedLimit,
                            onNavigateToSettings = { viewModel.setScreen(AppScreen.SETTINGS) },
                            modifier = Modifier.fillMaxSize()
                        )

                        AppScreen.PROBLEMS -> ProblemsScreenContent(
                            platform = problemsPlatform,
                            subTab = problemsSubTab,
                            searchQuery = problemsSearchQuery,
                            difficultyFilter = difficultyFilter,
                            problems = problemsList,
                            isLoadingProblems = isLoadingProblems,
                            selectedProblemDetail = selectedProblemDetail,
                            activeProblemNoteIndex = activeProblemNoteIndex,
                            generalNotes = generalNotesList,
                            selectedGeneralNote = selectedGeneralNote,
                            backupRepoInput = backupRepoInput,
                            isSyncingBackupRepo = isSyncingBackupRepo,
                            leetCodeSearchResults = leetCodeSearchResults,
                            isSearchingLeetCode = isSearchingLeetCode,
                            isAddingProblem = isAddingProblem,
                            onPlatformSelected = viewModel::setProblemsPlatform,
                            onSubTabSelected = viewModel::setProblemsSubTab,
                            onSearchQueryChanged = viewModel::setProblemsSearchQuery,
                            onDifficultyFilterSelected = viewModel::setDifficultyFilter,
                            onSelectProblem = viewModel::selectProblem,
                            onActiveProblemNoteIndexChanged = viewModel::setActiveProblemNoteIndex,
                            onDownloadProblemOffline = viewModel::downloadProblemOffline,
                            onDeleteProblemOffline = viewModel::deleteProblemOffline,
                            onSearchLeetCode = viewModel::searchLeetCode,
                            onClearLeetCodeSearch = viewModel::clearLeetCodeSearchResults,
                            onAddProblemFromLeetCode = viewModel::addProblemFromLeetCode,
                            onAddMultipleProblemsFromLeetCode = viewModel::addMultipleProblemsFromLeetCode,
                            onSaveProblemNote = viewModel::saveProblemNote,
                            onDeleteProblemNote = viewModel::deleteProblemNote,
                            onBackupRepoChanged = viewModel::onBackupRepoInputChanged,
                            onSaveBackupRepo = viewModel::saveBackupRepo,
                            onSyncFromGitHubBackup = viewModel::syncFromGitHubBackupRepo,
                            onSelectGeneralNote = viewModel::selectGeneralNote,
                            onSaveGeneralNote = viewModel::saveGeneralNote,
                            onDeleteGeneralNote = viewModel::deleteGeneralNote,
                            onBulkDeleteProblems = viewModel::deleteMultipleProblemsOffline,
                            onBulkDeleteGeneralNotes = viewModel::deleteMultipleGeneralNotes,
                            onUploadProblemDocument = viewModel::uploadProblemDocument,
                            onUploadGeneralDocument = viewModel::uploadGeneralDocument,
                            modifier = Modifier.fillMaxSize()
                        )

                        AppScreen.NOTES -> {
                            BackHandler(enabled = openedNoteFile != null || notesCurrentPath.isNotBlank()) {
                                if (openedNoteFile != null) {
                                    viewModel.closeNoteFile()
                                } else {
                                    viewModel.navigateNotesUp()
                                }
                            }
                            NotesScreenContent(
                                modifier = Modifier.fillMaxSize(),
                                gitHubUsername = gitHubInput,
                                notesRepoInput = notesRepoInput,
                                notesTokenInput = notesTokenInput,
                                currentPath = notesCurrentPath,
                                entries = notesEntries,
                                searchQuery = notesSearchQuery,
                                isSyncing = isSyncingNotes,
                                isLoadingFile = isLoadingNoteFile,
                                onNotesRepoChanged = viewModel::onNotesRepoInputChanged,
                                onNotesTokenChanged = viewModel::onNotesTokenInputChanged,
                                onSaveNotesConfig = viewModel::saveNotesRepoConfig,
                                onSearchQueryChanged = viewModel::setNotesSearchQuery,
                                onNavigateTo = viewModel::navigateNotesTo,
                                onNavigateUp = viewModel::navigateNotesUp,
                                onSyncNotes = { viewModel.syncNotesFromGitHub() },
                                onOpenFile = viewModel::openNoteFile,
                                onCreateFolder = viewModel::createNoteFolder,
                                onCreateMarkdownNote = viewModel::createMarkdownNote,
                                onUploadDocument = viewModel::uploadNoteDocument,
                                onDeleteEntry = viewModel::deleteNoteEntry,
                                onNavigateToSettings = { viewModel.setScreen(AppScreen.SETTINGS) }
                            )
                        }

                        AppScreen.WIDGETS -> WidgetsScreenContent(
                            modifier = Modifier.fillMaxSize(),
                            dashboardData = dashboardData,
                            selectedInterval = selectedInterval,
                            heatmapOrientation = heatmapOrientation,
                            widgetWallpaperType = widgetWallpaperType,
                            widgetSpecificWallpapers = widgetSpecificWallpapers,
                            onIntervalSelected = viewModel::setRefreshInterval,
                            onOrientationSelected = viewModel::setHeatmapOrientation,
                            onWidgetWallpaperTypeSelected = viewModel::setWidgetWallpaperType,
                            onSetWidgetSpecificWallpaper = viewModel::setWidgetWallpaperTypeFor,
                            getWidgetSpecificWallpaper = { key ->
                                widgetSpecificWallpapers[key.trim().uppercase()] ?: viewModel.getWidgetWallpaperTypeFor(key)
                            },
                            onSetWidgetElementOffset = viewModel::setWidgetElementOffset,
                            getWidgetElementOffset = { key ->
                                viewModel.getWidgetElementOffsetX(key) to viewModel.getWidgetElementOffsetY(key)
                            },
                            onSetWidgetOuterDivSize = viewModel::setWidgetOuterDivSize,
                            getWidgetOuterDivSize = viewModel::getWidgetOuterDivSize,
                            onSetWidgetInsideDivColor = viewModel::setWidgetInsideDivColor,
                            getWidgetInsideDivColor = viewModel::getWidgetInsideDivColor,
                            onSetWidgetShowHeading = viewModel::setWidgetShowHeading,
                            getWidgetShowHeading = viewModel::getWidgetShowHeading,
                            onSetWidgetOrderReversed = viewModel::setWidgetOrderReversed,
                            getWidgetOrderReversed = viewModel::getWidgetOrderReversed,
                            onPinWidget = { providerClass -> pinWidgetToHomeScreen(context, providerClass) }
                        )

                        AppScreen.WALLPAPER -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                WallpaperScreenContent(
                                    viewModel = viewModel,
                                    dashboardData = dashboardData,
                                    heatmapOrientation = heatmapOrientation
                                )
                            }
                        }

                        AppScreen.SETTINGS -> SettingsScreenContent(
                            dashboardData = dashboardData,
                            leetCodeInput = leetCodeInput,
                            gitHubInput = gitHubInput,
                            tokenInput = tokenInput,
                            backupRepoInput = backupRepoInput,
                            problemsTokenInput = problemsTokenInput,
                            notesRepoInput = notesRepoInput,
                            notesTokenInput = notesTokenInput,
                            isSyncing = isSyncing,
                            isSyncingNotes = isSyncingNotes,
                            isVerifyingLc = isVerifyingLc,
                            isVerifyingGh = isVerifyingGh,
                            isCheckingUpdate = isCheckingUpdate,
                            onLeetCodeChanged = viewModel::onLeetCodeInputChanged,
                            onGitHubChanged = viewModel::onGitHubInputChanged,
                            onTokenChanged = viewModel::onGitHubTokenChanged,
                            onBackupRepoChanged = viewModel::onBackupRepoInputChanged,
                            onProblemsTokenChanged = viewModel::onProblemsTokenInputChanged,
                            onSaveBackupRepo = viewModel::saveBackupRepo,
                            onNotesRepoChanged = viewModel::onNotesRepoInputChanged,
                            onNotesTokenChanged = viewModel::onNotesTokenInputChanged,
                            onSaveNotesConfig = viewModel::saveNotesRepoConfig,
                            onSyncNotes = { viewModel.syncNotesFromGitHub() },
                            onVerifyLeetCode = viewModel::verifyLeetCode,
                            onVerifyGitHub = viewModel::verifyGitHub,
                            onSyncAll = {
                                viewModel.saveAndSync()
                                DevActivityWidgetProvider.enqueueImmediateSync(context)
                            },
                            onCheckForUpdate = { viewModel.checkForUpdates(manual = true) },
                            onOpenWallpaper = { viewModel.setScreen(AppScreen.WALLPAPER) },
                            onLogoutAll = viewModel::showLogoutConfirmation,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Full-page Problem Detail Overlay
        if (currentScreen == AppScreen.PROBLEMS) {
            selectedProblemDetail?.let { problem ->
                BackHandler(onBack = { viewModel.selectProblem(null) })
                LeetCodeProblemDetailView(
                    problem = problem,
                    activeNoteIndex = activeProblemNoteIndex,
                    onDismiss = { viewModel.selectProblem(null) },
                    onActiveNoteIndexChanged = viewModel::setActiveProblemNoteIndex,
                    onDownloadOffline = { viewModel.downloadProblemOffline(problem.folderName, problem.titleSlug) },
                    onDeleteOffline = { viewModel.deleteProblemOffline(problem.folderName) },
                    onSaveNote = { filename, content -> viewModel.saveProblemNote(problem.folderName, filename, content) },
                    onDeleteNote = { filename -> viewModel.deleteProblemNote(problem.folderName, filename) },
                    onUploadNoteDocument = { filename, bytes -> viewModel.uploadProblemDocument(problem.folderName, filename, bytes) },
                    onSyncFromGit = { viewModel.syncSingleProblemFromGitHub(problem.folderName, silent = true) },
                    isSyncingFromGit = isSyncingBackupRepo,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Full-page Notes Reader & Editor Overlay
        if (currentScreen == AppScreen.NOTES) {
            openedNoteFile?.let { file ->
                BackHandler(onBack = { viewModel.closeNoteFile() })
                NoteFileViewerOverlay(
                    openedFile = file,
                    isSaving = isSavingNoteFile,
                    onClose = { viewModel.closeNoteFile() },
                    onSaveText = { updated -> viewModel.saveOpenedNoteFile(updated) },
                    onResolveLocalAsset = viewModel::resolveNoteAssetBlocking,
                    onFetchAuthenticatedUrl = viewModel::fetchNoteUrlBlocking,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Material 3 Status Dialog
        syncMessage?.let { msg ->
            val isError = msg.contains("fail", ignoreCase = true) || msg.contains("error", ignoreCase = true)
            AlertDialog(
                onDismissRequest = viewModel::dismissMessage,
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                icon = {
                    Icon(
                        imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (isError) MaterialTheme.colorScheme.error else GoogleGreen,
                        modifier = Modifier.size(28.dp)
                    )
                },
                title = {
                    Text(
                        text = if (isError) "Action needed" else "Done",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                text = {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = viewModel::dismissMessage,
                        shape = CircleShape
                    ) {
                        Text("Got it")
                    }
                }
            )
        }
    }

    // Material 3 Update Dialog
    if (showUpdateDialog && updateInfo != null) {
        val info = updateInfo!!
        val sections = remember(info.releaseNotes) {
            val parsed = ChangelogParser.parse(info.releaseNotes)
            if (parsed.isEmpty() || parsed.all { it.items.isEmpty() }) {
                ChangelogParser.getFallbackChangelog()
            } else {
                parsed
            }
        }
        AlertDialog(
            onDismissRequest = viewModel::dismissUpdateDialog,
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Update available",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Version ${info.latestVersion}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (info.releaseName.isNotBlank() && info.releaseName != info.latestVersion) {
                        Text(
                            text = info.releaseName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    sections.forEach { section ->
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        section.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 7.dp)
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetUrl = info.downloadUrl.ifBlank { info.releaseHtmlUrl }
                        if (targetUrl.isNotBlank()) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                        viewModel.dismissUpdateDialog()
                    },
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download")
                }
            },
            dismissButton = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = viewModel::ignoreCurrentUpdate) {
                        Text("Skip version")
                    }
                    TextButton(onClick = viewModel::dismissUpdateDialog) {
                        Text("Later")
                    }
                }
            }
        )
    }

    // Material 3 Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissLogoutConfirmation,
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = "Sign out of all accounts?",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = "This clears saved LeetCode and GitHub usernames, access tokens, and cached widget telemetry on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmLogout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = CircleShape
                ) {
                    Text("Sign out")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissLogoutConfirmation) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
internal fun AccountStatusBadge(
    status: AccountStatus,
    isVerifying: Boolean,
    connectedText: String,
    failedText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    GoogleStatusPill(
        status = status,
        isVerifying = isVerifying,
        connectedText = connectedText,
        failedText = failedText,
        onClick = onClick,
        modifier = modifier
    )
}
