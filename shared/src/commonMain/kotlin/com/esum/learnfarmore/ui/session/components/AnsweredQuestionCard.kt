package com.esum.learnfarmore.ui.session.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.AnswerVerdict
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.WrittenGrade
import com.esum.learnfarmore.agent.displayOptions
import com.esum.learnfarmore.agent.isCorrect
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.ui.components.LearnFarMoreLoadingIndicator
import com.esum.learnfarmore.ui.components.RichText
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.session.AnswerFeedbackBanner
import com.esum.learnfarmore.ui.session.answerFeedback
import com.esum.learnfarmore.ui.session.confidenceLabel
import com.esum.learnfarmore.ui.session.purposeLabel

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
