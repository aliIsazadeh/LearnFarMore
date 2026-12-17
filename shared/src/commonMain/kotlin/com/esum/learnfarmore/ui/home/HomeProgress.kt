package com.esum.learnfarmore.ui.home

import com.esum.learnfarmore.agent.QuestionPurpose
import com.esum.learnfarmore.agent.newPracticeSession
import com.esum.learnfarmore.agent.toQuestion
import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.LhMessage
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.StringsEn

data class HomeProgress(val sessions: Int, val ideas: Int, val checksAnswered: Int) {
    fun line(strings: AppStrings = StringsEn): String =
        strings.homeProgressLine(sessions, ideas, checksAnswered)
}

internal fun homeProgress(sessions: List<Session>, ideas: Int): HomeProgress =
    HomeProgress(sessions.size, ideas, sessions.sumOf { it.checksAnswered() })

/** A check counts once the learner answered it: a non-error result exists for its call. */
internal fun Session.checksAnswered(): Int {
    val results = messages.filterIsInstance<LhMessage.ToolResult>().associateBy { it.callId }
    return messages.filterIsInstance<LhMessage.Assistant>()
        .flatMap { it.toolCalls }
        .count { call ->
            val question = call.toQuestion() ?: return@count false
            question.purpose == QuestionPurpose.CHECK && results[call.id]?.isError == false
        }
}

internal fun lastActivityLabel(updatedAt: Long, now: Long, strings: AppStrings = StringsEn): String {
    val minutes = ((now - updatedAt) / 60_000L).coerceAtLeast(0L)
    return when {
        minutes < 1 -> strings.lastActivityJustNow
        minutes < 60 -> strings.lastActivityMinutesAgo(minutes)
        minutes < 60 * 24 -> strings.lastActivityHoursAgo(minutes / 60)
        else -> strings.lastActivityDaysAgo(minutes / (60 * 24))
    }
}

internal fun matchesSessionQuery(session: Session, query: String): Boolean =
    query.isBlank() || session.goal.contains(query.trim(), ignoreCase = true)

internal const val DAILY_REVIEW_LIMIT = 5

internal fun dueReviewCount(graph: KnowledgeGraph, now: Long): Int =
    graph.dueForReview(now = now, limit = graph.propositions.size).size

internal fun dueReviewLabel(dueCount: Int, strings: AppStrings = StringsEn): String =
    strings.dueReviewLabel(dueCount)

internal fun dueReviewTargetIds(
    graph: KnowledgeGraph,
    now: Long,
    limit: Int = DAILY_REVIEW_LIMIT,
): List<String> = graph.dueForReview(now = now, limit = limit).map { it.id }

internal fun newDueReviewSession(
    id: String,
    graph: KnowledgeGraph,
    now: Long,
    limit: Int = DAILY_REVIEW_LIMIT,
): Session? {
    val targets = dueReviewTargetIds(graph, now, limit)
    if (targets.isEmpty()) return null
    return newPracticeSession(id = id, targetIds = targets, graph = graph, now = now)
}
