package com.esum.learnfarmore.agent

import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.domain.LhMessage
import com.esum.learnfarmore.domain.PracticeOutcome
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.domain.SessionKind
import com.esum.learnfarmore.domain.SessionPhase
import com.esum.learnfarmore.domain.StepRun
import kotlinx.serialization.json.Json
import kotlin.random.Random

sealed interface SessionStatus {
    /** The teacher asked a question and is waiting for the answer. */
    data class AwaitingAnswer(val question: Question) : SessionStatus

    /** The teacher finished its turn without a question; the learner may write freely. */
    data object AwaitingLearner : SessionStatus

    /** The last message is the learner's (or a tool result), so the teacher should run. */
    data object NeedsTeacher : SessionStatus
}

fun Session.status(): SessionStatus {
    pendingQuestion()?.let { return SessionStatus.AwaitingAnswer(it) }
    val last = messages.lastOrNull()
    return if (last is LhMessage.Assistant && last.toolCalls.isEmpty()) {
        SessionStatus.AwaitingLearner
    } else {
        SessionStatus.NeedsTeacher
    }
}

/** True once probing is over; older sessions count as teaching as soon as they have a plan. */
fun Session.isTeaching(): Boolean = kind == SessionKind.TEACH && (phase == SessionPhase.TEACHING || plan.isNotEmpty())

fun Session.isPractice(): Boolean = kind == SessionKind.PRACTICE

/** Fixed marker so a compaction checkpoint is never mistaken for learner speech. */
internal const val CONTEXT_CHECKPOINT_PREFIX = "Session checkpoint (not the learner):\n"

/** Fixed marker so a collapsed step recap is never mistaken for learner speech. */
internal const val STEP_RECAP_PREFIX = "Completed step recap (not the learner):\n"

/**
 * One element of the model-facing transcript starting at [Session.modelTranscriptFrom]:
 * either a single raw message at [fromIndex], or a collapsed completed [StepRun]
 * starting at [fromIndex] in [Session.messages].
 */
internal data class ProjectedEntry(
    val message: LhMessage,
    val fromIndex: Int,
)

/**
 * What the model sees for the next complete() call.
 * Prefers the latest compaction checkpoint; otherwise the probe→teach cut; otherwise the full transcript.
 * Completed, acknowledged, debriefed [StepRun]s preceding the active run are collapsed into concise
 * recap messages while leaving [Session.messages] intact on disk.
 * Only one summary checkpoint is ever prepended (never stacked).
 */
fun Session.modelMessages(): List<LhMessage> {
    val prefix = modelPrefixMessage()
    val body = projectedTranscriptEntries().map { it.message }
    return if (prefix != null) listOf(prefix) + body else body
}

/** Absolute index into [Session.messages] where the current model projection's transcript starts. */
fun Session.modelTranscriptFrom(): Int = when {
    contextSummary.isNotBlank() -> contextFrom.coerceIn(0, messages.size)
    kind == SessionKind.TEACH && phase == SessionPhase.TEACHING && probeSummary.isNotBlank() ->
        teachingFrom.coerceIn(0, messages.size)
    else -> 0
}

private fun Session.modelPrefixMessage(): LhMessage.User? = when {
    contextSummary.isNotBlank() ->
        LhMessage.User(CONTEXT_CHECKPOINT_PREFIX + contextSummary.trim())
    kind == SessionKind.TEACH && phase == SessionPhase.TEACHING && probeSummary.isNotBlank() ->
        LhMessage.User("What the learner holds and wants, from probing:\n$probeSummary")
    else -> null
}

internal fun Session.projectedTranscriptEntries(): List<ProjectedEntry> {
    val from = modelTranscriptFrom()
    if (from >= messages.size) return emptyList()
    val collapsible = collapsibleStepRuns(from)
    if (collapsible.isEmpty()) {
        return (from..messages.lastIndex).map { index ->
            ProjectedEntry(messages[index], index)
        }
    }
    val entries = mutableListOf<ProjectedEntry>()
    var cursor = from
    for (span in collapsible) {
        while (cursor < span.start) {
            entries += ProjectedEntry(messages[cursor], cursor)
            cursor++
        }
        entries += ProjectedEntry(
            message = LhMessage.User(formatStepRecap(span.run)),
            fromIndex = span.start,
        )
        cursor = span.end + 1
    }
    while (cursor < messages.size) {
        entries += ProjectedEntry(messages[cursor], cursor)
        cursor++
    }
    return entries
}

private data class CollapsibleSpan(
    val run: StepRun,
    val start: Int,
    val end: Int,
)

private fun StepRun.isDebriefCollapsible(): Boolean =
    toMessage != null && acknowledged && debrief != null && debrief.summary.isNotBlank()

