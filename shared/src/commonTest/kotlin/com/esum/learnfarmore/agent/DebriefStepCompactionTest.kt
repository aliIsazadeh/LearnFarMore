package com.esum.learnfarmore.agent

import com.esum.learnfarmore.data.ProviderKind
import com.esum.learnfarmore.domain.Knowledge
import com.esum.learnfarmore.domain.LhMessage
import com.esum.learnfarmore.domain.PlanStep
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.domain.SessionPhase
import com.esum.learnfarmore.domain.StepDebrief
import com.esum.learnfarmore.domain.StepRun
import com.esum.learnfarmore.domain.StepStatus
import com.esum.learnfarmore.domain.ToolCall
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DebriefStepCompactionTest {

    private val step1 = PlanStep(id = "s1", title = "Density and mass", status = StepStatus.DONE)
    private val step2 = PlanStep(id = "s2", title = "Buoyant force", dependsOn = listOf("s1"), status = StepStatus.ACTIVE)

    private fun askCall(id: String, prompt: String): ToolCall =
        ToolCall(
            id = id,
            name = TeacherTools.ASK_QUESTION,
            arguments = buildJsonObject {
                put("prompt", prompt)
                put("purpose", "check")
            },
        )

    private fun setStepDoneCall(id: String, stepId: String): ToolCall =
        ToolCall(
            id = id,
            name = TeacherTools.SET_STEP_STATUS,
            arguments = buildJsonObject {
                put("step_id", stepId)
                put("status", "done")
            },
        )

    private fun setPlanCall(id: String): ToolCall =
        ToolCall(
            id = id,
            name = TeacherTools.SET_PLAN,
            arguments = buildJsonObject { put("steps", "[]") },
        )

    private fun verboseStepMessages(stepId: String, attempt: Int, callPrefix: String): List<LhMessage> {
        val filler = "Detailed explanation about how water molecules pack into a hexagonal lattice when freezing. ".repeat(6)
        return listOf(
            stepRunMarker(stepId, attempt),
            LhMessage.Assistant("Step $stepId attempt $attempt intro: $filler", listOf(askCall("${callPrefix}_q1", "Why does ice expand?"))),
            LhMessage.ToolResult("${callPrefix}_q1", """{"answer":"Hydrogen bonds hold molecules further apart.","confidence":"CONFIDENT","correct":true}"""),
            LhMessage.Assistant("Great reasoning! $filler", listOf(setStepDoneCall("${callPrefix}_done", stepId))),
            LhMessage.ToolResult("${callPrefix}_done", "Step $stepId is done."),
        )
    }

    @Test
    fun completedDebriefedStepCollapsesAndReducesTokenEstimate() {
        val probe = listOf(
            LhMessage.User("I want to understand: Why ice floats"),
            LhMessage.Assistant("Probing done.", emptyList()),
        )
        val planTurn = listOf(
            LhMessage.Assistant("Here is the plan.", listOf(setPlanCall("plan_1"))),
            LhMessage.ToolResult("plan_1", "Plan saved with 2 steps."),
        )
        val step1Msgs = verboseStepMessages("s1", attempt = 1, callPrefix = "s1a1")
        val step2Msgs = listOf(
            stepRunMarker("s2", 1),
            LhMessage.Assistant("Now let's look at buoyant force.", listOf(askCall("s2_q1", "What pushes upward?"))),
            LhMessage.ToolResult("s2_q1", """{"answer":"Displaced water weight.","confidence":"UNSURE","correct":true}"""),
        )
        val allMessages = probe + planTurn + step1Msgs + step2Msgs
        val step1From = probe.size + planTurn.size
        val step1To = step1From + step1Msgs.size - 1
        val step2From = step1To + 1

        val uncollapsed = Session(
            id = "sess-1",
            goal = "Why ice floats",
            createdAt = 0,
            updatedAt = 0,
            phase = SessionPhase.TEACHING,
            probeSummary = "Knows water freezes at 0C.",
            teachingFrom = probe.size,
            plan = listOf(step1, step2),
            messages = allMessages,
            stepRuns = listOf(
                StepRun(
                    stepId = "s1",
                    attempt = 1,
                    fromMessage = step1From,
                    toMessage = step1To,
                    startedAt = 1,
                    completedAt = 2,
                    debrief = null,
                    acknowledged = false,
                    stepTitle = step1.title,
                ),
                StepRun(
                    stepId = "s2",
                    attempt = 1,
                    fromMessage = step2From,
                    toMessage = null,
                    startedAt = 3,
                    stepTitle = step2.title,
                ),
            ),
        )
        val collapsed = uncollapsed.copy(
            stepRuns = listOf(
                uncollapsed.stepRuns[0].copy(
                    acknowledged = true,
                    debrief = StepDebrief(
                        summary = "You connected lattice spacing to lower ice density.",
                        knowledge = Knowledge.SOLID,
                        gaps = listOf("Linking density ratio to submerged fraction"),
                    ),
                ),
                uncollapsed.stepRuns[1],
            ),
        )

        val beforeEstimate = ContextCompactor.projectedTokenEstimate(uncollapsed)
        val afterEstimate = ContextCompactor.projectedTokenEstimate(collapsed)
        assertTrue(afterEstimate < beforeEstimate, "Expected collapsed estimate ($afterEstimate) < uncollapsed ($beforeEstimate)")

        val projected = collapsed.modelMessages()
        // probe summary + planTurn (2) + 1 recap for step 1 + step 2 verbatim (3) = 7
        assertEquals(7, projected.size)
        val recap = (projected[3] as LhMessage.User).text
        assertTrue(recap.startsWith(STEP_RECAP_PREFIX))
        assertTrue("Density and mass" in recap)
        assertTrue("attempt 1" in recap)
        assertTrue("You connected lattice spacing to lower ice density." in recap)
        assertTrue("Linking density ratio to submerged fraction" in recap)

        // Full transcript on disk is untouched
        assertEquals(allMessages, collapsed.messages)
        // Active step stays verbatim
        assertEquals(step2Msgs, projected.takeLast(step2Msgs.size))
    }

    @Test
    fun activeOrUndebriefedOrUnacknowledgedStepStaysVerbatim() {
        val step1Msgs = verboseStepMessages("s1", attempt = 1, callPrefix = "s1")
        val step2Msgs = listOf(
            stepRunMarker("s2", 1),
            LhMessage.Assistant("Working on step 2.", emptyList()),
        )
        val messages = step1Msgs + step2Msgs
        val base = Session(
            id = "sess-2",
            goal = "Goal",
            createdAt = 0,
            updatedAt = 0,
            phase = SessionPhase.TEACHING,
            probeSummary = "Summary.",
            teachingFrom = 0,
            plan = listOf(step1, step2),
            messages = messages,
            stepRuns = listOf(
                StepRun(
                    stepId = "s1",
                    attempt = 1,
                    fromMessage = 0,
                    toMessage = step1Msgs.lastIndex,
                    startedAt = 1,
                    completedAt = 2,
                    debrief = null,
                    acknowledged = true,
                    stepTitle = step1.title,
                ),
                StepRun(
                    stepId = "s2",
                    attempt = 1,
                    fromMessage = step1Msgs.size,
                    toMessage = null,
                    startedAt = 3,
                    stepTitle = step2.title,
                ),
            ),
        )

        // Un-debriefed (even if acknowledged) stays verbatim
        val undebriefedProjected = base.modelMessages()
        assertEquals(1 + messages.size, undebriefedProjected.size)
        assertEquals(messages, undebriefedProjected.drop(1))

        // Debriefed but not yet acknowledged stays verbatim
        val unacknowledged = base.copy(
            stepRuns = listOf(
                base.stepRuns[0].copy(
                    acknowledged = false,
                    debrief = StepDebrief(summary = "Good work.", knowledge = Knowledge.SOLID),
                ),
                base.stepRuns[1],
            ),
        )
        val unackedProjected = unacknowledged.modelMessages()
        assertEquals(1 + messages.size, unackedProjected.size)
        assertEquals(messages, unackedProjected.drop(1))
    }

    @Test
    fun retriedStepCollapsesPriorAttemptCleanly() {
        val attempt1Msgs = verboseStepMessages("s1", attempt = 1, callPrefix = "a1")
        val attempt2Msgs = listOf(
            stepRunMarker("s1", 2),
            LhMessage.Assistant("Let's try a fresh example for density.", listOf(askCall("a2_q1", "Compare cork and iron?"))),
            LhMessage.ToolResult("a2_q1", """{"answer":"Same volume, iron has more mass.","confidence":"CONFIDENT","correct":true}"""),
        )
        val messages = attempt1Msgs + attempt2Msgs
        val session = Session(
            id = "sess-retry",
            goal = "Density",
            createdAt = 0,
            updatedAt = 0,
            phase = SessionPhase.TEACHING,
            probeSummary = "Basic intuition.",
            teachingFrom = 0,
            plan = listOf(step1.copy(status = StepStatus.ACTIVE)),
            messages = messages,
            stepRuns = listOf(
                StepRun(
                    stepId = "s1",
                    attempt = 1,
                    fromMessage = 0,
                    toMessage = attempt1Msgs.lastIndex,
                    startedAt = 1,
                    completedAt = 2,
                    acknowledged = true,
                    stepTitle = step1.title,
                    debrief = StepDebrief(
                        summary = "Confused mass with weight on the first pass.",
                        knowledge = Knowledge.SHAKY,
                        gaps = listOf("Distinguishing mass per unit volume from total mass"),
                    ),
                ),
                StepRun(
                    stepId = "s1",
                    attempt = 2,
                    fromMessage = attempt1Msgs.size,
                    toMessage = null,
                    startedAt = 3,
                    stepTitle = step1.title,
                ),
            ),
        )

        val projected = session.modelMessages()
        // probe summary + 1 recap for attempt 1 + attempt 2 verbatim (3) = 5
        assertEquals(5, projected.size)
        val recap = (projected[1] as LhMessage.User).text
        assertTrue("Density and mass" in recap)
        assertTrue("attempt 1" in recap)
        assertTrue("Confused mass with weight on the first pass." in recap)
        assertTrue("Distinguishing mass per unit volume from total mass" in recap)
        assertEquals(attempt2Msgs, projected.drop(2))
    }

    @Test
    fun collapsedProjectionMapsCleanlyThroughAnthropicAndOpenAiMappers() {
        val planTurn = listOf(
            LhMessage.Assistant("Setting plan.", listOf(setPlanCall("plan_call"))),
            LhMessage.ToolResult("plan_call", "Plan saved with 2 steps."),
        )
        val step1Msgs = verboseStepMessages("s1", attempt = 1, callPrefix = "s1")
        val step2Msgs = listOf(
            stepRunMarker("s2", 1),
            LhMessage.Assistant("Step 2 question.", listOf(askCall("s2_q1", "Predict?"))),
            LhMessage.ToolResult("s2_q1", """{"answer":"Upward force","confidence":"CONFIDENT","correct":true}"""),
        )
        val messages = planTurn + step1Msgs + step2Msgs
        val session = Session(
            id = "sess-map",
            goal = "Buoyancy",
            createdAt = 0,
            updatedAt = 0,
            phase = SessionPhase.TEACHING,
            probeSummary = "Knows mass.",
            teachingFrom = 0,
            plan = listOf(step1, step2),
            messages = messages,
            stepRuns = listOf(
                StepRun(
                    stepId = "s1",
                    attempt = 1,
                    fromMessage = planTurn.size,
                    toMessage = planTurn.size + step1Msgs.lastIndex,
                    startedAt = 1,
                    completedAt = 2,
                    acknowledged = true,
                    stepTitle = step1.title,
                    debrief = StepDebrief(summary = "Solid on density.", knowledge = Knowledge.SOLID),
                ),
                StepRun(
                    stepId = "s2",
                    attempt = 1,
                    fromMessage = planTurn.size + step1Msgs.size,
                    toMessage = null,
                    startedAt = 3,
                    stepTitle = step2.title,
                ),
            ),
        )

        val projected = session.modelMessages()
        val prompt = TeachingPrompt.parts(session)

        // Anthropic mapping: strictly alternating user/assistant starting with user, every tool_use matched by tool_result
        val anthropicMessages = AnthropicClient.messagesJson(projected).map { it.jsonObject }
        val anthropicRoles = anthropicMessages.map { it.getValue("role").jsonPrimitive.content }
        assertEquals("user", anthropicRoles.first())
        for (i in 1 until anthropicRoles.size) {
            assertTrue(
                anthropicRoles[i] != anthropicRoles[i - 1],
                "Anthropic roles must alternate: $anthropicRoles",
            )
        }
        assertAnthropicToolPairsIntact(anthropicMessages)

        // OpenAI-compatible mapping: every tool message follows an assistant tool_call with matching id, no dangling calls
        val openAiRequest = OpenAiCompatibleClient.buildRequest("gpt-4o", prompt, projected, TeacherTools.specs)
        val openAiMessages = openAiRequest.getValue("messages").jsonArray.map { it.jsonObject }
        assertOpenAiToolPairsIntact(openAiMessages)
    }

    @Test
    fun replannedOrDeletedStepFallsBackToSnapshotTitleAndId() {
        val stepMsgs = verboseStepMessages("old_step", attempt = 1, callPrefix = "old")
        val session = Session(
            id = "sess-replan",
            goal = "Goal",
            createdAt = 0,
            updatedAt = 0,
            phase = SessionPhase.TEACHING,
            probeSummary = "Probe.",
            teachingFrom = 0,
            plan = listOf(PlanStep("new_step", "Replacement step")),
            messages = stepMsgs,
            stepRuns = listOf(
                StepRun(
                    stepId = "old_step",
                    attempt = 1,
                    fromMessage = 0,
                    toMessage = stepMsgs.lastIndex,
                    startedAt = 1,
                    completedAt = 2,
                    acknowledged = true,
                    stepTitle = "Original snapshot title",
                    debrief = StepDebrief(summary = "Covered basics.", knowledge = Knowledge.SOLID),
                ),
            ),
        )

        val recap = (session.modelMessages()[1] as LhMessage.User).text
        assertTrue("Original snapshot title" in recap)

        val blankTitleSession = session.copy(
            stepRuns = listOf(session.stepRuns.single().copy(stepTitle = "")),
        )
        val fallbackRecap = (blankTitleSession.modelMessages()[1] as LhMessage.User).text
        assertTrue("old_step" in fallbackRecap)
    }

    @Test
    fun contextFromSkipsPriorCompletedRunsAndCompactorCutsOnCollapsedBoundaries() = runTest {
        val step1Msgs = verboseStepMessages("s1", attempt = 1, callPrefix = "s1")
        val step2Msgs = verboseStepMessages("s2", attempt = 1, callPrefix = "s2")
        val activeMsgs = List(6) { i ->
            if (i % 2 == 0) LhMessage.User("Active learner turn $i")
            else LhMessage.Assistant("Active teacher turn $i", emptyList())
        }
        val messages = step1Msgs + step2Msgs + activeMsgs
        val step2From = step1Msgs.size
        val step2To = step2From + step2Msgs.lastIndex
        val activeFrom = step2To + 1

        val session = Session(
            id = "sess-ctx",
            goal = "Goal",
            createdAt = 0,
            updatedAt = 0,
            phase = SessionPhase.TEACHING,
            probeSummary = "Probe.",
            teachingFrom = 0,
            contextSummary = "Already summarized step 1.",
            contextFrom = step2From,
            plan = listOf(step1, step2.copy(status = StepStatus.DONE), PlanStep("s3", "Step 3", status = StepStatus.ACTIVE)),
            messages = messages,
            stepRuns = listOf(
                StepRun(
                    stepId = "s1",
                    attempt = 1,
                    fromMessage = 0,
                    toMessage = step1Msgs.lastIndex,
                    startedAt = 1,
                    completedAt = 2,
                    acknowledged = true,
                    stepTitle = step1.title,
                    debrief = StepDebrief(summary = "Step 1 debrief.", knowledge = Knowledge.SOLID),
                ),
                StepRun(
                    stepId = "s2",
                    attempt = 1,
                    fromMessage = step2From,
                    toMessage = step2To,
                    startedAt = 3,
                    completedAt = 4,
                    acknowledged = true,
                    stepTitle = step2.title,
                    debrief = StepDebrief(summary = "Step 2 debrief.", knowledge = Knowledge.SOLID),
                ),
                StepRun(
                    stepId = "s3",
                    attempt = 1,
                    fromMessage = activeFrom,
                    toMessage = null,
                    startedAt = 5,
                    stepTitle = "Step 3",
                ),
            ),
        )

        // Step 1 precedes contextFrom so it must NOT reappear; Step 2 collapses; active stays verbatim
        val projected = session.modelMessages()
        assertFalse(projected.any { it is LhMessage.User && "Step 1 debrief." in it.text })
        assertTrue((projected[1] as LhMessage.User).text.contains("Step 2 debrief."))
        assertEquals(1 + 1 + activeMsgs.size, projected.size)

        // Force compaction: cut must land on a projected entry boundary (never inside step 2)
        val client = object : ModelClient {
            override suspend fun complete(prompt: PromptParts, messages: List<LhMessage>, tools: List<ToolSpec>): ModelReply =
                ModelReply("New checkpoint.", emptyList())
        }
        val compacted = ContextCompactor(client, clock = { 50L })
            .compactIfNeeded(session, ProviderKind.ANTHROPIC, "claude-sonnet-4-5", force = true)
        assertTrue(compacted.contextFrom >= activeFrom, "Expected cut >= $activeFrom, got ${compacted.contextFrom}")
        assertFalse(compacted.messages[compacted.contextFrom] is LhMessage.ToolResult)
    }

    @Test
    fun boundarySplittingToolPairPreventsCollapsingCorruptedRun() {
        // Corrupt run whose toMessage stops at Assistant(toolCall) while ToolResult sits at toMessage + 1
        val messages = listOf(
            stepRunMarker("s1", 1),
            LhMessage.Assistant("Ask?", listOf(askCall("c1", "Q?"))),
            LhMessage.ToolResult("c1", """{"answer":"A","confidence":"CONFIDENT","correct":true}"""),
            LhMessage.User("Next"),
        )
        val session = Session(
            id = "sess-corrupt",
            goal = "Goal",
            createdAt = 0,
            updatedAt = 0,
            phase = SessionPhase.TEACHING,
            probeSummary = "Probe.",
            teachingFrom = 0,
            plan = listOf(step1),
            messages = messages,
            stepRuns = listOf(
                StepRun(
                    stepId = "s1",
                    attempt = 1,
                    fromMessage = 0,
                    toMessage = 1, // splits c1 Assistant and ToolResult!
                    startedAt = 1,
                    completedAt = 2,
                    acknowledged = true,
                    stepTitle = step1.title,
                    debrief = StepDebrief(summary = "Should not collapse.", knowledge = Knowledge.SOLID),
                ),
            ),
        )

        val projected = session.modelMessages()
        // Must stay verbatim rather than leaving an orphaned ToolResult
        assertEquals(1 + messages.size, projected.size)
        assertAnthropicToolPairsIntact(AnthropicClient.messagesJson(projected).map { it.jsonObject })
        val openAiMessages = OpenAiCompatibleClient.buildRequest("gpt-4o", PromptParts("s"), projected, TeacherTools.specs)
            .getValue("messages").jsonArray.map { it.jsonObject }
        assertOpenAiToolPairsIntact(openAiMessages)
    }

    @Test
    fun overlappingRunsDoNotDuplicateMessagesAndForcedCompactionNeverSplitsToolPair() = runTest {
        val step1Msgs = verboseStepMessages("s1", attempt = 1, callPrefix = "ov1")
        val tailMsgs = listOf(
            LhMessage.Assistant("Question", listOf(askCall("tail_q", "Check?"))),
            LhMessage.ToolResult("tail_q", """{"answer":"Yes","confidence":"CONFIDENT","correct":true}"""),
        )
        val messages = step1Msgs + tailMsgs
        val session = Session(
            id = "sess-overlap",
            goal = "Goal",
            createdAt = 0,
            updatedAt = 0,
            phase = SessionPhase.TEACHING,
            probeSummary = "Probe.",
            teachingFrom = 0,
            plan = listOf(step1),
            messages = messages,
            stepRuns = listOf(
                StepRun(
                    stepId = "s1",
                    attempt = 1,
                    fromMessage = 0,
                    toMessage = step1Msgs.lastIndex,
                    startedAt = 1,
                    completedAt = 2,
                    acknowledged = true,
                    stepTitle = step1.title,
                    debrief = StepDebrief(summary = "Primary summary.", knowledge = Knowledge.SOLID),
                ),
                // Overlapping duplicate run covering a subset
                StepRun(
                    stepId = "s1",
                    attempt = 2,
                    fromMessage = 1,
                    toMessage = step1Msgs.lastIndex,
                    startedAt = 3,
                    completedAt = 4,
                    acknowledged = true,
                    stepTitle = step1.title,
                    debrief = StepDebrief(summary = "Duplicate overlapping summary.", knowledge = Knowledge.SOLID),
                ),
            ),
        )

        val projected = session.modelMessages()
        // probe summary + 1 recap (not 2) + 2 tail messages = 4
        assertEquals(4, projected.size)
        assertTrue((projected[1] as LhMessage.User).text.contains("Primary summary."))
        assertFalse(projected.any { it is LhMessage.User && "Duplicate overlapping summary." in it.text })

        // Forced compaction on [recap, Assistant(tail_q), ToolResult(tail_q)]: midpoint is index 1 (Assistant),
        // which snaps to 0, and forward scan skips index 2 (ToolResult) -> must not split tool pair.
        val client = object : ModelClient {
            override suspend fun complete(prompt: PromptParts, messages: List<LhMessage>, tools: List<ToolSpec>): ModelReply =
                ModelReply("Compacted.", emptyList())
        }
        val compacted = ContextCompactor(client, clock = { 60L })
            .compactIfNeeded(session, ProviderKind.ANTHROPIC, "claude-sonnet-4-5", force = true)
        val compactedProjected = compacted.modelMessages()
        assertAnthropicToolPairsIntact(AnthropicClient.messagesJson(compactedProjected).map { it.jsonObject })
        val openAiMessages = OpenAiCompatibleClient.buildRequest("gpt-4o", PromptParts("s"), compactedProjected, TeacherTools.specs)
            .getValue("messages").jsonArray.map { it.jsonObject }
        assertOpenAiToolPairsIntact(openAiMessages)
    }

    private fun assertAnthropicToolPairsIntact(turns: List<JsonObject>) {
        var expectedToolIds = emptySet<String>()
        for (turn in turns) {
            val role = turn.getValue("role").jsonPrimitive.content
            val blocks = turn.getValue("content").jsonArray.map { it.jsonObject }
            if (role == "assistant") {
                assertTrue(expectedToolIds.isEmpty(), "Dangling tool_use ids with no tool_result: $expectedToolIds")
                expectedToolIds = blocks
                    .filter { it.getValue("type").jsonPrimitive.content == "tool_use" }
                    .map { it.getValue("id").jsonPrimitive.content }
                    .toSet()
            } else {
                val resultIds = blocks
                    .filter { it.getValue("type").jsonPrimitive.content == "tool_result" }
                    .map { it.getValue("tool_use_id").jsonPrimitive.content }
                    .toSet()
                assertEquals(expectedToolIds, resultIds, "Tool results must match preceding assistant tool_use ids")
                expectedToolIds = emptySet()
            }
        }
        assertTrue(expectedToolIds.isEmpty(), "Trailing dangling tool_use ids: $expectedToolIds")
    }

    private fun assertOpenAiToolPairsIntact(messages: List<JsonObject>) {
        val pendingToolIds = mutableSetOf<String>()
        for (msg in messages) {
            val role = msg.getValue("role").jsonPrimitive.content
            when (role) {
                "assistant" -> {
                    assertTrue(pendingToolIds.isEmpty(), "Dangling OpenAI tool_calls before next assistant: $pendingToolIds")
                    val toolCalls = msg["tool_calls"] as? JsonArray
                    toolCalls?.forEach { call ->
                        pendingToolIds += call.jsonObject.getValue("id").jsonPrimitive.content
                    }
                }
                "tool" -> {
                    val id = msg.getValue("tool_call_id").jsonPrimitive.content
                    assertTrue(pendingToolIds.remove(id), "Orphaned OpenAI tool message for id=$id")
                }
                else -> {
                    assertTrue(pendingToolIds.isEmpty(), "Dangling OpenAI tool_calls before role=$role: $pendingToolIds")
                }
            }
        }
        assertTrue(pendingToolIds.isEmpty(), "Trailing dangling OpenAI tool_calls: $pendingToolIds")
    }
}
