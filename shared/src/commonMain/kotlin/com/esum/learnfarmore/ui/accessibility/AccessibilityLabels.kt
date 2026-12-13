package com.esum.learnfarmore.ui.accessibility

import com.esum.learnfarmore.agent.RoadmapNode
import com.esum.learnfarmore.agent.RoadmapNodeState
import com.esum.learnfarmore.domain.Knowledge
import kotlin.math.roundToInt

/**
 * Pure accessibility label formatters shared across Compose screens so screen-reader
 * strings remain consistent and directly unit-testable in `commonTest`.
 */
fun roadmapNodeContentDescription(
    node: RoadmapNode,
    stepNumber: Int? = null,
    totalSteps: Int = 0,
): String = when {
    node.isProbe -> "Start: ${node.title}"
    node.isGoal -> if (node.title.equals("Goal", ignoreCase = true)) {
        "Goal"
    } else {
        "Goal: ${node.title}"
    }
    stepNumber != null && totalSteps > 0 -> "Step $stepNumber of $totalSteps: ${node.title}"
    else -> "Step: ${node.title}"
}

fun roadmapNodeStateDescription(node: RoadmapNode): String {
    val stateLabel = when (node.state) {
        RoadmapNodeState.DONE -> "Completed"
        RoadmapNodeState.CURRENT -> "Current"
        RoadmapNodeState.OPEN -> "Open"
        RoadmapNodeState.LOCKED -> "Locked"
    }
    val mastery = node.mastery
    return if (mastery != null && !node.isProbe && !node.isGoal) {
        val percent = (mastery.coerceIn(0f, 1f) * 100f).roundToInt()
        "$stateLabel, $percent% mastery"
    } else {
        stateLabel
    }
}

fun roadmapProgressDescription(doneCount: Int, totalCount: Int): String {
    val safeDone = doneCount.coerceAtLeast(0)
    val safeTotal = totalCount.coerceAtLeast(0)
    val unit = if (safeTotal == 1) "step" else "steps"
    return "$safeDone of $safeTotal $unit completed"
}

fun streakDotsDescription(
    correctCount: Int,
    gradedCount: Int,
    answeredCount: Int = gradedCount,
    totalChecks: Int = answeredCount,
): String {
    val safeCorrect = correctCount.coerceAtLeast(0)
    val safeGraded = gradedCount.coerceAtLeast(0)
    val safeAnswered = answeredCount.coerceAtLeast(0)
    val safeTotal = totalChecks.coerceAtLeast(0)
    return when {
        safeGraded > 0 -> {
            val unit = if (safeGraded == 1) "check" else "checks"
            "$safeCorrect of $safeGraded $unit correct"
        }
        safeAnswered > 0 -> {
            val unit = if (safeAnswered == 1) "question" else "questions"
            "$safeAnswered $unit answered"
        }
        safeTotal > 0 -> {
            val unit = if (safeTotal == 1) "check" else "checks"
            "0 of $safeTotal $unit answered"
        }
        else -> "No checks yet"
    }
}

fun masteryRingDescription(
    mastery: Float?,
    knowledge: Knowledge?,
    answeredCount: Int = 0,
): String {
    val knowledgeLabel = when (knowledge) {
        Knowledge.SOLID -> "Solid"
        Knowledge.PARTIAL -> "Partial"
        Knowledge.SHAKY -> "Shaky"
        null -> null
    }
    if (mastery != null) {
        val percent = (mastery.coerceIn(0f, 1f) * 100f).roundToInt()
        return if (knowledgeLabel != null) {
            "Mastery: $percent%, $knowledgeLabel"
        } else {
            "Mastery: $percent%"
        }
    }
    return when {
        knowledgeLabel != null -> "Mastery: $knowledgeLabel"
        answeredCount == 0 -> "Step complete"
        else -> "Mastery unavailable"
    }
}

fun focusCardCounterDescription(currentIndex: Int, totalCards: Int): String {
    if (totalCards <= 0) return "No cards"
    val position = (currentIndex + 1).coerceIn(1, totalCards)
    return "Card $position of $totalCards"
}

fun graphStatsDescription(totalNodes: Int, totalLinks: Int): String {
    val safeNodes = totalNodes.coerceAtLeast(0)
    val safeLinks = totalLinks.coerceAtLeast(0)
    val nodeUnit = if (safeNodes == 1) "node" else "nodes"
    val linkUnit = if (safeLinks == 1) "link" else "links"
    return "$safeNodes $nodeUnit, $safeLinks $linkUnit"
}

fun graphCanvasDescription(propositionCount: Int, planStepCount: Int): String {
    val safeProps = propositionCount.coerceAtLeast(0)
    val safePlans = planStepCount.coerceAtLeast(0)
    val propUnit = if (safeProps == 1) "idea" else "ideas"
    val planPart = if (safePlans > 0) {
        val planUnit = if (safePlans == 1) "plan step" else "plan steps"
        " and $safePlans $planUnit"
    } else {
        ""
    }
    return "Knowledge graph map with $safeProps $propUnit$planPart. Switch to List view to browse all ideas."
}
