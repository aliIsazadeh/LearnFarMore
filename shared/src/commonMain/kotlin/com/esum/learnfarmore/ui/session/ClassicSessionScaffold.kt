package com.esum.learnfarmore.ui.session

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.SessionStatus
import com.esum.learnfarmore.agent.status
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.lesson.AnswerVerdictHapticEffect
import com.esum.learnfarmore.ui.lesson.FocusDeckState
import com.esum.learnfarmore.ui.lesson.FocusLessonView
import com.esum.learnfarmore.ui.lesson.goNext
import com.esum.learnfarmore.ui.lesson.goPrevious
import com.esum.learnfarmore.ui.lesson.jumpTo
import com.esum.learnfarmore.ui.lesson.syncWith
import com.esum.learnfarmore.ui.session.components.ErrorPanel
import com.esum.learnfarmore.ui.session.components.SessionCardList
import com.esum.learnfarmore.ui.session.components.ThinkingCard
import kotlinx.serialization.json.Json

@Composable
internal fun ClassicSessionScaffold(
    sessionId: String,
    session: Session,
    state: SessionViewModel.UiState,
    viewModel: SessionViewModel,
    json: Json,
    showRoadmapAction: Boolean,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTrail: () -> Unit,
    onBackToRoadmap: () -> Unit,
) {
    var headerCollapsed by remember(sessionId) { mutableStateOf(false) }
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
    val strings = LocalStrings.current
    val haptics = LocalHapticFeedback.current
    val items = remember(session.messages) { session.transcript(json) }
    val status = remember(session) { session.status() }
    val summary = remember(session, items, strings) { session.summary(items, strings) }
    val error = state.error

    var savedFocusIndex by rememberSaveable(sessionId) { mutableStateOf(-1) }
    var focusDeck by remember(sessionId) {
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SessionCollapsibleHeader(
                goal = session.goal,
                hasSession = true,
                plan = session.plan,
                displayMode = state.displayMode,
                collapsed = headerCollapsed,
                showRoadmapAction = showRoadmapAction,
                focusDeck = if (state.displayMode == SessionDisplayMode.FOCUS) focusDeck else null,
                onPreviousCard = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    focusDeck = focusDeck.goPrevious()
                },
                onNextCard = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    focusDeck = focusDeck.goNext()
                },
                onBack = onBack,
                onOpenTrail = onOpenTrail,
                onBackToRoadmap = onBackToRoadmap,
                onModeSelected = viewModel::setDisplayMode,
                onExpandHeader = { headerCollapsed = false },
                allowWrittenQuestions = state.allowWrittenQuestions,
                onAllowWrittenQuestionsChange = viewModel::setAllowWrittenQuestions,
            )
        },
    ) { padding ->
        AnswerVerdictHapticEffect(sessionKey = sessionId, items = items)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            summary?.let { SessionSummaryStrip(it) }
            Crossfade(
                targetState = state.displayMode,
                animationSpec = tween(150),
                modifier = Modifier.weight(1f),
                label = "SessionDisplayModeCrossfade",
            ) { mode ->
                when (mode) {
                    SessionDisplayMode.FOCUS -> FocusLessonView(
                        deck = focusDeck,
                        status = status,
                        running = state.running,
                        streamingText = state.streamingText,
                        error = error,
                        missingKey = state.missingKey,
                        draftQuestionId = state.draftQuestionId,
                        draftAnswer = state.draftAnswer,
                        draftThinking = state.draftThinking,
                        draftConfidence = state.draftConfidence,
                        expandedAnsweredIds = state.expandedAnsweredIds,
                        composerText = state.composerText,
                        continueLabel = if (showRoadmapAction) strings.sessionBackToRoadmap else strings.continueLabel,
                        onPreviousCard = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            focusDeck = focusDeck.goPrevious()
                        },
                        onNextCard = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            focusDeck = focusDeck.goNext()
                        },
                        onAnswerChange = viewModel::setDraftAnswer,
                        onThinkingChange = viewModel::setDraftThinking,
                        onConfidenceSelect = viewModel::setDraftConfidence,
                        onSubmitAnswer = viewModel::submitDraftAnswer,
                        onToggleAnsweredExpanded = viewModel::toggleAnsweredExpanded,
                        onComposerTextChange = viewModel::setComposerText,
                        onSendComposerMessage = viewModel::sendComposerMessage,
                        onContinue = if (showRoadmapAction) onBackToRoadmap else viewModel::retry,
                        onRetry = viewModel::retry,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.fillMaxSize(),
                        draftSelections = state.draftSelections,
                        draftOtherText = state.draftOtherText,
                        draftLetTutorPick = state.draftLetTutorPick,
                        onToggleSelection = viewModel::toggleDraftSelection,
                        onToggleSelectAll = viewModel::toggleSelectAllDraftOptions,
                        onOtherTextChange = viewModel::setDraftOtherText,
                        onLetTutorPickChange = viewModel::setDraftLetTutorPick,
                    )

                    SessionDisplayMode.CHAT -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            TranscriptList(
                                items = items,
                                expandedAnsweredIds = state.expandedAnsweredIds,
                                onToggleAnsweredExpanded = viewModel::toggleAnsweredExpanded,
                                running = state.running,
                                streamingText = state.streamingText,
                                nestedScrollConnection = headerScrollConnection,
                                modifier = Modifier.weight(1f),
                            )
                            val showDock = !(state.running && state.streamingText.isNotBlank())
                            if (showDock) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                    when {
                                        state.running -> ThinkingCard()
                                        error != null -> ErrorPanel(
                                            message = error,
                                            missingKey = state.missingKey,
                                            onRetry = viewModel::retry,
                                            onOpenSettings = onOpenSettings,
                                        )
                                        status is SessionStatus.AwaitingAnswer -> AnswerDock(
                                            question = status.question,
                                            draftQuestionId = state.draftQuestionId,
                                            draftAnswer = state.draftAnswer,
                                            draftThinking = state.draftThinking,
                                            draftConfidence = state.draftConfidence,
                                            onAnswerChange = { value ->
                                                viewModel.setDraftAnswer(status.question.callId, value)
                                            },
                                            onThinkingChange = { value ->
                                                viewModel.setDraftThinking(status.question.callId, value)
                                            },
                                            onConfidenceSelect = { value ->
                                                viewModel.setDraftConfidence(status.question.callId, value)
                                            },
                                            onSubmit = { viewModel.submitDraftAnswer(status.question) },
                                            draftSelections = state.draftSelections,
                                            draftOtherText = state.draftOtherText,
                                            draftLetTutorPick = state.draftLetTutorPick,
                                            onToggleSelection = { option ->
                                                viewModel.toggleDraftSelection(status.question.callId, option)
                                            },
                                            onToggleSelectAll = {
                                                viewModel.toggleSelectAllDraftOptions(status.question.callId, status.question.options)
                                            },
                                            onOtherTextChange = { text ->
                                                viewModel.setDraftOtherText(status.question.callId, text)
                                            },
                                            onLetTutorPickChange = { enabled ->
                                                viewModel.setDraftLetTutorPick(status.question.callId, enabled)
                                            },
                                        )
                                        status is SessionStatus.AwaitingLearner -> Composer(
                                            text = state.composerText,
                                            onTextChange = viewModel::setComposerText,
                                            onSend = viewModel::sendComposerMessage,
                                        )
                                        showRoadmapAction -> BackToRoadmapButton(onClick = onBackToRoadmap)
                                        else -> ContinueButton(onClick = viewModel::retry)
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
                                error = error,
                                missingKey = state.missingKey,
                                draftQuestionId = state.draftQuestionId,
                                draftAnswer = state.draftAnswer,
                                draftThinking = state.draftThinking,
                                draftConfidence = state.draftConfidence,
                                expandedAnsweredIds = state.expandedAnsweredIds,
                                onAnswerChange = viewModel::setDraftAnswer,
                                onThinkingChange = viewModel::setDraftThinking,
                                onConfidenceSelect = viewModel::setDraftConfidence,
                                onSubmitAnswer = viewModel::submitDraftAnswer,
                                onToggleAnsweredExpanded = viewModel::toggleAnsweredExpanded,
                                onRetry = viewModel::retry,
                                onOpenSettings = onOpenSettings,
                                nestedScrollConnection = headerScrollConnection,
                                modifier = Modifier.weight(1f),
                                draftSelections = state.draftSelections,
                                draftOtherText = state.draftOtherText,
                                draftLetTutorPick = state.draftLetTutorPick,
                                onToggleSelection = viewModel::toggleDraftSelection,
                                onToggleSelectAll = viewModel::toggleSelectAllDraftOptions,
                                onOtherTextChange = viewModel::setDraftOtherText,
                                onLetTutorPickChange = viewModel::setDraftLetTutorPick,
                            )
                            if (!state.running && error == null) {
                                when (status) {
                                    is SessionStatus.AwaitingLearner -> {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                            Composer(
                                                text = state.composerText,
                                                onTextChange = viewModel::setComposerText,
                                                onSend = viewModel::sendComposerMessage,
                                            )
                                        }
                                    }
                                    SessionStatus.NeedsTeacher -> {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                            if (showRoadmapAction) {
                                                BackToRoadmapButton(onClick = onBackToRoadmap)
                                            } else {
                                                ContinueButton(onClick = viewModel::retry)
                                            }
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
}

@Composable
private fun BackToRoadmapButton(onClick: () -> Unit) {
    val strings = LocalStrings.current
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(strings.sessionBackToRoadmap)
    }
}

@Composable
internal fun ContinueButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(strings.continueLabel)
    }
}