private fun Session.collapsibleStepRuns(transcriptFrom: Int): List<CollapsibleSpan> {
    if (messages.isEmpty() || stepRuns.isEmpty()) return emptyList()
    val activeRun = openStepRun()
    val protectedRanges = stepRuns.mapNotNull { run ->
        if (run.isDebriefCollapsible()) return@mapNotNull null
        val start = run.fromMessage.coerceAtLeast(0)
        val end = (run.toMessage ?: messages.lastIndex).coerceAtMost(messages.lastIndex)
        if (start <= end) start..end else null
    }
    val candidates = stepRuns.mapNotNull { run ->
        if (!run.isDebriefCollapsible()) return@mapNotNull null
        val rawTo = run.toMessage ?: return@mapNotNull null
        if (run.fromMessage < 0 || rawTo < run.fromMessage || run.fromMessage > messages.lastIndex) {
            return@mapNotNull null
        }
        val end = rawTo.coerceAtMost(messages.lastIndex)
        if (end < transcriptFrom) return@mapNotNull null
        val start = run.fromMessage.coerceAtLeast(transcriptFrom)
        if (start > end) return@mapNotNull null
        if (activeRun != null && end >= activeRun.fromMessage) return@mapNotNull null
        if (protectedRanges.any { start <= it.last && it.first <= end }) return@mapNotNull null
        if (!preservesToolPairs(transcriptFrom, start, end)) return@mapNotNull null
        CollapsibleSpan(run = run, start = start, end = end)
    }.sortedWith(compareBy<CollapsibleSpan> { it.start }.thenByDescending { it.end })

    val accepted = mutableListOf<CollapsibleSpan>()
    for (candidate in candidates) {
        val prev = accepted.lastOrNull()
        if (prev != null && candidate.start <= prev.end) continue
        accepted += candidate
    }
    return accepted
}

private fun Session.preservesToolPairs(transcriptFrom: Int, start: Int, end: Int): Boolean {
    if (messages[start] is LhMessage.ToolResult) return false
    if (end + 1 < messages.size && messages[end + 1] is LhMessage.ToolResult) return false

    val callIdsBefore = HashSet<String>()
    for (i in transcriptFrom until start) {
        val message = messages[i]
        if (message is LhMessage.Assistant) {
            message.toolCalls.forEach { callIdsBefore += it.id }
        }
    }
    val callIdsInside = HashSet<String>()
    for (i in start..end) {
        when (val message = messages[i]) {
            is LhMessage.Assistant -> message.toolCalls.forEach { callIdsInside += it.id }
            is LhMessage.ToolResult -> if (message.callId in callIdsBefore) return false
            is LhMessage.User -> Unit
        }
    }
    if (callIdsInside.isNotEmpty()) {
        for (i in (end + 1) until messages.size) {
            val message = messages[i]
            if (message is LhMessage.ToolResult && message.callId in callIdsInside) return false
        }
    }
    return true
}

private fun Session.formatStepRecap(run: StepRun): String {
    val debrief = requireNotNull(run.debrief)
    val title = plan.firstOrNull { it.id == run.stepId }?.title?.takeIf { it.isNotBlank() }
        ?: run.stepTitle.ifBlank { run.stepId }
    val gaps = debrief.gaps.map { it.trim() }.filter { it.isNotEmpty() }
    return buildString {
        append(STEP_RECAP_PREFIX)
        append("Step: ").append(title).append(" (attempt ").append(run.attempt).append(')')
        append('\n')
        append("Summary: ").append(debrief.summary.trim())
        if (gaps.isNotEmpty()) {
            append('\n')
            append("Gaps: ").append(gaps.joinToString("; "))
        }
    }
}

/** Oldest held ideas first, capped for a short practice run. */
fun KnowledgeGraph.practiceTargets(limit: Int = 4): List<String> =
    propositions.sortedBy { it.createdAt }.map { it.id }.distinct().take(limit)

/** Proposition ids marked failed in any practice session. */
fun shakyPropositionIds(sessions: List<Session>): Set<String> =
    sessions.asSequence()
        .filter { it.kind == SessionKind.PRACTICE }
        .flatMap { it.practiceResults }
        .filter { it.outcome == PracticeOutcome.FAILED }
        .map { it.propositionId }
        .toSet()

/**
 * Answer choices in the order shown:
 * - [QuestionKind.CHOICE] / [QuestionKind.MULTI_CHOICE]: options shuffled stably per question + "I don't know".
 * - [QuestionKind.PICK] / [QuestionKind.MULTI_PICK]: options in model order, without "I don't know".
 * - [QuestionKind.WRITTEN]: empty list.
 */
fun Question.displayOptions(): List<String> = when (kind) {
    QuestionKind.CHOICE, QuestionKind.MULTI_CHOICE ->
        if (options.isEmpty()) emptyList() else options.shuffled(Random(callId.hashCode())) + TeacherTools.DONT_KNOW
    QuestionKind.PICK, QuestionKind.MULTI_PICK -> options
    QuestionKind.WRITTEN -> emptyList()
}

