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
// 1. HOME SCREEN (LeetCode & GitHub Deep Insights)
// =========================================================================

@Composable
internal fun HomeScreenContent(
    dashboardData: WidgetDashboardData,
    currentTab: HomeTab,
    feedLimit: FeedLimit,
    onTabSelected: (HomeTab) -> Unit,
    onFeedLimitSelected: (FeedLimit) -> Unit,
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item(key = "home_tab_switcher") {
        // Top Segmented Switcher [ LeetCode | GitHub ]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ThemeTopBarBg)
                .border(
                    1.dp,
                    ThemeTopBarBorder,
                    RoundedCornerShape(16.dp)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // LeetCode Tab Button
            val isLcSelected = currentTab == HomeTab.LEETCODE
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isLcSelected) ThemeCardBgElevated else Color.Transparent)
                    .border(
                        1.dp,
                        if (isLcSelected) ThemeCardBorder else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onTabSelected(HomeTab.LEETCODE) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_leetcode_logo),
                        contentDescription = "LeetCode",
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "LeetCode",
                        color = if (isLcSelected) ThemeAccentAmber else ThemeTextSecondary,
                        fontWeight = if (isLcSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }

            // GitHub Tab Button
            val isGhSelected = currentTab == HomeTab.GITHUB
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isGhSelected) ThemeCardBgElevated else Color.Transparent)
                    .border(
                        1.dp,
                        if (isGhSelected) ThemeCardBorder else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onTabSelected(HomeTab.GITHUB) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_github_logo),
                        contentDescription = "GitHub",
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "GitHub",
                        color = if (isGhSelected) ThemeAccentGreen else ThemeTextSecondary,
                        fontWeight = if (isGhSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }

        }

        // Selected Platform View
        item(key = "home_platform_${currentTab.name}") {
            when (currentTab) {
                HomeTab.LEETCODE -> LeetCodeDetailView(
                    stats = dashboardData.leetCode,
                    feedLimit = feedLimit,
                    onFeedLimitSelected = onFeedLimitSelected,
                    onNavigateToSettings = onNavigateToSettings
                )
                HomeTab.GITHUB -> GitHubDetailView(
                    stats = dashboardData.gitHub,
                    feedLimit = feedLimit,
                    onFeedLimitSelected = onFeedLimitSelected,
                    onNavigateToSettings = onNavigateToSettings
                )
            }
        }
    }
}

@Composable
private fun LeetCodeDetailView(
    stats: LeetCodeStats,
    feedLimit: FeedLimit,
    onFeedLimitSelected: (FeedLimit) -> Unit,
    onNavigateToSettings: () -> Unit = {}
) {
    val lcCircleBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, stats) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderLeetCodeCircle(stats, sizePx = 420).asImageBitmap()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // User Profile & Status Card (Responsive & Collision Free with Dedicated Div Boxes)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Div Box 1: User Handle Container
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ThemeInnerBoxBg)
                        .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(14.dp))
                        .clickable { onNavigateToSettings() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_leetcode_logo),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (stats.username.isNotBlank()) "@${stats.username}" else "@not_linked",
                            color = ThemeTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                AccountStatusBadge(
                    status = stats.status,
                    isVerifying = false,
                    connectedText = "Connected",
                    failedText = "Offline",
                    onClick = onNavigateToSettings
                )
            }
        }

        // Setup Banner when Not Connected
        if (stats.status != AccountStatus.CONNECTED) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ThemeInnerBoxBg)
                    .border(1.dp, ThemeCardBorder, RoundedCornerShape(14.dp))
                    .clickable { onNavigateToSettings() }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Link your LeetCode Account",
                            color = ThemeAccentAmber,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tap here to set your username in Settings & view live solved problems & heatmap.",
                            color = ThemeTextSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemeAccentAmber)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Setup →",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 1. The 3/4 Circular Gauge Card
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
                Text(
                    text = "Solved Problems Gauge",
                    color = ThemeTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val lcBmp = lcCircleBitmap
                    if (lcBmp != null) {
                        Image(
                            bitmap = lcBmp,
                            contentDescription = "LeetCode Progress Gauge",
                            modifier = Modifier.size(150.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.size(150.dp))
                    }

                    val maxTarget = stats.totalSolved.coerceAtLeast(100)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DifficultyPill(label = "Easy", solved = stats.easySolved, max = maxTarget, color = Color(0xFFFFFFFF))
                        DifficultyPill(label = "Medium", solved = stats.mediumSolved, max = maxTarget, color = Color(0xFFCCCCCC))
                        DifficultyPill(label = "Hard", solved = stats.hardSolved, max = maxTarget, color = Color(0xFF888888))
                    }
                }
            }
        }

        // 2. Submission Heatmap (Authentic Continuous Calendar)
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
            ContinuousCalendarHeatmap(
                rawDaysMap = stats.submissionCalendar.toDaysMap(),
                isLeetCode = true
            )
        }

        // 3. Bubble Map / Problem Topic Tags Cloud
        LeetCodeBubbleMapCard(
            topicTags = stats.topicTags,
            isConnected = stats.status == AccountStatus.CONNECTED
        )

        // 4. Recent Submissions Feed
        RecentSubmissionsCard(
            submissions = stats.recentSubmissions,
            feedLimit = feedLimit,
            onFeedLimitSelected = onFeedLimitSelected,
            isConnected = stats.status == AccountStatus.CONNECTED
        )
    }
}

