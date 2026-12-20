package com.esum.learnfarmore.ui.session

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.displayOptions
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.displayAnswerOption
import com.esum.learnfarmore.ui.session.components.MultiPickExtras
import com.esum.learnfarmore.ui.session.components.MultiSelectChoicesColumn
import com.esum.learnfarmore.ui.session.components.WrittenQuestionInput

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AnswerDock(
    question: Question,
    draftQuestionId: String?,
    draftAnswer: String,
    draftThinking: String,
    draftConfidence: Confidence?,
    onAnswerChange: (String) -> Unit,
    onThinkingChange: (String) -> Unit,
    onConfidenceSelect: (Confidence) -> Unit,
    onSubmit: () -> Unit,
    draftSelections: Set<String> = emptySet(),
    draftOtherText: String = "",
    draftLetTutorPick: Boolean = false,
    onToggleSelection: (String) -> Unit = {},
    onToggleSelectAll: () -> Unit = {},
    onOtherTextChange: (String) -> Unit = {},
    onLetTutorPickChange: (Boolean) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val haptics = LocalHapticFeedback.current
    val isCurrent = draftQuestionId == question.callId
    val answer = if (isCurrent) draftAnswer else ""
    val thinking = if (isCurrent) draftThinking else ""
    val confidence = if (isCurrent) draftConfidence else null
    val selections = if (isCurrent) draftSelections else emptySet()
    val otherText = if (isCurrent) draftOtherText else ""
    val letTutorPick = if (isCurrent) draftLetTutorPick else false
    val choices = remember(question.callId, question.kind, question.options) {
        question.displayOptions()
    }
    var showNoteField by remember(question.callId) { mutableStateOf(thinking.isNotBlank()) }
    val isUngradedPick = question.kind == QuestionKind.PICK || question.kind == QuestionKind.MULTI_PICK
    val isDontKnow = !isUngradedPick && answer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)
    val hasAnswer = when (question.kind) {
        QuestionKind.CHOICE, QuestionKind.PICK, QuestionKind.WRITTEN -> answer.isNotBlank()
        QuestionKind.MULTI_CHOICE -> isDontKnow || selections.isNotEmpty()
        QuestionKind.MULTI_PICK -> letTutorPick || selections.isNotEmpty() || otherText.isNotBlank()
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (question.kind) {
            QuestionKind.CHOICE, QuestionKind.PICK -> {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    choices.forEach { option ->
                        FilterChip(
                            selected = answer == option,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAnswerChange(option)
                            },
                            label = { Text(displayAnswerOption(option, strings)) },
                        )
                    }
                }
            }
            QuestionKind.MULTI_CHOICE -> {
                MultiSelectChoicesColumn(
                    choices = choices,
                    selectedOptions = selections,
                    dontKnowSelected = isDontKnow,
                    onToggleOption = onToggleSelection,
                    onDontKnowSelect = { onAnswerChange(TeacherTools.DONT_KNOW) },
                )
            }
            QuestionKind.MULTI_PICK -> {
                MultiSelectChoicesColumn(
                    choices = choices,
                    selectedOptions = selections,
                    dontKnowSelected = false,
                    onToggleOption = onToggleSelection,
                    onDontKnowSelect = {},
                )
                MultiPickExtras(
                    questionId = question.callId,
                    allOptions = question.options,
                    selectedOptions = selections,
                    otherText = otherText,
                    letTutorPick = letTutorPick,
                    onToggleSelectAll = onToggleSelectAll,
                    onOtherTextChange = onOtherTextChange,
                    onLetTutorPick = { onLetTutorPickChange(!letTutorPick) },
                )
            }
            QuestionKind.WRITTEN -> {
                WrittenQuestionInput(
                    answer = answer,
                    isDontKnow = isDontKnow,
                    onAnswerChange = onAnswerChange,
                    onDontKnowSelect = { onAnswerChange(TeacherTools.DONT_KNOW) },
                )
            }
        }

        if (!showNoteField) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showNoteField = true }
                    .padding(vertical = 2.dp),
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
                value = thinking,
                onValueChange = onThinkingChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.sessionThinkOutLoudOptional) },
                maxLines = 4,
                shape = MaterialTheme.shapes.medium,
            )
        }

        AnimatedVisibility(
            visible = hasAnswer,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isUngradedPick) {
                    Row(
                        modifier = Modifier.alpha(if (isDontKnow) 0.4f else 1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Confidence.entries.forEach { value ->
                            FilterChip(
                                selected = !isDontKnow && confidence == value,
                                enabled = !isDontKnow,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onConfidenceSelect(value)
                                },
                                label = { Text(confidenceLabel(value, strings)) },
                            )
                        }
                    }
                }
                val countSuffix = when {
                    question.kind == QuestionKind.MULTI_CHOICE && !isDontKnow && selections.isNotEmpty() ->
                        " (${selections.size})"
                    question.kind == QuestionKind.MULTI_PICK && !letTutorPick -> {
                        val total = selections.size + if (otherText.isNotBlank()) 1 else 0
                        if (total > 0) " ($total)" else ""
                    }
                    else -> ""
                }
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSubmit()
                    },
                    enabled = hasAnswer && (isUngradedPick || isDontKnow || confidence != null),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(if (isUngradedPick) "${strings.continueLabel}$countSuffix" else "${strings.sessionSubmitAnswer}$countSuffix")
                }
            }
        }
    }
}

@Composable
internal fun Composer(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text(strings.sessionComposerPlaceholder) },
            maxLines = 4,
            shape = RoundedCornerShape(24.dp),
        )
        IconButton(
            onClick = onSend,
            enabled = text.isNotBlank(),
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send)
        }
    }
}
