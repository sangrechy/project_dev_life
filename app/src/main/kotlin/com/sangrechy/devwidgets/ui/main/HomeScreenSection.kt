package com.sangrechy.devwidgets.ui.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Commit
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sangrechy.devwidgets.R
import com.sangrechy.devwidgets.data.model.AccountStatus
import com.sangrechy.devwidgets.data.model.GitHubEvent
import com.sangrechy.devwidgets.data.model.GitHubLanguageStat
import com.sangrechy.devwidgets.data.model.GitHubStats
import com.sangrechy.devwidgets.data.model.LeetCodeStats
import com.sangrechy.devwidgets.data.model.LeetCodeSubmission
import com.sangrechy.devwidgets.data.model.ProblemTopicTag
import com.sangrechy.devwidgets.data.model.WidgetDashboardData
import com.sangrechy.devwidgets.ui.component.ContinuousCalendarHeatmap
import com.sangrechy.devwidgets.ui.component.GoogleCard
import com.sangrechy.devwidgets.ui.component.GoogleSectionHeader
import com.sangrechy.devwidgets.ui.component.GoogleStatusPill
import com.sangrechy.devwidgets.ui.component.googleGroupedShape
import com.sangrechy.devwidgets.ui.theme.GoogleGreen
import com.sangrechy.devwidgets.ui.theme.GoogleRed
import com.sangrechy.devwidgets.ui.theme.GoogleYellow
import com.sangrechy.devwidgets.widget.WidgetBitmapRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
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
    val statsLc = dashboardData.leetCode
    val statsGh = dashboardData.gitHub

    val displayedLc = remember(statsLc.recentSubmissions, feedLimit) {
        statsLc.recentSubmissions.take(feedLimit.count)
    }
    val displayedGh = remember(statsGh.recentEvents, feedLimit) {
        statsGh.recentEvents.take(feedLimit.count)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
    ) {
        item(key = "platform_segmented_switcher") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    Triple(HomeTab.LEETCODE, "LeetCode", R.drawable.ic_leetcode_logo),
                    Triple(HomeTab.GITHUB, "GitHub", R.drawable.ic_github_logo)
                )
                tabs.forEachIndexed { index, (tab, label, logoRes) ->
                    val selected = currentTab == tab
                    SegmentedButton(
                        selected = selected,
                        onClick = { onTabSelected(tab) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        icon = {
                            Image(
                                painter = painterResource(logoRes),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
                }
            }
        }

        if (currentTab == HomeTab.LEETCODE) {
            leetCodeHomeItems(
                stats = statsLc,
                displayedSubmissions = displayedLc,
                feedLimit = feedLimit,
                onFeedLimitSelected = onFeedLimitSelected,
                onNavigateToSettings = onNavigateToSettings
            )
        } else {
            gitHubHomeItems(
                stats = statsGh,
                displayedEvents = displayedGh,
                feedLimit = feedLimit,
                onFeedLimitSelected = onFeedLimitSelected,
                onNavigateToSettings = onNavigateToSettings
            )
        }
    }
}

