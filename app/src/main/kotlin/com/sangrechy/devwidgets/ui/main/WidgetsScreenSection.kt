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
// 2. WIDGETS SCREEN (Auto-refresh 15 options & Multiple Widgets Gallery)
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WidgetsScreenContent(
    modifier: Modifier = Modifier,
    dashboardData: WidgetDashboardData,
    selectedInterval: String,
    heatmapOrientation: String,
    widgetWallpaperType: String,
    widgetSpecificWallpapers: Map<String, String> = emptyMap(),
    onIntervalSelected: (String) -> Unit,
    onOrientationSelected: (String) -> Unit,
    onWidgetWallpaperTypeSelected: (String) -> Unit,
    onSetWidgetSpecificWallpaper: (widgetKey: String, type: String) -> Unit = { _, _ -> },
    getWidgetSpecificWallpaper: (widgetKey: String) -> String = { "DEFAULT" },
    onSetWidgetElementOffset: (widgetKey: String, dx: Float, dy: Float, ratioX: Float?, ratioY: Float?) -> Unit = { _, _, _, _, _ -> },
    getWidgetElementOffset: (widgetKey: String) -> Pair<Float, Float> = { 0f to 0f },
    onSetWidgetOuterDivSize: (widgetKey: String, size: String) -> Unit = { _, _ -> },
    getWidgetOuterDivSize: (widgetKey: String) -> String = { "x*2" },
    onSetWidgetInsideDivColor: (widgetKey: String, color: String) -> Unit = { _, _ -> },
    getWidgetInsideDivColor: (widgetKey: String) -> String = { "AUTO" },
    onSetWidgetShowHeading: (widgetKey: String, show: Boolean) -> Unit = { _, _ -> },
    getWidgetShowHeading: (widgetKey: String) -> Boolean = { true },
    onSetWidgetOrderReversed: (widgetKey: String, reversed: Boolean) -> Unit = { _, _ -> },
    getWidgetOrderReversed: (widgetKey: String) -> Boolean = { false },
    onPinWidget: (Class<out AppWidgetProvider>) -> Unit
) {
    val sharedLcCircle by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, dashboardData.leetCode) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderLeetCodeCircle(dashboardData.leetCode, sizePx = 360).asImageBitmap()
        }
    }
    val sharedGhCircle by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, dashboardData.gitHub) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderGitHubTypeMap(dashboardData.gitHub, sizePx = 360).asImageBitmap()
        }
    }
    val sharedLcHeatmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, dashboardData.leetCode.submissionCalendar, heatmapOrientation) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderHeatmap(
                dashboardData.leetCode.submissionCalendar,
                isLeetCode = true,
                widthPx = 680,
                heightPx = 340,
                weeksCount = 52,
                orientation = heatmapOrientation
            ).asImageBitmap()
        }
    }
    val sharedGhHeatmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, dashboardData.gitHub.contributionDays, heatmapOrientation) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderHeatmap(
                dashboardData.gitHub.contributionDays,
                isLeetCode = false,
                widthPx = 680,
                heightPx = 340,
                weeksCount = 52,
                orientation = heatmapOrientation
            ).asImageBitmap()
        }
    }
    val sharedLcHeatmapCompact by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, dashboardData.leetCode.submissionCalendar, heatmapOrientation) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderHeatmap(
                dashboardData.leetCode.submissionCalendar,
                isLeetCode = true,
                widthPx = 450,
                heightPx = 420,
                weeksCount = 52,
                orientation = heatmapOrientation
            ).asImageBitmap()
        }
    }
    val sharedGhHeatmapCompact by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, dashboardData.gitHub.contributionDays, heatmapOrientation) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderHeatmap(
                dashboardData.gitHub.contributionDays,
                isLeetCode = false,
                widthPx = 450,
                heightPx = 420,
                weeksCount = 52,
                orientation = heatmapOrientation
            ).asImageBitmap()
        }
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "settings_header") {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Heatmap Orientation Selector Box (Horizontal vs Vertical 90°)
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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Heatmap Orientation",
                            color = ThemeTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Horizontal calendar grid or vertical 90° LeetCode style",
                            color = ThemeTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemeAccentBlue.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (heatmapOrientation == "vertical") "Vertical (90°)" else "Horizontal",
                            color = ThemeAccentBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Toggle Selector Pills: [ Horizontal ] | [ Vertical (90°) ]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isHoriz = (heatmapOrientation == "horizontal")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isHoriz) ThemeAccentBlue else ThemeInnerBoxBg)
                            .border(
                                1.dp,
                                if (isHoriz) ThemeAccentBlue else ThemeInnerBoxBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onOrientationSelected("horizontal") }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⊞ Horizontal",
                            color = if (isHoriz) Color.Black else ThemeTextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (isHoriz) FontWeight.Bold else FontWeight.Medium
                        )
                    }

                    val isVert = (heatmapOrientation == "vertical")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isVert) ThemeAccentBlue else ThemeInnerBoxBg)
                            .border(
                                1.dp,
                                if (isVert) ThemeAccentBlue else ThemeInnerBoxBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onOrientationSelected("vertical") }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⊟ Vertical (90°)",
                            color = if (isVert) Color.Black else ThemeTextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (isVert) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = "Controls launcher widgets and gallery previews instantly.",
                    color = ThemeTextMuted,
                    fontSize = 11.sp
                )
            }
        }

        // 1.5 Widget Background & Wallpaper Chassis Selector Box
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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Widget Chassis Background",
                            color = ThemeTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Solid obsidian, frosted translucent, transparent, or wallpaper",
                            color = ThemeTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemeAccentGreen.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = when (widgetWallpaperType) {
                                "TRANSLUCENT" -> "Translucent Frost"
                                "TRANSPARENT" -> "Transparent Glass"
                                "MATCH_APP" -> "App Wallpaper"
                                "CUSTOM" -> "Custom Photo"
                                else -> "Obsidian Matte"
                            },
                            color = ThemeAccentGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Row of Pills: [ Obsidian ] | [ Frost ] | [ Clear ] | [ Wallpaper ]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val styles = listOf(
                        "DEFAULT" to "Obsidian",
                        "TRANSLUCENT" to "Frost",
                        "TRANSPARENT" to "Clear",
                        "MATCH_APP" to "Wallpaper"
                    )
                    styles.forEach { (typeKey, label) ->
                        val isSelected = (widgetWallpaperType == typeKey)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ThemeTextPrimary else ThemeInnerBoxBg)
                                .border(
                                    1.dp,
                                    if (isSelected) ThemeTextPrimary else ThemeInnerBoxBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onWidgetWallpaperTypeSelected(typeKey) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) ThemeBgDark else ThemeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // 2. Auto-Refresh Frequency Box (Segmented Toggle: 1m | 5m | 1h | 4h)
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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-Refresh Frequency",
                            color = ThemeTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Cadence for background widget and foreground sync",
                            color = ThemeTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemePillBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = selectedInterval,
                            color = ThemeTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                // 4-Option Segmented Toggle Switch: 1m | 5m | 1h | 4h
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ThemeInnerBoxBg)
                        .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("1m", "5m", "1h", "4h").forEach { interval ->
                        val isSelected = (selectedInterval == interval)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ThemeTextPrimary else Color.Transparent)
                                .clickable { onIntervalSelected(interval) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = interval,
                                color = if (isSelected) ThemeBgDark else ThemeTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Text(
                    text = "Controls app foreground loop and background launcher widget auto-refresh.",
                    color = ThemeTextMuted,
                    fontSize = 10.5.sp
                )
            }
        }

        // 3. Widget Gallery Header
        Text(
            text = "Official Widget Styles (8 Styles • Click to Pin)",
            color = ThemeTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
            }
        }

        // 1. LeetCode Heatmap (4x2)
        item(key = "card_lc_heatmap") {
        var lcHmShowHeading by remember { mutableStateOf(getWidgetShowHeading("leetcode_heatmap")) }
        WidgetGalleryCard(
            title = "LeetCode Heatmap (4x2)",
            subtitle = "Full-width dedicated LeetCode submission activity calendar",
            tag = "Fixed 4x2",
            widgetKey = "leetcode_heatmap",
            currentWidgetWallpaper = getWidgetSpecificWallpaper("leetcode_heatmap"),
            onSelectWidgetWallpaper = { onSetWidgetSpecificWallpaper("leetcode_heatmap", it) },
            showHeading = lcHmShowHeading,
            onToggleShowHeading = {
                lcHmShowHeading = it
                onSetWidgetShowHeading("leetcode_heatmap", it)
            },
            onReset = {
                lcHmShowHeading = true
                onSetWidgetShowHeading("leetcode_heatmap", true)
                onSetWidgetSpecificWallpaper("leetcode_heatmap", "DEFAULT")
            },
            onClick = { onPinWidget(LeetCodeHeatmapWidgetProvider::class.java) },
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (lcHmShowHeading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_leetcode_logo),
                                    contentDescription = "LeetCode",
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("LeetCode", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (dashboardData.leetCode.username.isNotBlank()) "@${dashboardData.leetCode.username}" else "@dev",
                                    color = Color(0xFFAAAAAA),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("Sync: Just now", color = Color(0xFFCBD5E1), fontSize = 9.sp)
                        }
                    }
                    sharedLcHeatmap?.let { bmp ->
                        Image(
                            bitmap = bmp,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        )
                    } ?: Spacer(modifier = Modifier.fillMaxWidth().height(110.dp))
                }
            }
        )
        }

        // 2. GitHub Heatmap (4x2)
        item(key = "card_gh_heatmap") {
        var ghHmShowHeading by remember { mutableStateOf(getWidgetShowHeading("github_heatmap")) }
        WidgetGalleryCard(
            title = "GitHub Heatmap (4x2)",
            subtitle = "Full-width dedicated GitHub emerald contribution activity calendar",
            tag = "Fixed 4x2",
            widgetKey = "github_heatmap",
            currentWidgetWallpaper = getWidgetSpecificWallpaper("github_heatmap"),
            onSelectWidgetWallpaper = { onSetWidgetSpecificWallpaper("github_heatmap", it) },
            showHeading = ghHmShowHeading,
            onToggleShowHeading = {
                ghHmShowHeading = it
                onSetWidgetShowHeading("github_heatmap", it)
            },
            onReset = {
                ghHmShowHeading = true
                onSetWidgetShowHeading("github_heatmap", true)
                onSetWidgetSpecificWallpaper("github_heatmap", "DEFAULT")
            },
            onClick = { onPinWidget(GitHubHeatmapWidgetProvider::class.java) },
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (ghHmShowHeading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_github_logo),
                                    contentDescription = "GitHub",
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("GitHub", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (dashboardData.gitHub.username.isNotBlank()) "@${dashboardData.gitHub.username}" else "@dev",
                                    color = Color(0xFFAAAAAA),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("Sync: Just now", color = Color(0xFFCBD5E1), fontSize = 9.sp)
                        }
                    }
                    sharedGhHeatmap?.let { bmp ->
                        Image(
                            bitmap = bmp,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        )
                    } ?: Spacer(modifier = Modifier.fillMaxWidth().height(110.dp))
                }
            }
        )
        }

        // 3. LeetCode Solved Circle (x*2 / x*3 with Free Edge-to-Edge Drag)
        item(key = "card_lc_circle") {
        var lcShowHeading by remember { mutableStateOf(getWidgetShowHeading("leetcode_circle")) }
        var lcWidgetWallpaper by remember { mutableStateOf(getWidgetSpecificWallpaper("leetcode_circle")) }
        var lcOuterSize by remember { mutableStateOf(getWidgetOuterDivSize("leetcode_circle")) }
        val lcInitialOffset = remember { getWidgetElementOffset("leetcode_circle") }
        var lcMaxDx by remember { mutableStateOf(120f) }
        var lcMaxDy by remember { mutableStateOf(28f) }
        var lcOffsetX by remember { mutableStateOf(lcInitialOffset.first) }
        var lcOffsetY by remember { mutableStateOf(lcInitialOffset.second) }

        WidgetGalleryCard(
            title = "LeetCode Solved Circle",
            subtitle = "Height-locked ($lcOuterSize) — horizontal width expands without changing height",
            tag = lcOuterSize,
            widgetKey = "leetcode_circle",
            currentWidgetWallpaper = lcWidgetWallpaper,
            onSelectWidgetWallpaper = {
                lcWidgetWallpaper = it
                onSetWidgetSpecificWallpaper("leetcode_circle", it)
            },
            outerSize = lcOuterSize,
            onSelectOuterSize = {
                lcOuterSize = it
                onSetWidgetOuterDivSize("leetcode_circle", it)
            },
            showHeading = lcShowHeading,
            onToggleShowHeading = {
                lcShowHeading = it
                onSetWidgetShowHeading("leetcode_circle", it)
            },
            hasOffsetControls = true,
            offsetX = lcOffsetX,
            offsetY = lcOffsetY,
            onNudge = { dx, dy ->
                val nx = (lcOffsetX + dx).coerceIn(-lcMaxDx, lcMaxDx)
                val ny = (lcOffsetY + dy).coerceIn(-lcMaxDy, lcMaxDy)
                lcOffsetX = nx
                lcOffsetY = ny
                val rx = if (lcMaxDx > 0f) (nx / lcMaxDx).coerceIn(-1f, 1f) else 0f
                val ry = if (lcMaxDy > 0f) (ny / lcMaxDy).coerceIn(-1f, 1f) else 0f
                onSetWidgetElementOffset("leetcode_circle", nx, ny, rx, ry)
            },
            onResetOffset = {
                lcOffsetX = 0f
                lcOffsetY = 0f
                onSetWidgetElementOffset("leetcode_circle", 0f, 0f, 0f, 0f)
            },
            onReset = {
                lcShowHeading = true
                onSetWidgetShowHeading("leetcode_circle", true)
                lcOuterSize = "x*2"
                onSetWidgetOuterDivSize("leetcode_circle", "x*2")
                lcWidgetWallpaper = "DEFAULT"
                onSetWidgetSpecificWallpaper("leetcode_circle", "DEFAULT")
                lcOffsetX = 0f
                lcOffsetY = 0f
                onSetWidgetElementOffset("leetcode_circle", 0f, 0f, 0f, 0f)
            },
            onClick = {
                val targetProvider = if (lcOuterSize == "x*3") {
                    LeetCodeCircleTallWidgetProvider::class.java
                } else {
                    LeetCodeCircleWidgetProvider::class.java
                }
                onPinWidget(targetProvider)
            },
            content = {
                val context = LocalContext.current
                val density = LocalDensity.current
                val lcPodColor by produceState("WHITE", lcWidgetWallpaper) {
                    value = withContext(Dispatchers.IO) {
                        WallpaperManager.resolvePodColorForWallpaper(context, lcWidgetWallpaper, "leetcode_circle")
                    }
                }
                val isLcPodBlack = (lcPodColor == "BLACK")

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (lcShowHeading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_leetcode_logo),
                                contentDescription = "LeetCode",
                                modifier = Modifier.size(14.dp)
                            )
                            Text("LeetCode", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (dashboardData.leetCode.username.isNotBlank()) "@${dashboardData.leetCode.username}" else "@dev",
                                color = Color(0xFFAAAAAA),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (lcOuterSize == "x*3") 172.dp else 115.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val currentMaxDx = ((maxWidth - 86.dp) / 2).coerceAtLeast(0.dp).value
                        val currentMaxDy = ((maxHeight - 86.dp) / 2).coerceAtLeast(0.dp).value
                        LaunchedEffect(currentMaxDx, currentMaxDy) {
                            lcMaxDx = currentMaxDx
                            lcMaxDy = currentMaxDy
                        }

                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (lcOffsetX.coerceIn(-currentMaxDx, currentMaxDx) * density.density).roundToInt(),
                                        (lcOffsetY.coerceIn(-currentMaxDy, currentMaxDy) * density.density).roundToInt()
                                    )
                                }
                                .size(86.dp)
                                .pointerInput(currentMaxDx, currentMaxDy) {
                                    detectDragGestures(
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            lcOffsetX = (lcOffsetX + dragAmount.x / density.density).coerceIn(-currentMaxDx, currentMaxDx)
                                            lcOffsetY = (lcOffsetY + dragAmount.y / density.density).coerceIn(-currentMaxDy, currentMaxDy)
                                        },
                                        onDragEnd = {
                                            val rx = if (currentMaxDx > 0f) (lcOffsetX / currentMaxDx).coerceIn(-1f, 1f) else 0f
                                            val ry = if (currentMaxDy > 0f) (lcOffsetY / currentMaxDy).coerceIn(-1f, 1f) else 0f
                                            onSetWidgetElementOffset("leetcode_circle", lcOffsetX, lcOffsetY, rx, ry)
                                        }
                                    )
                                }
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isLcPodBlack) Color(0xD90B0B0D) else Color(0x26FFFFFF))
                                .border(1.dp, if (isLcPodBlack) Color(0x33FFFFFF) else Color(0x38FFFFFF), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            sharedLcCircle?.let { bmp ->
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "LeetCode Gauge",
                                    modifier = Modifier.size(76.dp)
                                )
                            }
                        }
                    }
                }
            }
        )
        }

        // 4. GitHub Contribution Circle (x*2 / x*3 with Free Edge-to-Edge Drag)
        item(key = "card_gh_circle") {
        var ghShowHeading by remember { mutableStateOf(getWidgetShowHeading("github_circle")) }
        var ghWidgetWallpaper by remember { mutableStateOf(getWidgetSpecificWallpaper("github_circle")) }
        var ghOuterSize by remember { mutableStateOf(getWidgetOuterDivSize("github_circle")) }
        val ghInitialOffset = remember { getWidgetElementOffset("github_circle") }
        var ghMaxDx by remember { mutableStateOf(120f) }
        var ghMaxDy by remember { mutableStateOf(28f) }
        var ghOffsetX by remember { mutableStateOf(ghInitialOffset.first) }
        var ghOffsetY by remember { mutableStateOf(ghInitialOffset.second) }

        WidgetGalleryCard(
            title = "GitHub Contribution Circle",
            subtitle = "Height-locked ($ghOuterSize) — horizontal width expands without changing height",
            tag = ghOuterSize,
            widgetKey = "github_circle",
            currentWidgetWallpaper = ghWidgetWallpaper,
            onSelectWidgetWallpaper = {
                ghWidgetWallpaper = it
                onSetWidgetSpecificWallpaper("github_circle", it)
            },
            outerSize = ghOuterSize,
            onSelectOuterSize = {
                ghOuterSize = it
                onSetWidgetOuterDivSize("github_circle", it)
            },
            showHeading = ghShowHeading,
            onToggleShowHeading = {
                ghShowHeading = it
                onSetWidgetShowHeading("github_circle", it)
            },
            hasOffsetControls = true,
            offsetX = ghOffsetX,
            offsetY = ghOffsetY,
            onNudge = { dx, dy ->
                val nx = (ghOffsetX + dx).coerceIn(-ghMaxDx, ghMaxDx)
                val ny = (ghOffsetY + dy).coerceIn(-ghMaxDy, ghMaxDy)
                ghOffsetX = nx
                ghOffsetY = ny
                val rx = if (ghMaxDx > 0f) (nx / ghMaxDx).coerceIn(-1f, 1f) else 0f
                val ry = if (ghMaxDy > 0f) (ny / ghMaxDy).coerceIn(-1f, 1f) else 0f
                onSetWidgetElementOffset("github_circle", nx, ny, rx, ry)
            },
            onResetOffset = {
                ghOffsetX = 0f
                ghOffsetY = 0f
                onSetWidgetElementOffset("github_circle", 0f, 0f, 0f, 0f)
            },
            onReset = {
                ghShowHeading = true
                onSetWidgetShowHeading("github_circle", true)
                ghOuterSize = "x*2"
                onSetWidgetOuterDivSize("github_circle", "x*2")
                ghWidgetWallpaper = "DEFAULT"
                onSetWidgetSpecificWallpaper("github_circle", "DEFAULT")
                ghOffsetX = 0f
                ghOffsetY = 0f
                onSetWidgetElementOffset("github_circle", 0f, 0f, 0f, 0f)
            },
            onClick = {
                val targetProvider = if (ghOuterSize == "x*3") {
                    GitHubCircleTallWidgetProvider::class.java
                } else {
                    GitHubCircleWidgetProvider::class.java
                }
                onPinWidget(targetProvider)
            },
            content = {
                val context = LocalContext.current
                val density = LocalDensity.current
                val ghPodColor by produceState("WHITE", ghWidgetWallpaper) {
                    value = withContext(Dispatchers.IO) {
                        WallpaperManager.resolvePodColorForWallpaper(context, ghWidgetWallpaper, "github_circle")
                    }
                }
                val isGhPodBlack = (ghPodColor == "BLACK")

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (ghShowHeading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_github_logo),
                                contentDescription = "GitHub",
                                modifier = Modifier.size(14.dp)
                            )
                            Text("GitHub", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (dashboardData.gitHub.username.isNotBlank()) "@${dashboardData.gitHub.username}" else "@dev",
                                color = Color(0xFFAAAAAA),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (ghOuterSize == "x*3") 172.dp else 115.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val currentMaxDx = ((maxWidth - 86.dp) / 2).coerceAtLeast(0.dp).value
                        val currentMaxDy = ((maxHeight - 86.dp) / 2).coerceAtLeast(0.dp).value
                        LaunchedEffect(currentMaxDx, currentMaxDy) {
                            ghMaxDx = currentMaxDx
                            ghMaxDy = currentMaxDy
                        }

                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (ghOffsetX.coerceIn(-currentMaxDx, currentMaxDx) * density.density).roundToInt(),
                                        (ghOffsetY.coerceIn(-currentMaxDy, currentMaxDy) * density.density).roundToInt()
                                    )
                                }
                                .size(86.dp)
                                .pointerInput(currentMaxDx, currentMaxDy) {
                                    detectDragGestures(
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            ghOffsetX = (ghOffsetX + dragAmount.x / density.density).coerceIn(-currentMaxDx, currentMaxDx)
                                            ghOffsetY = (ghOffsetY + dragAmount.y / density.density).coerceIn(-currentMaxDy, currentMaxDy)
                                        },
                                        onDragEnd = {
                                            val rx = if (currentMaxDx > 0f) (ghOffsetX / currentMaxDx).coerceIn(-1f, 1f) else 0f
                                            val ry = if (currentMaxDy > 0f) (ghOffsetY / currentMaxDy).coerceIn(-1f, 1f) else 0f
                                            onSetWidgetElementOffset("github_circle", ghOffsetX, ghOffsetY, rx, ry)
                                        }
                                    )
                                }
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isGhPodBlack) Color(0xD90B0B0D) else Color(0x26FFFFFF))
                                .border(1.dp, if (isGhPodBlack) Color(0x33FFFFFF) else Color(0x38FFFFFF), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            sharedGhCircle?.let { bmp ->
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "GitHub Contribution Circle",
                                    modifier = Modifier.size(76.dp)
                                )
                            }
                        }
                    }
                }
            }
        )
        }

        // 5. LeetCode Full (Circle + Heatmap) (4x2)
        item(key = "card_lc_full") {
        var lcFullShowHeading by remember { mutableStateOf(getWidgetShowHeading("leetcode")) }
        WidgetGalleryCard(
            title = "LeetCode Full: Circle + Heatmap (4x2)",
            subtitle = "Speedometer circle gauge and 52-week submission calendar side-by-side",
            tag = "Fixed 4x2",
            widgetKey = "leetcode",
            currentWidgetWallpaper = getWidgetSpecificWallpaper("leetcode"),
            onSelectWidgetWallpaper = { onSetWidgetSpecificWallpaper("leetcode", it) },
            showHeading = lcFullShowHeading,
            onToggleShowHeading = {
                lcFullShowHeading = it
                onSetWidgetShowHeading("leetcode", it)
            },
            onReset = {
                lcFullShowHeading = true
                onSetWidgetShowHeading("leetcode", true)
                onSetWidgetSpecificWallpaper("leetcode", "DEFAULT")
            },
            onClick = { onPinWidget(LeetCodeWidgetProvider::class.java) },
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (lcFullShowHeading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_leetcode_logo),
                                    contentDescription = "LeetCode",
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("LeetCode", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (dashboardData.leetCode.username.isNotBlank()) "@${dashboardData.leetCode.username}" else "@dev",
                                    color = Color(0xFFAAAAAA),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("Sync: Just now", color = Color(0xFFCBD5E1), fontSize = 9.sp)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        sharedLcCircle?.let { bmp ->
                            Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.42f).fillMaxHeight())
                        } ?: Spacer(modifier = Modifier.weight(0.42f).fillMaxHeight())
                        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(ThemeCardBorder))
                        sharedLcHeatmapCompact?.let { bmp ->
                            Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.58f).fillMaxHeight())
                        } ?: Spacer(modifier = Modifier.weight(0.58f).fillMaxHeight())
                    }
                }
            }
        )
        }

        // 6. GitHub Full (Circle + Heatmap) (4x2)
        item(key = "card_gh_full") {
        var ghFullShowHeading by remember { mutableStateOf(getWidgetShowHeading("github")) }
        WidgetGalleryCard(
            title = "GitHub Full: Circle + Heatmap (4x2)",
            subtitle = "Contribution radar polygon and 52-week activity heatmap side-by-side",
            tag = "Fixed 4x2",
            widgetKey = "github",
            currentWidgetWallpaper = getWidgetSpecificWallpaper("github"),
            onSelectWidgetWallpaper = { onSetWidgetSpecificWallpaper("github", it) },
            showHeading = ghFullShowHeading,
            onToggleShowHeading = {
                ghFullShowHeading = it
                onSetWidgetShowHeading("github", it)
            },
            onReset = {
                ghFullShowHeading = true
                onSetWidgetShowHeading("github", true)
                onSetWidgetSpecificWallpaper("github", "DEFAULT")
            },
            onClick = { onPinWidget(GitHubWidgetProvider::class.java) },
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (ghFullShowHeading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_github_logo),
                                    contentDescription = "GitHub",
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("GitHub", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (dashboardData.gitHub.username.isNotBlank()) "@${dashboardData.gitHub.username}" else "@dev",
                                    color = Color(0xFFAAAAAA),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("Sync: Just now", color = Color(0xFFCBD5E1), fontSize = 9.sp)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        sharedGhCircle?.let { bmp ->
                            Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.42f).fillMaxHeight())
                        } ?: Spacer(modifier = Modifier.weight(0.42f).fillMaxHeight())
                        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(ThemeCardBorder))
                        sharedGhHeatmapCompact?.let { bmp ->
                            Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.58f).fillMaxHeight())
                        } ?: Spacer(modifier = Modifier.weight(0.58f).fillMaxHeight())
                    }
                }
            }
        )
        }

        // 7. Combined All: Master Dev Life (4x4)
        item(key = "card_combined_all") {
        var devActShowHeading by remember { mutableStateOf(getWidgetShowHeading("dev_activity")) }
        var devActIsReversed by remember { mutableStateOf(getWidgetOrderReversed("dev_activity")) }
        var devActWallpaper by remember { mutableStateOf(getWidgetSpecificWallpaper("dev_activity")) }
        WidgetGalleryCard(
            title = "Combined All: Master Dev Life (4x4)",
            subtitle = "Master dashboard with LeetCode & GitHub gauges and dual uniform heatmaps",
            tag = "Fixed 4x4",
            widgetKey = "dev_activity",
            currentWidgetWallpaper = devActWallpaper,
            onSelectWidgetWallpaper = {
                devActWallpaper = it
                onSetWidgetSpecificWallpaper("dev_activity", it)
            },
            showHeading = devActShowHeading,
            onToggleShowHeading = {
                devActShowHeading = it
                onSetWidgetShowHeading("dev_activity", it)
            },
            orderOption = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Order:",
                        color = ThemeTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(false to "LC on Top", true to "GH on Top").forEach { (reversed, label) ->
                            val isSelected = (devActIsReversed == reversed)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ThemeTextPrimary else ThemeCardBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) ThemeTextPrimary else ThemeCardBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        devActIsReversed = reversed
                                        onSetWidgetOrderReversed("dev_activity", reversed)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) ThemeBgDark else ThemeTextSecondary,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            },
            onReset = {
                devActShowHeading = true
                onSetWidgetShowHeading("dev_activity", true)
                devActWallpaper = "DEFAULT"
                onSetWidgetSpecificWallpaper("dev_activity", "DEFAULT")
                devActIsReversed = false
                onSetWidgetOrderReversed("dev_activity", false)
            },
            onClick = { onPinWidget(DevActivityWidgetProvider::class.java) },
            content = {
                WidgetVisualPreview(
                    data = dashboardData,
                    orientation = heatmapOrientation,
                    showHeading = devActShowHeading,
                    isReversed = devActIsReversed
                )
            }
        )
        }

        // 8. Dual Combined Heatmaps (4x4)
        item(key = "card_combined_hm") {
        var combHmShowHeading by remember { mutableStateOf(getWidgetShowHeading("combined_heatmap")) }
        var combHmWallpaper by remember { mutableStateOf(getWidgetSpecificWallpaper("combined_heatmap")) }
        WidgetGalleryCard(
            title = "Combined Heatmaps (4x4)",
            subtitle = "Dual synchronized LeetCode and GitHub 52-week activity calendars",
            tag = "Fixed 4x4",
            widgetKey = "combined_heatmap",
            currentWidgetWallpaper = combHmWallpaper,
            onSelectWidgetWallpaper = {
                combHmWallpaper = it
                onSetWidgetSpecificWallpaper("combined_heatmap", it)
            },
            showHeading = combHmShowHeading,
            onToggleShowHeading = {
                combHmShowHeading = it
                onSetWidgetShowHeading("combined_heatmap", it)
            },
            onReset = {
                combHmShowHeading = true
                onSetWidgetShowHeading("combined_heatmap", true)
                combHmWallpaper = "DEFAULT"
                onSetWidgetSpecificWallpaper("combined_heatmap", "DEFAULT")
            },
            onClick = { onPinWidget(CombinedHeatmapWidgetProvider::class.java) },
            content = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (combHmShowHeading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Heatmap Activity", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Sync: Just now", color = Color(0xFFCBD5E1), fontSize = 9.sp)
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ThemeInnerBoxBg)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (dashboardData.leetCode.username.isNotBlank()) "LeetCode (@${dashboardData.leetCode.username})" else "LeetCode",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        sharedLcHeatmap?.let { bmp ->
                            Image(bitmap = bmp, contentDescription = null, modifier = Modifier.fillMaxWidth().height(80.dp))
                        } ?: Spacer(modifier = Modifier.fillMaxWidth().height(80.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ThemeCardBorder))
                        Text(
                            text = if (dashboardData.gitHub.username.isNotBlank()) "GitHub (@${dashboardData.gitHub.username})" else "GitHub",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        sharedGhHeatmap?.let { bmp ->
                            Image(bitmap = bmp, contentDescription = null, modifier = Modifier.fillMaxWidth().height(80.dp))
                        } ?: Spacer(modifier = Modifier.fillMaxWidth().height(80.dp))
                    }
                }
            }
        )
        }
    }
}