@Composable
private fun DifficultyPill(label: String, solved: Int, max: Int, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ThemeInnerBoxBg)
            .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Text(text = label, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Text(text = "$solved", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(5.dp))
            val fraction = if (max > 0) (solved.toFloat() / max.toFloat()).coerceIn(0f, 1f) else 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color(0x26FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeetCodeBubbleMapCard(
    topicTags: List<ProblemTopicTag>,
    isConnected: Boolean = false
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Fundamental", "Intermediate", "Advanced")

    val filteredTags = remember(topicTags, selectedCategory) {
        if (selectedCategory == "All") topicTags
        else topicTags.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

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
                Text(
                    text = "Skills & Problem Topics Cloud",
                    color = ThemeTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filteredTags.size} Topics",
                    color = ThemeTextSecondary,
                    fontSize = 11.sp
                )
            }

            // Category filter pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) ThemeAccentAmber.copy(alpha = 0.2f) else ThemeInnerBoxBg)
                            .border(
                                1.dp,
                                if (isSelected) ThemeAccentAmber else ThemeInnerBoxBorder,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) ThemeAccentAmber else ThemeTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Flow of topic bubbles
            if (filteredTags.isEmpty()) {
                val emptyMessage = if (isConnected) {
                    if (topicTags.isEmpty()) "No solved problem topics found for this profile yet."
                    else "No topic data available in category '$selectedCategory'."
                } else {
                    "No topic data available yet. Link and sync your LeetCode account in Settings."
                }
                Text(
                    text = emptyMessage,
                    color = ThemeTextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredTags.forEach { tag ->
                        TopicBubbleChip(tag = tag)
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicBubbleChip(tag: ProblemTopicTag) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ThemeInnerBoxBg)
            .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = tag.name,
                color = ThemeTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ThemePillBg)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${tag.solvedCount}",
                    color = ThemeTextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun RecentSubmissionsCard(
    submissions: List<LeetCodeSubmission>,
    feedLimit: FeedLimit,
    onFeedLimitSelected: (FeedLimit) -> Unit,
    isConnected: Boolean = false
) {
    val displayed: List<LeetCodeSubmission> = remember(submissions, feedLimit) {
        submissions.take(feedLimit.count)
    }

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
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "Recent Submissions",
                        color = ThemeTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Showing ${displayed.size} submissions",
                        color = ThemeTextSecondary,
                        fontSize = 11.sp
                    )
                }

                // Limit switcher: 10 | 50 | 100
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ThemeInnerBoxBg)
                        .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(8.dp))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    FeedLimit.values().forEach { limit ->
                        val isSelected = feedLimit == limit
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) ThemeTextPrimary else Color.Transparent)
                                .clickable { onFeedLimitSelected(limit) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${limit.count}",
                                color = if (isSelected) ThemeBgDark else ThemeTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (displayed.isEmpty()) {
                val emptyMessage = if (isConnected) {
                    "No recent submissions found for this profile."
                } else {
                    "No recent submissions logged. Sync your profile to view history."
                }
                Text(
                    text = emptyMessage,
                    color = ThemeTextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    displayed.forEach { sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ThemeInnerBoxBg)
                                .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sub.title,
                                    color = ThemeTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${sub.lang} • ${formatTimestamp(sub.timestamp)}",
                                    color = ThemeTextSecondary,
                                    fontSize = 10.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ThemePillBg)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = sub.statusDisplay.ifBlank { "Accepted" },
                                    color = ThemeTextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// -------------------------------------------------------------------------
// GitHub Detail Screen
// -------------------------------------------------------------------------

@Composable
private fun GitHubDetailView(
    stats: GitHubStats,
    feedLimit: FeedLimit,
    onFeedLimitSelected: (FeedLimit) -> Unit,
    onNavigateToSettings: () -> Unit = {}
) {
    val ghTypeMapBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, stats) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderGitHubTypeMap(stats, sizePx = 420).asImageBitmap()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // User Profile & Status Card (Responsive & Collision Free with Dedicated Div Boxes)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Div Box 1: User Handle Container
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ThemeInnerBoxBg)
                        .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(14.dp))
                        .clickable { onNavigateToSettings() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_github_logo),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (stats.username.isNotBlank()) "@${stats.username}" else "@not_linked",
                            color = ThemeTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                AccountStatusBadge(
                    status = stats.status,
                    isVerifying = false,
                    connectedText = "Connected",
                    failedText = "Offline",
                    onClick = onNavigateToSettings
                )
            }
        }

        // Setup Banner when Not Connected
        if (stats.status != AccountStatus.CONNECTED) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ThemeInnerBoxBg)
                    .border(1.dp, ThemeCardBorder, RoundedCornerShape(14.dp))
                    .clickable { onNavigateToSettings() }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Link your GitHub Account",
                            color = ThemeAccentGreen,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tap here to configure your username & token in Settings to view radar & commits.",
                            color = ThemeTextSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThemeAccentGreen)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Setup →",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 1. Spider Radar Activity Card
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
                Text(
                    text = "Activity Radar & Contribution Types",
                    color = ThemeTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val ghBmp = ghTypeMapBitmap
                    if (ghBmp != null) {
                        Image(
                            bitmap = ghBmp,
                            contentDescription = "GitHub Spider Radar",
                            modifier = Modifier.size(150.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.size(150.dp))
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ContribMetricItem(label = "Commits", count = stats.commitsCount, color = Color(0xFFFFFFFF))
                        ContribMetricItem(label = "Pull Requests", count = stats.pullRequestsCount, color = Color(0xFFE0E0E0))
                        ContribMetricItem(label = "Issues", count = stats.issuesCount, color = Color(0xFFCCCCCC))
                        ContribMetricItem(label = "Code Reviews", count = stats.reviewsCount, color = Color(0xFFA0A0A0))
                    }
                }
            }
        }

        // 2. Contribution Heatmap (Authentic Continuous Calendar)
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
            ContinuousCalendarHeatmap(
                rawDaysMap = stats.contributionDays,
                isLeetCode = false
            )
        }

        // 3. Top Languages Breakdown
        GitHubLanguagesCard(
            languages = stats.topLanguages,
            isConnected = stats.status == AccountStatus.CONNECTED
        )

        // 4. Recent GitHub Events Feed
        RecentGitHubEventsCard(
            events = stats.recentEvents,
            feedLimit = feedLimit,
            onFeedLimitSelected = onFeedLimitSelected,
            isConnected = stats.status == AccountStatus.CONNECTED
        )
    }
}

