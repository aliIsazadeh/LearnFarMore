package com.esum.learnfarmore.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.esum.learnfarmore.AppContainer
import com.esum.learnfarmore.agent.ModelClient
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.SessionStatus
import com.esum.learnfarmore.agent.TangentMessage
import com.esum.learnfarmore.agent.TangentResponder
import com.esum.learnfarmore.agent.TeacherRunner.RunState
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.friendlyError
import com.esum.learnfarmore.agent.newPracticeSession
import com.esum.learnfarmore.agent.openStepRun
import com.esum.learnfarmore.agent.pendingQuestion
import com.esum.learnfarmore.agent.plus
import com.esum.learnfarmore.agent.practiceTargets
import com.esum.learnfarmore.agent.shakyPropositionIds
import com.esum.learnfarmore.agent.status
import com.esum.learnfarmore.agent.teacherShouldRun
import com.esum.learnfarmore.agent.withAnswer
import com.esum.learnfarmore.agent.withDebriefAcknowledged
import com.esum.learnfarmore.agent.withLearnerMessage
import com.esum.learnfarmore.agent.withStepRetried
import com.esum.learnfarmore.agent.withStepRunStarted
import com.esum.learnfarmore.data.ProviderSettings
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.domain.PlanStep
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.domain.StepRun
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class SessionViewModel(
    private val sessionId: String,
    private val container: AppContainer,
    private val tangentClientFor: (ProviderSettings, String) -> ModelClient = container::modelClient,
) : ViewModel() {

    data class TangentUiState(
        val open: Boolean = false,
        val messages: List<TangentMessage> = emptyList(),
        val input: String = "",
        val loading: Boolean = false,
        val error: String? = null,
        val missingKey: Boolean = false,
    )

    data class UiState(
        val session: Session? = null,
        val running: Boolean = false,
        val streamingText: String = "",
        val error: String? = null,
        val missingKey: Boolean = false,
        val debriefing: Boolean = false,
        val debriefError: String? = null,
        val viewingRoadmap: Boolean = false,
        val forceClassicChat: Boolean = false,
        val displayMode: SessionDisplayMode = SessionDisplayMode.FOCUS,
        val allowWrittenQuestions: Boolean = false,
        val draftQuestionId: String? = null,
        val draftAnswer: String = "",
        val draftThinking: String = "",
        val draftConfidence: Confidence? = null,
        val draftSelections: Set<String> = emptySet(),
        val draftOtherText: String = "",
        val draftLetTutorPick: Boolean = false,
        val composerText: String = "",
        val expandedAnsweredIds: Set<String> = emptySet(),
        val tangent: TangentUiState = TangentUiState(),
    )

    private data class DraftState(
        val displayMode: SessionDisplayMode,
        val viewingRoadmap: Boolean = false,
        val forceClassicChat: Boolean = false,
        val draftQuestionId: String? = null,
        val draftAnswer: String = "",
        val draftThinking: String = "",
        val draftConfidence: Confidence? = null,
        val draftSelections: Set<String> = emptySet(),
        val draftOtherText: String = "",
        val draftLetTutorPick: Boolean = false,
        val composerText: String = "",
        val expandedAnsweredIds: Set<String> = emptySet(),
        val tangent: TangentUiState = TangentUiState(),
    )

    private val teacher = container.teacher
    private val initialSession = container.sessions.get(sessionId)
    private val initialSettings = container.settings.settings.value
    private val initialMode = initialSettings.defaultSessionMode
    private var tangentJob: Job? = null

    private val draftState = MutableStateFlow(
        DraftState(
            displayMode = initialMode,
            draftQuestionId = initialSession?.pendingQuestion()?.callId,
        ),
    )

    val state: StateFlow<UiState> = combine(
        container.sessions.sessions.map { all -> all.firstOrNull { it.id == sessionId } },
        teacher.states.map { it[sessionId] ?: RunState() },
        draftState,
        container.settings.settings,
    ) { session, run, draft, settings ->
        val synced = syncDraftForQuestion(draft, session?.pendingQuestion()?.callId)
        UiState(
            session = session,
            running = run.running,
            streamingText = if (run.running) run.streamingText else "",
            error = run.error,
            missingKey = run.missingKey,
            debriefing = run.debriefing,
            debriefError = run.debriefError,
            viewingRoadmap = synced.viewingRoadmap,
            forceClassicChat = synced.forceClassicChat,
            displayMode = synced.displayMode,
            allowWrittenQuestions = settings.allowWrittenQuestions,
            draftQuestionId = synced.draftQuestionId,
            draftAnswer = synced.draftAnswer,
            draftThinking = synced.draftThinking,
            draftConfidence = synced.draftConfidence,
            draftSelections = synced.draftSelections,
            draftOtherText = synced.draftOtherText,
            draftLetTutorPick = synced.draftLetTutorPick,
            composerText = synced.composerText,
            expandedAnsweredIds = synced.expandedAnsweredIds,
            tangent = synced.tangent,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        UiState(
            session = initialSession,
            running = teacher.states.value[sessionId]?.running == true,
            streamingText = teacher.states.value[sessionId]?.takeIf { it.running }?.streamingText.orEmpty(),
            debriefing = teacher.states.value[sessionId]?.debriefing == true,
            debriefError = teacher.states.value[sessionId]?.debriefError,
            displayMode = initialMode,
            allowWrittenQuestions = initialSettings.allowWrittenQuestions,
            draftQuestionId = initialSession?.pendingQuestion()?.callId,
        ),
    )

    init {
        resumeIfNeeded()
    }

    /** Continues on its own when the teacher owes the next move (API failure, app restart), so no Continue tap is needed. */
    fun resumeIfNeeded() {
        if (container.sessions.get(sessionId)?.teacherShouldRun() == true) teacher.start(sessionId)
    }

    fun setDisplayMode(mode: SessionDisplayMode) {
        draftState.update { it.copy(displayMode = mode) }
    }

    fun startOrResumeStep(step: PlanStep) {
        dismissTangent()
        draftState.update { it.copy(viewingRoadmap = false, forceClassicChat = false) }
        val current = state.value.session ?: return
        val open = current.openStepRun()
        if (open != null && open.stepId == step.id) {
            if (current.status() == SessionStatus.NeedsTeacher) {
                teacher.start(sessionId)
            }
        } else {
            teacher.start(sessionId) { it.withStepRunStarted(step, container.clock()) }
        }
    }

    fun retryStep(step: PlanStep) {
        dismissTangent()
        draftState.update { it.copy(viewingRoadmap = false, forceClassicChat = false) }
        teacher.start(sessionId) { it.withStepRetried(step, container.clock()) }
    }

    fun acknowledgeDebrief(run: StepRun) {
        dismissTangent()
        draftState.update { it.copy(viewingRoadmap = false, forceClassicChat = false) }
        teacher.updateSession(sessionId) { it.withDebriefAcknowledged(run, container.clock()) }
    }

    fun retryDebrief(run: StepRun) {
        teacher.retryDebrief(sessionId, run)
    }

    fun exitLessonToRoadmap() {
        dismissTangent()
        draftState.update { it.copy(viewingRoadmap = true, forceClassicChat = false) }
    }

    fun openTangent() {
        draftState.update { it.copy(tangent = it.tangent.copy(open = true, error = null, missingKey = false)) }
    }

    fun dismissTangent() {
        tangentJob?.cancel()
        tangentJob = null
        draftState.update { it.copy(tangent = TangentUiState()) }
    }

    fun setTangentInput(value: String) {
        draftState.update { it.copy(tangent = it.tangent.copy(input = value)) }
    }

    fun sendTangentQuestion(stepTitle: String) {
        val currentTangent = draftState.value.tangent
        if (currentTangent.loading) return
        val question = currentTangent.input.trim()
        if (question.isBlank()) return
        val session = state.value.session ?: return
        val provider = container.settings.settings.value
        val priorHistory = currentTangent.messages
        draftState.update {
            it.copy(
                tangent = it.tangent.copy(
                    messages = priorHistory + TangentMessage(isLearner = true, text = question),
                    input = "",
                    loading = true,
                    error = null,
                    missingKey = false,
                ),
            )
        }
        tangentJob = viewModelScope.launch {
            try {
                val apiKey = container.settings.activeApiKey().orEmpty()
                if (apiKey.isBlank() && provider.requiresApiKey()) {
                    draftState.update { current ->
                        if (!current.tangent.open) {
                            current
                        } else {
                            current.copy(
                                tangent = current.tangent.copy(
                                    messages = priorHistory,
                                    input = current.tangent.input.ifBlank { question },
                                    loading = false,
                                    error = "Add your API key in Settings to ask a side question.",
                                    missingKey = true,
                                ),
                            )
                        }
                    }
                    return@launch
                }
                val bgModel = provider.backgroundModel()
                val tangentReply = try {
                    TangentResponder(tangentClientFor(provider.copy(model = bgModel), apiKey)).askWithUsage(
                        stepTitle = stepTitle,
                        goal = session.goal,
                        history = priorHistory,
                        question = question,
                        language = provider.language,
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (bgModel == provider.model) throw e
                    TangentResponder(tangentClientFor(provider, apiKey)).askWithUsage(
                        stepTitle = stepTitle,
                        goal = session.goal,
                        history = priorHistory,
                        question = question,
                        language = provider.language,
                    )
                }
                container.sessions.get(sessionId)?.let { latest ->
                    container.sessions.save(latest.copy(usage = latest.usage + tangentReply.usage))
                }
                draftState.update { current ->
                    if (!current.tangent.open) {
                        current
                    } else {
                        current.copy(
                            tangent = current.tangent.copy(
                                messages = current.tangent.messages + TangentMessage(isLearner = false, text = tangentReply.text),
                                loading = false,
                                error = null,
                                missingKey = false,
                            ),
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val friendly = friendlyError(e)
                draftState.update { current ->
                    if (!current.tangent.open) {
                        current
                    } else {
                        current.copy(
                            tangent = current.tangent.copy(
                                messages = priorHistory,
                                input = current.tangent.input.ifBlank { question },
                                loading = false,
                                error = friendly.message,
                                missingKey = friendly.missingKey,
                            ),
                        )
                    }
                }
            }
        }
    }

    fun setForceClassicChat(enabled: Boolean) {
        draftState.update { it.copy(forceClassicChat = enabled, viewingRoadmap = false) }
    }

    fun startPracticeFromSession(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val graph = container.graph.graph.value
            val allSessions = container.sessions.sessions.value
            val shaky = shakyPropositionIds(allSessions)
            val fromThisSession = graph.propositions.filter { it.sessionId == sessionId }.map { it.id }
            val targets = when {
                fromThisSession.any { it in shaky } -> fromThisSession.filter { it in shaky }.take(4)
                fromThisSession.isNotEmpty() -> fromThisSession.take(4)
                else -> graph.practiceTargets()
            }
            if (targets.isEmpty()) return@launch
            val practice = newPracticeSession(
                id = Uuid.random().toString(),
                targetIds = targets,
                graph = graph,
                now = container.clock(),
            )
            container.sessions.save(practice)
            onCreated(practice.id)
        }
    }

    fun setDraftAnswer(questionId: String, value: String) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            val isDontKnow = value.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)
            synced.copy(
                draftAnswer = value,
                draftConfidence = if (isDontKnow) null else synced.draftConfidence,
                draftSelections = if (isDontKnow) emptySet() else synced.draftSelections,
            )
        }
    }

    fun toggleDraftSelection(questionId: String, option: String) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            val next = if (option in synced.draftSelections) {
                synced.draftSelections - option
            } else {
                synced.draftSelections + option
            }
            val clearedDontKnow = if (synced.draftAnswer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)) {
                ""
            } else {
                synced.draftAnswer
            }
            synced.copy(
                draftAnswer = clearedDontKnow,
                draftSelections = next,
                draftLetTutorPick = false,
            )
        }
    }

    fun toggleSelectAllDraftOptions(questionId: String, options: List<String>) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            val allSelected = options.isNotEmpty() && options.all { it in synced.draftSelections }
            val next = if (allSelected) emptySet() else options.toSet()
            val clearedDontKnow = if (synced.draftAnswer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)) {
                ""
            } else {
                synced.draftAnswer
            }
            synced.copy(
                draftAnswer = clearedDontKnow,
                draftSelections = next,
                draftLetTutorPick = false,
            )
        }
    }

    fun setDraftOtherText(questionId: String, value: String) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            synced.copy(
                draftOtherText = value,
                draftLetTutorPick = if (value.isNotBlank()) false else synced.draftLetTutorPick,
            )
        }
    }

    fun setDraftLetTutorPick(questionId: String, enabled: Boolean) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            synced.copy(
                draftLetTutorPick = enabled,
                draftSelections = if (enabled) emptySet() else synced.draftSelections,
                draftOtherText = if (enabled) "" else synced.draftOtherText,
            )
        }
    }

    fun setAllowWrittenQuestions(enabled: Boolean) {
        viewModelScope.launch {
            container.settings.setAllowWrittenQuestions(enabled)
        }
    }

    fun setDraftThinking(questionId: String, value: String) {
        draftState.update { syncDraftForQuestion(it, questionId).copy(draftThinking = value) }
    }

    fun setDraftConfidence(questionId: String, value: Confidence) {
        draftState.update { syncDraftForQuestion(it, questionId).copy(draftConfidence = value) }
    }

    fun setComposerText(value: String) {
        draftState.update { it.copy(composerText = value) }
    }

    fun toggleAnsweredExpanded(key: String) {
        draftState.update { current ->
            val updated = if (key in current.expandedAnsweredIds) {
                current.expandedAnsweredIds - key
            } else {
                current.expandedAnsweredIds + key
            }
            current.copy(expandedAnsweredIds = updated)
        }
    }

    fun submitDraftAnswer(question: Question) {
        val synced = syncDraftForQuestion(draftState.value, question.callId)
        val thinkingText = synced.draftThinking.trim()
        val learnerAnswer: LearnerAnswer = when (question.kind) {
            QuestionKind.CHOICE, QuestionKind.WRITTEN -> {
                val answerText = synced.draftAnswer.trim()
                if (answerText.isBlank()) return
                val isDontKnow = answerText.equals(TeacherTools.DONT_KNOW, ignoreCase = true)
                val confidence = if (isDontKnow) Confidence.GUESS else synced.draftConfidence ?: return
                LearnerAnswer(
                    answer = if (isDontKnow) TeacherTools.DONT_KNOW else answerText,
                    thinking = thinkingText,
                    confidence = confidence,
                )
            }
            QuestionKind.MULTI_CHOICE -> {
                val isDontKnow = synced.draftAnswer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)
                if (isDontKnow) {
                    LearnerAnswer(
                        answer = TeacherTools.DONT_KNOW,
                        thinking = thinkingText,
                        confidence = Confidence.GUESS,
                    )
                } else {
                    val ordered = question.options.filter { it in synced.draftSelections }
                    if (ordered.isEmpty()) return
                    val confidence = synced.draftConfidence ?: return
                    LearnerAnswer(
                        answer = ordered.joinToString(", "),
                        thinking = thinkingText,
                        confidence = confidence,
                        selections = ordered,
                    )
                }
            }
            QuestionKind.PICK -> {
                val answerText = synced.draftAnswer.trim()
                if (answerText.isBlank()) return
                LearnerAnswer(
                    answer = answerText,
                    thinking = thinkingText,
                    confidence = null,
                    selections = listOf(answerText),
                )
            }
            QuestionKind.MULTI_PICK -> {
                if (synced.draftLetTutorPick) {
                    LearnerAnswer(
                        answer = "Not sure — tutor will pick",
                        thinking = thinkingText,
                        confidence = null,
                        letTutorPick = true,
                    )
                } else {
                    val ordered = question.options.filter { it in synced.draftSelections }
                    val other = synced.draftOtherText.trim()
                    if (ordered.isEmpty() && other.isBlank()) return
                    val parts = buildList {
                        addAll(ordered)
                        if (other.isNotBlank()) add(other)
                    }
                    LearnerAnswer(
                        answer = parts.joinToString(", "),
                        thinking = thinkingText,
                        confidence = null,
                        selections = ordered,
                        other = other,
                    )
                }
            }
        }
        draftState.update {
            it.copy(
                draftQuestionId = null,
                draftAnswer = "",
                draftThinking = "",
                draftConfidence = null,
                draftSelections = emptySet(),
                draftOtherText = "",
                draftLetTutorPick = false,
            )
        }
        answer(question, learnerAnswer)
    }

    fun sendComposerMessage() {
        val text = draftState.value.composerText.trim()
        if (text.isBlank()) return
        draftState.update { it.copy(composerText = "") }
        send(text)
    }

    fun answer(question: Question, answer: LearnerAnswer) {
        val now = container.clock()
        val current = state.value.session ?: container.sessions.get(sessionId)
        val preview = current?.withAnswer(question, answer, container.json, now)
        if (preview != null && !preview.teacherShouldRun()) {
            teacher.updateSession(sessionId) { session ->
                session.withAnswer(question, answer, container.json, now)
            }
        } else {
            teacher.start(sessionId) { session ->
                session.withAnswer(question, answer, container.json, now)
            }
        }
    }

    fun send(text: String) = teacher.start(sessionId) { session -> session.withLearnerMessage(text, container.clock()) }

    fun retry() = teacher.start(sessionId)

    private fun syncDraftForQuestion(draft: DraftState, questionId: String?): DraftState =
        if (draft.draftQuestionId == questionId) {
            draft
        } else {
            draft.copy(
                draftQuestionId = questionId,
                draftAnswer = "",
                draftThinking = "",
                draftConfidence = null,
                draftSelections = emptySet(),
                draftOtherText = "",
                draftLetTutorPick = false,
            )
        }
}
