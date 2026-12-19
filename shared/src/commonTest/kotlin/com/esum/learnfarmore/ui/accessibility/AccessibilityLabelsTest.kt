package com.esum.learnfarmore.ui.accessibility

import com.esum.learnfarmore.agent.RoadmapNode
import com.esum.learnfarmore.agent.RoadmapNodeState
import com.esum.learnfarmore.domain.Knowledge
import com.esum.learnfarmore.ui.i18n.StringsEs
import com.esum.learnfarmore.ui.i18n.StringsFa
import kotlin.test.Test
import kotlin.test.assertEquals

class AccessibilityLabelsTest {

    @Test
    fun roadmapNodeContentDescriptionFormatsStartStepAndGoal() {
        val probe = RoadmapNode(
            id = "probe",
            title = "Find your starting point",
            state = RoadmapNodeState.DONE,
            isProbe = true,
        )
        val step = RoadmapNode(
            id = "s2",
            title = "Derivatives",
            state = RoadmapNodeState.CURRENT,
        )
        val defaultGoal = RoadmapNode(
            id = "goal",
            title = "Goal",
            state = RoadmapNodeState.LOCKED,
            isGoal = true,
        )
        val customGoal = RoadmapNode(
            id = "goal",
            title = "Master Calculus",
            state = RoadmapNodeState.DONE,
            isGoal = true,
        )

        assertEquals("Start: Find your starting point", roadmapNodeContentDescription(probe))
        assertEquals("Step 2 of 5: Derivatives", roadmapNodeContentDescription(step, stepNumber = 2, totalSteps = 5))
        assertEquals("Step: Derivatives", roadmapNodeContentDescription(step))
        assertEquals("Goal", roadmapNodeContentDescription(defaultGoal))
        assertEquals("Goal: Master Calculus", roadmapNodeContentDescription(customGoal))
    }

    @Test
    fun roadmapNodeStateDescriptionFormatsStatesAndMastery() {
        val doneWithMastery = RoadmapNode(
            id = "s1",
            title = "Limits",
            state = RoadmapNodeState.DONE,
            mastery = 0.846f,
        )
        val doneNoMastery = RoadmapNode(
            id = "s2",
            title = "Limits",
            state = RoadmapNodeState.DONE,
        )
        val current = RoadmapNode(
            id = "s3",
            title = "Derivatives",
            state = RoadmapNodeState.CURRENT,
        )
        val open = RoadmapNode(
            id = "s4",
            title = "Chain rule",
            state = RoadmapNodeState.OPEN,
        )
        val locked = RoadmapNode(
            id = "s5",
            title = "Integrals",
            state = RoadmapNodeState.LOCKED,
        )
        val clampedMastery = RoadmapNode(
            id = "s6",
            title = "Overflow",
            state = RoadmapNodeState.DONE,
            mastery = 1.4f,
        )
        val probeWithMastery = RoadmapNode(
            id = "probe",
            title = "Start",
            state = RoadmapNodeState.DONE,
            mastery = 0.9f,
            isProbe = true,
        )

        assertEquals("Completed, 85% mastery", roadmapNodeStateDescription(doneWithMastery))
        assertEquals("Completed", roadmapNodeStateDescription(doneNoMastery))
        assertEquals("Current", roadmapNodeStateDescription(current))
        assertEquals("Open", roadmapNodeStateDescription(open))
        assertEquals("Locked", roadmapNodeStateDescription(locked))
        assertEquals("Completed, 100% mastery", roadmapNodeStateDescription(clampedMastery))
        assertEquals("Completed", roadmapNodeStateDescription(probeWithMastery))
    }

    @Test
    fun roadmapProgressDescriptionHandlesSingularAndPlural() {
        assertEquals("0 of 1 step completed", roadmapProgressDescription(0, 1))
        assertEquals("3 of 5 steps completed", roadmapProgressDescription(3, 5))
    }

