package com.sangrechy.devwidgets.ui.main

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import com.sangrechy.devwidgets.data.WallpaperManager
import com.sangrechy.devwidgets.data.WallpaperPreset
import androidx.activity.compose.BackHandler
import com.sangrechy.devwidgets.ui.notes.NoteFileViewerOverlay
import com.sangrechy.devwidgets.ui.notes.NotesScreenContent
import com.sangrechy.devwidgets.ui.problems.LeetCodeProblemDetailView
import com.sangrechy.devwidgets.ui.problems.GeneralNoteEditorView
import com.sangrechy.devwidgets.util.ChangelogParser
import com.sangrechy.devwidgets.ui.problems.ProblemsScreenContent
import com.sangrechy.devwidgets.ui.wallpaper.WallpaperScreenContent
import com.sangrechy.devwidgets.ui.theme.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.sangrechy.devwidgets.BuildConfig
import com.sangrechy.devwidgets.R
import com.sangrechy.devwidgets.data.DefaultDataRepository
import com.sangrechy.devwidgets.data.model.AccountStatus
import com.sangrechy.devwidgets.data.model.GitHubEvent
import com.sangrechy.devwidgets.data.model.GitHubLanguageStat
import android.appwidget.AppWidgetProvider
import com.sangrechy.devwidgets.data.model.GitHubStats
import com.sangrechy.devwidgets.data.model.LeetCodeStats
import com.sangrechy.devwidgets.data.model.LeetCodeSubmission
import com.sangrechy.devwidgets.data.model.ProblemTopicTag
import com.sangrechy.devwidgets.data.model.WidgetDashboardData
import com.sangrechy.devwidgets.ui.component.ContinuousCalendarHeatmap
import com.sangrechy.devwidgets.widget.AutoRefreshScheduler
import com.sangrechy.devwidgets.widget.CombinedHeatmapWidgetProvider
import com.sangrechy.devwidgets.widget.DevActivityWidgetProvider
import com.sangrechy.devwidgets.widget.GitHubHeatmapWidgetProvider
import com.sangrechy.devwidgets.widget.GitHubWidgetProvider
import com.sangrechy.devwidgets.widget.LeetCodeCircleWidgetProvider
import com.sangrechy.devwidgets.widget.LeetCodeCircleTallWidgetProvider
import com.sangrechy.devwidgets.widget.GitHubCircleWidgetProvider
import com.sangrechy.devwidgets.widget.GitHubCircleTallWidgetProvider
import com.sangrechy.devwidgets.widget.LeetCodeHeatmapWidgetProvider
import com.sangrechy.devwidgets.widget.LeetCodeWidgetProvider
import com.sangrechy.devwidgets.widget.WidgetBitmapRenderer
import com.sangrechy.devwidgets.widget.WidgetManagerHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant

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

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Sync profiles and check updates silently on initial launch
    LaunchedEffect(Unit) {
        viewModel.syncSilently()
        viewModel.checkForUpdates(manual = false)
    }

    // Active foreground auto-refresh loop matching chosen cadence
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

    val bgGradient = remember {
        Brush.verticalGradient(
            listOf(
                ThemeBgTop,
                ThemeBgMid,
                ThemeBgBottom
            )
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = ThemeDrawerBg,
                drawerContentColor = ThemeTextPrimary,
                modifier = Modifier.width(300.dp)
            ) {
                // Drawer Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ThemeDrawerHeaderBg)
                        .padding(20.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_skill_jane),
                        contentDescription = "Chibi Jane Logo",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, ThemeCardBorder, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Dev Life",
                        color = ThemeTextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} • Multi-Platform Hub",
                        color = ThemeTextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Accounts Mini Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniAccountChip(
                            name = "LeetCode",
                            status = dashboardData.leetCode.status,
                            color = ThemeAccentAmber
                        )
                        MiniAccountChip(
                            name = "GitHub",
                            status = dashboardData.gitHub.status,
                            color = ThemeAccentGreen
                        )
                    }
                }

                HorizontalDivider(color = ThemeCardBorder)
                Spacer(modifier = Modifier.height(8.dp))

                // Navigation Items
                NavigationDrawerItem(
                    label = { Text("Home", fontWeight = FontWeight.SemiBold) },
                    selected = currentScreen == AppScreen.HOME,
                    onClick = {
                        viewModel.setScreen(AppScreen.HOME)
                        coroutineScope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = ThemeDrawerItemSelected,
                        selectedTextColor = ThemeTextPrimary,
                        selectedIconColor = ThemeAccentBlue,
                        unselectedTextColor = ThemeTextSecondary,
                        unselectedIconColor = ThemeTextMuted
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Problems", fontWeight = FontWeight.SemiBold) },
                    selected = currentScreen == AppScreen.PROBLEMS,
                    onClick = {
                        viewModel.setScreen(AppScreen.PROBLEMS)
                        coroutineScope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Code, contentDescription = "Problems") },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = ThemeDrawerItemSelected,
                        selectedTextColor = ThemeTextPrimary,
                        selectedIconColor = ThemeAccentBlue,
                        unselectedTextColor = ThemeTextSecondary,
                        unselectedIconColor = ThemeTextMuted
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Notes", fontWeight = FontWeight.SemiBold) },
                    selected = currentScreen == AppScreen.NOTES,
                    onClick = {
                        viewModel.setScreen(AppScreen.NOTES)
                        coroutineScope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Notes") },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = ThemeDrawerItemSelected,
                        selectedTextColor = ThemeTextPrimary,
                        selectedIconColor = ThemeAccentBlue,
                        unselectedTextColor = ThemeTextSecondary,
                        unselectedIconColor = ThemeTextMuted
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Widgets", fontWeight = FontWeight.SemiBold) },
                    selected = currentScreen == AppScreen.WIDGETS,
                    onClick = {
                        viewModel.setScreen(AppScreen.WIDGETS)
                        coroutineScope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Widgets, contentDescription = "Widgets") },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = ThemeDrawerItemSelected,
                        selectedTextColor = ThemeTextPrimary,
                        selectedIconColor = ThemeAccentBlue,
                        unselectedTextColor = ThemeTextSecondary,
                        unselectedIconColor = ThemeTextMuted
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Wallpaper", fontWeight = FontWeight.SemiBold) },
                    selected = currentScreen == AppScreen.WALLPAPER,
                    onClick = {
                        viewModel.setScreen(AppScreen.WALLPAPER)
                        coroutineScope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Wallpaper, contentDescription = "Wallpaper") },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = ThemeDrawerItemSelected,
                        selectedTextColor = ThemeTextPrimary,
                        selectedIconColor = ThemeAccentBlue,
                        unselectedTextColor = ThemeTextSecondary,
                        unselectedIconColor = ThemeTextMuted
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                NavigationDrawerItem(
                    label = { Text("Settings", fontWeight = FontWeight.SemiBold) },
                    selected = currentScreen == AppScreen.SETTINGS,
                    onClick = {
                        viewModel.setScreen(AppScreen.SETTINGS)
                        coroutineScope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = ThemeDrawerItemSelected,
                        selectedTextColor = ThemeTextPrimary,
                        selectedIconColor = ThemeAccentBlue,
                        unselectedTextColor = ThemeTextSecondary,
                        unselectedIconColor = ThemeTextMuted
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(color = ThemeCardBorder)

                NavigationDrawerItem(
                    label = { Text("Logout All", fontWeight = FontWeight.Bold, color = ThemeAccentRed) },
                    selected = false,
                    onClick = {
                        coroutineScope.launch { drawerState.close() }
                        viewModel.showLogoutConfirmation()
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = ThemeAccentRed) },
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                Column {
                    HorizontalDivider(color = ThemeTopBarBorder)
                    androidx.compose.material3.NavigationBar(
                        containerColor = ThemeBgDark,
                        tonalElevation = 0.dp
                    ) {
                        val tabs = listOf(
                            Triple(AppScreen.HOME, "Home", Icons.Default.Home),
                            Triple(AppScreen.PROBLEMS, "Problems", Icons.Default.Code),
                            Triple(AppScreen.NOTES, "Notes", Icons.AutoMirrored.Filled.MenuBook),
                            Triple(AppScreen.WIDGETS, "Widgets", Icons.Default.Widgets),
                            Triple(AppScreen.SETTINGS, "Settings", Icons.Default.Settings)
                        )
                        tabs.forEach { (screen, label, icon) ->
                            NavigationBarItem(
                                selected = currentScreen == screen,
                                onClick = { viewModel.setScreen(screen) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                    selectedIconColor = ThemeTextPrimary,
                                    selectedTextColor = ThemeTextPrimary,
                                    indicatorColor = ThemeDrawerItemSelected,
                                    unselectedIconColor = ThemeTextMuted,
                                    unselectedTextColor = ThemeTextMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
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

            val currentWallpaperBitmap = wallpaperBitmap
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgGradient)
            ) {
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

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(start = 4.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Navigation Menu",
                                tint = ThemeTextSecondary
                            )
                        }
                        Text(
                            text = when (currentScreen) {
                                AppScreen.HOME -> "Home"
                                AppScreen.PROBLEMS -> "Problems"
                                AppScreen.NOTES -> "Notes"
                                AppScreen.WIDGETS -> "Widgets"
                                AppScreen.WALLPAPER -> "Wallpaper"
                                AppScreen.SETTINGS -> "Settings"
                            },
                            color = ThemeTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (currentScreen == AppScreen.NOTES) {
                                    viewModel.syncNotesFromGitHub()
                                } else {
                                    viewModel.refreshCurrentScreen()
                                    DevActivityWidgetProvider.enqueueImmediateSync(context)
                                }
                            },
                            enabled = !isSyncing && !isSyncingNotes
                        ) {
                            if (isSyncing || (currentScreen == AppScreen.NOTES && isSyncingNotes)) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ThemeAccentBlue
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Quick Sync",
                                    tint = ThemeTextSecondary
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = ThemeTopBarBorder)

                    Box(modifier = Modifier.fillMaxWidth().weight(1f).padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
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
            }

        // Problem Detail Full-Page View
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
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ThemeBgDark)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                )
            }
        }

        // Notes Full-Page Reader & Editor (True edge-to-edge full screen, zero window border)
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

        // Centered Modal Dialog for Alerts, Confirmations, and Save Notifications (Rendered ON TOP of detail views)
        syncMessage?.let { msg ->
            val isError = msg.contains("fail", ignoreCase = true) || msg.contains("error", ignoreCase = true)
            AlertDialog(
                onDismissRequest = viewModel::dismissMessage,
                containerColor = ThemeCardBgElevated,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.border(1.dp, ThemeCardBorder, RoundedCornerShape(14.dp)),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (isError) ThemeAccentRed.copy(alpha = 0.2f) else ThemeAccentGreen.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isError) Icons.Default.Close else Icons.Default.Check,
                                contentDescription = null,
                                tint = if (isError) ThemeAccentRed else ThemeAccentGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = if (isError) "Notice" else "Success",
                            color = ThemeTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Text(
                        text = msg,
                        color = ThemeTextSecondary,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = viewModel::dismissMessage,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isError) ThemeAccentRed else ThemeAccentGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("OK", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            )
        }
            }
        }
    }

    // App Update Dialog with Markdown / What's New Catcher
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
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ThemePillBg)
                            .border(1.dp, ThemeCardBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = "Update",
                            tint = ThemeTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Update Available",
                            style = BalancedHeading.copy(fontSize = 16.sp),
                            color = ThemeTextPrimary
                        )
                        Text(
                            text = "Version ${info.latestVersion}",
                            style = BalancedParagraph.copy(fontSize = 12.sp, color = ThemeTextSecondary)
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (info.releaseName.isNotBlank() && info.releaseName != info.latestVersion) {
                        Text(
                            text = info.releaseName,
                            style = BalancedParagraph.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = ThemeTextPrimary,
                                fontSize = 13.sp
                            )
                        )
                    }

                    sections.forEach { section ->
                        Text(
                            text = section.title,
                            style = BalancedParagraph.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = ThemeTextSecondary,
                                fontSize = 12.sp
                            )
                        )
                        section.items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 4.dp, top = 2.dp, bottom = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(ThemeTextSecondary)
                                )
                                Text(
                                    text = item,
                                    style = BalancedParagraph.copy(
                                        color = ThemeTextPrimary.copy(alpha = 0.9f),
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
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
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        }
                        viewModel.dismissUpdateDialog()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeTextPrimary,
                        contentColor = ThemeBgDark
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download APK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = viewModel::ignoreCurrentUpdate) {
                        Text("Never ask again", color = ThemeTextMuted, fontSize = 11.sp)
                    }
                    TextButton(onClick = viewModel::dismissUpdateDialog) {
                        Text("Later", color = ThemeTextSecondary, fontSize = 12.sp)
                    }
                }
            },
            containerColor = ThemeCardBg,
            shape = RoundedCornerShape(14.dp)
        )
    }

    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissLogoutConfirmation,
            title = {
                Text(
                    text = "Logout from All Accounts?",
                    fontWeight = FontWeight.Bold,
                    color = ThemeTextPrimary
                )
            },
            text = {
                Text(
                    text = "This will clear your saved LeetCode and GitHub usernames, private access token, and all cached widget telemetry.",
                    color = ThemeTextSecondary,
                    fontSize = 13.sp,
                    style = BalancedParagraph
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmLogout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeAccentRed.copy(alpha = 0.2f),
                        contentColor = ThemeAccentRed
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ThemeCardBorder)
                ) {
                    Text("Logout All", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissLogoutConfirmation) {
                    Text("Cancel", color = ThemeTextSecondary)
                }
            },
            containerColor = ThemeCardBgElevated,
            shape = RoundedCornerShape(14.dp)
        )
    }
}


// =========================================================================
// SHARED UTILITY COMPONENTS & HELPERS
// =========================================================================

@Composable
private fun MiniAccountChip(
    name: String,
    status: AccountStatus,
    color: Color
) {
    val isConnected = status == AccountStatus.CONNECTED
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ThemeInnerBoxBg)
            .border(
                1.dp,
                ThemeInnerBoxBorder,
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (isConnected) color else ThemeTextMuted)
            )
            Text(
                text = name,
                color = if (isConnected) ThemeTextPrimary else ThemeTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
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
    val (dotColor, text) = when {
        isVerifying -> Pair(ThemeAccentBlue, "Verifying...")
        status == AccountStatus.CONNECTED -> Pair(ThemeAccentGreen, connectedText)
        status == AccountStatus.FAILED -> Pair(ThemeAccentRed, failedText)
        else -> Pair(ThemeTextMuted, "Not Linked")
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ThemeInnerBoxBg)
            .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = text,
            color = ThemeTextSecondary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false
        )
    }
}

