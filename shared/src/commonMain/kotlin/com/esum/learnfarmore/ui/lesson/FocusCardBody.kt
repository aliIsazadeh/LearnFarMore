package com.esum.learnfarmore.ui.lesson

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.displayOptions
import com.esum.learnfarmore.ui.components.RichText
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.session.AnswerFeedbackBanner
import com.esum.learnfarmore.ui.session.TranscriptItem
import com.esum.learnfarmore.ui.session.components.AnsweredQuestionCard
import com.esum.learnfarmore.ui.session.components.GraphAddedBanner
import com.esum.learnfarmore.ui.session.components.LearnerMessageCard
import com.esum.learnfarmore.ui.session.components.MultiPickExtras
import com.esum.learnfarmore.ui.session.components.MultiSelectChoicesColumn
import com.esum.learnfarmore.ui.session.components.QuestionChoicesColumn
import com.esum.learnfarmore.ui.session.components.WrittenQuestionInput
import com.esum.learnfarmore.ui.session.purposeLabel

@Composable
internal fun FocusCardBody(
    card: FocusCard,
    running: Boolean,
    draftQuestionId: String?,
    draftAnswer: String,
    draftThinking: String,
    expandedAnsweredIds: Set<String>,
    onAnswerChange: (String, String) -> Unit,
    onThinkingChange: (String, String) -> Unit,
    onToggleAnsweredExpanded: (String) -> Unit,
    modifier: Modifier = Modifier,
    draftSelections: Set<String> = emptySet(),
    draftOtherText: String = "",
    draftLetTutorPick: Boolean = false,
    onToggleSelection: (String, String) -> Unit = { _, _ -> },
    onToggleSelectAll: (String, List<String>) -> Unit = { _, _ -> },
    onOtherTextChange: (String, String) -> Unit = { _, _ -> },
    onLetTutorPickChange: (String, Boolean) -> Unit = { _, _ -> },
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val scrollState = remember(card.key) { ScrollState(0) }

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (val item = card.item) {
            is TranscriptItem.Teacher -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    shadowElevation = 1.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = strings.sessionExplanationUpper,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                            modifier = Modifier.semantics { heading() },
                        )
                        RichText(
                            text = item.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface,
                        )
                    }
                }
            }

            is TranscriptItem.Learner -> LearnerMessageCard(item.text)

            is TranscriptItem.Recorded -> GraphAddedBanner(item.statement)

            is TranscriptItem.Asked -> {
                if (item.answer == null) {
                    val prevFeedback = card.previousAnswerFeedback
                    if (prevFeedback != null && prevFeedback.correct) {
                        AnswerFeedbackBanner(prevFeedback)
                    }
                    val isCurrent = draftQuestionId == item.question.callId
                    val currentAnswer = if (isCurrent) draftAnswer else ""
                    val currentThinking = if (isCurrent) draftThinking else ""
                    val currentSelections = if (isCurrent) draftSelections else emptySet()
                    val currentOtherText = if (isCurrent) draftOtherText else ""
                    val currentLetTutorPick = if (isCurrent) draftLetTutorPick else false
                    val isDontKnow = item.question.kind != QuestionKind.PICK &&
                        item.question.kind != QuestionKind.MULTI_PICK &&
                        currentAnswer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)
                    val choices = remember(item.question.callId, item.question.kind, item.question.options) {
                        item.question.displayOptions()
                    }
                    var showNoteField by remember(item.question.callId) {
                        mutableStateOf(currentThinking.isNotBlank())
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        shadowElevation = 2.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (!card.precedingExplanation.isNullOrBlank()) {
                                FocusContextCollapsible(
                                    cardKey = card.key,
                                    explanation = card.precedingExplanation,
                                )
                            }
                            Text(
                                text = purposeLabel(item.question.purpose, strings).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                                modifier = Modifier.semantics { heading() },
                            )
                            RichText(
                                text = item.question.prompt,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            when (item.question.kind) {
                                QuestionKind.CHOICE, QuestionKind.PICK -> {
                                    QuestionChoicesColumn(
                                        choices = choices,
                                        selectedAnswer = currentAnswer,
                                        onOptionSelect = { option ->
                                            onAnswerChange(item.question.callId, option)
                                        },
                                    )
                                }
                                QuestionKind.MULTI_CHOICE -> {
                                    MultiSelectChoicesColumn(
                                        choices = choices,
                                        selectedOptions = currentSelections,
                                        dontKnowSelected = isDontKnow,
                                        onToggleOption = { option ->
                                            onToggleSelection(item.question.callId, option)
                                        },
                                        onDontKnowSelect = {
                                            onAnswerChange(item.question.callId, TeacherTools.DONT_KNOW)
                                        },
                                    )
                                }
                                QuestionKind.MULTI_PICK -> {
                                    MultiSelectChoicesColumn(
                                        choices = choices,
                                        selectedOptions = currentSelections,
                                        dontKnowSelected = false,
                                        onToggleOption = { option ->
                                            onToggleSelection(item.question.callId, option)
                                        },
                                        onDontKnowSelect = {},
                                    )
                                    MultiPickExtras(
                                        questionId = item.question.callId,
                                        allOptions = item.question.options,
                                        selectedOptions = currentSelections,
                                        otherText = currentOtherText,
                                        letTutorPick = currentLetTutorPick,
                                        onToggleSelectAll = {
                                            onToggleSelectAll(item.question.callId, item.question.options)
                                        },
                                        onOtherTextChange = { text ->
                                            onOtherTextChange(item.question.callId, text)
                                        },
                                        onLetTutorPick = {
                                            onLetTutorPickChange(item.question.callId, !currentLetTutorPick)
                                        },
                                    )
                                }
                                QuestionKind.WRITTEN -> {
                                    WrittenQuestionInput(
                                        answer = currentAnswer,
                                        isDontKnow = isDontKnow,
                                        onAnswerChange = { value ->
                                            onAnswerChange(item.question.callId, value)
                                        },
                                        onDontKnowSelect = {
                                            onAnswerChange(item.question.callId, TeacherTools.DONT_KNOW)
                                        },
                                    )
                                }
                            }
                            if (!showNoteField) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showNoteField = true }
                                        .padding(vertical = 2.dp, horizontal = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = strings.sessionAddNoteOptional,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            } else {
                                OutlinedTextField(
                                    value = currentThinking,
                                    onValueChange = { value ->
                                        onThinkingChange(item.question.callId, value)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text(strings.sessionThinkOutLoudOptional) },
                                    maxLines = 4,
                                    shape = MaterialTheme.shapes.medium,
                                )
                            }
                        }
                    }
                } else {
                    if (!card.precedingExplanation.isNullOrBlank()) {
                        FocusContextCollapsible(
                            cardKey = card.key,
                            explanation = card.precedingExplanation,
                        )
                    }
                    val checkingWritten = running &&
                        item.question.kind == QuestionKind.WRITTEN &&
                        item.writtenGrade == null
                    AnsweredQuestionCard(
                        question = item.question,
                        answer = item.answer,
                        expanded = item.key in expandedAnsweredIds,
                        onToggleExpand = { onToggleAnsweredExpanded(item.key) },
                        writtenGrade = item.writtenGrade,
                        isCheckingAnswer = checkingWritten,
                    )
                }
            }
        }

        card.recordedNotes.forEach { statement ->
            GraphAddedBanner(statement)
        }
    }
}

@Composable
private fun FocusContextCollapsible(
    cardKey: String,
    explanation: String,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    var expanded by remember(cardKey) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            onClick = { expanded = !expanded },
            shape = RoundedCornerShape(50),
            color = colors.surfaceContainerHigh,
            modifier = Modifier.semantics {
                stateDescription = if (expanded) strings.lessonExpanded else strings.lessonCollapsed
            },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = strings.lessonContext,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                RichText(
                    text = explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }
    }
}