/** Collects accepted [WrittenGrade]s keyed by the target `ask_question` call id. */
fun Session.writtenGrades(): Map<String, WrittenGrade> {
    val results = messages.filterIsInstance<LhMessage.ToolResult>().associateBy { it.callId }
    val grades = LinkedHashMap<String, WrittenGrade>()
    for (message in messages) {
        if (message !is LhMessage.Assistant) continue
        for (call in message.toolCalls) {
            if (results[call.id]?.isError != false) continue
            val grade = call.toWrittenGrade() ?: continue
            if (grade.callId !in grades) {
                grades[grade.callId] = grade
            }
        }
    }
    return grades
}

fun Session.pendingQuestion(): Question? {
    val index = messages.indexOfLast { it is LhMessage.Assistant }
    if (index < 0) return null
    val assistant = messages[index] as LhMessage.Assistant
    val resolved = messages.subList(index + 1, messages.size)
        .filterIsInstance<LhMessage.ToolResult>()
        .mapTo(HashSet()) { it.callId }
    return assistant.toolCalls.firstNotNullOfOrNull { call ->
        if (call.id in resolved) null else call.toQuestion()
    }
}

fun newSession(id: String, goal: String, now: Long): Session = Session(
    id = id,
    goal = goal.trim(),
    createdAt = now,
    updatedAt = now,
    messages = listOf(LhMessage.User("I want to understand: ${goal.trim()}")),
)

fun newPracticeSession(id: String, targetIds: List<String>, graph: KnowledgeGraph, now: Long): Session {
    val labels = targetIds.mapNotNull { graph.byId(it)?.statement }.take(3)
    val goal = when {
        labels.isEmpty() -> "Practice held ideas"
        labels.size == 1 -> "Practice: ${labels.single()}"
        else -> "Practice: ${labels.joinToString("; ")}"
    }
    return Session(
        id = id,
        goal = goal,
        createdAt = now,
        updatedAt = now,
        kind = SessionKind.PRACTICE,
        phase = SessionPhase.TEACHING,
        practiceTargets = targetIds,
        messages = listOf(LhMessage.User("I want to practice these ideas without being told their names.")),
    )
}

fun Session.withAnswer(question: Question, answer: LearnerAnswer, json: Json, now: Long): Session {
    val graded = answer.copy(correct = question.isCorrect(answer))
    return copy(
        messages = messages + LhMessage.ToolResult(question.callId, json.encodeToString(LearnerAnswer.serializer(), graded)),
        updatedAt = now,
    )
}

fun Session.withLearnerMessage(text: String, now: Long): Session = copy(
    messages = messages + LhMessage.User(text.trim()),
    updatedAt = now,
)

/**
 * If a session in Probing or an active StepRun has a trailing tool-less assistant message that leaked
 * an inline question (e.g. saved by an older build before bulleted/direct-question guards), drops that
 * broken turn so the teacher can re-emit it as a clickable `ask_question` tool call.
 */
fun Session.isLeakedTapOnlyQuestion(
    text: String,
    allowWrittenQuestions: Boolean,
    maxStepQuestions: Int = TeachingAgent.DEFAULT_MAX_STEP_QUESTIONS,
    maxProbes: Int? = null,
): Boolean {
    if (allowWrittenQuestions || isPractice()) return false
    if (!QuestionSanitizer.endsWithDirectQuestion(text)) return false
    if (isTeaching()) {
        val openRun = openStepRun() ?: return false
        return questionsInRun(openRun) < maxStepQuestions
    }
    val probesAsked = messages.filterIsInstance<LhMessage.Assistant>()
        .flatMap { it.toolCalls }
        .count { it.toQuestion()?.purpose == QuestionPurpose.PROBE }
    return maxProbes == null || probesAsked < maxProbes
}

fun Session.withTrailingLeakedQuestionDropped(
    now: Long,
    allowWrittenQuestions: Boolean = true,
    maxStepQuestions: Int = TeachingAgent.DEFAULT_MAX_STEP_QUESTIONS,
    maxProbes: Int? = null,
): Session? {
    if (!isPractice() && lessonStage().stopsTeacher()) return null
    if (messages.size < 2) return null
    val last = messages.last() as? LhMessage.Assistant ?: return null
    if (last.toolCalls.isNotEmpty()) return null
    val leakedInline = QuestionSanitizer.looksLikeInlineQuestion(last.text)
    val leakedTapOnlyDirect = isLeakedTapOnlyQuestion(
        text = last.text,
        allowWrittenQuestions = allowWrittenQuestions,
        maxStepQuestions = maxStepQuestions,
        maxProbes = maxProbes,
    )
    if (!leakedInline && !leakedTapOnlyDirect) return null
    val trimmed = messages.dropLast(1)
    val recovered = copy(
        messages = trimmed,
        graphedThrough = graphedThrough.coerceAtMost(trimmed.size),
        updatedAt = now,
    )
    return recovered.takeIf { it.status() == SessionStatus.NeedsTeacher }
}