    @Test
    fun streakDotsDescriptionCoversGradedUngradedAndEmptyStates() {
        assertEquals("3 of 4 checks correct", streakDotsDescription(correctCount = 3, gradedCount = 4))
        assertEquals("1 of 1 check correct", streakDotsDescription(correctCount = 1, gradedCount = 1))
        assertEquals(
            "2 questions answered",
            streakDotsDescription(correctCount = 0, gradedCount = 0, answeredCount = 2, totalChecks = 2),
        )
        assertEquals(
            "1 question answered",
            streakDotsDescription(correctCount = 0, gradedCount = 0, answeredCount = 1, totalChecks = 1),
        )
        assertEquals(
            "0 of 3 checks answered",
            streakDotsDescription(correctCount = 0, gradedCount = 0, answeredCount = 0, totalChecks = 3),
        )
        assertEquals(
            "No checks yet",
            streakDotsDescription(correctCount = 0, gradedCount = 0, answeredCount = 0, totalChecks = 0),
        )
    }

    @Test
    fun masteryRingDescriptionFormatsMasteryAndKnowledgeCombinations() {
        assertEquals("Mastery: 80%, Solid", masteryRingDescription(0.8f, Knowledge.SOLID, answeredCount = 4))
        assertEquals("Mastery: 55%, Partial", masteryRingDescription(0.55f, Knowledge.PARTIAL, answeredCount = 3))
        assertEquals("Mastery: 25%, Shaky", masteryRingDescription(0.25f, Knowledge.SHAKY, answeredCount = 2))
        assertEquals("Mastery: 75%", masteryRingDescription(0.75f, null, answeredCount = 4))
        assertEquals("Mastery: Solid", masteryRingDescription(null, Knowledge.SOLID, answeredCount = 0))
        assertEquals("Step complete", masteryRingDescription(null, null, answeredCount = 0))
        assertEquals("Mastery unavailable", masteryRingDescription(null, null, answeredCount = 2))
        assertEquals("Mastery: 0%, Shaky", masteryRingDescription(-0.2f, Knowledge.SHAKY, answeredCount = 1))
    }

    @Test
    fun focusCardCounterDescriptionFormatsPositionAndClampsBounds() {
        assertEquals("Card 2 of 4", focusCardCounterDescription(currentIndex = 1, totalCards = 4))
        assertEquals("Card 1 of 1", focusCardCounterDescription(currentIndex = 0, totalCards = 1))
        assertEquals("Card 1 of 3", focusCardCounterDescription(currentIndex = -2, totalCards = 3))
        assertEquals("Card 3 of 3", focusCardCounterDescription(currentIndex = 10, totalCards = 3))
        assertEquals("No cards", focusCardCounterDescription(currentIndex = 0, totalCards = 0))
    }

    @Test
    fun graphDescriptionsHandleSingularAndPlural() {
        assertEquals("1 node, 1 link", graphStatsDescription(1, 1))
        assertEquals("12 nodes, 8 links", graphStatsDescription(12, 8))
        assertEquals(
            "Knowledge graph map with 5 ideas and 2 plan steps. Switch to List view to browse all ideas.",
            graphCanvasDescription(5, 2),
        )
        assertEquals(
            "Knowledge graph map with 1 idea. Switch to List view to browse all ideas.",
            graphCanvasDescription(1, 0),
        )
    }

    @Test
    fun accessibilityLabelsUseProvidedAppStrings() {
        val step = RoadmapNode(
            id = "s1",
            title = "Limits",
            state = RoadmapNodeState.DONE,
            mastery = 0.8f,
        )
        assertEquals(
            StringsEs.a11yRoadmapStepWithNumber(1, 3, "Limits"),
            roadmapNodeContentDescription(step, stepNumber = 1, totalSteps = 3, strings = StringsEs),
        )
        assertEquals(
            StringsFa.a11yRoadmapNodeStateWithMastery(StringsFa.roadmapNodeStateLabel(RoadmapNodeState.DONE), 80),
            roadmapNodeStateDescription(step, strings = StringsFa),
        )
        assertEquals(
            StringsFa.a11yFocusCardOfTotal(2, 5),
            focusCardCounterDescription(currentIndex = 1, totalCards = 5, strings = StringsFa),
        )
        assertEquals(
            StringsEs.a11yMasteryPercentAndKnowledge(90, StringsEs.knowledgeLabel(Knowledge.SOLID)),
            masteryRingDescription(0.9f, Knowledge.SOLID, answeredCount = 3, strings = StringsEs),
        )
    }
}