@Composable
private fun ContribMetricItem(label: String, count: Int, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ThemeInnerBoxBg)
            .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(text = label, color = ThemeTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Text(text = "$count", color = ThemeTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GitHubLanguagesCard(
    languages: List<GitHubLanguageStat>,
    isConnected: Boolean = false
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
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Top Languages & Technologies",
                    color = ThemeTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${languages.size} Tracked",
                    color = ThemeTextSecondary,
                    fontSize = 11.sp
                )
            }

            if (languages.isEmpty()) {
                val emptyMessage = if (isConnected) {
                    "No public language statistics found for this profile yet."
                } else {
                    "No public language statistics available. Sync your profile to populate repositories."
                }
                Text(
                    text = emptyMessage,
                    color = ThemeTextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    languages.forEach { lang ->
                        val parsedColor = try {
                            val c = android.graphics.Color.parseColor(lang.colorHex)
                            val lum = (0.299 * android.graphics.Color.red(c) + 0.587 * android.graphics.Color.green(c) + 0.114 * android.graphics.Color.blue(c)).toInt().coerceIn(120, 255)
                            Color(lum, lum, lum)
                        } catch (_: Exception) {
                            Color(0xFFD4D4D4)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ThemeInnerBoxBg)
                                .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(parsedColor)
                                )
                                Text(
                                    text = lang.name,
                                    color = ThemeTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ThemePillBg)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${lang.repoCount} repos",
                                        color = ThemeTextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentGitHubEventsCard(
    events: List<GitHubEvent>,
    feedLimit: FeedLimit,
    onFeedLimitSelected: (FeedLimit) -> Unit,
    isConnected: Boolean = false
) {
    val displayed: List<GitHubEvent> = remember(events, feedLimit) {
        events.take(feedLimit.count)
    }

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
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "Recent GitHub Activity",
                        color = ThemeTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Showing ${displayed.size} events",
                        color = ThemeTextSecondary,
                        fontSize = 11.sp
                    )
                }

                // Limit switcher: 10 | 50 | 100
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ThemeInnerBoxBg)
                        .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(8.dp))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    FeedLimit.values().forEach { limit ->
                        val isSelected = feedLimit == limit
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) ThemeTextPrimary else Color.Transparent)
                                .clickable { onFeedLimitSelected(limit) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${limit.count}",
                                color = if (isSelected) ThemeBgDark else ThemeTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (displayed.isEmpty()) {
                val emptyMessage = if (isConnected) {
                    "No recent public events recorded for this profile."
                } else {
                    "No recent public events recorded. Sync your profile to load contributions."
                }
                Text(
                    text = emptyMessage,
                    color = ThemeTextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    displayed.forEach { event ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ThemeInnerBoxBg)
                                .border(1.dp, ThemeInnerBoxBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.repoName,
                                    color = ThemeTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${event.actionSummary.ifBlank { event.type }} • ${formatIsoDate(event.createdAt)}",
                                    color = ThemeTextSecondary,
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ThemePillBg)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = event.type.replace("Event", ""),
                                    color = ThemeTextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


private fun formatTimestamp(epochSeconds: Long): String {
    return try {
        if (epochSeconds <= 0L) return "Recently"
        val millis = if (epochSeconds < 100000000000L) epochSeconds * 1000 else epochSeconds
        val diff = System.currentTimeMillis() - millis
        val minutes = diff / (1000 * 60)
        val hours = diff / (1000 * 60 * 60)
        val days = diff / (1000 * 60 * 60 * 24)
        when {
            minutes < 1 -> "just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 30 -> "${days}d ago"
            else -> "${days / 30}mo ago"
        }
    } catch (_: Exception) {
        "Recently"
    }
}

private fun formatIsoDate(isoString: String): String {
    return try {
        val instant = Instant.parse(isoString)
        val diff = System.currentTimeMillis() - instant.toEpochMilli()
        val minutes = diff / (1000 * 60)
        val hours = diff / (1000 * 60 * 60)
        val days = diff / (1000 * 60 * 60 * 24)
        when {
            minutes < 1 -> "just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 30 -> "${days}d ago"
            else -> "${days / 30}mo ago"
        }
    } catch (_: Exception) {
        isoString.take(10)
    }
}

private fun Map<Long, Int>.toDaysMap(): Map<String, Int> {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
        timeZone = java.util.TimeZone.getTimeZone("UTC")
    }
    val result = mutableMapOf<String, Int>()
    forEach { (ts, count) ->
        val millis = if (ts < 100000000000L) ts * 1000L else ts
        val dStr = sdf.format(java.util.Date(millis))
        result[dStr] = (result[dStr] ?: 0) + count
    }
    return result
}
