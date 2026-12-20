package com.esum.learnfarmore.ui.graph

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.displayAnswerOption
import com.esum.learnfarmore.ui.session.TranscriptItem
import com.esum.learnfarmore.ui.session.transcript
import kotlinx.serialization.json.Json

/**
 * Graph Option A Inspector Sheet: clean elevated bottom sheet with drag handle,
 * status badge + source session, numbered premises, derived conclusions with chevrons,
 * and a primary-tinted "Open related session" button.
 */
@Composable
internal fun PropositionInspector(
    graph: KnowledgeGraph,
    shownCount: Int,
    selectedId: String?,
    shakyIds: Set<String>,
    sessions: List<Session>,
    json: Json,
    onSelect: (String) -> Unit,
    onOpenSession: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val proposition = selectedId?.let(graph::byId)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 310.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Subtle centered drag handle pill
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.outlineVariant),
                )
            }

            if (proposition == null) {
                Text(
                    text = strings.graphInspectorEmpty(shownCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                val isShaky = proposition.id in shakyIds
                val session = sessions.firstOrNull { it.id == proposition.sessionId }

                // Badge + Learned-in meta row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isShaky) colors.errorContainer else colors.tertiaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (!isShaky) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.tertiary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Text(
                                text = if (isShaky) strings.graphShakyNeedsPractice else strings.graphHeldProposition,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isShaky) colors.error else colors.tertiary,
                            )
                        }
                    }
                    if (session != null) {
                        Text(
                            text = session.goal,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .widthIn(max = 160.dp),
                        )
                    }
                }

                // Statement Title
                Text(
                    text = proposition.statement,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    modifier = Modifier.semantics { heading() },
                )

                val (premises, conclusions) = propositionLinks(graph, proposition.id)

                // Numbered Premises (Graph Option A)
                if (premises.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) { heading() },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.graphLinkedPremises,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                            )
                            Text(
                                text = strings.graphPriorsCount(premises.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        premises.forEachIndexed { index, idea ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceContainerLow,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.Button, onClickLabel = strings.graphInspectPremiseLabel) {
                                        onSelect(idea.id)
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(colors.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onPrimaryContainer,
                                        )
                                    }
                                    Text(
                                        text = idea.statement,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                // Derived Conclusions with trailing chevron (Graph Option A)
                if (conclusions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.graphLeadsToConclusions(conclusions.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            modifier = Modifier.semantics { heading() },
                        )
                        conclusions.forEach { idea ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceContainerLow,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.Button, onClickLabel = strings.graphInspectConclusionLabel) {
                                        onSelect(idea.id)
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = idea.statement,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Reasoning chain
                val chain = graph.chainTo(proposition.id)
                if (chain.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.graphReasoningChain,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            modifier = Modifier.semantics { heading() },
                        )
                        chain.forEachIndexed { index, step ->
                            Text(
                                "${index + 1}. ${step.statement}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.Button, onClickLabel = strings.graphInspectIdeaLabel) {
                                        onSelect(step.id)
                                    }
                                    .padding(vertical = 2.dp),
                            )
                        }
                    }
                }

                // Evidence Q&A
                if (session != null && proposition.evidence.isNotEmpty()) {
                    val asked = remember(session.messages) {
                        session.transcript(json)
                            .filterIsInstance<TranscriptItem.Asked>()
                            .associateBy { it.question.callId }
                    }
                    val exchanges = proposition.evidence.mapNotNull { asked[it] }.filter { it.answer != null }
                    if (exchanges.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.graphWhyWeThinkYouHoldThis,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                                modifier = Modifier.semantics { heading() },
                            )
                            exchanges.forEach { item ->
                                val answer = item.answer ?: return@forEach
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics(mergeDescendants = true) {},
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(strings.roadmapQuestionPrefix(item.question.prompt), style = MaterialTheme.typography.bodySmall)
                                    val confSuffix = answer.confidence?.let { " (${strings.confidenceLabel(it)})" }.orEmpty()
                                    Text(
                                        strings.roadmapAnswerPrefix("${displayAnswerOption(answer.answer, strings)}$confSuffix"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                    if (answer.thinking.isNotBlank()) {
                                        Text(
                                            answer.thinking,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Primary action: Open related session
                if (session != null) {
                    Button(
                        onClick = { onOpenSession(session.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                        ),
                    ) {
                        Text(
                            text = strings.graphOpenRelatedSession,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
