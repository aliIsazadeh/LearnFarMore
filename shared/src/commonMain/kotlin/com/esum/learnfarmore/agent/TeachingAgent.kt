package com.esum.learnfarmore.agent

import com.esum.learnfarmore.data.AppLanguage
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.domain.LhMessage
import com.esum.learnfarmore.domain.PlanStep
import com.esum.learnfarmore.domain.PracticeOutcome
import com.esum.learnfarmore.domain.PracticeResult
import com.esum.learnfarmore.domain.ReviewScheduler
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.domain.SessionPhase
import com.esum.learnfarmore.domain.StepCloseReason
import com.esum.learnfarmore.domain.StepRun
import com.esum.learnfarmore.domain.StepStatus
import com.esum.learnfarmore.domain.ToolCall
import kotlinx.serialization.json.Json

data class TeachingState(
    val session: Session,
    val graph: KnowledgeGraph,
    /** Goals/labels for sessions that contributed graph propositions (id → goal). */
    val sessionLabels: Map<String, String> = emptyMap(),
)

/**
 * Runs the teacher until it needs the learner: a pending question, a reply without tool calls,
 * a roadmap/debrief gate, or [maxModelCalls] model calls in one turn. [onUpdate] receives every
 * intermediate state so callers can persist progress before the next model call.
 */
