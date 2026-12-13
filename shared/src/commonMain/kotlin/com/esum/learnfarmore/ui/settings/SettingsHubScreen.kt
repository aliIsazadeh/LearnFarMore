package com.esum.learnfarmore.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.data.ThemeMode
import com.esum.learnfarmore.data.ThemeStyle
import com.esum.learnfarmore.ui.session.formatTokenCount

@Composable
internal fun SettingsHubScreen(
    state: SettingsViewModel.UiState,
    sync: SettingsViewModel.SyncUiState,
    usageOverview: SettingsViewModel.UsageOverview,
    onOpenProviders: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenStudyAndSync: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val activeToken = state.savedTokens.firstOrNull { it.id == state.activeTokenId }
        val providersSubtitle = if (activeToken != null) {
            "${tokenDisplayTitle(activeToken)} · ${activeToken.model}"
        } else if (state.savedTokens.isEmpty()) {
            "No provider configured · Tap to add"
        } else {
            "${providerLabel(state.provider)} · ${state.model}"
        }
        val providersBadge = if (state.savedTokens.isNotEmpty()) {
            "${state.savedTokens.size} saved"
        } else {
            null
        }

        SettingsHubRowCard(
            title = "AI Providers & Keys",
            subtitle = providersSubtitle,
            badge = providersBadge,
            onClick = onOpenProviders,
        )

        val themeModeLabel = when (state.themeMode) {
            ThemeMode.SYSTEM -> "System"
            ThemeMode.LIGHT -> "Light"
            ThemeMode.DARK -> "Dark"
        }
        val styleLabel = if (state.themeStyle == ThemeStyle.NORMAL) {
            "Normal (${state.normalAccentColor.displayName})"
        } else {
            state.themeStyle.displayName
        }
        SettingsHubRowCard(
            title = "Appearance & Language",
            subtitle = "$styleLabel · $themeModeLabel · ${state.language.displayName}",
            badge = null,
            onClick = onOpenAppearance,
        )

        val sessionModeLabel = when (state.defaultSessionMode) {
            SessionDisplayMode.FOCUS -> "Focus view"
            SessionDisplayMode.CARDS -> "Cards view"
            SessionDisplayMode.CHAT -> "Chat view"
        }
        val probeLabel = state.probeLimit.takeIf { it.isNotBlank() }?.let { "Probe limit: $it" } ?: "Default probing"
        val syncLabel = when {
            !sync.connected -> "GitHub sync off"
            sync.enabled && sync.repo.isNotBlank() -> "Syncing ${sync.repo}"
            else -> "GitHub connected"
        }
        val usageLabel = if (usageOverview.usage.totalTokens > 0L) {
            "${formatTokenCount(usageOverview.usage.totalTokens)} tokens"
        } else {
            "No usage yet"
        }
        SettingsHubRowCard(
            title = "Study, Teacher & Sync",
            subtitle = "$sessionModeLabel · $probeLabel · $syncLabel · $usageLabel",
            badge = null,
            onClick = onOpenStudyAndSync,
        )

        val uriHandler = LocalUriHandler.current
        SettingsSectionCard(title = "LearnFarMore Cloud & About") {
            Text(
                text = "Want LearnFarMore without managing API keys or GitHub sync? Join the Cloud waitlist or share feedback.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = { uriHandler.openUri(AppLinks.CLOUD_WAITLIST_URL) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Join Cloud waitlist & feedback")
            }
            TextButton(
                onClick = { uriHandler.openUri(AppLinks.SOURCE_REPO_URL) },
            ) {
                Text("Source code (AGPL-3.0)")
            }
        }

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "API keys, model choices, and study preferences stay encrypted locally on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsHubRowCard(
    title: String,
    subtitle: String,
    badge: String?,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
