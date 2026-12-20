package com.esum.learnfarmore.ui.lesson

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.SessionStatus
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.session.AnswerFeedbackBanner
import com.esum.learnfarmore.ui.session.Composer
import com.esum.learnfarmore.ui.session.components.ErrorPanel
import com.esum.learnfarmore.ui.session.components.StreamingTeacherBlock
import com.esum.learnfarmore.ui.session.components.ThinkingCard
import com.esum.learnfarmore.ui.session.confidenceLabel

@Composable
internal fun FocusLessonView(
    deck: FocusDeckState,
    status: SessionStatus,
    running: Boolean,
    streamingText: String = "",
    error: String?,
    missingKey: Boolean,
    draftQuestionId: String?,
    draftAnswer: String,
    draftThinking: String,
    draftConfidence: Confidence?,
    expandedAnsweredIds: Set<String>,
    composerText: String,
    continueLabel: String,
    onPreviousCard: () -> Unit,
    onNextCard: () -> Unit,
    onAnswerChange: (String, String) -> Unit,
    onThinkingChange: (String, String) -> Unit,
    onConfidenceSelect: (String, Confidence) -> Unit,
    onSubmitAnswer: (Question) -> Unit,
    onToggleAnsweredExpanded: (String) -> Unit,
    onComposerTextChange: (String) -> Unit,
    onSendComposerMessage: () -> Unit,
    onContinue: () -> Unit,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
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
    val isStreamingCardVisible = running &&
        streamingText.isNotBlank() &&
        deck.isOnLatest &&
        deck.pendingReviewCardKey == null &&
        !deck.isAwaitingWrittenGrade()
    val bottomMode = resolveFocusBottomBar(
        deck = deck,
        status = status,
        running = running,
        error = error,
        missingKey = missingKey,
        strings = strings,
    )
    var dragTotal by remember { mutableFloatStateOf(0f) }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(deck.currentIndex, deck.totalCards, isStreamingCardVisible) {
                    if (isStreamingCardVisible || deck.totalCards <= 1) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { dragTotal = 0f },
                        onHorizontalDrag = { _, dragAmount -> dragTotal += dragAmount },
                        onDragEnd = {
                            val threshold = 48.dp.toPx()
                            if (dragTotal > threshold && deck.canGoPrevious) {
                                onPreviousCard()
                            } else if (dragTotal < -threshold && deck.canGoNext) {
                                onNextCard()
                            }
                            dragTotal = 0f
                        },
                        onDragCancel = { dragTotal = 0f },
                    )
                },
        ) {
            if (isStreamingCardVisible) {
                FocusStreamingCard(
                    streamingText = streamingText,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                AnimatedContent(
                    targetState = deck.currentCard,
                    transitionSpec = {
                        val forward = deck.navigationDirection >= 0
                        val enter = slideInHorizontally(tween(200)) { width ->
                            if (forward) width / 3 else -width / 3
                        } + fadeIn(tween(200))
                        val exit = slideOutHorizontally(tween(180)) { width ->
                            if (forward) -width / 3 else width / 3
                        } + fadeOut(tween(160))
                        (enter togetherWith exit).using(SizeTransform(clip = false))
                    },
                    contentKey = { it?.key ?: "empty" },
                    label = "FocusCardTransition",
                    modifier = Modifier.fillMaxSize(),
                ) { card ->
                    if (card == null) {
                        if (!running && error == null) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = strings.lessonPreparing,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        FocusCardBody(
                            card = card,
                            running = running,
                            draftQuestionId = draftQuestionId,
                            draftAnswer = draftAnswer,
                            draftThinking = draftThinking,
                            expandedAnsweredIds = expandedAnsweredIds,
                            onAnswerChange = onAnswerChange,
                            onThinkingChange = onThinkingChange,
                            onToggleAnsweredExpanded = onToggleAnsweredExpanded,
                            modifier = Modifier.fillMaxSize(),
                            draftSelections = draftSelections,
                            draftOtherText = draftOtherText,
                            draftLetTutorPick = draftLetTutorPick,
                            onToggleSelection = onToggleSelection,
                            onToggleSelectAll = onToggleSelectAll,
                            onOtherTextChange = onOtherTextChange,
                            onLetTutorPickChange = onLetTutorPickChange,
                        )
                    }
                }
            }
        }

        val showBottomSurface = !(isStreamingCardVisible && bottomMode is FocusBottomBarMode.Thinking)
        if (showBottomSurface) {
            HorizontalDivider(color = colors.outlineVariant)
            Surface(color = colors.surface) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    when (bottomMode) {
                        FocusBottomBarMode.NextCard -> Button(
                            onClick = onNextCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(strings.continueLabel)
                        }

                        is FocusBottomBarMode.AnswerQuestion -> FocusConfidenceSubmitBar(
                            question = bottomMode.question,
                            draftQuestionId = draftQuestionId,
                            draftAnswer = draftAnswer,
                            draftConfidence = draftConfidence,
                            draftSelections = draftSelections,
                            draftOtherText = draftOtherText,
                            draftLetTutorPick = draftLetTutorPick,
                            onConfidenceSelect = { value -> onConfidenceSelect(bottomMode.question.callId, value) },
                            onSubmit = { onSubmitAnswer(bottomMode.question) },
                        )

                        is FocusBottomBarMode.AnsweredFeedback -> Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val fb = bottomMode.feedback
                            if (fb != null && fb.correct) {
                                AnswerFeedbackBanner(fb)
                            }
                            if (bottomMode.waitingForTeacher && !isStreamingCardVisible && !bottomMode.checkingWrittenAnswer) {
                                ThinkingCard()
                            }
                        }

                        FocusBottomBarMode.Thinking -> ThinkingCard()

                        is FocusBottomBarMode.Error -> ErrorPanel(
                            message = bottomMode.message,
                            missingKey = bottomMode.missingKey,
                            onRetry = onRetry,
                            onOpenSettings = onOpenSettings,
                        )

                        FocusBottomBarMode.Composer -> Composer(
                            text = composerText,
                            onTextChange = onComposerTextChange,
                            onSend = onSendComposerMessage,
                        )

                        FocusBottomBarMode.Continue -> Button(
                            onClick = onContinue,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(continueLabel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusStreamingCard(
    streamingText: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val scrollState = rememberScrollState()
    LaunchedEffect(streamingText.length) {
        if (scrollState.maxValue - scrollState.value <= 200) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }
    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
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
                StreamingTeacherBlock(streamingText)
            }
        }
    }
}

@Composable
internal fun CompactDeckPager(
    counterLabel: String,
    counterDescription: String,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(enabled = canGoPrevious, onClickLabel = strings.lessonPreviousCard, onClick = onPrevious)
                .alpha(if (canGoPrevious) 1f else 0.3f),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = colors.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = counterLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .clearAndSetSemantics { contentDescription = counterDescription },
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(enabled = canGoNext, onClickLabel = strings.lessonNextCard, onClick = onNext)
                .alpha(if (canGoNext) 1f else 0.3f),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun FocusConfidenceSubmitBar(
    question: Question,
    draftQuestionId: String?,
    draftAnswer: String,
    draftConfidence: Confidence?,
    draftSelections: Set<String> = emptySet(),
    draftOtherText: String = "",
    draftLetTutorPick: Boolean = false,
    onConfidenceSelect: (Confidence) -> Unit,
    onSubmit: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val haptics = LocalHapticFeedback.current
    val isCurrent = draftQuestionId == question.callId
    val answer = if (isCurrent) draftAnswer else ""
    val confidence = if (isCurrent) draftConfidence else null
    val selections = if (isCurrent) draftSelections else emptySet()
    val otherText = if (isCurrent) draftOtherText else ""
    val letTutorPick = if (isCurrent) draftLetTutorPick else false
    val isUngradedPick = question.kind == QuestionKind.PICK || question.kind == QuestionKind.MULTI_PICK
    val isDontKnow = !isUngradedPick && answer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)
    val hasAnswer = when (question.kind) {
        QuestionKind.CHOICE, QuestionKind.PICK, QuestionKind.WRITTEN -> answer.isNotBlank()
        QuestionKind.MULTI_CHOICE -> isDontKnow || selections.isNotEmpty()
        QuestionKind.MULTI_PICK -> letTutorPick || selections.isNotEmpty() || otherText.isNotBlank()
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!isUngradedPick) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.sessionHowSureAreYou,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isDontKnow) 0.4f else 1f),
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isDontKnow) 0.4f else 1f),
                ) {
                    Confidence.entries.forEachIndexed { index, value ->
                        val selected = !isDontKnow && confidence == value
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
                                inactiveContainerColor = colors.surfaceContainerLow,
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
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(if (isUngradedPick) "${strings.continueLabel}$countSuffix" else "${strings.sessionSubmitAnswer}$countSuffix")
        }
    }
}
