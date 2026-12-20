package com.esum.learnfarmore.ui.graph

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.AppContainer
import com.esum.learnfarmore.agent.shakyPropositionIds
import com.esum.learnfarmore.ui.accessibility.graphStatsDescription
import com.esum.learnfarmore.ui.i18n.LocalStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphScreen(container: AppContainer, onBack: () -> Unit, onOpenSession: (String) -> Unit) {
    val strings = LocalStrings.current
    val fullGraph by container.graph.graph.collectAsState()
    val sessions by container.sessions.sessions.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var sessionFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var foundationsOnly by rememberSaveable { mutableStateOf(false) }
    val graph = remember(fullGraph, sessionFilter, foundationsOnly) { fullGraph.filtered(sessionFilter, foundationsOnly) }
    val planNodes = remember(sessions, sessionFilter) {
        planNodesOf(if (sessionFilter == null) sessions else sessions.filter { it.id == sessionFilter })
    }
    val shakyIds = remember(sessions) { shakyPropositionIds(sessions) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(Size.Zero) }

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
                        text = strings.graphTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                },
                actions = {
                    if (tab == 0 && (fullGraph.propositions.isNotEmpty() || planNodes.isNotEmpty())) {
                        IconButton(
                            onClick = {
                                zoom = 1f
                                pan = Offset.Zero
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = strings.graphResetViewDesc,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (fullGraph.propositions.isEmpty() && planNodes.isEmpty()) {
                GraphEmptyState(modifier = Modifier.fillMaxSize())
            } else {
                GraphModeSwitcher(
                    selectedTab = tab,
                    onSelectTab = { tab = it },
                )
                GraphFilters(
                    sessions = sessions.filter { session -> fullGraph.propositions.any { it.sessionId == session.id } },
                    sessionFilter = sessionFilter,
                    foundationsOnly = foundationsOnly,
                    onSession = {
                        sessionFilter = it
                        selectedId = null
                        zoom = 1f
                        pan = Offset.Zero
                    },
                    onFoundations = {
                        foundationsOnly = it
                        selectedId = null
                        zoom = 1f
                        pan = Offset.Zero
                    },
                )
                if (tab == 0) {
                    val totalNodes = graph.propositions.size + planNodes.size
                    val totalLinks = remember(graph, planNodes) {
                        graph.propositions.sumOf { it.premiseIds.size } + planNodes.sumOf { it.dependsOn.size }
                    }
                    // Interactive Map Surface with floating compact legend & node count pills (Graph Option A)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        GraphCanvas(
                            graph = graph,
                            plan = planNodes,
                            selectedId = selectedId,
                            shakyIds = shakyIds,
                            zoom = zoom,
                            pan = pan,
                            onTransform = { centroid, size, zoomChange, panChange ->
                                val updated = applyGraphTransform(zoom, pan, centroid, size, panChange, zoomChange)
                                zoom = updated.zoom
                                pan = updated.pan
                            },
                            onCanvasSizeChange = { canvasSize = it },
                            onSelect = { selectedId = it },
                            onOpenSession = onOpenSession,
                            modifier = Modifier.fillMaxSize(),
                        )
                        FloatingLegendPill(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = strings.graphStats(totalNodes, totalLinks),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .clearAndSetSemantics {
                                        contentDescription = graphStatsDescription(totalNodes, totalLinks, strings)
                                    },
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp),
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = {
                                        val center = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
                                        val updated = applyGraphTransform(zoom, pan, center, canvasSize, Offset.Zero, 0.72f)
                                        zoom = updated.zoom
                                        pan = updated.pan
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = "−",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.clearAndSetSemantics { contentDescription = strings.roadmapZoomOutDesc },
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        zoom = 1f
                                        pan = Offset.Zero
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = strings.roadmapFit,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.clearAndSetSemantics {
                                            contentDescription = strings.graphResetZoomCenterDesc
                                        },
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        val center = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
                                        val updated = applyGraphTransform(zoom, pan, center, canvasSize, Offset.Zero, 1.38f)
                                        zoom = updated.zoom
                                        pan = updated.pan
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = "+",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.clearAndSetSemantics { contentDescription = strings.roadmapZoomInDesc },
                                    )
                                }
                            }
                        }
                    }
                    PropositionInspector(
                        graph = fullGraph,
                        shownCount = graph.propositions.size,
                        selectedId = selectedId,
                        shakyIds = shakyIds,
                        sessions = sessions,
                        json = container.json,
                        onSelect = { selectedId = it },
                        onOpenSession = onOpenSession,
                    )
                } else {
                    PropositionList(
                        graph = graph,
                        modifier = Modifier.weight(1f),
                        onSelect = { id ->
                            selectedId = id
                            tab = 0
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun GraphEmptyState(modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) {
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(strings.graphEmptyTitle, style = MaterialTheme.typography.titleMedium)
                Text(
                    strings.graphEmptyBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GraphModeSwitcher(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    Surface(
        color = colors.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                val options = listOf(strings.graphTabMap, strings.graphTabList)
                Row(
                    modifier = Modifier
                        .widthIn(min = 220.dp, max = 260.dp)
                        .height(38.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.surfaceContainerHigh)
                        .padding(3.dp)
                        .selectableGroup(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    options.forEachIndexed { index, label ->
                        val selected = selectedTab == index
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .selectable(
                                    selected = selected,
                                    role = Role.Tab,
                                    onClick = { onSelectTab(index) },
                                ),
                            shape = RoundedCornerShape(50),
                            color = if (selected) colors.surfaceContainerLowest else colors.surfaceContainerHigh,
                            shadowElevation = if (selected) 1.dp else 0.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) colors.onSurface else colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.outlineVariant)
        }
    }
}

@Composable
private fun FloatingLegendPill(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = colors.surfaceContainerLowest.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .clearAndSetSemantics {
                    contentDescription = strings.graphLegendDesc
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LegendItem(label = strings.graphLegendHeld, color = colors.secondary, isCircle = true)
            LegendItem(label = strings.graphLegendShaky, color = colors.error, isCircle = true)
            LegendItem(label = strings.graphLegendDone, color = colors.tertiary, isCircle = false)
            LegendItem(label = strings.graphLegendActive, color = colors.primary, isCircle = false)
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color, isCircle: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(
                    color = color,
                    shape = if (isCircle) CircleShape else RoundedCornerShape(2.dp),
                ),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
