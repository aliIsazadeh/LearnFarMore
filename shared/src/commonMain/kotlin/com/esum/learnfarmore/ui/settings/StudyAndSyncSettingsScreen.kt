package com.esum.learnfarmore.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.TeachingPrompt
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.ui.session.formatRequestCount
import com.esum.learnfarmore.ui.session.formatTokenCount
import com.esum.learnfarmore.ui.session.formatTokenSummary
import kotlin.time.Instant

@Composable
internal fun StudyAndSyncSettingsScreen(
    state: SettingsViewModel.UiState,
    usageOverview: SettingsViewModel.UsageOverview,
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
) {
    var showPrompt by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SettingsSectionCard(title = "Study preferences") {
            Text(
                text = "Default session view",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val modes = listOf(
                SessionDisplayMode.FOCUS to "Focus",
                SessionDisplayMode.CARDS to "Cards",
                SessionDisplayMode.CHAT to "Chat",
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                modes.forEachIndexed { index, (mode, label) ->
                    SegmentedButton(
                        selected = state.defaultSessionMode == mode,
                        onClick = { viewModel.setDefaultSessionMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            inactiveContainerColor = MaterialTheme.colorScheme.surface,
                            inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        icon = {},
                    ) {
                        Text(
                            text = label,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Allow written questions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Off by default so you answer by tapping. Turn on when you want typed questions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.allowWrittenQuestions,
                    onCheckedChange = viewModel::setAllowWrittenQuestions,
                )
            }

            OutlinedTextField(
                value = state.probeLimit,
                onValueChange = viewModel::setProbeLimit,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Probe question limit (testing)") },
                supportingText = { Text("Blank lets the teacher decide when probing is done.") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            TextButton(onClick = { showPrompt = true }) {
                Text("View the teacher's instructions")
            }
        }

        SettingsSectionCard(title = "Usage across sessions") {
            val usage = usageOverview.usage
            if (usage.requests == 0 && usage.totalTokens == 0L) {
                Text(
                    text = "No requests recorded yet. Token usage and cache savings appear here after your next tutor turn.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val tokenSummary = formatTokenSummary(usage)
                val sessionsLabel = "${usageOverview.sessionCount} ${if (usageOverview.sessionCount == 1) "session" else "sessions"}"
                if (tokenSummary != null) {
                    Text(
                        text = tokenSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${formatTokenCount(usage.totalTokens)} total · ${formatRequestCount(usage.requests)} across $sessionsLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text = "${formatRequestCount(usage.requests)} across $sessionsLabel · token counts not reported by provider",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        SettingsSectionCard(title = "GitHub sync") {
            GitHubSyncSection(viewModel)
        }
    }

    if (showPrompt) {
        AlertDialog(
            onDismissRequest = { showPrompt = false },
            confirmButton = { TextButton(onClick = { showPrompt = false }) { Text("Close") } },
            title = { Text("Teacher instructions") },
            text = {
                Text(
                    TeachingPrompt.method(),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    style = MaterialTheme.typography.bodySmall,
                )
            },
        )
    }
}

@Composable
private fun GitHubSyncSection(viewModel: SettingsViewModel) {
    val sync by viewModel.sync.collectAsState()
    val uriHandler = LocalUriHandler.current
    var repoInput by remember(sync.repo) { mutableStateOf(sync.repo) }

    Text(
        "Uploads your chats and learning graph to a GitHub repository you choose. Use a private repository.",
        style = MaterialTheme.typography.bodySmall,
    )
    if (!sync.connected) {
        if (sync.userCode.isNotBlank()) {
            Text("Enter code ${sync.userCode} on GitHub.", style = MaterialTheme.typography.titleMedium)
            Button(onClick = { uriHandler.openUri(sync.verificationUri) }, modifier = Modifier.fillMaxWidth()) { Text("Open GitHub") }
        }
        Button(onClick = viewModel::connectGitHub, enabled = !sync.busy, modifier = Modifier.fillMaxWidth()) { Text("Connect GitHub") }
    } else {
        OutlinedTextField(
            value = repoInput,
            onValueChange = { repoInput = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Repository (owner/name)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Uri),
        )
        Button(onClick = { viewModel.saveRepo(repoInput) }, enabled = !sync.busy, modifier = Modifier.fillMaxWidth()) { Text("Save repository") }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Sync learning data", modifier = Modifier.weight(1f))
            Switch(
                checked = sync.enabled,
                onCheckedChange = viewModel::setSyncEnabled,
                enabled = !sync.busy && sync.repo.isNotBlank(),
            )
        }
        Button(onClick = viewModel::syncNow, enabled = sync.enabled && !sync.busy, modifier = Modifier.fillMaxWidth()) { Text("Sync now") }
        sync.lastSyncedAt?.let {
            Text("Last synced ${Instant.fromEpochMilliseconds(it)}", style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = viewModel::disconnectGitHub) { Text("Disconnect GitHub") }
    }
    sync.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}