class TeachingAgent(
    private val client: ModelClient,
    private val clock: () -> Long,
    private val maxModelCalls: Int = 8,
    private val maxProbes: Int? = null,
    private val maxStepQuestions: Int = DEFAULT_MAX_STEP_QUESTIONS,
    private val json: Json = Json { ignoreUnknownKeys = true },
    private val allowWrittenQuestions: Boolean = false,
) {

    suspend fun run(
        initial: TeachingState,
        onStreamDelta: (String) -> Unit = {},
        onStreamReset: () -> Unit = {},
        language: AppLanguage = AppLanguage.ENGLISH,
        onUpdate: suspend (TeachingState) -> Unit,
    ): TeachingState {
        var state = initial
        var inlineQuestionRetries = 0
        var transientMessages = emptyList<LhMessage>()
        repeat(maxModelCalls) {
            if (state.session.status() != SessionStatus.NeedsTeacher) return state
            if (!state.session.isPractice() && state.session.lessonStage().stopsTeacher()) return state
            onStreamReset()
            val reply = try {
                client.completeStream(
                    prompt = TeachingPrompt.parts(
                        state.session,
                        state.graph,
                        language = language,
                        allowWrittenQuestions = allowWrittenQuestions,
                    ),
                    messages = state.session.modelMessages() + transientMessages,
                    tools = TeachingPrompt.toolsFor(state.session),
                    onTextDelta = onStreamDelta,
                )
            } finally {
                onStreamReset()
            }
            if (reply.text.isBlank() && reply.toolCalls.isEmpty()) {
                throw ModelException("The model returned an empty reply.")
            }
            if (!hasQuestionOrTransitionTool(reply) &&
                inlineQuestionRetries < MAX_INLINE_QUESTION_RETRIES &&
                (QuestionSanitizer.looksLikeInlineQuestion(reply.text) ||
                    state.session.isLeakedTapOnlyQuestion(
                        text = reply.text,
                        allowWrittenQuestions = allowWrittenQuestions,
                        maxStepQuestions = maxStepQuestions,
                        maxProbes = maxProbes,
                    ))
            ) {
                inlineQuestionRetries++
                val totalInput = reply.usage?.totalInput
                state = state.copy(
                    session = state.session.copy(
                        lastInputTokens = if (totalInput != null && totalInput > 0) totalInput else state.session.lastInputTokens,
                        usage = state.session.usage + reply.usage,
                    ),
                )
                transientMessages = listOf(
                    LhMessage.Assistant(reply.text, emptyList()),
                    LhMessage.User(
                        "System reminder (not the learner): Your previous reply was NOT shown to the learner because you wrote a question or answer choices in plain text without calling ask_question. " +
                            "Rewrite your turn now: put ONLY any brief explanation in your message text (no 'Check question:' header, no bullet or A/B/C/D options, and no 'tap the option' text), repeat any needed bookkeeping tool calls, and call ask_question with distinct options.",
                    ),
                )
                return@repeat
            }
            transientMessages = emptyList()
            state = apply(state, reply).let { next ->
                val totalInput = reply.usage?.totalInput
                next.copy(
                    session = next.session.copy(
                        lastInputTokens = if (totalInput != null && totalInput > 0) totalInput else next.session.lastInputTokens,
                        usage = next.session.usage + reply.usage,
                    ),
                )
            }
            onUpdate(state)
        }
        return state
    }

    internal fun apply(state: TeachingState, rawReply: ModelReply): TeachingState {
        val reply = withUniqueCallIds(rawReply, state.session.messages)
        val turn = TurnState.from(state, reply)
        val results = mutableListOf<LhMessage.ToolResult>()

        reply.toolCalls.forEach { call ->
            val question = call.toQuestion()
            if (question != null) {
                handleAskQuestion(call, question, turn)?.let { results += it }
                return@forEach
            }
            val outcome = when (call.name) {
                TeacherTools.GRADE_ANSWER -> handleGradeAnswer(call, turn)
                TeacherTools.PROBE_DONE -> handleProbeDone(call, turn)
                TeacherTools.SET_PLAN, TeacherTools.SET_STEP_STATUS -> handlePlanOrStepStatus(call, turn)
                TeacherTools.NOTE_LEARNER_MODEL ->
                    if (call.arguments.string("note").isNullOrBlank()) Outcome.error("A note needs text.") else Outcome("Noted.")
                TeacherTools.GIVE_HINT -> handleGiveHint(call, turn)
                TeacherTools.RECORD_PRACTICE_RESULT -> handleRecordPracticeResult(call, turn)
                TeacherTools.LIST_SESSIONS, TeacherTools.LIST_PROPOSITIONS -> handleGraphLookup(call, turn)
                TeacherTools.ASK_QUESTION -> Outcome.error("A question needs a non-empty prompt.")
                else -> Outcome.error("Unknown tool: ${call.name}")
            }
            results += LhMessage.ToolResult(call.id, outcome.message, outcome.isError)
        }

        val attemptedQuestions = reply.toolCalls.mapNotNull { it.toQuestion() }
        val assistantText = if (attemptedQuestions.isNotEmpty()) {
            QuestionSanitizer.stripDuplicatedQuestionFromMessage(reply.text, attemptedQuestions)
        } else {
            reply.text
        }
        val messages = state.session.messages + LhMessage.Assistant(assistantText, reply.toolCalls) + results
        val handoff = turn.probeSummary
        var session = state.session.copy(
            messages = messages,
            plan = turn.plan,
            updatedAt = clock(),
            phase = if (handoff != null) SessionPhase.TEACHING else state.session.phase,
            probeSummary = handoff ?: state.session.probeSummary,
            teachingFrom = if (handoff != null) messages.size else state.session.teachingFrom,
            practiceResults = turn.practiceResults,
        )
        turn.closedRun?.let { runToClose ->
            session = session.withStepRunClosed(
                run = runToClose,
                now = clock(),
                reason = turn.closeReason ?: StepCloseReason.TEACHER_DONE,
            )
        }
        return TeachingState(session, turn.graph, state.sessionLabels)
    }

    private fun handleAskQuestion(
        call: ToolCall,
        question: Question,
        turn: TurnState,
    ): LhMessage.ToolResult? {
        val validation = QuestionValidator.validate(
            call = call,
            question = question,
            ctx = QuestionValidationContext(
                teaching = turn.teaching,
                practice = turn.practice,
                hasOpenRun = turn.openRun != null,
                planIsEmpty = turn.plan.isEmpty(),
                hasClosedRun = turn.closedRun != null,
                marksStepDoneInTurn = turn.marksStepDoneInTurn,
                probeFinished = turn.probeSummary != null,
                stepQuestions = turn.stepQuestions,
                maxStepQuestions = maxStepQuestions,
                acceptedQuestions = turn.acceptedQuestions,
                acceptedWritten = turn.acceptedWritten,
                batchingChecks = turn.batchingChecks,
                maxBatchQuestions = MAX_BATCH_QUESTIONS,
                allowWrittenQuestions = allowWrittenQuestions,
                probes = turn.probes,
                maxProbes = maxProbes,
                practiceTargets = turn.session.practiceTargets,
                graph = turn.graph,
            ),
        )
        return when (validation) {
            is QuestionValidationResult.Rejected -> {
                if (validation.closesRunForCap) {
                    turn.closedRun = turn.openRun
                    turn.closeReason = StepCloseReason.QUESTION_CAP
                }
                LhMessage.ToolResult(call.id, validation.message, isError = true)
            }
            QuestionValidationResult.Accepted -> {
                if (turn.acceptedQuestions == 0) {
                    turn.acceptedWritten = question.kind == QuestionKind.WRITTEN
                    turn.batchingChecks = turn.teaching && !turn.practice &&
                        question.purpose == QuestionPurpose.CHECK &&
                        question.kind in listOf(QuestionKind.CHOICE, QuestionKind.MULTI_CHOICE)
                }
                turn.acceptedQuestions++
                if (question.purpose == QuestionPurpose.PROBE) turn.probes++
                if (turn.openRun != null && question.purpose != QuestionPurpose.PREFERENCE) turn.stepQuestions++
                null
            }
        }
    }

    private fun handleGradeAnswer(call: ToolCall, turn: TurnState): Outcome {
        val grade = call.toWrittenGrade()
        return when {
            grade == null -> Outcome.error("grade_answer needs call_id and verdict (correct, partial, or incorrect).")
            grade.callId !in turn.answeredWrittenIds -> Outcome.error("call_id must match an answered written question.")
            grade.callId in turn.alreadyGradedIds || !turn.gradedInTurn.add(grade.callId) ->
                Outcome.error("Question ${grade.callId} has already been graded.")
            else -> Outcome("Graded.")
        }
    }

    private fun handleProbeDone(call: ToolCall, turn: TurnState): Outcome = when {
        turn.practice -> Outcome.error("probe_done is not used in practice.")
        turn.teaching -> Outcome.error("Probing is already finished. Teach from the summary you were given.")
        turn.acceptedQuestions > 0 || turn.probeSummary != null ->
            Outcome.error("Call probe_done alone (or with grade_answer), once, without a question.")
        call.arguments.string("summary").isNullOrBlank() ->
            Outcome.error("probe_done needs a non-empty summary.")
        else -> Outcome("Probing finished. A teacher takes over.")
            .also { turn.probeSummary = call.arguments.string("summary")?.trim() }
    }

    private fun handlePlanOrStepStatus(call: ToolCall, turn: TurnState): Outcome = when {
        turn.practice -> Outcome.error("Practice sessions do not use a lesson plan.")
        !turn.teaching -> Outcome.error("Finish probing first: call probe_done with your summary.")
        call.name == TeacherTools.SET_PLAN -> setPlan(call, turn.plan).also { outcome ->
            if (!outcome.isError && outcome.plan != null) {
                turn.plan = outcome.plan
                if (turn.openRun != null && turn.plan.none { it.id == turn.openRun.stepId }) {
                    turn.closedRun = turn.openRun
                    turn.closeReason = StepCloseReason.REPLANNED
                }
            }
        }
        else -> {
            val targetId = call.arguments.string("step_id")
            if (turn.openRun != null && targetId != turn.openRun.stepId) {
                Outcome.error("Only the current step ${turn.openRun.stepId} may be updated right now.")
            } else {
                setStepStatus(call, turn.plan).also { outcome ->
                    if (!outcome.isError && outcome.plan != null) {
                        turn.plan = outcome.plan
                        if (turn.openRun != null &&
                            call.arguments.string("status").equals("done", ignoreCase = true)
                        ) {
                            turn.closedRun = turn.openRun
                            turn.closeReason = StepCloseReason.TEACHER_DONE
                        }
                    }
                }
            }
        }
    }

    private fun handleGiveHint(call: ToolCall, turn: TurnState): Outcome = when {
        !turn.practice -> Outcome.error("give_hint is only for practice sessions.")
        turn.priorPracticeQuestions == 0 -> Outcome.error("Give a hint only after the learner has answered a practice problem.")
        call.arguments.string("hint").isNullOrBlank() -> Outcome.error("A hint needs text.")
        else -> Outcome("Hint shown.")
    }

    private fun handleRecordPracticeResult(call: ToolCall, turn: TurnState): Outcome = when {
        !turn.practice -> Outcome.error("record_practice_result is only for practice sessions.")
        else -> recordPractice(call, turn.session, turn.graph).also { recorded ->
            if (!recorded.isError) {
                val id = call.arguments.string("proposition_id")!!.trim()
                val passed = call.arguments.string("outcome").equals("passed", ignoreCase = true)
                val outcomeEnum = if (passed) PracticeOutcome.PASSED else PracticeOutcome.FAILED
                turn.practiceResults = turn.practiceResults.filterNot { it.propositionId == id } +
                    PracticeResult(id, outcomeEnum)
                if (turn.scoredPropsInTurn.add(id) && shouldUpdateReview(turn.session.messages, id)) {
                    turn.graph.byId(id)?.let { proposition ->
                        val confidence = if (turn.practiceScoreCallsInTurn == 1) {
                            latestPracticeAnswerConfidence(turn.session.messages)
                        } else {
                            null
                        }
                        val updatedReview = ReviewScheduler.nextReviewState(
                            current = proposition.review,
                            outcome = outcomeEnum,
                            confidence = confidence,
                            now = clock(),
                        )
                        turn.graph = turn.graph.withUpdatedReview(id, updatedReview)
                    }
                }
            }
        }
    }

    private fun handleGraphLookup(call: ToolCall, turn: TurnState): Outcome = when {
        turn.teaching && !turn.practice -> Outcome.error("Graph lookup tools are not available while teaching.")
        call.name == TeacherTools.LIST_SESSIONS ->
            Outcome(GraphLookup.listSessions(turn.graph, turn.sessionLabels))
        else -> Outcome(GraphLookup.listPropositions(turn.graph, call.arguments.string("session_id").orEmpty()))
    }

    private class TurnState(
        val session: Session,
        val sessionLabels: Map<String, String>,
        val teaching: Boolean,
        val practice: Boolean,
        val openRun: StepRun?,
        val marksStepDoneInTurn: Boolean,
        val answeredWrittenIds: Set<String>,
        val alreadyGradedIds: Set<String>,
        val priorPracticeQuestions: Int,
        val practiceScoreCallsInTurn: Int,
        var plan: List<PlanStep>,
        var stepQuestions: Int,
        var practiceResults: List<PracticeResult>,
        var graph: KnowledgeGraph,
        var probes: Int,
        var closedRun: StepRun? = null,
        var closeReason: StepCloseReason? = null,
        var probeSummary: String? = null,
        var acceptedQuestions: Int = 0,
        var acceptedWritten: Boolean = false,
        var batchingChecks: Boolean = false,
        val gradedInTurn: MutableSet<String> = mutableSetOf(),
        val scoredPropsInTurn: MutableSet<String> = mutableSetOf(),
    ) {
        companion object {
            fun from(state: TeachingState, reply: ModelReply): TurnState {
                val teaching = state.session.isTeaching()
                val practice = state.session.isPractice()
                val openRun = if (!practice) state.session.openStepRun() else null
                val resultByCallId = state.session.messages
                    .filterIsInstance<LhMessage.ToolResult>()
                    .associateBy { it.callId }
                val answeredIds = resultByCallId.keys
                val assistantCalls = state.session.messages
                    .filterIsInstance<LhMessage.Assistant>()
                    .flatMap { it.toolCalls }
                val answeredWrittenIds = assistantCalls
                    .filter { call ->
                        call.toQuestion()?.kind == QuestionKind.WRITTEN &&
                            resultByCallId[call.id]?.isError == false
                    }
                    .mapTo(HashSet()) { it.id }
                val marksStepDoneInTurn = teaching && !practice && reply.toolCalls.any { call ->
                    call.name == TeacherTools.SET_STEP_STATUS &&
                        call.arguments.string("status").equals("done", ignoreCase = true)
                }
                val probes = assistantCalls.count { it.toQuestion()?.purpose == QuestionPurpose.PROBE }
                val priorPracticeQuestions = assistantCalls
                    .mapNotNull { it.toQuestion() }
                    .count { it.purpose == QuestionPurpose.PRACTICE && it.callId in answeredIds }
                return TurnState(
                    session = state.session,
                    sessionLabels = state.sessionLabels,
                    teaching = teaching,
                    practice = practice,
                    openRun = openRun,
                    marksStepDoneInTurn = marksStepDoneInTurn,
                    answeredWrittenIds = answeredWrittenIds,
                    alreadyGradedIds = state.session.writtenGrades().keys,
                    priorPracticeQuestions = priorPracticeQuestions,
                    practiceScoreCallsInTurn = reply.toolCalls.count { it.name == TeacherTools.RECORD_PRACTICE_RESULT },
                    plan = state.session.plan,
                    stepQuestions = if (openRun != null) state.session.questionsInRun(openRun) else 0,
                    practiceResults = state.session.practiceResults,
                    graph = state.graph,
                    probes = probes,
                )
            }
        }
    }

    companion object {
        const val DEFAULT_MAX_STEP_QUESTIONS = 6
        const val MAX_BATCH_QUESTIONS = 3
        private const val MAX_INLINE_QUESTION_RETRIES = 2
    }

    private fun hasQuestionOrTransitionTool(reply: ModelReply): Boolean = reply.toolCalls.any { call ->
        call.toQuestion() != null ||
            call.name == TeacherTools.PROBE_DONE ||
            call.name == TeacherTools.SET_PLAN ||
            call.name == TeacherTools.RECORD_PRACTICE_RESULT ||
            call.name == TeacherTools.GIVE_HINT ||
            call.name == TeacherTools.LIST_SESSIONS ||
            call.name == TeacherTools.LIST_PROPOSITIONS ||
            (call.name == TeacherTools.SET_STEP_STATUS &&
                call.arguments.string("status").equals("done", ignoreCase = true))
    }

    private fun shouldUpdateReview(messages: List<LhMessage>, propositionId: String): Boolean {
        val practiceQuestionIds = messages.asSequence()
            .filterIsInstance<LhMessage.Assistant>()
            .flatMap { it.toolCalls.asSequence() }
            .filter { it.toQuestion()?.purpose == QuestionPurpose.PRACTICE }
            .mapTo(HashSet()) { it.id }
        val succeededCallIds = messages.asSequence()
            .filterIsInstance<LhMessage.ToolResult>()
            .filter { !it.isError }
            .mapTo(HashSet()) { it.callId }
        for (index in messages.lastIndex downTo 0) {
            when (val message = messages[index]) {
                is LhMessage.ToolResult -> {
                    if (!message.isError && message.callId in practiceQuestionIds) return true
                }
                is LhMessage.Assistant -> {
                    val scoredHere = message.toolCalls.any {
                        it.name == TeacherTools.RECORD_PRACTICE_RESULT &&
                            it.id in succeededCallIds &&
                            it.arguments.string("proposition_id")?.trim() == propositionId
                    }
                    if (scoredHere) return false
                }
                is LhMessage.User -> Unit
            }
        }
        return true
    }

    private fun latestPracticeAnswerConfidence(messages: List<LhMessage>): Confidence? {
        val practiceQuestionIds = messages.asSequence()
            .filterIsInstance<LhMessage.Assistant>()
            .flatMap { it.toolCalls.asSequence() }
            .filter { it.toQuestion()?.purpose == QuestionPurpose.PRACTICE }
            .mapTo(HashSet()) { it.id }
        if (practiceQuestionIds.isEmpty()) return null
        for (index in messages.lastIndex downTo 0) {
            val result = messages[index] as? LhMessage.ToolResult ?: continue
            if (result.isError || result.callId !in practiceQuestionIds) continue
            val parsed = runCatching { json.decodeFromString(LearnerAnswer.serializer(), result.content) }.getOrNull()
            if (parsed != null) return parsed.confidence
        }
        return null
    }

    private fun recordPractice(call: ToolCall, session: Session, graph: KnowledgeGraph): Outcome {
        val id = call.arguments.string("proposition_id")?.trim().orEmpty()
        val outcome = call.arguments.string("outcome")?.lowercase()
        return when {
            id.isEmpty() -> Outcome.error("record_practice_result needs proposition_id.")
            graph.byId(id) == null -> Outcome.error("Unknown proposition id $id.")
            session.practiceTargets.isNotEmpty() && id !in session.practiceTargets ->
                Outcome.error("proposition_id must be one of the practice targets.")
            outcome != "passed" && outcome != "failed" -> Outcome.error("outcome must be passed or failed.")
            else -> Outcome("Recorded $outcome for $id.")
        }
    }

    /** Answers are matched to questions by call id, so ids must be unique across the whole session. */
    private fun withUniqueCallIds(reply: ModelReply, history: List<LhMessage>): ModelReply {
        val used = history.filterIsInstance<LhMessage.Assistant>().flatMap { it.toolCalls }.mapTo(HashSet()) { it.id }
        val calls = reply.toolCalls.map { call ->
            val base = call.id.ifBlank { "call" }
            var id = base
            var suffix = 2
            while (id in used) id = "${base}_${suffix++}"
            used += id
            if (id == call.id) call else call.copy(id = id)
        }
        return reply.copy(toolCalls = calls)
    }

    private fun setPlan(call: ToolCall, current: List<PlanStep>): Outcome {
        val steps = call.arguments.objects("steps").map { step ->
            val id = step.string("id")?.trim().orEmpty()
            PlanStep(
                id = id,
                title = step.string("title")?.trim().orEmpty(),
                dependsOn = step.strings("depends_on"),
                status = current.firstOrNull { it.id == id }?.status ?: StepStatus.PENDING,
            )
        }
        val ids = steps.map { it.id }
        return when {
            steps.isEmpty() -> Outcome.error("The plan needs at least one step.")
            steps.any { it.id.isEmpty() || it.title.isEmpty() } -> Outcome.error("Every step needs an id and a title.")
            ids.toSet().size != ids.size -> Outcome.error("Step ids must be unique.")
            steps.any { step -> step.dependsOn.any { it !in ids } } -> Outcome.error("depends_on may only reference ids in this plan.")
            else -> Outcome("Plan saved with ${steps.size} steps.", plan = steps)
        }
    }

    private fun setStepStatus(call: ToolCall, current: List<PlanStep>): Outcome {
        val id = call.arguments.string("step_id")
        val status = StepStatus.entries.firstOrNull { it.name.equals(call.arguments.string("status"), ignoreCase = true) }
            ?: return Outcome.error("status must be pending, active, or done.")
        if (current.none { it.id == id }) return Outcome.error("No plan step with id $id.")
        return Outcome(
            "Step $id is ${status.name.lowercase()}.",
            plan = current.map { if (it.id == id) it.copy(status = status) else it },
        )
    }

    private data class Outcome(
        val message: String,
        val isError: Boolean = false,
        val plan: List<PlanStep>? = null,
    ) {
        companion object {
            fun error(message: String) = Outcome(message, isError = true)
        }
    }
}