@Composable
private fun WidgetGalleryCard(
    title: String,
    subtitle: String,
    tag: String,
    widgetKey: String? = null,
    currentWidgetWallpaper: String = "DEFAULT",
    onSelectWidgetWallpaper: (String) -> Unit = {},
    showHeading: Boolean = true,
    onToggleShowHeading: ((Boolean) -> Unit)? = null,
    outerSize: String? = null,
    onSelectOuterSize: ((String) -> Unit)? = null,
    hasOffsetControls: Boolean = false,
    offsetX: Float = 0f,
    offsetY: Float = 0f,
    onNudge: ((dx: Float, dy: Float) -> Unit)? = null,
    onResetOffset: (() -> Unit)? = null,
    orderOption: (@Composable () -> Unit)? = null,
    onReset: (() -> Unit)? = null,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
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
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // 1. Header: Name (Size if fixed widget) + Subtitle + Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = ThemeTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = ThemeTextSecondary,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ThemePillBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = tag,
                        color = ThemeTextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 2. Options Block (Wallpaper, Heading, Size if customizable, Position arrows + Reset)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ThemeInnerBoxBg)
                    .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Wallpaper Row
                if (widgetKey != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Wallpaper:",
                            color = ThemeTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                "CUSTOM" to "Custom",
                                "MATCH_APP" to "App",
                                "TRANSLUCENT" to "Glassy",
                                "DEFAULT" to "Obsidian",
                                "TRANSPARENT" to "Clear"
                            ).forEach { (styleKey, label) ->
                                val isSelected = currentWidgetWallpaper == styleKey
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) ThemeTextPrimary else ThemeCardBg)
                                        .border(
                                            1.dp,
                                            if (isSelected) ThemeTextPrimary else ThemeCardBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onSelectWidgetWallpaper(styleKey) }
                                        .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) ThemeBgDark else ThemeTextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // Heading Toggle Row (Dedicated Row)
                if (onToggleShowHeading != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Heading:",
                            color = ThemeTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(true to "Show", false to "Hide").forEach { (show, label) ->
                                val isSelected = (showHeading == show)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) ThemeTextPrimary else ThemeCardBg)
                                        .border(
                                            1.dp,
                                            if (isSelected) ThemeTextPrimary else ThemeCardBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onToggleShowHeading(show) }
                                        .padding(horizontal = 12.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) ThemeBgDark else ThemeTextSecondary,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // Size Row (Dedicated Row)
                if (outerSize != null && onSelectOuterSize != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Size:",
                            color = ThemeTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("x*2", "x*3").forEach { size ->
                                val isSelected = (outerSize == size)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) ThemeTextPrimary else ThemeCardBg)
                                        .border(
                                            1.dp,
                                            if (isSelected) ThemeTextPrimary else ThemeCardBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onSelectOuterSize(size) }
                                        .padding(horizontal = 14.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = size,
                                        color = if (isSelected) ThemeBgDark else ThemeTextSecondary,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // Position Controls (4-Way D-Pad Shift for circle pods)
                if (hasOffsetControls) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Position:",
                            color = ThemeTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ThemeCardBg)
                                    .border(1.dp, ThemeCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { onNudge?.invoke(-8f, 0f) }
                                    .padding(horizontal = 6.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("←", color = ThemeTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ThemeCardBg)
                                    .border(1.dp, ThemeCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { onNudge?.invoke(0f, -8f) }
                                    .padding(horizontal = 6.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("↑", color = ThemeTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ThemeCardBg)
                                    .border(1.dp, ThemeCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { onNudge?.invoke(0f, 8f) }
                                    .padding(horizontal = 6.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("↓", color = ThemeTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ThemeCardBg)
                                    .border(1.dp, ThemeCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { onNudge?.invoke(8f, 0f) }
                                    .padding(horizontal = 6.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("→", color = ThemeTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (offsetX != 0f || offsetY != 0f) ThemeAccentRed.copy(alpha = 0.2f) else ThemeCardBg)
                                    .border(1.dp, if (offsetX != 0f || offsetY != 0f) ThemeAccentRed.copy(alpha = 0.4f) else ThemeCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { onResetOffset?.invoke() }
                                    .padding(horizontal = 6.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("↺", color = ThemeTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }

                // Custom Order Row (e.g. Combined All)
                if (orderOption != null) {
                    orderOption()
                }

                // Dedicated Reset Row in Options Block
                if (onReset != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ThemeCardBg)
                                .border(1.dp, ThemeCardBorder, RoundedCornerShape(8.dp))
                                .clickable { onReset() }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("↺", color = ThemeTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Reset", color = ThemeTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. Visual Preview Chassis (Clean Wallpaper Chassis with ONLY Content)
            val context = LocalContext.current
            val previewWallpaperBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
                initialValue = null,
                key1 = currentWidgetWallpaper,
                key2 = widgetKey
            ) {
                value = if (currentWidgetWallpaper in listOf("MATCH_APP", "CUSTOM", "PRESET")) {
                    withContext(Dispatchers.IO) {
                        try {
                            val bmp = WallpaperManager.getWidgetWallpaperBitmap(context, width = 340, height = 180, widgetKey = widgetKey)
                            if (bmp != null && !bmp.isRecycled) bmp.asImageBitmap() else null
                        } catch (_: Exception) {
                            null
                        }
                    }
                } else null
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .then(
                        when (currentWidgetWallpaper) {
                            "TRANSLUCENT" -> Modifier
                                .background(Brush.verticalGradient(listOf(Color(0x33262A36), Color(0x1F1A1C24))))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(14.dp))
                            "TRANSPARENT" -> Modifier
                                .background(Color(0x0DFFFFFF))
                                .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(14.dp))
                            else -> Modifier
                                .background(ThemeInnerBoxBg)
                                .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(14.dp))
                        }
                    )
            ) {
                previewWallpaperBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp,
                        contentDescription = "Widget Wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.55f))
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (hasOffsetControls) 0.dp else 8.dp)
                ) {
                    content()
                }
            }

            // 4. Add Widget to Home Screen Button
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeCardBgElevated,
                    contentColor = ThemeTextPrimary
                ),
                border = BorderStroke(1.dp, ThemeCardBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Widget to Home Screen", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}


private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun WidgetVisualPreview(
    data: WidgetDashboardData,
    orientation: String = "horizontal",
    showHeading: Boolean = true,
    isReversed: Boolean = false,
    lcOffsetX: Float = 0f,
    lcOffsetY: Float = 0f,
    ghOffsetX: Float = 0f,
    ghOffsetY: Float = 0f
) {
    val lcCircle by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, data.leetCode) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderLeetCodeCircle(data.leetCode, sizePx = 360).asImageBitmap()
        }
    }
    val lcHeatmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, data.leetCode.submissionCalendar, orientation) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderHeatmap(
                data.leetCode.submissionCalendar,
                isLeetCode = true,
                widthPx = 450,
                heightPx = 480,
                weeksCount = 52,
                orientation = orientation
            ).asImageBitmap()
        }
    }
    val ghTypeMap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, data.gitHub) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderGitHubTypeMap(data.gitHub, sizePx = 360).asImageBitmap()
        }
    }
    val ghHeatmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, data.gitHub.contributionDays, orientation) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderHeatmap(
                data.gitHub.contributionDays,
                isLeetCode = false,
                widthPx = 450,
                heightPx = 480,
                weeksCount = 52,
                orientation = orientation
            ).asImageBitmap()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ThemeCardBgElevated)
            .border(
                1.5.dp,
                ThemeCardBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header with Dev Life brand
            if (showHeading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_skill_jane),
                        contentDescription = "Dev Life",
                        modifier = Modifier
                            .size(20.dp)
                            .padding(end = 6.dp)
                    )
                    Text(
                        text = "Dev Life",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Composables for each Div
            val renderLeetCodeDiv: @Composable () -> Unit = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(lcOffsetX.roundToInt(), lcOffsetY.roundToInt()) }
                        .background(Color.Transparent)
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_leetcode_logo),
                                contentDescription = "LeetCode",
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "LeetCode",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (data.leetCode.status == AccountStatus.FAILED)
                                    "@${data.leetCode.username.ifBlank { "dev" }} (Offline)"
                                else
                                    "@${data.leetCode.username.ifBlank { "dev" }}",
                                color = Color(0xFFAAAAAA),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Side-by-side: 3/4 Circular Gauge (Left 42%) + Divider + Month-Aware Heatmap (Right 58%)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(125.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            lcCircle?.let { bmp ->
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "LeetCode Count",
                                    modifier = Modifier
                                        .weight(0.42f)
                                        .fillMaxHeight()
                                )
                            } ?: Spacer(modifier = Modifier.weight(0.42f).fillMaxHeight())
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(Color(0x26FFFFFF))
                            )
                            lcHeatmap?.let { bmp ->
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "LeetCode Heatmap",
                                    modifier = Modifier
                                        .weight(0.58f)
                                        .fillMaxHeight()
                                )
                            } ?: Spacer(modifier = Modifier.weight(0.58f).fillMaxHeight())
                        }
                    }
                }
            }

            val renderGitHubDiv: @Composable () -> Unit = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(ghOffsetX.roundToInt(), ghOffsetY.roundToInt()) }
                        .background(Color.Transparent)
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_github_logo),
                                contentDescription = "GitHub",
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "GitHub",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (data.gitHub.status == AccountStatus.FAILED)
                                    "@${data.gitHub.username.ifBlank { "dev" }} (Offline)"
                                else
                                    "@${data.gitHub.username.ifBlank { "dev" }}",
                                color = Color(0xFFAAAAAA),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Side-by-side: Spider Radar Activity (Left 42%) + Divider + Month-Aware Heatmap (Right 58%)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(125.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ghTypeMap?.let { bmp ->
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "GitHub Type Map",
                                    modifier = Modifier
                                        .weight(0.42f)
                                        .fillMaxHeight()
                                )
                            } ?: Spacer(modifier = Modifier.weight(0.42f).fillMaxHeight())
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(Color(0x26FFFFFF))
                            )
                            ghHeatmap?.let { bmp ->
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "GitHub Heatmap",
                                    modifier = Modifier
                                        .weight(0.58f)
                                        .fillMaxHeight()
                                )
                            } ?: Spacer(modifier = Modifier.weight(0.58f).fillMaxHeight())
                        }
                    }
                }
            }

            // Display in configured order (Top div then Bottom div)
            if (!isReversed) {
                renderLeetCodeDiv()
                renderGitHubDiv()
            } else {
                renderGitHubDiv()
                renderLeetCodeDiv()
            }
        }
    }
}

internal fun pinWidgetToHomeScreen(context: Context, providerClass: Class<*>? = null) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val targetClass = providerClass ?: DevActivityWidgetProvider::class.java
        val provider = ComponentName(context, targetClass)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            appWidgetManager.requestPinAppWidget(provider, null, null)
            Toast.makeText(context, "Pinning widget to home screen...", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                context,
                "Add widget manually from your home screen widget menu",
                Toast.LENGTH_LONG
            ).show()
        }
    } else {
        Toast.makeText(
            context,
            "Long-press your home screen and select DevWidgets",
            Toast.LENGTH_LONG
        ).show()
    }
}

