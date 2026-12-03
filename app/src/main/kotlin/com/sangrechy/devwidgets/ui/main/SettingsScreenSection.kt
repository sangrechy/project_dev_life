package com.sangrechy.devwidgets.ui.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.sangrechy.devwidgets.BuildConfig
import com.sangrechy.devwidgets.R
import com.sangrechy.devwidgets.data.model.AccountStatus
import com.sangrechy.devwidgets.data.model.WidgetDashboardData
import com.sangrechy.devwidgets.ui.component.GoogleCard
import com.sangrechy.devwidgets.ui.component.GoogleSectionHeader
import com.sangrechy.devwidgets.ui.component.GoogleStatusPill
import com.sangrechy.devwidgets.ui.component.googleGroupedShape
import com.sangrechy.devwidgets.ui.component.googleOutlinedTextFieldColors
import com.sangrechy.devwidgets.ui.theme.GoogleGreen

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
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp)
    ) {
        // Appearance Section (Pixel Settings style)
        item(key = "sec_appearance") {
            GoogleSectionHeader(title = "Appearance")
            Spacer(modifier = Modifier.height(6.dp))
            GoogleCard(onClick = onOpenWallpaper) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Wallpaper & style",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "App background, widget theme, and dim level",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Connected Accounts Section
        item(key = "sec_accounts_header") {
            Spacer(modifier = Modifier.height(4.dp))
            GoogleSectionHeader(title = "Connected accounts")
        }

        // 1. LeetCode Card
        item(key = "card_leetcode_account") {
            GoogleCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_leetcode_logo),
                                contentDescription = "LeetCode",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LeetCode", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Solved stats & calendar",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    GoogleStatusPill(
                        status = dashboardData.leetCode.status,
                        isVerifying = isVerifyingLc,
                        connectedText = "Connected",
                        failedText = "Failed"
                    )
                }

                if (dashboardData.leetCode.status == AccountStatus.FAILED &&
                    dashboardData.leetCode.statusMessage.isNotBlank()
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dashboardData.leetCode.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = leetCodeInput,
                    onValueChange = onLeetCodeChanged,
                    label = { Text("LeetCode username") },
                    placeholder = { Text("e.g. sangrechy") },
                    trailingIcon = {
                        if (leetCodeInput.isNotEmpty()) {
                            IconButton(onClick = { onLeetCodeChanged("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = googleOutlinedTextFieldColors(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                FilledTonalButton(
                    onClick = onVerifyLeetCode,
                    enabled = !isVerifyingLc && !isSyncing,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isVerifyingLc) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verifying...")
                    } else {
                        Text("Verify & link LeetCode")
                    }
                }
            }
        }

        // 2. GitHub Card
        item(key = "card_github_account") {
            GoogleCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_github_logo),
                                contentDescription = "GitHub",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("GitHub", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Shared username for repos",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    GoogleStatusPill(
                        status = dashboardData.gitHub.status,
                        isVerifying = isVerifyingGh,
                        connectedText = "Connected",
                        failedText = "Failed"
                    )
                }

                if (dashboardData.gitHub.status == AccountStatus.FAILED &&
                    dashboardData.gitHub.statusMessage.isNotBlank()
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dashboardData.gitHub.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = gitHubInput,
                    onValueChange = onGitHubChanged,
                    label = { Text("GitHub username") },
                    placeholder = { Text("e.g. sangrechy") },
                    trailingIcon = {
                        if (gitHubInput.isNotEmpty()) {
                            IconButton(onClick = { onGitHubChanged("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = googleOutlinedTextFieldColors(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = onTokenChanged,
                    label = { Text("Activity token (optional PAT)") },
                    placeholder = { Text("ghp_... for private contribution stats") },
                    trailingIcon = {
                        if (tokenInput.isNotEmpty()) {
                            IconButton(onClick = { onTokenChanged("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    colors = googleOutlinedTextFieldColors(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                val hasToken = tokenInput.isNotBlank()
                val tokenAuthenticated = hasToken &&
                    dashboardData.gitHub.isAuthenticated &&
                    dashboardData.gitHub.status == AccountStatus.CONNECTED

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    tokenAuthenticated -> GoogleGreen
                                    hasToken -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            )
                    )
                    Text(
                        text = when {
                            tokenAuthenticated -> "Token authenticated"
                            hasToken -> "Token saved (tap verify)"
                            else -> "Public mode (no token)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                FilledTonalButton(
                    onClick = onVerifyGitHub,
                    enabled = !isVerifyingGh && !isSyncing,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isVerifyingGh) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verifying...")
                    } else {
                        Text("Verify & link GitHub")
                    }
                }
            }
        }

        // GitHub Repositories Section
        item(key = "sec_repos_header") {
            Spacer(modifier = Modifier.height(4.dp))
            GoogleSectionHeader(title = "Repositories")
        }

        // 3. Problems Repository Card
        item(key = "card_problems_repo") {
            GoogleCard {
                Row(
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
                            imageVector = Icons.Outlined.Code,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Problems repository", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Offline LeetCode solutions & per-problem notes (@${gitHubInput.ifBlank { "not_set" }})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = backupRepoInput,
                    onValueChange = onBackupRepoChanged,
                    label = { Text("Problems repository") },
                    placeholder = { Text("leetcode or username/repo") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = googleOutlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = problemsTokenInput,
                    onValueChange = onProblemsTokenChanged,
                    label = { Text("Problems token (optional PAT)") },
                    placeholder = { Text("ghp_... (falls back to GitHub token)") },
                    trailingIcon = {
                        if (problemsTokenInput.isNotEmpty()) {
                            IconButton(onClick = { onProblemsTokenChanged("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    colors = googleOutlinedTextFieldColors(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                FilledTonalButton(
                    onClick = { onSaveBackupRepo(backupRepoInput) },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Problems repository")
                }
            }
        }

        // 4. Notes Vault Repository Card
        item(key = "card_notes_repo") {
            GoogleCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FolderSpecial,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notes vault repository", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Reads and pushes study folders & Markdown inside res/",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = notesRepoInput,
                    onValueChange = onNotesRepoChanged,
                    label = { Text("Notes repository") },
                    placeholder = { Text("notes or username/notes") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = googleOutlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notesTokenInput,
                    onValueChange = onNotesTokenChanged,
                    label = { Text("Notes token (PAT)") },
                    placeholder = { Text("ghp_... for private vault & push") },
                    trailingIcon = {
                        if (notesTokenInput.isNotEmpty()) {
                            IconButton(onClick = { onNotesTokenChanged("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    colors = googleOutlinedTextFieldColors(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSaveNotesConfig,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save")
                    }
                    FilledTonalButton(
                        onClick = {
                            onSaveNotesConfig()
                            onSyncNotes()
                        },
                        enabled = !isSyncingNotes,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isSyncingNotes) {
                            CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Syncing...")
                        } else {
                            Text("Save & sync")
                        }
                    }
                }
            }
        }

        // System & Sync Section
        item(key = "sec_system") {
            Spacer(modifier = Modifier.height(4.dp))
            GoogleSectionHeader(
                title = "System & sync",
                trailingText = "v${BuildConfig.VERSION_NAME}"
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onSyncAll,
                enabled = !isSyncing,
                shape = CircleShape,
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Syncing everything...")
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sync all & refresh widgets")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pixel-style grouped system rows
            Surface(
                onClick = onCheckForUpdate,
                enabled = !isCheckingUpdate,
                shape = googleGroupedShape(index = 0, count = 2),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isCheckingUpdate) "Checking for updates..." else "Check for updates",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Current build v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isCheckingUpdate) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Surface(
                onClick = onLogoutAll,
                shape = googleGroupedShape(index = 1, count = 2),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sign out of all accounts",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Clear saved credentials and local telemetry cache",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
