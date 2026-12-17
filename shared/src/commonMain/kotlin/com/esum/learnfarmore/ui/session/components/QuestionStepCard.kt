package com.esum.learnfarmore.ui.session.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.displayOptions
import com.esum.learnfarmore.agent.isCorrect
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.ui.components.RichText
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.displayAnswerOption
import com.esum.learnfarmore.ui.session.AnswerFeedbackBanner
import com.esum.learnfarmore.ui.session.answerFeedback
import com.esum.learnfarmore.ui.session.confidenceLabel
import com.esum.learnfarmore.ui.session.optionsWithDontKnow
import com.esum.learnfarmore.ui.session.purposeLabel

@Composable
fun TeacherExplanationBlock(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    RichText(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = colors.onBackground,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
    )
}

@Composable
fun LearnerMessageCard(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        Surface(
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
fun GraphAddedBanner(
    statement: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val tertiary = colors.tertiary
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = tertiary.copy(alpha = 0.12f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(tertiary, CircleShape),
            )
            Text(
                text = strings.sessionAddedToGraph(statement),
                style = MaterialTheme.typography.labelSmall,
                color = tertiary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Card Option C: crisp white elevated card with sage correct-answer option highlighting,
 * dimmed unselected options, and a collapsible "Why / Your thinking" parchment pill section.
 */
@Composable
fun AnsweredQuestionCard(
    question: Question,
    answer: LearnerAnswer,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val feedback = remember(question, answer, strings) { answerFeedback(question, answer, strings) }
    val choices = remember(question.callId, question.options) {
        optionsWithDontKnow(question.displayOptions())
    }
    val hasExpandableDetail = answer.thinking.isNotBlank()
    val showInlineWhy = feedback != null && !feedback.correct && choices.isNotEmpty()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Card Meta Header (sage pill when correct, error pill when wrong, neutral when ungraded)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val badgeBg = when (feedback?.correct) {
                    true -> colors.tertiaryContainer
                    false -> colors.errorContainer
                    null -> colors.secondaryContainer
                }
                val badgeFg = when (feedback?.correct) {
                    true -> colors.tertiary
                    false -> colors.error
                    null -> colors.onSecondaryContainer
                }
                val statusSuffix = when (feedback?.correct) {
                    true -> " · ${strings.sessionCorrectUpper}"
                    false -> " · ${strings.sessionNotQuiteUpper}"
                    null -> ""
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (feedback?.correct == true) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = "${purposeLabel(question.purpose, strings).uppercase()}$statusSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeFg,
                        )
                    }
                }
                Text(
                    text = confidenceLabel(answer.confidence, strings),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }

            // Question Prompt
            RichText(
                text = question.prompt,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )

            // Options Stack (Card Option C signature presentation) or Free-Text Answer
            if (choices.isNotEmpty()) {
                val normalizedAnswer = answer.answer.trim()
                val normalizedCorrect = question.correctOption?.trim()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    choices.forEachIndexed { index, option ->
                        val isDontKnowOption = option == TeacherTools.DONT_KNOW
                        val isOptionCorrect = normalizedCorrect != null && option.trim() == normalizedCorrect
                        val isLearnerPick = option.trim() == normalizedAnswer
                        val isWrongPick = isLearnerPick && question.isCorrect(answer.answer) == false
                        val isNeutralPick = isLearnerPick && normalizedCorrect == null

                        val rowBg = when {
                            isOptionCorrect -> colors.tertiary.copy(alpha = 0.12f)
                            isWrongPick -> colors.errorContainer.copy(alpha = 0.6f)
                            isNeutralPick -> colors.primaryContainer.copy(alpha = 0.65f)
                            else -> colors.surfaceContainerLow
                        }
                        val badgeContainer = when {
                            isOptionCorrect -> colors.tertiary
                            isWrongPick -> colors.error
                            isNeutralPick -> colors.primary
                            else -> colors.surfaceContainerHigh
                        }
                        val badgeText = when {
                            isOptionCorrect -> colors.onTertiary
                            isWrongPick -> colors.onError
                            isNeutralPick -> colors.onPrimary
                            else -> colors.onSurfaceVariant
                        }
                        val rowAlpha = if (isOptionCorrect || isLearnerPick) 1f else 0.72f
                        val letter = optionLetter(index)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(rowAlpha),
                            shape = RoundedCornerShape(12.dp),
                            color = rowBg,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (!isDontKnowOption) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(badgeContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeText,
                                        )
                                    }
                                }
                                Text(
                                    text = displayAnswerOption(option, strings),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isOptionCorrect || isLearnerPick) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isOptionCorrect || isLearnerPick) colors.onSurface else colors.onSurfaceVariant,
                                    textAlign = if (isDontKnowOption && !isWrongPick) TextAlign.Center else TextAlign.Start,
                                    modifier = Modifier.weight(1f),
                                )
                                if (isOptionCorrect) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = strings.sessionCorrectOptionDesc,
                                        tint = colors.tertiary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else if (isWrongPick) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = strings.sessionSelectedOptionDesc,
                                        tint = colors.error,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = displayAnswerOption(answer.answer, strings),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onPrimaryContainer,
                    )
                }
                feedback?.let { AnswerFeedbackBanner(it) }
            }

            // Inline "WHY" explanation immediately visible when an MCQ is missed
            if (showInlineWhy) {
                val whyText = question.explanation?.takeIf { it.isNotBlank() } ?: feedback.text
                InlineWhyCallout(whyText = whyText)
            }

            // Collapsible "Your reasoning" pill trigger when learner added thinking notes
            if (hasExpandableDetail) {
                Surface(
                    onClick = onToggleExpand,
                    shape = RoundedCornerShape(50),
                    color = colors.surfaceContainerHigh,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = strings.sessionYourReasoning,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (expanded) strings.sessionCollapseDetails else strings.sessionExpandDetails,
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
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceContainerLow,
                    ) {
                        Text(
                            text = answer.thinking,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}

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
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val haptics = LocalHapticFeedback.current
    val choices = remember(question.callId, question.options) {
        optionsWithDontKnow(question.displayOptions())
    }
    var showNoteField by remember(question.callId) { mutableStateOf(draftThinking.isNotBlank()) }
    val hasAnswer = draftAnswer.isNotBlank()
    val isDontKnow = draftAnswer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)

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
            if (choices.isNotEmpty()) {
                QuestionChoicesColumn(
                    choices = choices,
                    selectedAnswer = draftAnswer,
                    onOptionSelect = onAnswerChange,
                )
            } else {
                OutlinedTextField(
                    value = draftAnswer,
                    onValueChange = onAnswerChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(strings.sessionYourAnswerLabel) },
                    minLines = 2,
                    maxLines = 5,
                    shape = MaterialTheme.shapes.medium,
                )
            }

            // Quiet "+ Add note" toggle instead of an always-visible multiline input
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

            // Progressive disclosure: reveal Confidence + Submit once an answer is chosen/typed
            AnimatedVisibility(
                visible = hasAnswer,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSubmit()
                        },
                        enabled = hasAnswer && (isDontKnow || draftConfidence != null),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(strings.sessionSubmitAnswer)
                    }
                }
            }

            if (!hasAnswer) {
                Spacer(modifier = Modifier.size(0.dp))
                Text(
                    text = strings.sessionSelectOptionToContinue,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun InlineWhyCallout(
    whyText: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(colors.primary),
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = strings.sessionWhyUpper,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary,
                )
                RichText(
                    text = whyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface,
                )
            }
        }
    }
}

@Composable
internal fun QuestionChoicesColumn(
    choices: List<String>,
    selectedAnswer: String,
    onOptionSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val haptics = LocalHapticFeedback.current
    val regularChoices = choices.filter { it != TeacherTools.DONT_KNOW }
    val hasDontKnow = TeacherTools.DONT_KNOW in choices

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        regularChoices.forEachIndexed { index, option ->
            val selected = selectedAnswer == option
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOptionSelect(option)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) colors.primary else colors.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) colors.primary else colors.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = optionLetter(index),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (hasDontKnow) {
            val selected = selectedAnswer == TeacherTools.DONT_KNOW
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOptionSelect(TeacherTools.DONT_KNOW)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (selected) colors.secondaryContainer else colors.surface,
                border = if (selected) BorderStroke(1.5.dp, colors.secondary) else null,
            ) {
                Text(
                    text = strings.dontKnowOption,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

private fun optionLetter(index: Int): String =
    if (index in 0..25) ('A' + index).toString() else "${index + 1}"
