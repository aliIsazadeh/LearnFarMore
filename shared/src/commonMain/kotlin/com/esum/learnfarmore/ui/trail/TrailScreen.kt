package com.esum.learnfarmore.ui.trail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.AppContainer
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.displayAnswerOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrailScreen(sessionId: String, container: AppContainer, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val sessions by container.sessions.sessions.collectAsState()
    val session = sessions.firstOrNull { it.id == sessionId }
    val items = remember(session?.messages) { session?.trail(container.json).orEmpty() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.trailTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
                },
            )
        },
    ) { padding ->
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding).padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    strings.trailEmpty,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items, key = { it.key }) { item -> TrailCard(item) }
            }
        }
    }
}

@Composable
private fun TrailCard(item: TrailItem) {
    val strings = LocalStrings.current
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            when (item) {
                is TrailItem.Note -> {
                    Label(strings.trailTeachersNote)
                    Text(item.text, style = MaterialTheme.typography.bodyMedium)
                }
                is TrailItem.PlanSet -> {
                    Label(strings.trailPlanSet)
                    item.titles.forEachIndexed { index, title -> Text("${index + 1}. $title", style = MaterialTheme.typography.bodyMedium) }
                }
                is TrailItem.StepChange -> {
                    Label(strings.trailStepStatus(item.status))
                    Text(item.title, style = MaterialTheme.typography.bodyMedium)
                }
                is TrailItem.Exchange -> {
                    Label(strings.trailPurposeLabel(item.purpose))
                    Text(item.prompt, style = MaterialTheme.typography.bodyMedium)
                    val answer = item.answer
                    if (answer == null) {
                        Text(strings.trailWaitingForAnswer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        val confLabel = answer.confidence?.let { strings.confidenceLabel(it) }.orEmpty()
                        Text(
                            strings.trailYouAnswer(displayAnswerOption(answer.answer, strings), confLabel),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        item.writtenGrade?.let { grade ->
                            val label = when (grade.verdict) {
                                com.esum.learnfarmore.agent.AnswerVerdict.CORRECT -> "Correct"
                                com.esum.learnfarmore.agent.AnswerVerdict.PARTIAL -> "Partially right"
                                com.esum.learnfarmore.agent.AnswerVerdict.INCORRECT -> "Not quite"
                            }
                            Text(
                                text = buildString {
                                    append(label)
                                    if (grade.gotRight.isNotBlank()) append(" — ").append(grade.gotRight)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (answer.thinking.isNotBlank()) {
                            Text(answer.thinking, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Label(text: String) =
    Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
