package com.esum.learnfarmore.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.esum.learnfarmore.AppContainer
import com.esum.learnfarmore.data.ProviderKind
import com.esum.learnfarmore.data.SavedToken
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.StringsEn
import kotlinx.serialization.Serializable

@Serializable
private object SettingsHubRoute

@Serializable
private object ProvidersSettingsRoute

@Serializable
private object AppearanceSettingsRoute

@Serializable
private object StudyAndSyncSettingsRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val viewModel = viewModel { SettingsViewModel(container) }
    val state by viewModel.state.collectAsState()
    val sync by viewModel.sync.collectAsState()
    val usageOverview by viewModel.usageOverview.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val isProviders = currentDestination?.hasRoute<ProvidersSettingsRoute>() == true
    val isAppearance = currentDestination?.hasRoute<AppearanceSettingsRoute>() == true
    val isStudyAndSync = currentDestination?.hasRoute<StudyAndSyncSettingsRoute>() == true
    val isHub = !isProviders && !isAppearance && !isStudyAndSync

    val title = when {
        isProviders -> strings.settingsProvidersTitle
        isAppearance -> strings.settingsAppearanceTitle
        isStudyAndSync -> strings.settingsStudyAndSyncTitle
        else -> strings.settingsTitle
    }

    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editingTokenId by rememberSaveable { mutableStateOf<String?>(null) }
    val editingToken = editingTokenId?.let { id -> state.savedTokens.firstOrNull { it.id == id } }

    LaunchedEffect(state.savedCount) {
        if (state.savedCount > 0) {
            val message = when (state.statusMessage) {
                SettingsViewModel.SettingsStatusMessage.TOKEN_ADDED -> strings.settingsTokenAdded
                SettingsViewModel.SettingsStatusMessage.PROVIDER_ADDED -> strings.settingsProviderAdded
                SettingsViewModel.SettingsStatusMessage.PROVIDER_UPDATED -> strings.settingsProviderUpdated
                SettingsViewModel.SettingsStatusMessage.SETTINGS_SAVED, null -> strings.settingsSavedMessage
            }
            snackbar.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isHub) {
                                onBack()
                            } else {
                                navController.popBackStack()
                            }
                        },
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                },
                actions = {
                    if (isProviders) {
                        TextButton(
                            onClick = {
                                editingTokenId = null
                                editorOpen = true
                            },
                        ) {
                            Text(strings.settingsAddAction)
                        }
                    }
                },
            )
        },
        snackbarHost = {
            SnackbarHost(snackbar) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = MaterialTheme.shapes.medium,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = SettingsHubRoute,
            modifier = Modifier.padding(padding),
        ) {
            composable<SettingsHubRoute> {
                SettingsHubScreen(
                    state = state,
                    sync = sync,
                    usageOverview = usageOverview,
                    onOpenProviders = { navController.navigate(ProvidersSettingsRoute) },
                    onOpenAppearance = { navController.navigate(AppearanceSettingsRoute) },
                    onOpenStudyAndSync = { navController.navigate(StudyAndSyncSettingsRoute) },
                )
            }

            composable<ProvidersSettingsRoute> {
                ProvidersSettingsScreen(
                    state = state,
                    onSelectToken = viewModel::selectToken,
                    onAddProvider = {
                        editingTokenId = null
                        editorOpen = true
                    },
                    onEditToken = { token ->
                        editingTokenId = token.id
                        editorOpen = true
                    },
                    onDeleteToken = viewModel::removeToken,
                )
            }

            composable<AppearanceSettingsRoute> {
                AppearanceSettingsScreen(
                    state = state,
                    onSelectThemeStyle = viewModel::setThemeStyle,
                    onSelectNormalAccent = viewModel::setNormalAccentColor,
                    onSelectThemeMode = viewModel::setThemeMode,
                    onSelectFontSize = viewModel::setFontSize,
                    onSelectLanguage = viewModel::setLanguage,
                )
            }

            composable<StudyAndSyncSettingsRoute> {
                StudyAndSyncSettingsScreen(
                    state = state,
                    usageOverview = usageOverview,
                    viewModel = viewModel,
                )
            }
        }
    }

    if (editorOpen) {
        ProviderEditorSheet(
            editingToken = editingToken,
            onDismiss = { editorOpen = false },
            onSave = { tokenId, provider, label, model, baseUrl, fastModel, apiKey ->
                viewModel.saveProviderForm(
                    editingTokenId = tokenId,
                    provider = provider,
                    label = label,
                    model = model,
                    baseUrl = baseUrl,
                    fastModel = fastModel,
                    apiKey = apiKey,
                )
                editorOpen = false
            },
        )
    }
}

@Composable
internal fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            content()
        }
    }
}

internal fun tokenDisplayTitle(token: SavedToken, strings: AppStrings = StringsEn): String =
    token.label.trim().ifEmpty { providerLabel(token.provider, strings) }

internal fun tokenSubtitle(token: SavedToken, strings: AppStrings = StringsEn): String =
    if (token.label.isNotBlank()) "${providerLabel(token.provider, strings)} • ${token.model}" else token.model

internal fun isolateLtr(value: String): String =
    if (value.isEmpty()) value else "\u2066$value\u2069"

internal fun tokenDetails(token: SavedToken, strings: AppStrings = StringsEn): String =
    listOf(isolateLtr(token.keyHint.trim()), isolateLtr(token.baseUrl.trim()))
        .filter { it.isNotEmpty() }
        .joinToString(" • ")
        .ifEmpty { strings.settingsSavedKeyFallback }

internal fun providerLabel(provider: ProviderKind, strings: AppStrings = StringsEn): String =
    strings.providerLabel(provider)

internal fun fastModelPlaceholder(provider: ProviderKind): String = when (provider) {
    ProviderKind.ANTHROPIC -> "claude-haiku-4-5"
    ProviderKind.OPENAI_COMPATIBLE -> "gpt-4o-mini"
    ProviderKind.GROK -> "grok-3-mini"
}

internal fun endpointHint(provider: ProviderKind, strings: AppStrings = StringsEn): String =
    strings.endpointHint(provider)
