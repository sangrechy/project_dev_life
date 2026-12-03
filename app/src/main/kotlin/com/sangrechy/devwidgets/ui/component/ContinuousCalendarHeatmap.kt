package com.sangrechy.devwidgets.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ContinuousCalendarHeatmap(
    rawDaysMap: Map<String, Int>,
    isLeetCode: Boolean,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var selectedDay by remember { mutableStateOf<HeatmapDayInfo?>(null) }

    val density = LocalDensity.current
    var hasInitiallyScrolled by remember { mutableStateOf(false) }

    LaunchedEffect(scrollState.maxValue) {
        if (!hasInitiallyScrolled && scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
            hasInitiallyScrolled = true
        }
    }

    val displaySdf = remember { SimpleDateFormat("MMM d, yyyy", Locale.US) }
    val monthFmt = remember { SimpleDateFormat("MMM yyyy", Locale.US) }

    val monthBlocks = remember(rawDaysMap) {
        val calIter = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        calIter.add(Calendar.MONTH, -11)

        val dateCal = Calendar.getInstance()
        val blocks = mutableListOf<MonthBlockData>()

        for (m in 0 until 12) {
            val y = calIter.get(Calendar.YEAR)
            val mIdx = calIter.get(Calendar.MONTH)
            val mName = monthFmt.format(calIter.time)
            val daysCount = calIter.getActualMaximum(Calendar.DAY_OF_MONTH)
            val calDow = calIter.get(Calendar.DAY_OF_WEEK)
            val firstDowMondayBased = (calDow + 5) % 7

            var monthTotal = 0
            val daysList = MutableList<HeatmapDayInfo?>(42) { null }
            val monthPrefix = String.format(Locale.US, "%04d-%02d-", y, mIdx + 1)

            for (dayNum in 1..daysCount) {
                val slot = firstDowMondayBased + (dayNum - 1)
                val col = slot / 7
                val row = slot % 7
                val slotIdx = col * 7 + row

                val dateStr = if (dayNum < 10) "${monthPrefix}0$dayNum" else "$monthPrefix$dayNum"
                val count = rawDaysMap[dateStr] ?: 0
                monthTotal += count

                if (slotIdx in 0 until 42) {
                    dateCal.set(Calendar.YEAR, y)
                    dateCal.set(Calendar.MONTH, mIdx)
                    dateCal.set(Calendar.DAY_OF_MONTH, dayNum)
                    daysList[slotIdx] = HeatmapDayInfo(
                        dateStr = dateStr,
                        displayDate = displaySdf.format(dateCal.time),
                        count = count,
                        dayOfWeek = row,
                        weekIndex = col
                    )
                }
            }

            blocks.add(
                MonthBlockData(
                    year = y,
                    monthIdx = mIdx,
                    monthName = mName,
                    totalCount = monthTotal,
                    daysInMonth = daysCount,
                    firstDowMondayBased = firstDowMondayBased,
                    days = daysList
                )
            )
            calIter.add(Calendar.MONTH, 1)
        }
        blocks
    }

    val totalSubmissions = remember(rawDaysMap) { rawDaysMap.values.sum() }
    val activeDays = remember(rawDaysMap) { rawDaysMap.values.count { it > 0 } }

    val cellSize = 11.dp
    val cellSpacing = 2.5.dp
    val dayLabelWidth = 10.dp
    val uniformGridWidth = (6 * 11 + 5 * 2.5).dp // 78.5.dp
    val monthContentWidth = uniformGridWidth + dayLabelWidth + 4.dp // 92.5.dp
    val cardPadding = 10.dp
    val cardWidth = monthContentWidth + (cardPadding * 2)
    val cardSpacing = 8.dp
    val monthStepPx = with(density) { (cardWidth + cardSpacing).toPx() }

    val emptyCellColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isLeetCode) "Submission activity" else "Contribution activity",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$totalSubmissions total • $activeDays active days",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalIconButton(
                    onClick = {
                        coroutineScope.launch { scrollState.animateScrollBy(-monthStepPx) }
                    },
                    modifier = Modifier.size(32.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        modifier = Modifier.size(18.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = {
                        coroutineScope.launch { scrollState.animateScrollBy(monthStepPx) }
                    },
                    modifier = Modifier.size(32.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next month",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        val uniformGridHeight = (7 * 11 + 6 * 2.5).dp
        val cellSizePx = with(density) { cellSize.toPx() }
        val cellSpacingPx = with(density) { cellSpacing.toPx() }
        val cornerRadiusPx = with(density) { 3.5.dp.toPx() }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(cardSpacing),
            verticalAlignment = Alignment.Top
        ) {
            monthBlocks.forEach { month ->
                key(month.monthName) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(cardPadding),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .width(monthContentWidth)
                                    .height(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = month.monthName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )

                                if (month.totalCount > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer)
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "${month.totalCount}",
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.width(monthContentWidth),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(cellSpacing)) {
                                    DOW_SHORT.forEachIndexed { idx, label ->
                                        Box(
                                            modifier = Modifier.size(width = dayLabelWidth, height = cellSize),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            if (idx == 0 || idx == 2 || idx == 4) {
                                                Text(
                                                    text = label,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontSize = 8.sp,
                                                    lineHeight = 9.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    style = TextStyle(
                                                        platformStyle = PlatformTextStyle(
                                                            includeFontPadding = false
                                                        )
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }

                                Box {
                                    Canvas(
                                        modifier = Modifier
                                            .size(width = uniformGridWidth, height = uniformGridHeight)
                                            .pointerInput(month) {
                                                detectTapGestures { offset ->
                                                    val col = (offset.x / (cellSizePx + cellSpacingPx)).toInt()
                                                    val row = (offset.y / (cellSizePx + cellSpacingPx)).toInt()
                                                    if (col in 0 until 6 && row in 0 until 7) {
                                                        val slotIdx = col * 7 + row
                                                        val day = month.days.getOrNull(slotIdx)
                                                        selectedDay = if (selectedDay == day) null else day
                                                    }
                                                }
                                            }
                                    ) {
                                        for (col in 0 until 6) {
                                            for (row in 0 until 7) {
                                                val slotIdx = col * 7 + row
                                                val day = month.days.getOrNull(slotIdx)
                                                val x = col * (cellSizePx + cellSpacingPx)
                                                val y = row * (cellSizePx + cellSpacingPx)

                                                if (day != null) {
                                                    val cellColor = getCellColor(day.count, emptyCellColor)
                                                    drawRoundRect(
                                                        color = cellColor,
                                                        topLeft = Offset(x, y),
                                                        size = Size(cellSizePx, cellSizePx),
                                                        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (selectedDay != null && month.days.contains(selectedDay)) {
                                        val day = selectedDay!!
                                        Popup(
                                            alignment = Alignment.TopCenter,
                                            offset = IntOffset(0, -64),
                                            onDismissRequest = { selectedDay = null }
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.inverseSurface,
                                                shadowElevation = 6.dp
                                            ) {
                                                Text(
                                                    text = "${day.displayDate} • ${day.count}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.inverseOnSurface,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tap any day to inspect",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Less",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(0, 1, 3, 6, 10).forEach { lvl ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(getCellColor(lvl, emptyCellColor))
                    )
                }
                Text(
                    text = "More",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private val DOW_SHORT = listOf("M", "T", "W", "T", "F", "S", "S")

private data class MonthBlockData(
    val year: Int,
    val monthIdx: Int,
    val monthName: String,
    val totalCount: Int,
    val daysInMonth: Int,
    val firstDowMondayBased: Int,
    val days: List<HeatmapDayInfo?>
)

private data class HeatmapDayInfo(
    val dateStr: String,
    val displayDate: String,
    val count: Int,
    val dayOfWeek: Int,
    val weekIndex: Int
)

private fun getCellColor(count: Int, emptyColor: Color): Color {
    return when {
        count <= 0 -> emptyColor
        count in 1..2 -> Color(0xFF14532D)
        count in 3..5 -> Color(0xFF1E7E3E)
        count in 6..9 -> Color(0xFF34A853)
        else -> Color(0xFF81C995)
    }
}
