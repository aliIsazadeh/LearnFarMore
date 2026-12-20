package com.esum.learnfarmore.ui.session.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.displayOptions
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.ui.components.RichText
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.session.confidenceLabel
import com.esum.learnfarmore.ui.session.purposeLabel

@Composable
fun ActiveQuestionCard(
    question: Question,
    draftAnswer: String,
    draftThinking: String,
    draftConfidence: Confidence?,
    onAnswerChange: (String) -> Unit,
    onThinkingChange: (String) -> Unit,
    onConfidenceSelect: (Confidence) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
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
    val choices = remember(question.callId, question.kind, question.options) {
        question.displayOptions()
    }
    var showNoteField by remember(question.callId) { mutableStateOf(draftThinking.isNotBlank()) }
    val isUngradedPick = question.kind == QuestionKind.PICK || question.kind == QuestionKind.MULTI_PICK
    val isDontKnow = !isUngradedPick && draftAnswer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)
    val hasAnswer = when (question.kind) {
        QuestionKind.CHOICE, QuestionKind.PICK, QuestionKind.WRITTEN -> draftAnswer.isNotBlank()
        QuestionKind.MULTI_CHOICE -> isDontKnow || draftSelections.isNotEmpty()
        QuestionKind.MULTI_PICK -> draftLetTutorPick || draftSelections.isNotEmpty() || draftOtherText.isNotBlank()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.65f)),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = purposeLabel(question.purpose, strings).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
            )
            RichText(
                text = question.prompt,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            when (question.kind) {
                QuestionKind.CHOICE, QuestionKind.PICK -> {
                    QuestionChoicesColumn(
                        choices = choices,
                        selectedAnswer = draftAnswer,
                        onOptionSelect = onAnswerChange,
                    )
                }
                QuestionKind.MULTI_CHOICE -> {
                    MultiSelectChoicesColumn(
                        choices = choices,
                        selectedOptions = draftSelections,
                        dontKnowSelected = isDontKnow,
                        onToggleOption = onToggleSelection,
                        onDontKnowSelect = { onAnswerChange(TeacherTools.DONT_KNOW) },
                    )
                }
                QuestionKind.MULTI_PICK -> {
                    MultiSelectChoicesColumn(
                        choices = choices,
                        selectedOptions = draftSelections,
                        dontKnowSelected = false,
                        onToggleOption = onToggleSelection,
                        onDontKnowSelect = {},
                    )
                    MultiPickExtras(
                        questionId = question.callId,
                        allOptions = question.options,
                        selectedOptions = draftSelections,
                        otherText = draftOtherText,
                        letTutorPick = draftLetTutorPick,
                        onToggleSelectAll = onToggleSelectAll,
                        onOtherTextChange = onOtherTextChange,
                        onLetTutorPick = { onLetTutorPickChange(!draftLetTutorPick) },
                    )
                }
                QuestionKind.WRITTEN -> {
                    WrittenQuestionInput(
                        answer = draftAnswer,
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
                        .padding(vertical = 4.dp, horizontal = 2.dp),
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
                    value = draftThinking,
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!isUngradedPick) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.sessionHowSureAreYou,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (isDontKnow) 0.4f else 1f),
                            ) {
                                Confidence.entries.forEachIndexed { index, value ->
                                    val selected = !isDontKnow && draftConfidence == value
                                    SegmentedButton(
                                        selected = selected,
                                        enabled = !isDontKnow,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onConfidenceSelect(value)
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = Confidence.entries.size,
                                        ),
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = colors.primaryContainer,
                                            activeContentColor = colors.onPrimaryContainer,
                                            inactiveContainerColor = colors.surface,
                                            inactiveContentColor = colors.onSurfaceVariant,
                                            activeBorderColor = colors.primary,
                                            inactiveBorderColor = colors.outlineVariant,
                                        ),
                                        icon = {},
                                    ) {
                                        Text(
                                            text = confidenceLabel(value, strings),
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val countSuffix = when {
                        question.kind == QuestionKind.MULTI_CHOICE && !isDontKnow && draftSelections.isNotEmpty() ->
                            " (${draftSelections.size})"
                        question.kind == QuestionKind.MULTI_PICK && !draftLetTutorPick -> {
                            val total = draftSelections.size + if (draftOtherText.isNotBlank()) 1 else 0
                            if (total > 0) " ($total)" else ""
                        }
                        else -> ""
                    }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSubmit()
                        },
                        enabled = hasAnswer && (isUngradedPick || isDontKnow || draftConfidence != null),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(if (isUngradedPick) "${strings.continueLabel}$countSuffix" else "${strings.sessionSubmitAnswer}$countSuffix")
                    }
                }
            }

            if (!hasAnswer) {
                Spacer(modifier = Modifier.size(0.dp))
                val promptHint = when (question.kind) {
                    QuestionKind.WRITTEN -> "Type your answer or tap I don't know"
                    QuestionKind.MULTI_PICK -> "Pick one or more areas to continue"
                    QuestionKind.MULTI_CHOICE -> "Select all that apply to continue"
                    QuestionKind.CHOICE, QuestionKind.PICK -> "Select an option to continue"
                }
                Text(
                    text = if (question.kind == QuestionKind.CHOICE || question.kind == QuestionKind.PICK) strings.sessionSelectOptionToContinue else promptHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}
