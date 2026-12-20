package com.esum.learnfarmore.ui.lesson

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.AnswerVerdict
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.SessionStatus
import com.esum.learnfarmore.agent.status
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.domain.StepRun
import com.esum.learnfarmore.ui.accessibility.focusCardCounterDescription
import com.esum.learnfarmore.ui.accessibility.streakDotsDescription
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.session.AnswerDock
import com.esum.learnfarmore.ui.session.Composer
import com.esum.learnfarmore.ui.session.ContinueButton
import com.esum.learnfarmore.ui.session.SessionViewModel
import com.esum.learnfarmore.ui.session.TranscriptItem
import com.esum.learnfarmore.ui.session.TranscriptList
import com.esum.learnfarmore.ui.session.components.ErrorPanel
import com.esum.learnfarmore.ui.session.components.SessionCardList
import com.esum.learnfarmore.ui.session.components.SessionModeDropdown
import com.esum.learnfarmore.ui.session.components.ThinkingCard
import com.esum.learnfarmore.ui.session.transcript
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScene(
    session: Session,
    run: StepRun,
    state: SessionViewModel.UiState,
    json: Json,
    onBackToRoadmap: () -> Unit,
    onModeSelected: (SessionDisplayMode) -> Unit,
    onAnswerChange: (String, String) -> Unit,
    onThinkingChange: (String, String) -> Unit,
    onConfidenceSelect: (String, Confidence) -> Unit,
    onSubmitAnswer: (Question) -> Unit,
    onToggleAnsweredExpanded: (String) -> Unit,
    onComposerTextChange: (String) -> Unit,
    onSendComposerMessage: () -> Unit,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTangent: () -> Unit = {},
    onDismissTangent: () -> Unit = {},
    onTangentInputChange: (String) -> Unit = {},
    onSendTangentQuestion: (String) -> Unit = {},
    onToggleSelection: (String, String) -> Unit = { _, _ -> },
    onToggleSelectAll: (String, List<String>) -> Unit = { _, _ -> },
    onOtherTextChange: (String, String) -> Unit = { _, _ -> },
    onLetTutorPickChange: (String, Boolean) -> Unit = { _, _ -> },
    onAllowWrittenQuestionsChange: (Boolean) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val stepTitle = session.plan.firstOrNull { it.id == run.stepId }?.title
        ?: run.stepTitle.ifBlank { session.goal }
    val items = remember(session.messages, run.runKey, run.toMessage) { session.transcript(json, run) }
    val status = remember(session) { session.status() }
    val askedItems = remember(items) { items.filterIsInstance<TranscriptItem.Asked>() }
    val gradableAsked = remember(askedItems) {
        askedItems.filter {
            it.question.kind != QuestionKind.PICK &&
                it.question.kind != QuestionKind.MULTI_PICK &&
                !(it.question.kind == QuestionKind.WRITTEN && it.answer != null && it.writtenGrade == null)
        }
    }
    val answeredCount = remember(gradableAsked) { gradableAsked.count { it.answer != null } }
    val gradedCount = remember(gradableAsked) {
        gradableAsked.count { it.answer?.correct != null || it.writtenGrade != null }
    }
    val correctCount = remember(gradableAsked) {
        gradableAsked.count {
            it.answer?.correct == true || it.writtenGrade?.verdict == AnswerVerdict.CORRECT
        }
    }
    val streakDescription = remember(correctCount, gradedCount, answeredCount, gradableAsked.size, strings) {
        streakDotsDescription(
            correctCount = correctCount,
            gradedCount = gradedCount,
            answeredCount = answeredCount,
            totalChecks = gradableAsked.size,
            strings = strings,
        )
    }
    val haptics = LocalHapticFeedback.current
    var savedFocusIndex by rememberSaveable(run.runKey) { mutableStateOf(-1) }
    var focusDeck by remember(run.runKey) {
        val synced = FocusDeckState().syncWith(items, strings)
        val restored = if (savedFocusIndex in 0 until synced.totalCards) synced.jumpTo(savedFocusIndex) else synced
        mutableStateOf(restored)
    }
    LaunchedEffect(items, strings) {
        focusDeck = focusDeck.syncWith(items, strings)
    }
    LaunchedEffect(focusDeck.currentIndex, focusDeck.totalCards) {
        if (focusDeck.totalCards > 0) {
            savedFocusIndex = focusDeck.currentIndex
        }
    }

    var headerCollapsed by remember(run.runKey) { mutableStateOf(false) }
    val headerScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -8f && !headerCollapsed) {
                    headerCollapsed = true
                } else if (available.y > 8f && headerCollapsed) {
                    headerCollapsed = false
                }
                return Offset.Zero
            }
        }
    }

    AnswerVerdictHapticEffect(sessionKey = run.runKey, items = items)

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Surface(
                color = colors.surface,
                shadowElevation = if (headerCollapsed) 2.dp else 1.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                ) {
                    AnimatedVisibility(
                        visible = !headerCollapsed,
                        enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(120)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = onBackToRoadmap) {
                                Icon(Icons.Default.Close, contentDescription = strings.sessionBackToRoadmap)
                            }
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                                    .semantics { heading() },
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                SessionModeDropdown(
                                    currentMode = state.displayMode,
                                    onModeSelected = onModeSelected,
                                    allowWrittenQuestions = state.allowWrittenQuestions,
                                    onAllowWrittenQuestionsChange = onAllowWrittenQuestionsChange,
                                )
                                IconButton(
                                    onClick = onOpenTangent,
                                    modifier = Modifier.semantics { contentDescription = strings.lessonAskSideQuestionDesc },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .border(1.5.dp, colors.onSurfaceVariant, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "?",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.onSurfaceVariant,
                                            modifier = Modifier.clearAndSetSemantics {},
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .let { base ->
                                if (headerCollapsed) {
                                    base.clickable(onClickLabel = strings.lessonExpandHeaderLabel) { headerCollapsed = false }
                                } else {
                                    base
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (gradableAsked.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.semantics(mergeDescendants = true) {
                                        contentDescription = streakDescription
                                    },
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    gradableAsked.forEach { asked ->
                                        val ans = asked.answer
                                        val grade = asked.writtenGrade
                                        when {
                                            ans == null -> Surface(
                                                modifier = Modifier.size(8.dp),
                                                shape = CircleShape,
                                                color = colors.surface,
                                                border = BorderStroke(1.5.dp, colors.primary),
                                                content = {},
                                            )
                                            ans.correct == true || grade?.verdict == AnswerVerdict.CORRECT -> Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.tertiary),
                                            )
                                            grade?.verdict == AnswerVerdict.PARTIAL -> Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.secondary),
                                            )
                                            ans.correct == false || grade?.verdict == AnswerVerdict.INCORRECT -> Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.error),
                                            )
                                            else -> Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.primary),
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = strings.lessonAnsweredCount(answeredCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        if (state.displayMode == SessionDisplayMode.FOCUS && focusDeck.totalCards > 0) {
                            CompactDeckPager(
                                counterLabel = focusDeck.counterLabel,
                                counterDescription = focusCardCounterDescription(focusDeck.currentIndex, focusDeck.totalCards, strings),
                                canGoPrevious = focusDeck.canGoPrevious,
                                canGoNext = focusDeck.canGoNext,
                                onPrevious = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    focusDeck = focusDeck.goPrevious()
                                },
                                onNext = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    focusDeck = focusDeck.goNext()
                                },
                            )
                        }
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            Crossfade(
                targetState = state.displayMode,
                animationSpec = tween(150),
                modifier = Modifier.weight(1f),
                label = "LessonDisplayModeCrossfade",
            ) { mode ->
                when (mode) {
                    SessionDisplayMode.FOCUS -> FocusLessonView(
                        deck = focusDeck,
                        status = status,
                        running = state.running,
                        streamingText = state.streamingText,
                        error = state.error,
                        missingKey = state.missingKey,
                        draftQuestionId = state.draftQuestionId,
                        draftAnswer = state.draftAnswer,
                        draftThinking = state.draftThinking,
                        draftConfidence = state.draftConfidence,
                        expandedAnsweredIds = state.expandedAnsweredIds,
                        composerText = state.composerText,
                        continueLabel = strings.continueLabel,
                        onPreviousCard = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            focusDeck = focusDeck.goPrevious()
                        },
                        onNextCard = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            focusDeck = focusDeck.goNext()
                        },
                        onAnswerChange = onAnswerChange,
                        onThinkingChange = onThinkingChange,
                        onConfidenceSelect = onConfidenceSelect,
                        onSubmitAnswer = onSubmitAnswer,
                        onToggleAnsweredExpanded = onToggleAnsweredExpanded,
                        onComposerTextChange = onComposerTextChange,
                        onSendComposerMessage = onSendComposerMessage,
                        onContinue = onRetry,
                        onRetry = onRetry,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.fillMaxSize(),
                        draftSelections = state.draftSelections,
                        draftOtherText = state.draftOtherText,
                        draftLetTutorPick = state.draftLetTutorPick,
                        onToggleSelection = onToggleSelection,
                        onToggleSelectAll = onToggleSelectAll,
                        onOtherTextChange = onOtherTextChange,
                        onLetTutorPickChange = onLetTutorPickChange,
                    )

                    SessionDisplayMode.CHAT -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            TranscriptList(
                                items = items,
                                expandedAnsweredIds = state.expandedAnsweredIds,
                                onToggleAnsweredExpanded = onToggleAnsweredExpanded,
                                running = state.running,
                                streamingText = state.streamingText,
                                nestedScrollConnection = headerScrollConnection,
                                modifier = Modifier.weight(1f),
                            )
                            val showDock = !(state.running && state.streamingText.isNotBlank())
                            if (showDock) {
                                HorizontalDivider(color = colors.outlineVariant)
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                    when {
                                        state.running -> ThinkingCard()
                                        state.error != null -> ErrorPanel(
                                            message = state.error,
                                            missingKey = state.missingKey,
                                            onRetry = onRetry,
                                            onOpenSettings = onOpenSettings,
                                        )
                                        status is SessionStatus.AwaitingAnswer -> AnswerDock(
                                            question = status.question,
                                            draftQuestionId = state.draftQuestionId,
                                            draftAnswer = state.draftAnswer,
                                            draftThinking = state.draftThinking,
                                            draftConfidence = state.draftConfidence,
                                            onAnswerChange = { value -> onAnswerChange(status.question.callId, value) },
                                            onThinkingChange = { value -> onThinkingChange(status.question.callId, value) },
                                            onConfidenceSelect = { value -> onConfidenceSelect(status.question.callId, value) },
                                            onSubmit = { onSubmitAnswer(status.question) },
                                            draftSelections = state.draftSelections,
                                            draftOtherText = state.draftOtherText,
                                            draftLetTutorPick = state.draftLetTutorPick,
                                            onToggleSelection = { option -> onToggleSelection(status.question.callId, option) },
                                            onToggleSelectAll = { onToggleSelectAll(status.question.callId, status.question.options) },
                                            onOtherTextChange = { text -> onOtherTextChange(status.question.callId, text) },
                                            onLetTutorPickChange = { enabled -> onLetTutorPickChange(status.question.callId, enabled) },
                                        )
                                        status is SessionStatus.AwaitingLearner -> Composer(
                                            text = state.composerText,
                                            onTextChange = onComposerTextChange,
                                            onSend = onSendComposerMessage,
                                        )
                                        else -> ContinueButton(onClick = onRetry)
                                    }
                                }
                            }
                        }
                    }

                    SessionDisplayMode.CARDS -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            SessionCardList(
                                items = items,
                                running = state.running,
                                streamingText = state.streamingText,
                                error = state.error,
                                missingKey = state.missingKey,
                                draftQuestionId = state.draftQuestionId,
                                draftAnswer = state.draftAnswer,
                                draftThinking = state.draftThinking,
                                draftConfidence = state.draftConfidence,
                                expandedAnsweredIds = state.expandedAnsweredIds,
                                onAnswerChange = onAnswerChange,
                                onThinkingChange = onThinkingChange,
                                onConfidenceSelect = onConfidenceSelect,
                                onSubmitAnswer = onSubmitAnswer,
                                onToggleAnsweredExpanded = onToggleAnsweredExpanded,
                                onRetry = onRetry,
                                onOpenSettings = onOpenSettings,
                                nestedScrollConnection = headerScrollConnection,
                                modifier = Modifier.weight(1f),
                                draftSelections = state.draftSelections,
                                draftOtherText = state.draftOtherText,
                                draftLetTutorPick = state.draftLetTutorPick,
                                onToggleSelection = onToggleSelection,
                                onToggleSelectAll = onToggleSelectAll,
                                onOtherTextChange = onOtherTextChange,
                                onLetTutorPickChange = onLetTutorPickChange,
                            )
                            if (!state.running && state.error == null) {
                                when (status) {
                                    is SessionStatus.AwaitingLearner -> {
                                        HorizontalDivider(color = colors.outlineVariant)
                                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                            Composer(
                                                text = state.composerText,
                                                onTextChange = onComposerTextChange,
                                                onSend = onSendComposerMessage,
                                            )
                                        }
                                    }
                                    SessionStatus.NeedsTeacher -> {
                                        HorizontalDivider(color = colors.outlineVariant)
                                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                            ContinueButton(onClick = onRetry)
                                        }
                                    }
                                    is SessionStatus.AwaitingAnswer -> Unit
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.tangent.open) {
        TangentBottomSheet(
            stepTitle = stepTitle,
            tangent = state.tangent,
            onDismiss = onDismissTangent,
            onInputChange = onTangentInputChange,
            onSend = { onSendTangentQuestion(stepTitle) },
            onOpenSettings = {
                onDismissTangent()
                onOpenSettings()
            },
        )
    }
}

@Composable
internal fun AnswerVerdictHapticEffect(
    sessionKey: String,
    items: List<TranscriptItem>,
) {
    val haptics = LocalHapticFeedback.current
    val latestGraded = remember(items) {
        items.asReversed()
            .filterIsInstance<TranscriptItem.Asked>()
            .firstOrNull { it.answer?.correct != null || it.writtenGrade != null }
    }
    var seenGradedKey by remember(sessionKey) { mutableStateOf(latestGraded?.key) }

    LaunchedEffect(latestGraded?.key) {
        val current = latestGraded ?: return@LaunchedEffect
        if (current.key != seenGradedKey) {
            seenGradedKey = current.key
            val isRight = current.answer?.correct == true || current.writtenGrade?.verdict == AnswerVerdict.CORRECT
            val type = if (isRight) {
                HapticFeedbackType.LongPress
            } else {
                HapticFeedbackType.TextHandleMove
            }
            haptics.performHapticFeedback(type)
        }
    }
}
