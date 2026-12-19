package com.esum.learnfarmore.ui.session

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.esum.learnfarmore.AppContainer
import com.esum.learnfarmore.agent.LessonStage
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.QuestionPurpose
import com.esum.learnfarmore.agent.SessionStatus
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.displayOptions
import com.esum.learnfarmore.agent.isPractice
import com.esum.learnfarmore.agent.lessonStage
import com.esum.learnfarmore.agent.status
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.PlanStep
import com.esum.learnfarmore.domain.StepRun
import com.esum.learnfarmore.domain.StepStatus
import com.esum.learnfarmore.ui.accessibility.focusCardCounterDescription
import com.esum.learnfarmore.ui.components.RichText
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.i18n.StringsEn
import com.esum.learnfarmore.ui.i18n.displayAnswerOption
import com.esum.learnfarmore.ui.lesson.AnswerVerdictHapticEffect
import com.esum.learnfarmore.ui.lesson.CompactDeckPager
import com.esum.learnfarmore.ui.lesson.DebriefScene
import com.esum.learnfarmore.ui.lesson.FocusDeckState
import com.esum.learnfarmore.ui.lesson.FocusLessonView
import com.esum.learnfarmore.ui.lesson.LessonScene
import com.esum.learnfarmore.ui.lesson.goNext
import com.esum.learnfarmore.ui.lesson.goPrevious
import com.esum.learnfarmore.ui.lesson.jumpTo
import com.esum.learnfarmore.ui.lesson.syncWith
import com.esum.learnfarmore.ui.roadmap.RoadmapScene
import com.esum.learnfarmore.ui.session.components.AnsweredQuestionCard
import com.esum.learnfarmore.ui.session.components.ErrorPanel
import com.esum.learnfarmore.ui.session.components.GraphAddedBanner
import com.esum.learnfarmore.ui.session.components.MultiPickExtras
import com.esum.learnfarmore.ui.session.components.MultiSelectChoicesColumn
import com.esum.learnfarmore.ui.session.components.SessionCardList
import com.esum.learnfarmore.ui.session.components.SessionModeDropdown
import com.esum.learnfarmore.ui.session.components.StreamingTeacherBlock
import com.esum.learnfarmore.ui.session.components.ThinkingCard
import com.esum.learnfarmore.ui.session.components.WrittenQuestionInput
import kotlin.math.roundToInt

