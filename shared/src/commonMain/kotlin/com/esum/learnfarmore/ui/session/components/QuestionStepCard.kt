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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.esum.learnfarmore.agent.AnswerVerdict
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.WrittenGrade
import com.esum.learnfarmore.agent.displayOptions
import com.esum.learnfarmore.agent.isCorrect
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.ui.components.LearnFarMoreLoadingIndicator
import com.esum.learnfarmore.ui.components.RichText
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.displayAnswerOption
import com.esum.learnfarmore.ui.session.AnswerFeedback
import com.esum.learnfarmore.ui.session.AnswerFeedbackBanner
import com.esum.learnfarmore.ui.session.answerFeedback
import com.esum.learnfarmore.ui.session.confidenceLabel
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnsweredQuestionCard(
    question: Question,
    answer: LearnerAnswer,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
    writtenGrade: WrittenGrade? = null,
    isCheckingAnswer: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val feedback = remember(question, answer, writtenGrade, strings) {
        answerFeedback(question, answer, writtenGrade, strings)
    }
    val choices = remember(question.callId, question.kind, question.options) {
        question.displayOptions()
    }
    val hasExpandableDetail = answer.thinking.isNotBlank()
    val isUngradedPick = question.kind == QuestionKind.PICK || question.kind == QuestionKind.MULTI_PICK
    val showInlineWhy = (question.kind == QuestionKind.CHOICE || question.kind == QuestionKind.MULTI_CHOICE) &&
        feedback != null && !feedback.correct && choices.isNotEmpty()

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val badgeBg = when {
                    isUngradedPick -> colors.secondaryContainer
                    isCheckingAnswer -> colors.secondaryContainer
                    feedback?.verdict == AnswerVerdict.CORRECT -> colors.tertiaryContainer
                    feedback?.verdict == AnswerVerdict.PARTIAL -> colors.secondaryContainer
                    feedback?.verdict == AnswerVerdict.INCORRECT -> colors.errorContainer
                    else -> colors.secondaryContainer
                }
                val badgeFg = when {
                    isUngradedPick -> colors.onSecondaryContainer
                    isCheckingAnswer -> colors.onSecondaryContainer
                    feedback?.verdict == AnswerVerdict.CORRECT -> colors.tertiary
                    feedback?.verdict == AnswerVerdict.PARTIAL -> colors.onSecondaryContainer
                    feedback?.verdict == AnswerVerdict.INCORRECT -> colors.error
                    else -> colors.onSecondaryContainer
                }
                val badgeText = when {
                    question.kind == QuestionKind.PICK -> "YOUR PICK"
                    question.kind == QuestionKind.MULTI_PICK -> "YOUR PICKS"
                    isCheckingAnswer -> "${purposeLabel(question.purpose, strings).uppercase()} · CHECKING…"
                    feedback?.verdict == AnswerVerdict.CORRECT -> "${purposeLabel(question.purpose, strings).uppercase()} · ${strings.sessionCorrectUpper}"
                    feedback?.verdict == AnswerVerdict.PARTIAL -> "${purposeLabel(question.purpose, strings).uppercase()} · PARTIALLY RIGHT"
                    feedback?.verdict == AnswerVerdict.INCORRECT -> "${purposeLabel(question.purpose, strings).uppercase()} · ${strings.sessionNotQuiteUpper}"
                    else -> purposeLabel(question.purpose, strings).uppercase()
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
                        if (!isUngradedPick && feedback?.verdict == AnswerVerdict.CORRECT) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeFg,
                        )
                    }
                }
                if (!isUngradedPick) {
                    answer.confidence?.let { confidence ->
                        Text(
                            text = confidenceLabel(confidence, strings),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            RichText(
                text = question.prompt,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )

            when (question.kind) {
                QuestionKind.CHOICE -> {
                    if (choices.isNotEmpty()) {
                        val normalizedAnswer = answer.answer.trim()
                        val normalizedCorrect = question.correctOption?.trim()
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            choices.forEachIndexed { index, option ->
                                val isDontKnowOption = option == TeacherTools.DONT_KNOW
                                val isOptionCorrect = normalizedCorrect != null && option.trim() == normalizedCorrect
                                val isLearnerPick = option.trim() == normalizedAnswer
                                val isWrongPick = isLearnerPick && question.isCorrect(answer) == false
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
                                            text = option,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isOptionCorrect || isLearnerPick) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (isOptionCorrect || isLearnerPick) colors.onSurface else colors.onSurfaceVariant,
                                            textAlign = if (isDontKnowOption && !isWrongPick) TextAlign.Center else TextAlign.Start,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (isOptionCorrect) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Correct option",
                                                tint = colors.tertiary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        } else if (isWrongPick) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Selected option",
                                                tint = colors.error,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        WrittenAnswerBubble(answer.answer)
                        feedback?.let { AnswerFeedbackBanner(it) }
                    }
                }

                QuestionKind.MULTI_CHOICE -> {
                    val pickedSet = (if (answer.selections.isNotEmpty()) answer.selections else answer.answer.split(","))
                        .map { it.trim().lowercase() }
                        .filter { it.isNotEmpty() }
                        .toSet()
                    val correctSet = question.correctOptions.map { it.trim().lowercase() }.toSet()
                    val pickedDontKnow = answer.answer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        choices.forEachIndexed { index, option ->
                            val isDontKnowOption = option == TeacherTools.DONT_KNOW
                            val norm = option.trim().lowercase()
                            val isExpected = !isDontKnowOption && norm in correctSet
                            val isPicked = if (isDontKnowOption) pickedDontKnow else norm in pickedSet
                            val isRightPick = isExpected && isPicked
                            val isMissedRight = isExpected && !isPicked
                            val isWrongPick = !isExpected && isPicked

                            val rowBg = when {
                                isRightPick -> colors.tertiary.copy(alpha = 0.14f)
                                isMissedRight -> colors.tertiary.copy(alpha = 0.06f)
                                isWrongPick -> colors.errorContainer.copy(alpha = 0.6f)
                                else -> colors.surfaceContainerLow
                            }
                            val border = if (isMissedRight) BorderStroke(1.dp, colors.tertiary.copy(alpha = 0.6f)) else null
                            val rowAlpha = if (isExpected || isPicked) 1f else 0.7f

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(rowAlpha),
                                shape = RoundedCornerShape(12.dp),
                                color = rowBg,
                                border = border,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    if (!isDontKnowOption) {
                                        val badgeBg = when {
                                            isRightPick || isMissedRight -> colors.tertiary
                                            isWrongPick -> colors.error
                                            else -> colors.surfaceContainerHigh
                                        }
                                        val badgeFg = when {
                                            isRightPick || isMissedRight -> colors.onTertiary
                                            isWrongPick -> colors.onError
                                            else -> colors.onSurfaceVariant
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(badgeBg),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = optionLetter(index),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = badgeFg,
                                            )
                                        }
                                    }
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isExpected || isPicked) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isExpected || isPicked) colors.onSurface else colors.onSurfaceVariant,
                                        textAlign = if (isDontKnowOption && !isWrongPick) TextAlign.Center else TextAlign.Start,
                                        modifier = Modifier.weight(1f),
                                    )
                                    when {
                                        isRightPick -> Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Correctly selected",
                                            tint = colors.tertiary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        isMissedRight -> Text(
                                            text = "Missed",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.tertiary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        isWrongPick -> Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Wrong selection",
                                            tint = colors.error,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                QuestionKind.PICK, QuestionKind.MULTI_PICK -> {
                    if (answer.letTutorPick) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.secondaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Tutor will pick for you",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = colors.onSecondaryContainer,
                            )
                        }
                    } else {
                        val chips = buildList {
                            if (answer.selections.isNotEmpty()) {
                                addAll(answer.selections)
                            } else if (answer.answer.isNotBlank()) {
                                add(answer.answer)
                            }
                            if (answer.other.isNotBlank() && answer.other !in this) {
                                add(answer.other)
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            chips.forEach { label ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.secondaryContainer,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                QuestionKind.WRITTEN -> {
                    WrittenAnswerBubble(answer.answer)
                    if (isCheckingAnswer) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceContainerLow,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                LearnFarMoreLoadingIndicator(size = 20.dp)
                                Text(
                                    text = "Checking your answer…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    } else if (feedback != null) {
                        WrittenGradeCallout(feedback = feedback)
                    }
                }
            }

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
                    val buttonLabel = if (isUngradedPick) "Continue$countSuffix" else "Submit Answer$countSuffix"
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

@Composable
private fun WrittenAnswerBubble(text: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.primaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onPrimaryContainer,
        )
    }
}

@Composable
internal fun WrittenGradeCallout(
    feedback: AnswerFeedback,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val accent = when (feedback.verdict) {
        AnswerVerdict.CORRECT -> colors.tertiary
        AnswerVerdict.PARTIAL -> colors.secondary
        AnswerVerdict.INCORRECT -> colors.error
    }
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
                    .background(accent),
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = feedback.text.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                )
                feedback.gotRight?.let { gotRight ->
                    Text(
                        text = "✓ $gotRight",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                    )
                }
                feedback.missing?.let { missing ->
                    Text(
                        text = "✗ Missing: $missing",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (feedback.verdict != AnswerVerdict.CORRECT) {
                    feedback.modelAnswer?.let { modelAnswer ->
                        Text(
                            text = "Strong answer: $modelAnswer",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MultiSelectChoicesColumn(
    choices: List<String>,
    selectedOptions: Set<String>,
    dontKnowSelected: Boolean,
    onToggleOption: (String) -> Unit,
    onDontKnowSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val regularChoices = choices.filter { it != TeacherTools.DONT_KNOW }
    val hasDontKnow = TeacherTools.DONT_KNOW in choices

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        regularChoices.forEach { option ->
            val checked = !dontKnowSelected && option in selectedOptions
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleOption(option)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (checked) colors.primaryContainer else colors.surfaceContainerLow,
                border = BorderStroke(
                    width = if (checked) 1.5.dp else 1.dp,
                    color = if (checked) colors.primary else colors.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = null,
                    )
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (checked) colors.onPrimaryContainer else colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (hasDontKnow) {
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDontKnowSelect()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (dontKnowSelected) colors.secondaryContainer else colors.surface,
                border = if (dontKnowSelected) BorderStroke(1.5.dp, colors.secondary) else null,
            ) {
                Text(
                    text = TeacherTools.DONT_KNOW,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (dontKnowSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (dontKnowSelected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MultiPickExtras(
    questionId: String,
    allOptions: List<String>,
    selectedOptions: Set<String>,
    otherText: String,
    letTutorPick: Boolean,
    onToggleSelectAll: () -> Unit,
    onOtherTextChange: (String) -> Unit,
    onLetTutorPick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val allSelected = allOptions.isNotEmpty() && allOptions.all { it in selectedOptions }
    var showOtherField by remember(questionId) { mutableStateOf(otherText.isNotBlank()) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = allSelected,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleSelectAll()
                },
                label = { Text("Select all") },
            )
            FilterChip(
                selected = letTutorPick,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onLetTutorPick()
                },
                label = { Text("Not sure — you pick for me") },
            )
            if (!showOtherField) {
                FilterChip(
                    selected = false,
                    onClick = { showOtherField = true },
                    label = { Text("+ Something else…") },
                )
            }
        }
        if (showOtherField) {
            OutlinedTextField(
                value = otherText,
                onValueChange = onOtherTextChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Something else") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

@Composable
internal fun WrittenQuestionInput(
    answer: String,
    isDontKnow: Boolean,
    onAnswerChange: (String) -> Unit,
    onDontKnowSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = if (isDontKnow) "" else answer,
            onValueChange = onAnswerChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Your answer") },
            minLines = 2,
            maxLines = 5,
            shape = MaterialTheme.shapes.medium,
        )
        OutlinedButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDontKnowSelect()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                width = if (isDontKnow) 1.5.dp else 1.dp,
                color = if (isDontKnow) colors.secondary else colors.outlineVariant,
            ),
        ) {
            if (isDontKnow) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(TeacherTools.DONT_KNOW)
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
