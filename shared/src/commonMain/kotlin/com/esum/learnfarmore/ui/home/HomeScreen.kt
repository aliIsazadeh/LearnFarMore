package com.esum.learnfarmore.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.AppContainer
import com.esum.learnfarmore.agent.newPracticeSession
import com.esum.learnfarmore.agent.newSession
import com.esum.learnfarmore.agent.practiceTargets
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.ui.components.LearnFarMoreLogoMark
import com.esum.learnfarmore.ui.i18n.LocalStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    container: AppContainer,
    onOpenSession: (String) -> Unit,
    onOpenGraph: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val strings = LocalStrings.current
    val sessions by container.sessions.sessions.collectAsState()
    val graph by container.graph.graph.collectAsState()
    val settings by container.settings.settings.collectAsState()
    val hasKey by produceState<Boolean?>(null, settings) {
        value = !container.settings.activeApiKey().isNullOrBlank()
    }
    val needsSetup = hasKey == false && settings.requiresApiKey()
    val canPractice = graph.propositions.isNotEmpty()
    val scope = rememberCoroutineScope()
    var showNewSession by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Session?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var startingPractice by remember { mutableStateOf(false) }
    val visible = remember(sessions, query) { sessions.filter { matchesSessionQuery(it, query) } }
    val progress = remember(sessions, graph) { homeProgress(sessions, graph.propositions.size) }
    var now by remember { mutableStateOf(container.clock()) }
    LaunchedEffect(sessions, graph) {
        now = container.clock()
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            now = container.clock()
        }
    }
    val dueCount = remember(graph, now) { dueReviewCount(graph, now) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LearnFarMoreLogoMark(size = 24.dp)
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    if (canPractice) {
                        TextButton(
                            enabled = !startingPractice,
                            onClick = {
                                if (startingPractice) return@TextButton
                                startingPractice = true
                                scope.launch {
                                    try {
                                        val targets = graph.practiceTargets()
                                        if (targets.isEmpty()) return@launch
                                        val session = newPracticeSession(
                                            id = Uuid.random().toString(),
                                            targetIds = targets,
                                            graph = graph,
                                            now = container.clock(),
                                        )
                                        container.sessions.save(session)
                                        onOpenSession(session.id)
                                    } finally {
                                        startingPractice = false
                                    }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                        ) {
                            Text(
                                text = strings.homePractice,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    TextButton(
                        onClick = onOpenGraph,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                    ) {
                        Text(
                            text = strings.homeGraph,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = strings.settings)
                    }
                },
            )
        },
        floatingActionButton = {
            if (sessions.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showNewSession = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(strings.homeNewSession) },
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (needsSetup) {
                item { SetupCard(onOpenSettings) }
            }
            if (dueCount > 0) {
                item {
                    DueForReviewCard(
                        dueCount = dueCount,
                        onReviewNow = {
                            if (startingPractice) return@DueForReviewCard
                            startingPractice = true
                            scope.launch {
                                try {
                                    val currentGraph = container.graph.graph.value
                                    val clickNow = container.clock()
                                    val session = newDueReviewSession(
                                        id = Uuid.random().toString(),
                                        graph = currentGraph,
                                        now = clickNow,
                                    ) ?: return@launch
                                    container.sessions.save(session)
                                    onOpenSession(session.id)
                                } finally {
                                    startingPractice = false
                                }
                            }
                        },
                    )
                }
            }
            if (sessions.isEmpty()) {
                item { EmptyState(onStartSession = { showNewSession = true }) }
            } else {
                item { ProgressCard(progress.line(strings)) }
                item { SessionsHeader(count = sessions.size) }
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(strings.homeSearchSessions) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                    )
                }
                if (visible.isEmpty()) {
                    item {
                        Text(
                            text = strings.homeNoMatchingSessions(query.trim()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(visible, key = { it.id }) { session ->
                    SessionRow(
                        session = session,
                        lastActivity = lastActivityLabel(session.updatedAt, now, strings),
                        onClick = { onOpenSession(session.id) },
                        onDelete = { pendingDelete = session },
                    )
                }
            }
        }
    }

    if (showNewSession) {
        NewSessionSheet(
            onDismiss = { showNewSession = false },
            onStart = { goal ->
                showNewSession = false
                scope.launch {
                    val session = newSession(Uuid.random().toString(), goal, container.clock())
                    container.sessions.save(session)
                    onOpenSession(session.id)
                }
            },
        )
    }

    pendingDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = { Text(strings.homeDeleteSessionTitle) },
            text = { Text(strings.homeDeleteSessionBody) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    scope.launch { container.sessions.delete(session.id) }
                }) {
                    Text(strings.delete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
private fun SetupCard(onOpenSettings: () -> Unit) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.homeSetupTitle,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Text(
                        text = strings.homeSetupBadge,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = strings.homeSetupBody,
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onOpenSettings,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(strings.openSettings)
            }
        }
    }
}

@Composable
private fun EmptyState(onStartSession: () -> Unit) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.homeEmptyTitle,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = strings.homeEmptyBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onStartSession,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.homeEmptyStartButton, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ProgressCard(line: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            text = line,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun SessionsHeader(count: Int) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = strings.homeSessionsHeader,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
            )
        }
    }
}