private sealed interface SessionSceneTarget {
    data object Classic : SessionSceneTarget
    data object Roadmap : SessionSceneTarget
    data class Lesson(val run: StepRun) : SessionSceneTarget
    data class Debrief(val run: StepRun) : SessionSceneTarget
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(
    sessionId: String,
    container: AppContainer,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTrail: (String) -> Unit,
    onOpenGraph: () -> Unit = {},
    onOpenSession: (String) -> Unit = {},
) {
    val viewModel = viewModel(key = sessionId) { SessionViewModel(sessionId, container) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.resumeIfNeeded() }
    val state by viewModel.state.collectAsState()
    val graph by container.graph.graph.collectAsState()
    val session = state.session
    val strings = LocalStrings.current

    if (session == null) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                SessionCollapsibleHeader(
                    goal = "",
                    hasSession = false,
                    plan = emptyList(),
                    displayMode = state.displayMode,
                    collapsed = false,
                    showRoadmapAction = false,
                    onBack = onBack,
                    onOpenTrail = {},
                    onBackToRoadmap = {},
                    onModeSelected = viewModel::setDisplayMode,
                    onExpandHeader = {},
                )
            },
        ) { padding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(strings.sessionNotFound)
            }
        }
        return
    }

    val stage = remember(session) { session.lessonStage() }
    val sceneTarget = when {
        session.isPractice() || state.forceClassicChat ||
            stage is LessonStage.Probing || stage is LessonStage.Planning -> SessionSceneTarget.Classic
        state.viewingRoadmap -> SessionSceneTarget.Roadmap
        stage is LessonStage.InStep -> SessionSceneTarget.Lesson(stage.run)
        stage is LessonStage.Debrief -> SessionSceneTarget.Debrief(stage.run)
        else -> SessionSceneTarget.Roadmap
    }

    AnimatedContent(
        targetState = sceneTarget,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
        contentKey = { target ->
            when (target) {
                SessionSceneTarget.Classic -> "classic"
                SessionSceneTarget.Roadmap -> "roadmap"
                is SessionSceneTarget.Lesson -> "lesson-${target.run.runKey}"
                is SessionSceneTarget.Debrief -> "debrief-${target.run.runKey}"
            }
        },
        label = "SessionStageTransition",
    ) { target ->
        when (target) {
            SessionSceneTarget.Roadmap -> RoadmapScene(
                session = session,
                json = container.json,
                canPractice = graph.propositions.isNotEmpty(),
                onBack = onBack,
                onOpenClassicChat = { viewModel.setForceClassicChat(true) },
                onOpenTrail = { onOpenTrail(sessionId) },
                onContinueStep = viewModel::startOrResumeStep,
                onRetryStep = viewModel::retryStep,
                onPracticeShaky = { viewModel.startPracticeFromSession(onOpenSession) },
            )

            is SessionSceneTarget.Lesson -> LessonScene(
                session = session,
                run = target.run,
                state = state,
                json = container.json,
                onBackToRoadmap = viewModel::exitLessonToRoadmap,
                onModeSelected = viewModel::setDisplayMode,
                onAnswerChange = viewModel::setDraftAnswer,
                onThinkingChange = viewModel::setDraftThinking,
                onConfidenceSelect = viewModel::setDraftConfidence,
                onSubmitAnswer = viewModel::submitDraftAnswer,
                onToggleAnsweredExpanded = viewModel::toggleAnsweredExpanded,
                onComposerTextChange = viewModel::setComposerText,
                onSendComposerMessage = viewModel::sendComposerMessage,
                onRetry = viewModel::retry,
                onOpenSettings = onOpenSettings,
                onOpenTangent = viewModel::openTangent,
                onDismissTangent = viewModel::dismissTangent,
                onTangentInputChange = viewModel::setTangentInput,
                onSendTangentQuestion = viewModel::sendTangentQuestion,
                onToggleSelection = viewModel::toggleDraftSelection,
                onToggleSelectAll = viewModel::toggleSelectAllDraftOptions,
                onOtherTextChange = viewModel::setDraftOtherText,
                onLetTutorPickChange = viewModel::setDraftLetTutorPick,
                onAllowWrittenQuestionsChange = viewModel::setAllowWrittenQuestions,
            )

            is SessionSceneTarget.Debrief -> DebriefScene(
                session = session,
                run = target.run,
                graph = graph,
                json = container.json,
                debriefing = state.debriefing,
                debriefError = state.debriefError,
                onContinue = { viewModel.acknowledgeDebrief(target.run) },
                onRetryStep = {
                    val step = session.plan.firstOrNull { it.id == target.run.stepId }
                        ?: PlanStep(target.run.stepId, target.run.stepTitle.ifBlank { target.run.stepId })
                    viewModel.retryStep(step)
                },
                onRetryDebrief = { viewModel.retryDebrief(target.run) },
                onBackToRoadmap = viewModel::exitLessonToRoadmap,
                onOpenGraph = onOpenGraph,
            )

            SessionSceneTarget.Classic -> ClassicSessionScaffold(
                sessionId = sessionId,
                session = session,
                state = state,
                viewModel = viewModel,
                json = container.json,
                showRoadmapAction = !session.isPractice() && session.plan.isNotEmpty(),
                onBack = if (state.forceClassicChat) { { viewModel.setForceClassicChat(false) } } else onBack,
                onOpenSettings = onOpenSettings,
                onOpenTrail = { onOpenTrail(sessionId) },
                onBackToRoadmap = { viewModel.setForceClassicChat(false) },
            )
        }
    }
}

