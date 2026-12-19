package com.esum.learnfarmore.ui.lesson

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.AnswerVerdict
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.SessionStatus
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.displayOptions
import com.esum.learnfarmore.agent.status
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.domain.StepRun
import com.esum.learnfarmore.ui.accessibility.focusCardCounterDescription
import com.esum.learnfarmore.ui.accessibility.streakDotsDescription
import com.esum.learnfarmore.ui.components.RichText
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.session.AnswerDock
import com.esum.learnfarmore.ui.session.AnswerFeedbackBanner
import com.esum.learnfarmore.ui.session.Composer
import com.esum.learnfarmore.ui.session.ContinueButton
import com.esum.learnfarmore.ui.session.SessionViewModel
import com.esum.learnfarmore.ui.session.TranscriptItem
import com.esum.learnfarmore.ui.session.TranscriptList
import com.esum.learnfarmore.ui.session.components.AnsweredQuestionCard
import com.esum.learnfarmore.ui.session.components.ErrorPanel
import com.esum.learnfarmore.ui.session.components.GraphAddedBanner
import com.esum.learnfarmore.ui.session.components.LearnerMessageCard
import com.esum.learnfarmore.ui.session.components.MultiPickExtras
import com.esum.learnfarmore.ui.session.components.MultiSelectChoicesColumn
import com.esum.learnfarmore.ui.session.components.QuestionChoicesColumn
import com.esum.learnfarmore.ui.session.components.SessionCardList
import com.esum.learnfarmore.ui.session.components.SessionModeDropdown
import com.esum.learnfarmore.ui.session.components.StreamingTeacherBlock
import com.esum.learnfarmore.ui.session.components.ThinkingCard
import com.esum.learnfarmore.ui.session.components.WrittenQuestionInput
import com.esum.learnfarmore.ui.session.confidenceLabel
import com.esum.learnfarmore.ui.session.purposeLabel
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TangentBottomSheet(
    stepTitle: String,
    tangent: SessionViewModel.TangentUiState,
    onDismiss: () -> Unit,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.onSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.tangentTitle,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = strings.tangentSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = strings.tangentCloseDesc)
                }
            }

            if (tangent.messages.isEmpty() && !tangent.loading) {
                Text(
                    text = strings.tangentEmptyPrompt(stepTitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(tangent.messages) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isLearner) Arrangement.End else Arrangement.Start,
                        ) {
                            Surface(
                                modifier = Modifier.widthIn(max = 300.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = if (msg.isLearner) colors.primaryContainer else colors.surfaceVariant,
                                contentColor = if (msg.isLearner) colors.onPrimaryContainer else colors.onSurfaceVariant,
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (tangent.loading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                    Text(
                        text = strings.sessionThinking,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            tangent.error?.let { errorText ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (tangent.missingKey) {
                            TextButton(onClick = onOpenSettings) {
                                Text(strings.openSettings)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = tangent.input,
                    onValueChange = onInputChange,
                    enabled = !tangent.loading,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(strings.tangentPlaceholder) },
                    maxLines = 3,
                    shape = RoundedCornerShape(20.dp),
                )
                IconButton(
                    onClick = onSend,
                    enabled = tangent.input.isNotBlank() && !tangent.loading,
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.tangentSendDesc)
                }
            }
        }
    }
}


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
        val buttonLabel = if (isUngradedPick) "Continue$countSuffix" else "Submit Answer$countSuffix"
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

@Composable
private fun FocusCardBody(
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