private fun LazyListScope.leetCodeHomeItems(
    stats: LeetCodeStats,
    displayedSubmissions: List<LeetCodeSubmission>,
    feedLimit: FeedLimit,
    onFeedLimitSelected: (FeedLimit) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    item(key = "lc_profile_card") {
        ProfileHeaderCard(
            logoRes = R.drawable.ic_leetcode_logo,
            username = stats.username,
            platformSubtitle = "LeetCode account",
            status = stats.status,
            onNavigateToSettings = onNavigateToSettings
        )
    }

    if (stats.status != AccountStatus.CONNECTED) {
        item(key = "lc_setup_callout") {
            SetupAccountCallout(
                title = "Connect LeetCode",
                subtitle = "Add your username in Settings to sync solved counts, topic skills, and submission history.",
                onSetup = onNavigateToSettings
            )
        }
    }

    item(key = "lc_solved_overview") {
        LeetCodeSolvedOverviewCard(stats = stats)
    }

    item(key = "lc_calendar_card") {
        GoogleCard {
            ContinuousCalendarHeatmap(
                rawDaysMap = stats.submissionCalendar.toDaysMap(),
                isLeetCode = true
            )
        }
    }

    item(key = "lc_topics_card") {
        LeetCodeTopicsCard(
            topicTags = stats.topicTags,
            isConnected = stats.status == AccountStatus.CONNECTED
        )
    }

    item(key = "lc_recent_header") {
        FeedSectionHeader(
            title = "Recent submissions",
            count = displayedSubmissions.size,
            feedLimit = feedLimit,
            onFeedLimitSelected = onFeedLimitSelected
        )
    }

    if (displayedSubmissions.isEmpty()) {
        item(key = "lc_recent_empty") {
            GoogleCard {
                Text(
                    text = if (stats.status == AccountStatus.CONNECTED) {
                        "No recent submissions found on this profile."
                    } else {
                        "Sync your LeetCode profile to view recent submissions."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        itemsIndexed(
            items = displayedSubmissions,
            key = { index, sub -> "lc_sub_${index}_${sub.titleSlug}_${sub.timestamp}" }
        ) { index, sub ->
            val shape = googleGroupedShape(index = index, count = displayedSubmissions.size)
            val isAccepted = sub.statusDisplay.isBlank() || sub.statusDisplay.equals("Accepted", ignoreCase = true)
            Column {
                Surface(
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isAccepted) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.errorContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAccepted) Icons.Rounded.Done else Icons.Rounded.Code,
                                contentDescription = null,
                                tint = if (isAccepted) MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${sub.lang} • ${formatTimestamp(sub.timestamp)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = sub.statusDisplay.ifBlank { "Accepted" },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAccepted) GoogleGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                if (index < displayedSubmissions.lastIndex) {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}

private fun LazyListScope.gitHubHomeItems(
    stats: GitHubStats,
    displayedEvents: List<GitHubEvent>,
    feedLimit: FeedLimit,
    onFeedLimitSelected: (FeedLimit) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    item(key = "gh_profile_card") {
        ProfileHeaderCard(
            logoRes = R.drawable.ic_github_logo,
            username = stats.username,
            platformSubtitle = "GitHub account",
            status = stats.status,
            onNavigateToSettings = onNavigateToSettings
        )
    }

    if (stats.status != AccountStatus.CONNECTED) {
        item(key = "gh_setup_callout") {
            SetupAccountCallout(
                title = "Connect GitHub",
                subtitle = "Configure your GitHub username and optional token in Settings to load contributions and activity.",
                onSetup = onNavigateToSettings
            )
        }
    }

    item(key = "gh_overview_card") {
        GitHubOverviewCard(stats = stats)
    }

    item(key = "gh_calendar_card") {
        GoogleCard {
            ContinuousCalendarHeatmap(
                rawDaysMap = stats.contributionDays,
                isLeetCode = false
            )
        }
    }

    item(key = "gh_languages_card") {
        GitHubLanguagesCard(
            languages = stats.topLanguages,
            isConnected = stats.status == AccountStatus.CONNECTED
        )
    }

    item(key = "gh_recent_header") {
        FeedSectionHeader(
            title = "Recent activity",
            count = displayedEvents.size,
            feedLimit = feedLimit,
            onFeedLimitSelected = onFeedLimitSelected
        )
    }

    if (displayedEvents.isEmpty()) {
        item(key = "gh_recent_empty") {
            GoogleCard {
                Text(
                    text = if (stats.status == AccountStatus.CONNECTED) {
                        "No recent public events found for this account."
                    } else {
                        "Sync your GitHub profile to view recent repository activity."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        itemsIndexed(
            items = displayedEvents,
            key = { index, ev -> "gh_ev_${index}_${ev.repoName}_${ev.createdAt}" }
        ) { index, event ->
            val shape = googleGroupedShape(index = index, count = displayedEvents.size)
            Column {
                Surface(
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Commit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = event.repoName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${event.actionSummary.ifBlank { event.type }} • ${formatIsoDate(event.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = event.type.replace("Event", ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                if (index < displayedEvents.lastIndex) {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileHeaderCard(
    logoRes: Int,
    username: String,
    platformSubtitle: String,
    status: AccountStatus,
    onNavigateToSettings: () -> Unit
) {
    GoogleCard(onClick = onNavigateToSettings) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(logoRes),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (username.isNotBlank()) "@$username" else "Not linked",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = platformSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            GoogleStatusPill(
                status = status,
                connectedText = "Connected",
                failedText = "Offline"
            )
        }
    }
}

@Composable
private fun SetupAccountCallout(
    title: String,
    subtitle: String,
    onSetup: () -> Unit
) {
    GoogleCard(
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        onClick = onSetup
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(
                onClick = onSetup,
                shape = CircleShape
            ) {
                Text("Set up")
            }
        }
    }
}

@Composable
private fun LeetCodeSolvedOverviewCard(stats: LeetCodeStats) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    GoogleCard(contentPadding = PaddingValues(20.dp)) {
        Text(
            text = "Solved problems",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 12.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)
                    val startAngle = 135f
                    val fullSweep = 270f

                    drawArc(
                        color = trackColor,
                        startAngle = startAngle,
                        sweepAngle = fullSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    val total = (stats.easySolved + stats.mediumSolved + stats.hardSolved).coerceAtLeast(1)
                    if (stats.totalSolved > 0) {
                        var cursor = startAngle
                        val segments = listOf(
                            stats.easySolved to GoogleGreen,
                            stats.mediumSolved to GoogleYellow,
                            stats.hardSolved to GoogleRed
                        ).filter { it.first > 0 }

                        segments.forEach { (count, color) ->
                            val sweep = (count.toFloat() / total.toFloat()) * fullSweep
                            drawArc(
                                color = color,
                                startAngle = cursor,
                                sweepAngle = sweep.coerceAtLeast(4f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            cursor += sweep
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${stats.totalSolved}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Solved",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val maxTarget = stats.totalSolved.coerceAtLeast(50)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DifficultyProgressRow(
                    label = "Easy",
                    solved = stats.easySolved,
                    max = maxTarget,
                    accent = GoogleGreen
                )
                DifficultyProgressRow(
                    label = "Medium",
                    solved = stats.mediumSolved,
                    max = maxTarget,
                    accent = GoogleYellow
                )
                DifficultyProgressRow(
                    label = "Hard",
                    solved = stats.hardSolved,
                    max = maxTarget,
                    accent = GoogleRed
                )
            }
        }
    }
}

@Composable
private fun DifficultyProgressRow(
    label: String,
    solved: Int,
    max: Int,
    accent: Color
) {
    val progress = if (max > 0) (solved.toFloat() / max.toFloat()).coerceIn(0f, 1f) else 0f
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "$solved",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}

@Composable
private fun GitHubOverviewCard(stats: GitHubStats) {
    val ghTypeMapBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, stats) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderGitHubTypeMap(stats, sizePx = 420).asImageBitmap()
        }
    }

    GoogleCard(contentPadding = PaddingValues(20.dp)) {
        Text(
            text = "Contribution breakdown",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val ghBmp = ghTypeMapBitmap
            if (ghBmp != null) {
                Image(
                    bitmap = ghBmp,
                    contentDescription = "Contribution radar",
                    modifier = Modifier.size(136.dp)
                )
            } else {
                Spacer(modifier = Modifier.size(136.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GitHubStatTile(
                        label = "Commits",
                        value = stats.commitsCount,
                        modifier = Modifier.weight(1f)
                    )
                    GitHubStatTile(
                        label = "PRs",
                        value = stats.pullRequestsCount,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GitHubStatTile(
                        label = "Issues",
                        value = stats.issuesCount,
                        modifier = Modifier.weight(1f)
                    )
                    GitHubStatTile(
                        label = "Reviews",
                        value = stats.reviewsCount,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun GitHubStatTile(
    label: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeetCodeTopicsCard(
    topicTags: List<ProblemTopicTag>,
    isConnected: Boolean
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Fundamental", "Intermediate", "Advanced")

    val filteredTags = remember(topicTags, selectedCategory) {
        if (selectedCategory == "All") topicTags
        else topicTags.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    GoogleCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Problem topics",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${filteredTags.size} topics",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val selected = selectedCategory == cat
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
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

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredTags.isEmpty()) {
            Text(
                text = if (isConnected) "No topics recorded in this category yet."
                else "Link your LeetCode profile to view topic breakdown.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredTags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tag.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${tag.solvedCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GitHubLanguagesCard(
    languages: List<GitHubLanguageStat>,
    isConnected: Boolean
) {
    GoogleCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Top languages",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${languages.size} tracked",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (languages.isEmpty()) {
            Text(
                text = if (isConnected) "No public language breakdown found yet."
                else "Sync your GitHub account to view repository languages.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                languages.forEach { lang ->
                    val dotColor = try {
                        Color(android.graphics.Color.parseColor(lang.colorHex))
                    } catch (_: Exception) {
                        MaterialTheme.colorScheme.primary
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Text(
                                text = lang.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${lang.repoCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedSectionHeader(
    title: String,
    count: Int,
    feedLimit: FeedLimit,
    onFeedLimitSelected: (FeedLimit) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, start = 4.dp, end = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            GoogleSectionHeader(title = title)
            Text(
                text = "Showing $count items",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FeedLimit.entries.forEach { limit ->
                val selected = feedLimit == limit
                Surface(
                    onClick = { onFeedLimitSelected(limit) },
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "${limit.count}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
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