@Composable
private fun ClassicSessionScaffold(
    sessionId: String,
    session: com.esum.learnfarmore.domain.Session,
    state: SessionViewModel.UiState,
    viewModel: SessionViewModel,
    json: kotlinx.serialization.json.Json,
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
private fun SessionCollapsibleHeader(
    goal: String,
    hasSession: Boolean,
    plan: List<PlanStep>,
    displayMode: SessionDisplayMode,
    collapsed: Boolean,
    showRoadmapAction: Boolean,
    focusDeck: FocusDeckState? = null,
    onPreviousCard: () -> Unit = {},
    onNextCard: () -> Unit = {},
    onBack: () -> Unit,
    onOpenTrail: () -> Unit,
    onBackToRoadmap: () -> Unit,
    onModeSelected: (SessionDisplayMode) -> Unit,
    onExpandHeader: () -> Unit,
    allowWrittenQuestions: Boolean = false,
    onAllowWrittenQuestionsChange: ((Boolean) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val fraction = planProgressFraction(plan)
    val percentage = (fraction * 100f).roundToInt()
    val showDeckPager = hasSession && focusDeck != null && focusDeck.totalCards > 0

    Surface(
        color = colors.surface.copy(alpha = 0.96f),
        shadowElevation = if (collapsed) 2.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            AnimatedVisibility(
                visible = !collapsed || !hasSession,
                enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.back,
                            tint = colors.onSurface,
                        )
                    }
                    Text(
                        text = goal,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                    )
                    if (hasSession) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            SessionModeDropdown(
                                currentMode = displayMode,
                                onModeSelected = onModeSelected,
                                allowWrittenQuestions = allowWrittenQuestions,
                                onAllowWrittenQuestionsChange = onAllowWrittenQuestionsChange,
                            )
                            if (showRoadmapAction) {
                                TextButton(
                                    onClick = onBackToRoadmap,
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                ) {
                                    Text(
                                        text = strings.sessionRoadmap,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                            TextButton(
                                onClick = onOpenTrail,
                                contentPadding = PaddingValues(horizontal = 6.dp),
                            ) {
                                Text(
                                    text = strings.sessionTrail,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    } else {
                        Box(modifier = Modifier.size(48.dp))
                    }
                }
            }

            if (hasSession && plan.isNotEmpty()) {
                if (collapsed) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onExpandHeader)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50)),
                            color = colors.primary,
                            trackColor = colors.secondaryContainer,
                        )
                        Text(
                            text = strings.percentFormatted(percentage),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                        )
                        if (showDeckPager) {
                            CompactDeckPager(
                                counterLabel = focusDeck.counterLabel,
                                counterDescription = focusCardCounterDescription(focusDeck.currentIndex, focusDeck.totalCards, strings),
                                canGoPrevious = focusDeck.canGoPrevious,
                                canGoNext = focusDeck.canGoNext,
                                onPrevious = onPreviousCard,
                                onNext = onNextCard,
                            )
                        }
                    }
                } else {
                    PlanProgressHeader(
                        plan = plan,
                        fraction = fraction,
                        percentage = percentage,
                        focusDeck = if (showDeckPager) focusDeck else null,
                        onPreviousCard = onPreviousCard,
                        onNextCard = onNextCard,
                    )
                }
            } else if (hasSession && (collapsed || showDeckPager)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { base -> if (collapsed) base.clickable(onClick = onExpandHeader) else base }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (collapsed) {
                        Text(
                            text = strings.percentFormatted(percentage),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                        )
                    } else {
                        Box(modifier = Modifier.weight(1f))
                    }
                    if (showDeckPager) {
                        CompactDeckPager(
                            counterLabel = focusDeck.counterLabel,
                            counterDescription = focusCardCounterDescription(focusDeck.currentIndex, focusDeck.totalCards, strings),
                            canGoPrevious = focusDeck.canGoPrevious,
                            canGoNext = focusDeck.canGoNext,
                            onPrevious = onPreviousCard,
                            onNext = onNextCard,
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant)
        }
    }
}

