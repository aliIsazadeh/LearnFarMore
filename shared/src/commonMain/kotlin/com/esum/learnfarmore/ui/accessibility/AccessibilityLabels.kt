package com.esum.learnfarmore.ui.accessibility

import com.esum.learnfarmore.agent.RoadmapNode
import com.esum.learnfarmore.domain.Knowledge
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.StringsEn
import kotlin.math.roundToInt

/**
 * Pure accessibility label formatters shared across Compose screens so screen-reader
 * strings remain consistent and directly unit-testable in `commonTest`.
 */
fun roadmapNodeContentDescription(
    node: RoadmapNode,
    stepNumber: Int? = null,
    totalSteps: Int = 0,
    strings: AppStrings = StringsEn,
): String = when {
    node.isProbe -> strings.a11yRoadmapStart(strings.roadmapFindStartingPoint)
    node.isGoal -> if (node.title.equals("Goal", ignoreCase = true) || node.title == strings.a11yRoadmapGoal || node.title == strings.roadmapGoalTitle) {
        strings.a11yRoadmapGoal
    } else {
        strings.a11yRoadmapGoalWithTitle(node.title)
    }
    stepNumber != null && totalSteps > 0 -> strings.a11yRoadmapStepWithNumber(stepNumber, totalSteps, node.title)
    else -> strings.a11yRoadmapStep(node.title)
}

fun roadmapNodeStateDescription(
    node: RoadmapNode,
    strings: AppStrings = StringsEn,
): String {
    val stateLabel = strings.roadmapNodeStateLabel(node.state)
    val mastery = node.mastery
    return if (mastery != null && !node.isProbe && !node.isGoal) {
        val percent = (mastery.coerceIn(0f, 1f) * 100f).roundToInt()
        strings.a11yRoadmapNodeStateWithMastery(stateLabel, percent)
    } else {
        stateLabel
    }
}

fun roadmapProgressDescription(
    doneCount: Int,
    totalCount: Int,
    strings: AppStrings = StringsEn,
): String {
    val safeDone = doneCount.coerceAtLeast(0)
    val safeTotal = totalCount.coerceAtLeast(0)
    return strings.a11yRoadmapProgress(safeDone, safeTotal)
}

fun streakDotsDescription(
    correctCount: Int,
    gradedCount: Int,
    answeredCount: Int = gradedCount,
    totalChecks: Int = answeredCount,
    strings: AppStrings = StringsEn,
): String {
    val safeCorrect = correctCount.coerceAtLeast(0)
    val safeGraded = gradedCount.coerceAtLeast(0)
    val safeAnswered = answeredCount.coerceAtLeast(0)
    val safeTotal = totalChecks.coerceAtLeast(0)
    return when {
        safeGraded > 0 -> strings.a11yStreakCorrect(safeCorrect, safeGraded)
        safeAnswered > 0 -> strings.a11yStreakAnswered(safeAnswered)
        safeTotal > 0 -> strings.a11yStreakZeroOfTotal(safeTotal)
        else -> strings.a11yStreakNoChecks
    }
}

fun masteryRingDescription(
    mastery: Float?,
    knowledge: Knowledge?,
    answeredCount: Int = 0,
    strings: AppStrings = StringsEn,
): String {
    val knowledgeLabel = knowledge?.let { strings.knowledgeLabel(it) }
    if (mastery != null) {
        val percent = (mastery.coerceIn(0f, 1f) * 100f).roundToInt()
        return if (knowledgeLabel != null) {
            strings.a11yMasteryPercentAndKnowledge(percent, knowledgeLabel)
        } else {
            strings.a11yMasteryPercent(percent)
        }
    }
    return when {
        knowledgeLabel != null -> strings.a11yMasteryKnowledge(knowledgeLabel)
        answeredCount == 0 -> strings.a11yMasteryStepComplete
        else -> strings.a11yMasteryUnavailable
    }
}

fun focusCardCounterDescription(
    currentIndex: Int,
    totalCards: Int,
    strings: AppStrings = StringsEn,
): String {
    if (totalCards <= 0) return strings.a11yFocusNoCards
    val position = (currentIndex + 1).coerceIn(1, totalCards)
    return strings.a11yFocusCardOfTotal(position, totalCards)
}

fun graphStatsDescription(
    totalNodes: Int,
    totalLinks: Int,
    strings: AppStrings = StringsEn,
): String {
    val safeNodes = totalNodes.coerceAtLeast(0)
    val safeLinks = totalLinks.coerceAtLeast(0)
    return strings.a11yGraphStats(safeNodes, safeLinks)
}

fun graphCanvasDescription(
    propositionCount: Int,
    planStepCount: Int,
    strings: AppStrings = StringsEn,
): String {
    val safeProps = propositionCount.coerceAtLeast(0)
    val safePlans = planStepCount.coerceAtLeast(0)
    return strings.a11yGraphCanvas(safeProps, safePlans)
}
