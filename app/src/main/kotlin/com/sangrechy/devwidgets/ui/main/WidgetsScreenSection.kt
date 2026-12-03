package com.sangrechy.devwidgets.ui.main

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sangrechy.devwidgets.R
import com.sangrechy.devwidgets.data.WallpaperManager
import com.sangrechy.devwidgets.data.model.AccountStatus
import com.sangrechy.devwidgets.data.model.WidgetDashboardData
import com.sangrechy.devwidgets.ui.component.GoogleCard
import com.sangrechy.devwidgets.ui.component.GoogleSectionHeader
import com.sangrechy.devwidgets.widget.CombinedHeatmapWidgetProvider
import com.sangrechy.devwidgets.widget.DevActivityWidgetProvider
import com.sangrechy.devwidgets.widget.GitHubCircleTallWidgetProvider
import com.sangrechy.devwidgets.widget.GitHubCircleWidgetProvider
import com.sangrechy.devwidgets.widget.GitHubHeatmapWidgetProvider
import com.sangrechy.devwidgets.widget.GitHubWidgetProvider
import com.sangrechy.devwidgets.widget.LeetCodeCircleTallWidgetProvider
import com.sangrechy.devwidgets.widget.LeetCodeCircleWidgetProvider
import com.sangrechy.devwidgets.widget.LeetCodeHeatmapWidgetProvider
import com.sangrechy.devwidgets.widget.LeetCodeWidgetProvider
import com.sangrechy.devwidgets.widget.WidgetBitmapRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
    ) {
        item(key = "widgets_prefs_section_header") {
            GoogleSectionHeader(title = "Global preferences")
        }

        item(key = "widgets_global_prefs_card") {
            GoogleCard {
                Text(
                    text = "Heatmap orientation",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val orientations = listOf("horizontal" to "Horizontal", "vertical" to "Vertical 90°")
                    orientations.forEachIndexed { idx, (key, label) ->
                        SegmentedButton(
                            selected = heatmapOrientation == key,
                            onClick = { onOrientationSelected(key) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = orientations.size)
                        ) {
                            Text(label)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Default widget surface",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "DEFAULT" to "Obsidian",
                        "TRANSLUCENT" to "Frost",
                        "TRANSPARENT" to "Clear",
                        "MATCH_APP" to "App wallpaper"
                    ).forEach { (typeKey, label) ->
                        val selected = widgetWallpaperType == typeKey
                        FilterChip(
                            selected = selected,
                            onClick = { onWidgetWallpaperTypeSelected(typeKey) },
                            label = { Text(label) },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Auto-refresh interval",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                val intervals = listOf("1m", "5m", "1h", "4h")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    intervals.forEachIndexed { idx, interval ->
                        SegmentedButton(
                            selected = selectedInterval == interval,
                            onClick = { onIntervalSelected(interval) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = intervals.size)
                        ) {
                            Text(interval)
                        }
                    }
                }
            }
        }

        item(key = "widgets_gallery_header") {
            Spacer(modifier = Modifier.height(4.dp))
            GoogleSectionHeader(
                title = "Home screen widgets",
                trailingText = "8 styles"
            )
        }

        // 1. LeetCode Heatmap (4x2)
        item(key = "card_lc_heatmap") {
            var lcHmShowHeading by remember { mutableStateOf(getWidgetShowHeading("leetcode_heatmap")) }
            WidgetGalleryCard(
                title = "LeetCode Heatmap",
                subtitle = "52-week LeetCode submission calendar",
                tag = "4×2",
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
                            WidgetPreviewHeader(
                                logoRes = R.drawable.ic_leetcode_logo,
                                brand = "LeetCode",
                                username = dashboardData.leetCode.username
                            )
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
                title = "GitHub Heatmap",
                subtitle = "52-week GitHub contribution calendar",
                tag = "4×2",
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
                            WidgetPreviewHeader(
                                logoRes = R.drawable.ic_github_logo,
                                brand = "GitHub",
                                username = dashboardData.gitHub.username
                            )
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

        // 3. LeetCode Solved Circle (x*2 / x*3)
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
                subtitle = "Horizontal-resizable ($lcOuterSize height-locked), drag to position",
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
                            Box(modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp)) {
                                WidgetPreviewHeader(
                                    logoRes = R.drawable.ic_leetcode_logo,
                                    brand = "LeetCode",
                                    username = dashboardData.leetCode.username,
                                    showSync = false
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
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isLcPodBlack) Color(0xD9111318) else Color(0x26FFFFFF)),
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

        // 4. GitHub Contribution Circle (x*2 / x*3)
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
                subtitle = "Horizontal-resizable ($ghOuterSize height-locked), drag to position",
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
                            Box(modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp)) {
                                WidgetPreviewHeader(
                                    logoRes = R.drawable.ic_github_logo,
                                    brand = "GitHub",
                                    username = dashboardData.gitHub.username,
                                    showSync = false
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
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isGhPodBlack) Color(0xD9111318) else Color(0x26FFFFFF)),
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

        // 5. LeetCode Full (4x2)
        item(key = "card_lc_full") {
            var lcFullShowHeading by remember { mutableStateOf(getWidgetShowHeading("leetcode")) }
            WidgetGalleryCard(
                title = "LeetCode Combined",
                subtitle = "Solved gauge and 52-week calendar side-by-side",
                tag = "4×2",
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
                            WidgetPreviewHeader(
                                logoRes = R.drawable.ic_leetcode_logo,
                                brand = "LeetCode",
                                username = dashboardData.leetCode.username
                            )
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
                            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                            sharedLcHeatmapCompact?.let { bmp ->
                                Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.58f).fillMaxHeight())
                            } ?: Spacer(modifier = Modifier.weight(0.58f).fillMaxHeight())
                        }
                    }
                }
            )
        }

        // 6. GitHub Full (4x2)
        item(key = "card_gh_full") {
            var ghFullShowHeading by remember { mutableStateOf(getWidgetShowHeading("github")) }
            WidgetGalleryCard(
                title = "GitHub Combined",
                subtitle = "Contribution radar and 52-week calendar side-by-side",
                tag = "4×2",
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
                            WidgetPreviewHeader(
                                logoRes = R.drawable.ic_github_logo,
                                brand = "GitHub",
                                username = dashboardData.gitHub.username
                            )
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
                            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                            sharedGhHeatmapCompact?.let { bmp ->
                                Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.58f).fillMaxHeight())
                            } ?: Spacer(modifier = Modifier.weight(0.58f).fillMaxHeight())
                        }
                    }
                }
            )
        }

        // 7. Master Dev Life (4x4)
        item(key = "card_combined_all") {
            var devActShowHeading by remember { mutableStateOf(getWidgetShowHeading("dev_activity")) }
            var devActIsReversed by remember { mutableStateOf(getWidgetOrderReversed("dev_activity")) }
            var devActWallpaper by remember { mutableStateOf(getWidgetSpecificWallpaper("dev_activity")) }
            WidgetGalleryCard(
                title = "Dev Life Full Hub",
                subtitle = "Unified LeetCode and GitHub gauges with dual heatmaps",
                tag = "4×4",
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
                            text = "Platform order",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(false to "LeetCode top", true to "GitHub top").forEach { (reversed, label) ->
                                FilterChip(
                                    selected = devActIsReversed == reversed,
                                    onClick = {
                                        devActIsReversed = reversed
                                        onSetWidgetOrderReversed("dev_activity", reversed)
                                    },
                                    label = { Text(label) }
                                )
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
                title = "Dual Heatmaps",
                subtitle = "Stacked LeetCode and GitHub 52-week calendars",
                tag = "4×4",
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
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Activity Calendars", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text("Live", color = Color(0xFFC4C6D0), fontSize = 9.sp)
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (dashboardData.leetCode.username.isNotBlank()) "LeetCode (@${dashboardData.leetCode.username})" else "LeetCode",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                            sharedLcHeatmap?.let { bmp ->
                                Image(bitmap = bmp, contentDescription = null, modifier = Modifier.fillMaxWidth().height(80.dp))
                            } ?: Spacer(modifier = Modifier.fillMaxWidth().height(80.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
                            Text(
                                text = if (dashboardData.gitHub.username.isNotBlank()) "GitHub (@${dashboardData.gitHub.username})" else "GitHub",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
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
private fun WidgetPreviewHeader(
    logoRes: Int,
    brand: String,
    username: String,
    showSync: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Image(
                painter = painterResource(logoRes),
                contentDescription = brand,
                modifier = Modifier.size(14.dp)
            )
            Text(brand, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(
                text = if (username.isNotBlank()) "@$username" else "@dev",
                color = Color(0xFFC4C6D0),
                fontSize = 9.5.sp
            )
        }
        if (showSync) {
            Text("Synced", color = Color(0xFFC4C6D0), fontSize = 9.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
    var customizeExpanded by remember { mutableStateOf(false) }

    GoogleCard(
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            FilterChip(
                selected = customizeExpanded,
                onClick = { customizeExpanded = !customizeExpanded },
                label = { Text("Tune") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }

        AnimatedVisibility(visible = customizeExpanded) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (widgetKey != null) {
                        Text(
                            text = "Widget surface",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "DEFAULT" to "Obsidian",
                                "TRANSLUCENT" to "Frost",
                                "TRANSPARENT" to "Clear",
                                "MATCH_APP" to "App",
                                "CUSTOM" to "Custom"
                            ).forEach { (styleKey, label) ->
                                FilterChip(
                                    selected = currentWidgetWallpaper == styleKey,
                                    onClick = { onSelectWidgetWallpaper(styleKey) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    if (onToggleShowHeading != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Show title bar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Switch(
                                checked = showHeading,
                                onCheckedChange = onToggleShowHeading
                            )
                        }
                    }

                    if (outerSize != null && onSelectOuterSize != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Locked height",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            SingleChoiceSegmentedButtonRow {
                                val sizes = listOf("x*2", "x*3")
                                sizes.forEachIndexed { idx, sz ->
                                    SegmentedButton(
                                        selected = outerSize == sz,
                                        onClick = { onSelectOuterSize(sz) },
                                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = sizes.size)
                                    ) {
                                        Text(sz)
                                    }
                                }
                            }
                        }
                    }

                    if (hasOffsetControls) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Nudge pod",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilledTonalIconButton(
                                    onClick = { onNudge?.invoke(-8f, 0f) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Left", modifier = Modifier.size(18.dp))
                                }
                                FilledTonalIconButton(
                                    onClick = { onNudge?.invoke(0f, -8f) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up", modifier = Modifier.size(18.dp))
                                }
                                FilledTonalIconButton(
                                    onClick = { onNudge?.invoke(0f, 8f) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down", modifier = Modifier.size(18.dp))
                                }
                                FilledTonalIconButton(
                                    onClick = { onNudge?.invoke(8f, 0f) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Right", modifier = Modifier.size(18.dp))
                                }
                                if (offsetX != 0f || offsetY != 0f) {
                                    FilledTonalIconButton(
                                        onClick = { onResetOffset?.invoke() },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Center", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    orderOption?.invoke()

                    if (onReset != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onReset) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset defaults")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Preview Stage
        val context = LocalContext.current
        val previewWallpaperBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
            initialValue = null,
            key1 = currentWidgetWallpaper,
            key2 = widgetKey
        ) {
            value = if (currentWidgetWallpaper in listOf("MATCH_APP", "CUSTOM", "PRESET")) {
                withContext(Dispatchers.IO) {
                    runCatching {
                        val bmp = WallpaperManager.getWidgetWallpaperBitmap(context, width = 340, height = 180, widgetKey = widgetKey)
                        if (bmp != null && !bmp.isRecycled) bmp.asImageBitmap() else null
                    }.getOrNull()
                }
            } else null
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .then(
                    when (currentWidgetWallpaper) {
                        "TRANSLUCENT" -> Modifier.background(
                            Brush.verticalGradient(listOf(Color(0x33262A36), Color(0x1F1A1C24)))
                        )
                        "TRANSPARENT" -> Modifier.background(Color(0x14FFFFFF))
                        else -> Modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    }
                )
        ) {
            previewWallpaperBitmap?.let { bmp ->
                Image(
                    bitmap = bmp,
                    contentDescription = null,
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
                    .padding(if (hasOffsetControls) 0.dp else 12.dp)
            ) {
                content()
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        FilledTonalButton(
            onClick = onClick,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Outlined.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add to Home screen")
        }
    }
}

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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showHeading) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_skill_jane),
                    contentDescription = "Dev Life",
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                )
                Text(
                    text = "Dev Life",
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        val renderLeetCodeDiv: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(lcOffsetX.roundToInt(), lcOffsetY.roundToInt()) },
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WidgetPreviewHeader(
                    logoRes = R.drawable.ic_leetcode_logo,
                    brand = "LeetCode",
                    username = data.leetCode.username,
                    showSync = data.leetCode.status != AccountStatus.FAILED
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    lcCircle?.let { bmp ->
                        Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.42f).fillMaxHeight())
                    } ?: Spacer(modifier = Modifier.weight(0.42f).fillMaxHeight())
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                    lcHeatmap?.let { bmp ->
                        Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.58f).fillMaxHeight())
                    } ?: Spacer(modifier = Modifier.weight(0.58f).fillMaxHeight())
                }
            }
        }

        val renderGitHubDiv: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(ghOffsetX.roundToInt(), ghOffsetY.roundToInt()) },
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WidgetPreviewHeader(
                    logoRes = R.drawable.ic_github_logo,
                    brand = "GitHub",
                    username = data.gitHub.username,
                    showSync = data.gitHub.status != AccountStatus.FAILED
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ghTypeMap?.let { bmp ->
                        Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.42f).fillMaxHeight())
                    } ?: Spacer(modifier = Modifier.weight(0.42f).fillMaxHeight())
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                    ghHeatmap?.let { bmp ->
                        Image(bitmap = bmp, contentDescription = null, modifier = Modifier.weight(0.58f).fillMaxHeight())
                    } ?: Spacer(modifier = Modifier.weight(0.58f).fillMaxHeight())
                }
            }
        }

        if (!isReversed) {
            renderLeetCodeDiv()
            renderGitHubDiv()
        } else {
            renderGitHubDiv()
            renderLeetCodeDiv()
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
