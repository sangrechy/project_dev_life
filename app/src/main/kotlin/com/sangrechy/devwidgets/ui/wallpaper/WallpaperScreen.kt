package com.sangrechy.devwidgets.ui.wallpaper

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sangrechy.devwidgets.data.WallpaperManager
import com.sangrechy.devwidgets.data.WallpaperPreset
import com.sangrechy.devwidgets.data.model.WidgetDashboardData
import com.sangrechy.devwidgets.ui.component.GoogleCard
import com.sangrechy.devwidgets.ui.component.GoogleSectionHeader
import com.sangrechy.devwidgets.ui.main.MainScreenViewModel
import com.sangrechy.devwidgets.widget.WidgetBitmapRenderer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WallpaperScreenContent(
    viewModel: MainScreenViewModel,
    dashboardData: WidgetDashboardData,
    heatmapOrientation: String
) {
    val context = LocalContext.current

    val appWallpaperType by viewModel.appWallpaperType.collectAsState()
    val appWallpaperPreset by viewModel.appWallpaperPreset.collectAsState()
    val appWallpaperDim by viewModel.appWallpaperDim.collectAsState()
    val appWallpaperCustomPath by viewModel.appWallpaperCustomPath.collectAsState()

    val widgetWallpaperType by viewModel.widgetWallpaperType.collectAsState()
    val widgetWallpaperDim by viewModel.widgetWallpaperDim.collectAsState()
    val widgetWallpaperCustomPath by viewModel.widgetWallpaperCustomPath.collectAsState()

    val appPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            viewModel.setAppWallpaperCustomFromUri(uri)
        }
    }

    val widgetPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            viewModel.setWidgetWallpaperCustomFromUri(uri)
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.padding(bottom = 24.dp)
    ) {
        GoogleSectionHeader(title = "Live preview")

        GoogleCard(contentPadding = PaddingValues(16.dp)) {
            val appPreviewBitmap = remember(appWallpaperType, appWallpaperPreset, appWallpaperCustomPath) {
                runCatching {
                    WallpaperManager.getAppWallpaperBitmap(context, 720, 360)?.asImageBitmap()
                }.getOrNull()
            }

            val widgetCustomBitmap = remember(widgetWallpaperType, widgetWallpaperCustomPath) {
                if (widgetWallpaperType == "CUSTOM") {
                    runCatching {
                        WallpaperManager.getHighResCustomWallpaperForWidget(widgetWallpaperCustomPath, 340, 180)?.asImageBitmap()
                    }.getOrNull()
                } else null
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (appWallpaperType != "NONE" && appPreviewBitmap != null) {
                    Image(
                        bitmap = appPreviewBitmap,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = appWallpaperDim))
                    )
                }

                val lcCircle = remember(dashboardData.leetCode) {
                    WidgetBitmapRenderer.renderLeetCodeCircle(dashboardData.leetCode, sizePx = 220).asImageBitmap()
                }
                val ghRadar = remember(dashboardData.gitHub) {
                    WidgetBitmapRenderer.renderGitHubTypeMap(dashboardData.gitHub, sizePx = 220).asImageBitmap()
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    @Composable
                    fun PreviewTile(title: String, bitmap: androidx.compose.ui.graphics.ImageBitmap) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when (widgetWallpaperType) {
                                        "TRANSLUCENT" -> Color(0x40282A2F)
                                        "TRANSPARENT" -> Color(0x14FFFFFF)
                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                    }
                                )
                        ) {
                            if (widgetWallpaperType == "MATCH_APP" && appPreviewBitmap != null) {
                                Image(
                                    bitmap = appPreviewBitmap,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = widgetWallpaperDim))
                                )
                            } else if (widgetWallpaperType == "CUSTOM" && widgetCustomBitmap != null) {
                                Image(
                                    bitmap = widgetCustomBitmap,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = widgetWallpaperDim))
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = title,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = null,
                                    modifier = Modifier.size(72.dp)
                                )
                            }
                        }
                    }

                    PreviewTile("LeetCode", lcCircle)
                    PreviewTile("GitHub", ghRadar)
                }
            }
        }

        GoogleSectionHeader(title = "App background")

        GoogleCard {
            val appBadge = when {
                appWallpaperType == "CUSTOM" -> "Custom photo"
                appWallpaperType == "PRESET" -> WallpaperPreset.fromId(appWallpaperPreset).title
                else -> "Material surface"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("In-app canvas", style = MaterialTheme.typography.titleMedium)
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = appBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val appThemes = listOf(
                "OBSIDIAN" to "Material surface",
                "CUSTOM" to "Custom photo",
                "GLASSY" to "Deep Void",
                WallpaperPreset.CYBER_MATRIX.id to "Mono Matrix",
                WallpaperPreset.TERMINAL_CODE.id to "Terminal",
                WallpaperPreset.MINIMAL_CARBON.id to "Carbon",
                WallpaperPreset.SUNSET_DEV.id to "Studio"
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                appThemes.forEach { (key, label) ->
                    val selected = when (key) {
                        "OBSIDIAN" -> appWallpaperType == "NONE"
                        "CUSTOM" -> appWallpaperType == "CUSTOM"
                        "GLASSY" -> appWallpaperType == "PRESET" && appWallpaperPreset == WallpaperPreset.DEEP_COSMOS.id
                        else -> appWallpaperType == "PRESET" && appWallpaperPreset == key
                    }
                    FilterChip(
                        selected = selected,
                        onClick = {
                            when (key) {
                                "OBSIDIAN" -> viewModel.setAppWallpaperDefault()
                                "CUSTOM" -> appPhotoPicker.launch("image/*")
                                "GLASSY" -> {
                                    viewModel.setAppWallpaperPreset(WallpaperPreset.DEEP_COSMOS.id)
                                    viewModel.setAppWallpaperDim(0.40f)
                                }
                                else -> viewModel.setAppWallpaperPreset(key)
                            }
                        },
                        label = { Text(label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }

            if (appWallpaperType != "NONE") {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Background dim", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${(appWallpaperDim * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = appWallpaperDim,
                    onValueChange = viewModel::setAppWallpaperDim,
                    valueRange = 0.20f..0.90f
                )
            }
        }

        GoogleSectionHeader(title = "Home screen widgets")

        GoogleCard {
            val widgetThemes = listOf(
                "DEFAULT" to "Obsidian",
                "TRANSLUCENT" to "Frost",
                "TRANSPARENT" to "Clear",
                "MATCH_APP" to "Match app",
                "CUSTOM" to "Custom photo"
            )

            Text("Widget chassis", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                widgetThemes.forEach { (typeKey, label) ->
                    val selected = widgetWallpaperType == typeKey
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (typeKey == "CUSTOM") {
                                widgetPhotoPicker.launch("image/*")
                            } else {
                                viewModel.setWidgetWallpaperType(typeKey)
                            }
                        },
                        label = { Text(label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }

            if (widgetWallpaperType in listOf("MATCH_APP", "CUSTOM")) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Widget dim", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${(widgetWallpaperDim * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = widgetWallpaperDim,
                    onValueChange = viewModel::setWidgetWallpaperDim,
                    valueRange = 0.20f..0.90f
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FilledTonalButton(
                onClick = { viewModel.applyWidgetWallpaperToAllWidgets() },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Apply to active widgets")
            }
        }
    }
}
