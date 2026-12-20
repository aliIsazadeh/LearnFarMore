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
import com.esum.learnfarmore.agent.TeacherRunner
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
import com.esum.learnfarmore.agent.withTrailingLeakedQuestionDropped
import com.esum.learnfarmore.data.GraphRepository
import com.esum.learnfarmore.data.ProviderSettings
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.data.SessionRepository
import com.esum.learnfarmore.data.SettingsRepository
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.domain.LhMessage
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
import kotlinx.serialization.json.Json
import kotlin.uuid.Uuid

class SessionViewModel(
    private val sessionId: String,
    private val sessions: SessionRepository,
    private val graph: GraphRepository,
    private val settings: SettingsRepository,
    private val teacher: TeacherRunner,
    private val json: Json,
    private val clock: () -> Long,
    private val tangentClientFor: (ProviderSettings, String) -> ModelClient,
) : ViewModel() {

    constructor(
        sessionId: String,
        container: AppContainer,
        tangentClientFor: (ProviderSettings, String) -> ModelClient = container::modelClient,
    ) : this(
        sessionId = sessionId,
        sessions = container.sessions,
        graph = container.graph,
        settings = container.settings,
        teacher = container.teacher,
        json = container.json,
        clock = container.clock,
        tangentClientFor = tangentClientFor,
    )

    data class TangentUiState(
        val open: Boolean = false,
        val messages: List<TangentMessage> = emptyList(),
        val input: String = "",
        val loading: Boolean = false,
        val error: String? = null,
        val missingKey: Boolean = false,
    )

    data class QuestionDraft(
        val questionId: String? = null,
        val answer: String = "",
        val thinking: String = "",
        val confidence: Confidence? = null,
        val selections: Set<String> = emptySet(),
        val otherText: String = "",
        val letTutorPick: Boolean = false,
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
        val draft: QuestionDraft = QuestionDraft(),
        val composerText: String = "",
        val expandedAnsweredIds: Set<String> = emptySet(),
        val tangent: TangentUiState = TangentUiState(),
    ) {
        val draftQuestionId: String? get() = draft.questionId
        val draftAnswer: String get() = draft.answer
        val draftThinking: String get() = draft.thinking
        val draftConfidence: Confidence? get() = draft.confidence
        val draftSelections: Set<String> get() = draft.selections
        val draftOtherText: String get() = draft.otherText
        val draftLetTutorPick: Boolean get() = draft.letTutorPick
    }

    private data class DraftState(
        val displayMode: SessionDisplayMode,
        val viewingRoadmap: Boolean = false,
        val forceClassicChat: Boolean = false,
        val questionDraft: QuestionDraft = QuestionDraft(),
        val composerText: String = "",
        val expandedAnsweredIds: Set<String> = emptySet(),
        val tangent: TangentUiState = TangentUiState(),
    )

    private val initialSession = sessions.get(sessionId)
    private val initialSettings = settings.settings.value
    private val initialMode = initialSettings.defaultSessionMode
    private var tangentJob: Job? = null

    private val draftState = MutableStateFlow(
        DraftState(
            displayMode = initialMode,
            questionDraft = QuestionDraft(questionId = initialSession?.pendingQuestion()?.callId),
        ),
    )

    val state: StateFlow<UiState> = combine(
        sessions.sessions.map { all -> all.firstOrNull { it.id == sessionId } },
        teacher.states.map { it[sessionId] ?: RunState() },
        draftState,
        settings.settings,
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
            draft = synced.questionDraft,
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
            draft = QuestionDraft(questionId = initialSession?.pendingQuestion()?.callId),
        ),
    )

    init {
        resumeIfNeeded()
    }

    /** Continues on its own when the teacher owes the next move (API failure, app restart, or previously saved leaked inline question), so no Continue tap is needed. */
    fun resumeIfNeeded() {
        val current = sessions.get(sessionId) ?: return
        if (current.teacherShouldRun()) {
            teacher.start(sessionId)
        } else {
            autoHealTrailingLeakedQuestion(current)
        }
    }

    private fun autoHealTrailingLeakedQuestion(current: Session): Boolean {
        val allowWritten = settings.settings.value.allowWrittenQuestions
        val last = current.messages.lastOrNull() as? LhMessage.Assistant ?: return false
        val healKey = Triple(sessionId, current.messages.size, last.text.hashCode())
        if (healKey in autoHealedTrailingQuestionKeys) return false
        val healed = current.withTrailingLeakedQuestionDropped(clock(), allowWritten) ?: return false
        autoHealedTrailingQuestionKeys += healKey
        teacher.start(sessionId) { healed }
        return true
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
            } else {
                autoHealTrailingLeakedQuestion(current)
            }
        } else {
            teacher.start(sessionId) { it.withStepRunStarted(step, clock()) }
        }
    }

    fun retryStep(step: PlanStep) {
        dismissTangent()
        draftState.update { it.copy(viewingRoadmap = false, forceClassicChat = false) }
        teacher.start(sessionId) { it.withStepRetried(step, clock()) }
    }

    fun acknowledgeDebrief(run: StepRun) {
        dismissTangent()
        draftState.update { it.copy(viewingRoadmap = false, forceClassicChat = false) }
        teacher.updateSession(sessionId) { it.withDebriefAcknowledged(run, clock()) }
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
        val provider = settings.settings.value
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
                val apiKey = settings.activeApiKey().orEmpty()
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
                sessions.get(sessionId)?.let { latest ->
                    sessions.save(latest.copy(usage = latest.usage + tangentReply.usage))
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
            val currentGraph = graph.graph.value
            val allSessions = sessions.sessions.value
            val shaky = shakyPropositionIds(allSessions)
            val fromThisSession = currentGraph.propositions.filter { it.sessionId == sessionId }.map { it.id }
            val targets = when {
                fromThisSession.any { it in shaky } -> fromThisSession.filter { it in shaky }.take(4)
                fromThisSession.isNotEmpty() -> fromThisSession.take(4)
                else -> currentGraph.practiceTargets()
            }
            if (targets.isEmpty()) return@launch
            val practice = newPracticeSession(
                id = Uuid.random().toString(),
                targetIds = targets,
                graph = currentGraph,
                now = clock(),
            )
            sessions.save(practice)
            onCreated(practice.id)
        }
    }

    fun setDraftAnswer(questionId: String, value: String) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            val q = synced.questionDraft
            val isDontKnow = value.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)
            synced.copy(
                questionDraft = q.copy(
                    answer = value,
                    confidence = if (isDontKnow) null else q.confidence,
                    selections = if (isDontKnow) emptySet() else q.selections,
                ),
            )
        }
    }

    fun toggleDraftSelection(questionId: String, option: String) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            val q = synced.questionDraft
            val next = if (option in q.selections) {
                q.selections - option
            } else {
                q.selections + option
            }
            val clearedDontKnow = if (q.answer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)) {
                ""
            } else {
                q.answer
            }
            synced.copy(
                questionDraft = q.copy(
                    answer = clearedDontKnow,
                    selections = next,
                    letTutorPick = false,
                ),
            )
        }
    }

    fun toggleSelectAllDraftOptions(questionId: String, options: List<String>) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            val q = synced.questionDraft
            val allSelected = options.isNotEmpty() && options.all { it in q.selections }
            val next = if (allSelected) emptySet() else options.toSet()
            val clearedDontKnow = if (q.answer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)) {
                ""
            } else {
                q.answer
            }
            synced.copy(
                questionDraft = q.copy(
                    answer = clearedDontKnow,
                    selections = next,
                    letTutorPick = false,
                ),
            )
        }
    }

    fun setDraftOtherText(questionId: String, value: String) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            val q = synced.questionDraft
            synced.copy(
                questionDraft = q.copy(
                    otherText = value,
                    letTutorPick = if (value.isNotBlank()) false else q.letTutorPick,
                ),
            )
        }
    }

    fun setDraftLetTutorPick(questionId: String, enabled: Boolean) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            val q = synced.questionDraft
            synced.copy(
                questionDraft = q.copy(
                    letTutorPick = enabled,
                    selections = if (enabled) emptySet() else q.selections,
                    otherText = if (enabled) "" else q.otherText,
                ),
            )
        }
    }

    fun setAllowWrittenQuestions(enabled: Boolean) {
        viewModelScope.launch {
            settings.setAllowWrittenQuestions(enabled)
        }
    }

    fun setDraftThinking(questionId: String, value: String) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            synced.copy(questionDraft = synced.questionDraft.copy(thinking = value))
        }
    }

    fun setDraftConfidence(questionId: String, value: Confidence) {
        draftState.update { current ->
            val synced = syncDraftForQuestion(current, questionId)
            synced.copy(questionDraft = synced.questionDraft.copy(confidence = value))
        }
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
        val q = syncDraftForQuestion(draftState.value, question.callId).questionDraft
        val thinkingText = q.thinking.trim()
        val learnerAnswer: LearnerAnswer = when (question.kind) {
            QuestionKind.CHOICE, QuestionKind.WRITTEN -> {
                val answerText = q.answer.trim()
                if (answerText.isBlank()) return
                val isDontKnow = answerText.equals(TeacherTools.DONT_KNOW, ignoreCase = true)
                val confidence = if (isDontKnow) Confidence.GUESS else q.confidence ?: return
                LearnerAnswer(
                    answer = if (isDontKnow) TeacherTools.DONT_KNOW else answerText,
                    thinking = thinkingText,
                    confidence = confidence,
                )
            }
            QuestionKind.MULTI_CHOICE -> {
                val isDontKnow = q.answer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)
                if (isDontKnow) {
                    LearnerAnswer(
                        answer = TeacherTools.DONT_KNOW,
                        thinking = thinkingText,
                        confidence = Confidence.GUESS,
                    )
                } else {
                    val ordered = question.options.filter { it in q.selections }
                    if (ordered.isEmpty()) return
                    val confidence = q.confidence ?: return
                    LearnerAnswer(
                        answer = ordered.joinToString(", "),
                        thinking = thinkingText,
                        confidence = confidence,
                        selections = ordered,
                    )
                }
            }
            QuestionKind.PICK -> {
                val answerText = q.answer.trim()
                if (answerText.isBlank()) return
                LearnerAnswer(
                    answer = answerText,
                    thinking = thinkingText,
                    confidence = null,
                    selections = listOf(answerText),
                )
            }
            QuestionKind.MULTI_PICK -> {
                if (q.letTutorPick) {
                    LearnerAnswer(
                        answer = "Not sure — tutor will pick",
                        thinking = thinkingText,
                        confidence = null,
                        letTutorPick = true,
                    )
                } else {
                    val ordered = question.options.filter { it in q.selections }
                    val other = q.otherText.trim()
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
        draftState.update { it.copy(questionDraft = QuestionDraft()) }
        answer(question, learnerAnswer)
    }

    fun sendComposerMessage() {
        val text = draftState.value.composerText.trim()
        if (text.isBlank()) return
        draftState.update { it.copy(composerText = "") }
        send(text)
    }

    fun answer(question: Question, answer: LearnerAnswer) {
        val now = clock()
        val current = state.value.session ?: sessions.get(sessionId)
        val preview = current?.withAnswer(question, answer, json, now)
        if (preview != null && !preview.teacherShouldRun()) {
            teacher.updateSession(sessionId) { session ->
                session.withAnswer(question, answer, json, now)
            }
        } else {
            teacher.start(sessionId) { session ->
                session.withAnswer(question, answer, json, now)
            }
        }
    }

    fun send(text: String) = teacher.start(sessionId) { session -> session.withLearnerMessage(text, clock()) }

    fun retry() {
        val allowWritten = settings.settings.value.allowWrittenQuestions
        teacher.start(sessionId) {
            it.withTrailingLeakedQuestionDropped(clock(), allowWritten) ?: it
        }
    }

    companion object {
        // Guards against re-deleting & re-calling the LLM on every session reopen after retries are exhausted.
        private val autoHealedTrailingQuestionKeys = mutableSetOf<Triple<String, Int, Int>>()
    }

    private fun syncDraftForQuestion(draft: DraftState, questionId: String?): DraftState =
        if (draft.questionDraft.questionId == questionId) {
            draft
        } else {
            draft.copy(questionDraft = QuestionDraft(questionId = questionId))
        }
}
