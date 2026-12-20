package com.esum.learnfarmore.ui.graph

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.Proposition
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.StringsEn

@Composable
internal fun GraphFilters(
    sessions: List<Session>,
    sessionFilter: String?,
    foundationsOnly: Boolean,
    onSession: (String?) -> Unit,
    onFoundations: (Boolean) -> Unit,
) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = foundationsOnly,
            onClick = { onFoundations(!foundationsOnly) },
            label = { Text(strings.graphFoundationsOnly) },
        )
        if (sessions.size > 1) {
            FilterChip(
                selected = sessionFilter == null,
                onClick = { onSession(null) },
                label = { Text(strings.graphAllSessions) },
            )
            sessions.forEach { session ->
                FilterChip(
                    selected = sessionFilter == session.id,
                    onClick = { onSession(session.id) },
                    label = { Text(session.goal, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }
    }
}

@Composable
internal fun PropositionList(graph: KnowledgeGraph, modifier: Modifier, onSelect: (String) -> Unit) {
    val strings = LocalStrings.current
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(graph.propositions.asReversed(), key = { it.id }) { proposition ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClickLabel = strings.graphInspectIdeaLabel) {
                        onSelect(proposition.id)
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = proposition.statement,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = premiseRelationLabel(proposition.premiseIds.size, strings),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

internal fun premiseRelationLabel(premiseCount: Int, strings: AppStrings = StringsEn): String =
    strings.graphFollowsFromIdeas(premiseCount)

internal fun propositionLinks(
    graph: KnowledgeGraph,
    propositionId: String,
): Pair<List<Proposition>, List<Proposition>> {
    val proposition = graph.byId(propositionId) ?: return emptyList<Proposition>() to emptyList()
    val premises = proposition.premiseIds.mapNotNull(graph::byId)
    val conclusions = graph.conclusionsOf(proposition.id)
    return premises to conclusions
}
