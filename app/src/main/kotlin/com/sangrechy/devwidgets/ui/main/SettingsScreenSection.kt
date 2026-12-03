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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.automirrored.filled.MenuBook

// =========================================================================
// 3. SETTINGS SCREEN (Single Unified Box with All Connections, Updates, Logout)
// =========================================================================

@Composable
internal fun SettingsScreenContent(
    dashboardData: WidgetDashboardData,
    leetCodeInput: String,
    gitHubInput: String,
    tokenInput: String,
    backupRepoInput: String,
    problemsTokenInput: String,
    notesRepoInput: String,
    notesTokenInput: String,
    isSyncing: Boolean,
    isSyncingNotes: Boolean,
    isVerifyingLc: Boolean,
    isVerifyingGh: Boolean,
    isCheckingUpdate: Boolean,
    onLeetCodeChanged: (String) -> Unit,
    onGitHubChanged: (String) -> Unit,
    onTokenChanged: (String) -> Unit,
    onBackupRepoChanged: (String) -> Unit,
    onProblemsTokenChanged: (String) -> Unit,
    onSaveBackupRepo: (String) -> Unit,
    onNotesRepoChanged: (String) -> Unit,
    onNotesTokenChanged: (String) -> Unit,
    onSaveNotesConfig: () -> Unit,
    onSyncNotes: () -> Unit,
    onVerifyLeetCode: () -> Unit,
    onVerifyGitHub: () -> Unit,
    onSyncAll: () -> Unit,
    onCheckForUpdate: () -> Unit,
    onOpenWallpaper: () -> Unit = {},
    onLogoutAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item(key = "settings_card") {
    // Single Unified Settings Box / Card
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ThemeCardBg)
            .border(
                1.dp,
                ThemeCardBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Developer Accounts & Settings",
                    color = ThemeTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = ThemeTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // 1. LeetCode Connected Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ThemeInnerBoxBg)
                    .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_leetcode_logo),
                                contentDescription = "LeetCode",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "LeetCode",
                                color = ThemeAccentAmber,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AccountStatusBadge(
                            status = dashboardData.leetCode.status,
                            isVerifying = isVerifyingLc,
                            connectedText = "Connected",
                            failedText = "Failed",
                            modifier = Modifier.wrapContentWidth()
                        )
                    }

                    if (dashboardData.leetCode.status == AccountStatus.FAILED && dashboardData.leetCode.statusMessage.isNotBlank()) {
                        Text(
                            text = dashboardData.leetCode.statusMessage,
                            color = ThemeAccentRed,
                            fontSize = 11.sp
                        )
                    }

                    OutlinedTextField(
                        value = leetCodeInput,
                        onValueChange = onLeetCodeChanged,
                        label = { Text("username", color = ThemeTextSecondary) },
                        placeholder = { Text("e.g. sangrechy", color = ThemeTextMuted) },
                        trailingIcon = {
                            if (leetCodeInput.isNotEmpty()) {
                                IconButton(onClick = { onLeetCodeChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = ThemeTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ThemeTextPrimary,
                            unfocusedTextColor = ThemeTextPrimary,
                            focusedBorderColor = ThemeTextPrimary,
                            unfocusedBorderColor = ThemeInnerBoxBorder,
                            focusedContainerColor = ThemeTextFieldBg,
                            unfocusedContainerColor = ThemeTextFieldBg,
                            cursorColor = ThemeTextPrimary
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    Button(
                        onClick = onVerifyLeetCode,
                        enabled = !isVerifyingLc && !isSyncing,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeCardBgElevated,
                            contentColor = ThemeTextPrimary
                        ),
                        border = BorderStroke(1.dp, ThemeCardBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isVerifyingLc) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ThemeTextPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verifying...", fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Link & Verify LeetCode", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // 2. GitHub Connected Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ThemeInnerBoxBg)
                    .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_github_logo),
                                contentDescription = "GitHub",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "GitHub",
                                color = ThemeTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AccountStatusBadge(
                            status = dashboardData.gitHub.status,
                            isVerifying = isVerifyingGh,
                            connectedText = "Connected",
                            failedText = "Failed",
                            modifier = Modifier.wrapContentWidth()
                        )
                    }

                    if (dashboardData.gitHub.status == AccountStatus.FAILED && dashboardData.gitHub.statusMessage.isNotBlank()) {
                        Text(
                            text = dashboardData.gitHub.statusMessage,
                            color = ThemeAccentRed,
                            fontSize = 11.sp
                        )
                    }

                    OutlinedTextField(
                        value = gitHubInput,
                        onValueChange = onGitHubChanged,
                        label = { Text("username", color = ThemeTextSecondary) },
                        placeholder = { Text("e.g. sangrechy", color = ThemeTextMuted) },
                        trailingIcon = {
                            if (gitHubInput.isNotEmpty()) {
                                IconButton(onClick = { onGitHubChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = ThemeTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ThemeTextPrimary,
                            unfocusedTextColor = ThemeTextPrimary,
                            focusedBorderColor = ThemeTextPrimary,
                            unfocusedBorderColor = ThemeInnerBoxBorder,
                            focusedContainerColor = ThemeTextFieldBg,
                            unfocusedContainerColor = ThemeTextFieldBg,
                            cursorColor = ThemeTextPrimary
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = onTokenChanged,
                        label = { Text("token (optional)", color = ThemeTextSecondary) },
                        placeholder = { Text("ghp_... for private contributions & fast API sync", color = ThemeTextMuted) },
                        trailingIcon = {
                            if (tokenInput.isNotEmpty()) {
                                IconButton(onClick = { onTokenChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = ThemeTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ThemeTextPrimary,
                            unfocusedTextColor = ThemeTextPrimary,
                            focusedBorderColor = ThemeTextPrimary,
                            unfocusedBorderColor = ThemeInnerBoxBorder,
                            focusedContainerColor = ThemeTextFieldBg,
                            unfocusedContainerColor = ThemeTextFieldBg,
                            cursorColor = ThemeTextPrimary
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        )
                    )

                    // Token Status Indicator
                    val hasToken = tokenInput.isNotBlank()
                    val tokenAuthenticated = hasToken && dashboardData.gitHub.isAuthenticated && dashboardData.gitHub.status == AccountStatus.CONNECTED
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (tokenAuthenticated) ThemeAccentGreen else if (hasToken) ThemeTextSecondary else ThemeTextMuted)
                        )
                        Text(
                            text = when {
                                tokenAuthenticated -> "Token: Connected"
                                hasToken -> "Token: Unverified (Click verify)"
                                else -> "Token: None"
                            },
                            color = ThemeTextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = onVerifyGitHub,
                        enabled = !isVerifyingGh && !isSyncing,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeCardBgElevated,
                            contentColor = ThemeTextPrimary
                        ),
                        border = BorderStroke(1.dp, ThemeCardBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isVerifyingGh) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ThemeTextPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verifying...", fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Link & Verify GitHub", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // 3. Problems Repository & Token (LeetCode / Git The Leet)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ThemeInnerBoxBg)
                    .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Problems Repository",
                            color = ThemeTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ThemePillBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Git The Leet",
                                color = ThemeTextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        text = "Uses your common GitHub username (@${gitHubInput.ifBlank { "not_set" }}) with a dedicated repo & token for Problems",
                        color = ThemeTextSecondary,
                        fontSize = 11.sp
                    )
                    OutlinedTextField(
                        value = backupRepoInput,
                        onValueChange = onBackupRepoChanged,
                        label = { Text("Problems Repo Name", color = ThemeTextSecondary) },
                        placeholder = { Text("e.g. project_git_the_leet or username/repo", color = ThemeTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ThemeTextPrimary,
                            unfocusedTextColor = ThemeTextPrimary,
                            focusedBorderColor = ThemeTextPrimary,
                            unfocusedBorderColor = ThemeInnerBoxBorder,
                            focusedContainerColor = ThemeTextFieldBg,
                            unfocusedContainerColor = ThemeTextFieldBg,
                            cursorColor = ThemeTextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = problemsTokenInput,
                        onValueChange = onProblemsTokenChanged,
                        label = { Text("Problems Token (PAT)", color = ThemeTextSecondary) },
                        placeholder = { Text("ghp_... (optional, falls back to GitHub token)", color = ThemeTextMuted) },
                        trailingIcon = {
                            if (problemsTokenInput.isNotEmpty()) {
                                IconButton(onClick = { onProblemsTokenChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = ThemeTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ThemeTextPrimary,
                            unfocusedTextColor = ThemeTextPrimary,
                            focusedBorderColor = ThemeTextPrimary,
                            unfocusedBorderColor = ThemeInnerBoxBorder,
                            focusedContainerColor = ThemeTextFieldBg,
                            unfocusedContainerColor = ThemeTextFieldBg,
                            cursorColor = ThemeTextPrimary
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        )
                    )
                    Button(
                        onClick = { onSaveBackupRepo(backupRepoInput) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeCardBgElevated,
                            contentColor = ThemeTextPrimary
                        ),
                        border = BorderStroke(1.dp, ThemeCardBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Problems Repo & Token", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 4. Notes Repository & Token (Hardcoded res/ root)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ThemeInnerBoxBg)
                    .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Notes Repository",
                            color = ThemeTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ThemeAccentBlue.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "res/ Vault",
                                color = ThemeAccentBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        text = "Dedicated GitHub repo for your Notes tab (reads & edits folders/files inside res/)",
                        color = ThemeTextSecondary,
                        fontSize = 11.sp
                    )
                    OutlinedTextField(
                        value = notesRepoInput,
                        onValueChange = onNotesRepoChanged,
                        label = { Text("Notes Repo Name", color = ThemeTextSecondary) },
                        placeholder = { Text("e.g. notes or username/notes", color = ThemeTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ThemeTextPrimary,
                            unfocusedTextColor = ThemeTextPrimary,
                            focusedBorderColor = ThemeTextPrimary,
                            unfocusedBorderColor = ThemeInnerBoxBorder,
                            focusedContainerColor = ThemeTextFieldBg,
                            unfocusedContainerColor = ThemeTextFieldBg,
                            cursorColor = ThemeTextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = notesTokenInput,
                        onValueChange = onNotesTokenChanged,
                        label = { Text("Notes Token (PAT)", color = ThemeTextSecondary) },
                        placeholder = { Text("ghp_... (for private Notes repo & push edits)", color = ThemeTextMuted) },
                        trailingIcon = {
                            if (notesTokenInput.isNotEmpty()) {
                                IconButton(onClick = { onNotesTokenChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = ThemeTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ThemeTextPrimary,
                            unfocusedTextColor = ThemeTextPrimary,
                            focusedBorderColor = ThemeTextPrimary,
                            unfocusedBorderColor = ThemeInnerBoxBorder,
                            focusedContainerColor = ThemeTextFieldBg,
                            unfocusedContainerColor = ThemeTextFieldBg,
                            cursorColor = ThemeTextPrimary
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSaveNotesConfig,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ThemeCardBgElevated,
                                contentColor = ThemeTextPrimary
                            ),
                            border = BorderStroke(1.dp, ThemeCardBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Save Notes", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                onSaveNotesConfig()
                                onSyncNotes()
                            },
                            enabled = !isSyncingNotes,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ThemeAccentBlue.copy(alpha = 0.2f),
                                contentColor = ThemeAccentBlue
                            ),
                            border = BorderStroke(1.dp, ThemeAccentBlue.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isSyncingNotes) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = ThemeAccentBlue)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Syncing...", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            } else {
                                Text("Save & Sync", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Sync All Action (Full width)
            Button(
                onClick = onSyncAll,
                enabled = !isSyncing,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeTextPrimary,
                    contentColor = ThemeBgDark
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ThemeBgDark)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Syncing...", fontWeight = FontWeight.Bold)
                } else {
                    Text("Sync All & Update Widget", fontWeight = FontWeight.Bold)
                }
            }


            HorizontalDivider(color = ThemeCardBorder)

            // Check for Update Button
            Button(
                onClick = onCheckForUpdate,
                enabled = !isCheckingUpdate,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeCardBgElevated,
                    contentColor = ThemeTextPrimary
                ),
                border = BorderStroke(1.dp, ThemeCardBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isCheckingUpdate) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ThemeTextPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Checking GitHub Releases...", fontWeight = FontWeight.SemiBold)
                } else {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp), tint = ThemeTextSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Check for Update (GitHub Releases)", fontWeight = FontWeight.SemiBold)
                }
            }

            HorizontalDivider(color = ThemeCardBorder)

            // Logout All Button
            Button(
                onClick = onLogoutAll,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeCardBgElevated,
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, ThemeCardBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout All Accounts", fontWeight = FontWeight.SemiBold)
            }
        }
    }
        }
    }
}