@Composable
private fun PlanProgressHeader(
    plan: List<PlanStep>,
    fraction: Float,
    percentage: Int,
    focusDeck: FocusDeckState? = null,
    onPreviousCard: () -> Unit = {},
    onNextCard: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val activeIndex = plan.indexOfFirst { it.status == StepStatus.ACTIVE }
    val doneCount = plan.count { it.status == StepStatus.DONE }
    val stepLabel = when {
        activeIndex >= 0 -> strings.sessionStepOfTotalWithTitle(activeIndex + 1, plan.size, plan[activeIndex].title)
        doneCount == plan.size -> strings.sessionCompletedSteps(plan.size, plan.size)
        else -> strings.sessionStepOfTotal(doneCount.coerceAtLeast(1), plan.size)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = strings.percentFormatted(percentage),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary,
                )
                if (focusDeck != null) {
                    CompactDeckPager(
                        counterLabel = focusDeck.counterLabel,
                        counterDescription = focusCardCounterDescription(focusDeck.currentIndex, focusDeck.totalCards, strings),
                        canGoPrevious = focusDeck.canGoPrevious,
                        canGoNext = focusDeck.canGoNext,
                        onPrevious = onPreviousCard,
                        onNext = onNextCard,
                    )
                }
            }
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50)),
            color = colors.primary,
            trackColor = colors.secondaryContainer,
        )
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

@Composable
internal fun TranscriptList(
    items: List<TranscriptItem>,
    expandedAnsweredIds: Set<String>,
    onToggleAnsweredExpanded: (String) -> Unit,
    running: Boolean = false,
    streamingText: String = "",
    nestedScrollConnection: NestedScrollConnection? = null,
    modifier: Modifier = Modifier,
) {
    val visibleItems = remember(items) {
        var seenPending = false
        items.filter { item ->
            if (item is TranscriptItem.Asked && item.answer == null) {
                if (seenPending) false else true.also { seenPending = true }
            } else {
                true
            }
        }
    }
    val listState = rememberLazyListState()
    val hasStreaming = running && streamingText.isNotBlank()
    val totalCount = visibleItems.size + if (hasStreaming) 1 else 0
    val isNearBottom by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount == 0 || lastVisible >= info.totalItemsCount - 2
        }
    }
    LaunchedEffect(visibleItems.size, hasStreaming) {
        if (totalCount > 0 && isNearBottom) listState.animateScrollToItem(totalCount - 1)
    }
    LaunchedEffect(streamingText.length) {
        if (hasStreaming && totalCount > 0 && isNearBottom) {
            listState.scrollToItem(totalCount - 1, Int.MAX_VALUE)
        }
    }
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .let { if (nestedScrollConnection != null) it.nestedScroll(nestedScrollConnection) else it },
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(visibleItems, key = { it.key }) { item ->
            when (item) {
                is TranscriptItem.Learner -> LearnerBubble(item.text)
                is TranscriptItem.Teacher -> RichText(
                    text = item.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                is TranscriptItem.Asked -> {
                    val answer = item.answer
                    if (answer != null) {
                        val checkingWritten = running &&
                            item.question.kind == QuestionKind.WRITTEN &&
                            item.writtenGrade == null
                        AnsweredQuestionCard(
                            question = item.question,
                            answer = answer,
                            expanded = item.key in expandedAnsweredIds,
                            onToggleExpand = { onToggleAnsweredExpanded(item.key) },
                            writtenGrade = item.writtenGrade,
                            isCheckingAnswer = checkingWritten,
                        )
                    } else {
                        PendingChatQuestionCard(item.question)
                    }
                }
                is TranscriptItem.Recorded -> GraphAddedBanner(item.statement)
            }
        }
        if (hasStreaming) {
            item(key = "streaming-teacher") {
                StreamingTeacherBlock(streamingText)
            }
        }
    }
}

@Composable
private fun LearnerBubble(text: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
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
private fun PendingChatQuestionCard(question: Question) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = purposeLabel(question.purpose, strings).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
            )
            RichText(
                text = question.prompt,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
        }
    }
}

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

internal fun optionsWithDontKnow(options: List<String>): List<String> {
    if (options.isEmpty()) return emptyList()
    return if (TeacherTools.DONT_KNOW in options) options else options + TeacherTools.DONT_KNOW
}

internal fun purposeLabel(purpose: QuestionPurpose, strings: AppStrings = StringsEn): String =
    strings.purposeLabel(purpose)

internal fun confidenceLabel(confidence: Confidence, strings: AppStrings = StringsEn): String =
    strings.confidenceLabel(confidence)

internal fun planProgressFraction(plan: List<PlanStep>): Float =
    if (plan.isEmpty()) 0f else plan.count { it.status == StepStatus.DONE } / plan.size.toFloat()
