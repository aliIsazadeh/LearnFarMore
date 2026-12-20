package com.esum.learnfarmore.ui.session

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.esum.learnfarmore.AppContainer
import com.esum.learnfarmore.agent.LessonStage
import com.esum.learnfarmore.agent.isPractice
import com.esum.learnfarmore.agent.lessonStage
import com.esum.learnfarmore.domain.PlanStep
import com.esum.learnfarmore.domain.StepRun
import com.esum.learnfarmore.ui.i18n.LocalStrings
import com.esum.learnfarmore.ui.lesson.DebriefScene
import com.esum.learnfarmore.ui.lesson.LessonScene
import com.esum.learnfarmore.ui.roadmap.RoadmapScene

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
