package com.esum.learnfarmore.agent

import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.domain.LhMessage
import com.esum.learnfarmore.domain.PlanStep
import com.esum.learnfarmore.domain.Proposition
import com.esum.learnfarmore.domain.SessionPhase
import com.esum.learnfarmore.domain.SessionUsage
import com.esum.learnfarmore.domain.StepStatus
import com.esum.learnfarmore.domain.ToolCall
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class TeachingAgentTest {

    private val json = Json
    private var now = 1_000L
    private val start = TeachingState(newSession("s1", "Why is the sky blue?", 0), KnowledgeGraph())
    private val teachingStart = start.copy(
        session = start.session.copy(phase = SessionPhase.TEACHING, probeSummary = "Knows light is a wave.", teachingFrom = 1),
    )

    private class ScriptedClient(vararg replies: ModelReply) : ModelClient {
        private val queue = ArrayDeque(replies.toList())
        val requests = mutableListOf<List<LhMessage>>()
        val toolSets = mutableListOf<List<String>>()

        override suspend fun complete(prompt: PromptParts, messages: List<LhMessage>, tools: List<ToolSpec>): ModelReply {
            requests += messages
            toolSets += tools.map { it.name }
            return queue.removeFirst()
        }
    }

    private fun agent(
        client: ModelClient,
        maxModelCalls: Int = 8,
        maxProbes: Int? = null,
        allowWrittenQuestions: Boolean = true,
    ) = TeachingAgent(client, { now++ }, maxModelCalls, maxProbes, allowWrittenQuestions = allowWrittenQuestions)

    private fun call(id: String, name: String, arguments: JsonObjectBuilder.() -> Unit) =
        ToolCall(id, name, buildJsonObject(arguments))

    private fun question(id: String, prompt: String = "What is light?", purpose: String = "probe") =
        call(id, TeacherTools.ASK_QUESTION) {
            put("prompt", prompt)
            put("purpose", purpose)
        }

    private fun checkMcq(id: String, prompt: String, correct: String = "A") =
        call(id, TeacherTools.ASK_QUESTION) {
            put("prompt", prompt)
            put("purpose", "check")
            putJsonArray("options") { add("A"); add("B"); add("C"); add("D") }
            put("correct_option", correct)
        }

    @Test
    fun pausesOnQuestion() = runTest {
        val client = ScriptedClient(ModelReply("Let's see where you are.", listOf(question("q1"))))

        val result = agent(client).run(start) {}

        assertEquals(1, client.requests.size)
        val status = assertIs<SessionStatus.AwaitingAnswer>(result.session.status())
        assertEquals("What is light?", status.question.prompt)
        assertEquals(QuestionPurpose.PROBE, status.question.purpose)
    }

    @Test
    fun executesToolsUntilRoadmapGateStopsAfterSetPlan() = runTest {
        val plan = call("c1", TeacherTools.SET_PLAN) {
            putJsonArray("steps") {
                addJsonObject { put("id", "s1"); put("title", "Light is a mix of colors") }
                addJsonObject {
                    put("id", "s2"); put("title", "Air scatters blue light more")
                    putJsonArray("depends_on") { add("s1") }
                }
            }
        }
        val client = ScriptedClient(
            ModelReply("", listOf(plan)),
            ModelReply("Should not run before learner opens a step.", emptyList()),
        )
        val updates = mutableListOf<TeachingState>()

        val result = agent(client).run(teachingStart) { updates += it }

        assertEquals(1, client.requests.size)
        assertEquals(1, updates.size)
        assertEquals(listOf("s1", "s2"), result.session.plan.map { it.id })
        assertIs<LessonStage.Roadmap>(result.session.lessonStage())
    }

    @Test
    fun showsOnlyTheFirstQuestion() = runTest {
        val client = ScriptedClient(ModelReply("", listOf(question("q1", "First?"), question("q2", "Second?"))))

        val result = agent(client).run(start) {}

        val status = assertIs<SessionStatus.AwaitingAnswer>(result.session.status())
        assertEquals("q1", status.question.callId)
        val rejected = result.session.messages.filterIsInstance<LhMessage.ToolResult>().single()
        assertEquals("q2", rejected.callId)
        assertTrue(rejected.isError)
    }

    @Test
    fun answerResumesTeacher() = runTest {
        val client = ScriptedClient(
            ModelReply("", listOf(question("q1"))),
            ModelReply("Good, let's build on that.", emptyList()),
        )
        val paused = agent(client).run(start) {}
        val pending = assertIs<SessionStatus.AwaitingAnswer>(paused.session.status()).question

        val answered = paused.session.withAnswer(pending, LearnerAnswer("Waves", "Not sure", Confidence.UNSURE), json, now)
        assertEquals(SessionStatus.NeedsTeacher, answered.status())

        val result = agent(client).run(paused.copy(session = answered)) {}

        val sentAnswer = client.requests[1].last()
        assertIs<LhMessage.ToolResult>(sentAnswer)
        assertTrue("UNSURE" in sentAnswer.content)
        assertEquals(SessionStatus.AwaitingLearner, result.session.status())
    }

    @Test
    fun renamesReusedCallIds() = runTest {
        val client = ScriptedClient(
            ModelReply("", listOf(question("call_0", "First?"))),
            ModelReply("", listOf(question("call_0", "Second?"))),
        )
        val first = agent(client).run(start) {}
        val pending = assertIs<SessionStatus.AwaitingAnswer>(first.session.status()).question
        val answered = first.session.withAnswer(pending, LearnerAnswer("A", confidence = Confidence.CONFIDENT), json, now)

        val second = agent(client).run(first.copy(session = answered)) {}

        val next = assertIs<SessionStatus.AwaitingAnswer>(second.session.status()).question
        assertEquals("call_0_2", next.callId)
        assertEquals("Second?", next.prompt)
    }

    @Test
    fun marksStepStatus() = runTest {
        val plan = call("c1", TeacherTools.SET_PLAN) {
            putJsonArray("steps") { addJsonObject { put("id", "s1"); put("title", "Light is a mix of colors") } }
        }
        val active = call("c2", TeacherTools.SET_STEP_STATUS) { put("step_id", "s1"); put("status", "active") }
        val client = ScriptedClient(ModelReply("", listOf(plan, active)), ModelReply("Go on.", emptyList()))

        val result = agent(client).run(teachingStart) {}

        assertEquals(StepStatus.ACTIVE, result.session.plan.single().status)
    }

    @Test
    fun learnerModelNoteIsAcceptedAndBlankOneRejected() = runTest {
        val note = call("n1", TeacherTools.NOTE_LEARNER_MODEL) { put("note", "Thinks light is a wave only.") }
        val blank = call("n2", TeacherTools.NOTE_LEARNER_MODEL) { put("note", " ") }
        val client = ScriptedClient(ModelReply("", listOf(note, blank)), ModelReply("Go on.", emptyList()))

        val result = agent(client).run(teachingStart) {}

        val results = result.session.messages.filterIsInstance<LhMessage.ToolResult>().associateBy { it.callId }
        assertTrue(results.getValue("n1").isError.not())
        assertTrue(results.getValue("n2").isError)
        assertEquals(SessionStatus.AwaitingLearner, result.session.status())
    }

    @Test
    fun emptyReplyFailsWithoutSaving() = runTest {
        val client = ScriptedClient(ModelReply("  ", emptyList()))
        val updates = mutableListOf<TeachingState>()

        assertFailsWith<ModelException> { agent(client).run(start) { updates += it } }

        assertTrue(updates.isEmpty())
    }

    @Test
    fun probeLimitRefusesExtraProbes() = runTest {
        val client = ScriptedClient(
            ModelReply("", listOf(question("q1", "First?"))),
            ModelReply("", listOf(question("q2", "Second?"))),
            ModelReply("Let's plan.", emptyList()),
        )
        val first = agent(client, maxProbes = 1).run(start) {}
        val pending = assertIs<SessionStatus.AwaitingAnswer>(first.session.status()).question
        val answered = first.session.withAnswer(pending, LearnerAnswer("A", confidence = Confidence.CONFIDENT), json, now)

        val second = agent(client, maxProbes = 1).run(first.copy(session = answered)) {}

        val refused = second.session.messages.filterIsInstance<LhMessage.ToolResult>().last()
        assertEquals("q2", refused.callId)
        assertTrue(refused.isError)
        assertEquals(SessionStatus.AwaitingLearner, second.session.status())
    }

    @Test
    fun probeDoneHandsOffToTeacherWithOnlyTheSummary() = runTest {
        val done = call("d1", TeacherTools.PROBE_DONE) { put("summary", "Knows light is a wave; wants to know why scattering favors blue.") }
        val plan = call("p1", TeacherTools.SET_PLAN) {
            putJsonArray("steps") { addJsonObject { put("id", "s1"); put("title", "Short waves scatter more") } }
        }
        val client = ScriptedClient(
            ModelReply("", listOf(question("q1", "What is light?"))),
            ModelReply("", listOf(done)),
            ModelReply("", listOf(plan)),
        )
        val first = agent(client).run(start) {}
        val pending = assertIs<SessionStatus.AwaitingAnswer>(first.session.status()).question
        val answered = first.session.withAnswer(pending, LearnerAnswer("A wave", confidence = Confidence.CONFIDENT), json, now)

        val result = agent(client).run(first.copy(session = answered)) {}

        assertEquals(SessionPhase.TEACHING, result.session.phase)
        assertEquals(listOf("s1"), result.session.plan.map { it.id })
        assertIs<LessonStage.Roadmap>(result.session.lessonStage())
        val teacherRequest = client.requests[2]
        assertEquals(1, teacherRequest.size)
        assertTrue((teacherRequest.single() as LhMessage.User).text.contains("wants to know why scattering favors blue"))
    }

    @Test
    fun planningBeforeProbeDoneIsRejected() = runTest {
        val plan = call("p1", TeacherTools.SET_PLAN) {
            putJsonArray("steps") { addJsonObject { put("id", "s1"); put("title", "Anything") } }
        }
        val client = ScriptedClient(ModelReply("", listOf(plan)), ModelReply("Let me probe first.", emptyList()))

        val result = agent(client).run(start) {}

        assertTrue(result.session.plan.isEmpty())
        assertTrue(result.session.messages.filterIsInstance<LhMessage.ToolResult>().first().isError)
        assertEquals(SessionPhase.PROBING, result.session.phase)
    }

    @Test
    fun probeLimitForcesProbeDone() = runTest {
        val client = ScriptedClient(
            ModelReply("", listOf(question("q1", "First?"))),
            ModelReply("", listOf(question("q2", "Second?"))),
            ModelReply("Wrapping up.", emptyList()),
        )
        val first = agent(client, maxProbes = 1).run(start) {}
        val pending = assertIs<SessionStatus.AwaitingAnswer>(first.session.status()).question
        val answered = first.session.withAnswer(pending, LearnerAnswer("A", confidence = Confidence.CONFIDENT), json, now)

        val second = agent(client, maxProbes = 1).run(first.copy(session = answered)) {}

        val refused = second.session.messages.filterIsInstance<LhMessage.ToolResult>().last()
        assertTrue(refused.isError)
        assertTrue("probe_done" in refused.content)
    }

    @Test
    fun displayOptionsAreStableAndEndWithDontKnow() {
        val question = Question("q9", "Why?", QuestionPurpose.CHECK, listOf("a", "b", "c", "d"))

        val shown = question.displayOptions()

        assertEquals(shown, question.displayOptions())
        assertEquals(listOf("a", "b", "c", "d"), shown.dropLast(1).sorted())
        assertEquals(TeacherTools.DONT_KNOW, shown.last())
        assertTrue(Question("q9", "Why?", QuestionPurpose.CHECK, emptyList()).displayOptions().isEmpty())
    }

    @Test
    fun stopsAfterMaxModelCalls() = runTest {
        val looping = { id: String -> ModelReply("", listOf(call(id, TeacherTools.SET_STEP_STATUS) { put("step_id", "x"); put("status", "done") })) }
        val client = ScriptedClient(looping("c1"), looping("c2"), looping("c3"))

        val result = agent(client, maxModelCalls = 2).run(start) {}

        assertEquals(2, client.requests.size)
        assertEquals(SessionStatus.NeedsTeacher, result.session.status())
    }

    @Test
    fun proberGraphLookupContinuesThenQuestionStops() = runTest {
        val graph = KnowledgeGraph(
            listOf(Proposition("p1", "Light is a wave", sessionId = "prior", createdAt = 1)),
        )
        val state = start.copy(graph = graph, sessionLabels = mapOf("prior" to "Earlier light"))
        val list = call("g1", TeacherTools.LIST_SESSIONS) {}
        val ask = question("q1", "What is light?")
        val client = ScriptedClient(
            ModelReply("", listOf(list)),
            ModelReply("Let's check.", listOf(ask)),
        )

        val result = agent(client).run(state) {}

        assertTrue(TeacherTools.LIST_SESSIONS in client.toolSets.first())
        assertFalse(TeacherTools.LIST_SESSIONS in TeacherTools.specs.map { it.name })
        val listed = result.session.messages.filterIsInstance<LhMessage.ToolResult>().first { it.callId == "g1" }
        assertTrue(listed.content.contains("Earlier light"))
        assertFalse(listed.isError)
        assertIs<SessionStatus.AwaitingAnswer>(result.session.status())
        assertEquals(2, client.requests.size)
    }

    @Test
    fun teacherRefusesGraphLookupTools() = runTest {
        val client = ScriptedClient(
            ModelReply("", listOf(call("g1", TeacherTools.LIST_SESSIONS) {})),
            ModelReply("Go on.", emptyList()),
        )

        val result = agent(client).run(teachingStart) {}

        val refused = result.session.messages.filterIsInstance<LhMessage.ToolResult>().first { it.callId == "g1" }
        assertTrue(refused.isError)
        assertTrue(refused.content.contains("not available"))
    }

    @Test
    fun accumulatesUsageAndUpdatesLastInputTokensWithTotalInput() = runTest {
        val note = call("n1", TeacherTools.NOTE_LEARNER_MODEL) { put("note", "Holds wave model.") }
        val client = ScriptedClient(
            ModelReply("", listOf(note), usage = TokenUsage(input = 50, output = 15, cacheRead = 120, cacheWrite = 30)),
            ModelReply("Nice progress.", emptyList(), usage = null),
        )

        val result = agent(client).run(teachingStart) {}

        assertEquals(200, result.session.lastInputTokens)
        assertEquals(
            SessionUsage(
                inputTokens = 50,
                outputTokens = 15,
                cacheReadTokens = 120,
                cacheWriteTokens = 30,
                requests = 2,
            ),
            result.session.usage,
        )
    }

    private class StreamingScriptedClient(
        private vararg val chunksAndReplies: Pair<List<String>, ModelReply>,
    ) : ModelClient {
        private var index = 0

        override suspend fun complete(prompt: PromptParts, messages: List<LhMessage>, tools: List<ToolSpec>): ModelReply =
            chunksAndReplies[index++].second

        override suspend fun completeStream(
            prompt: PromptParts,
            messages: List<LhMessage>,
            tools: List<ToolSpec>,
            onTextDelta: (String) -> Unit,
        ): ModelReply {
            val (chunks, reply) = chunksAndReplies[index++]
            chunks.forEach(onTextDelta)
            return reply
        }
    }

    @Test
    fun streamingResetsBetweenMultiToolCalls() = runTest {
        val noteCall = call("n1", TeacherTools.NOTE_LEARNER_MODEL) { put("note", "Good start.") }
        val client = StreamingScriptedClient(
            listOf("Thinking ", "aloud") to ModelReply("Thinking aloud", listOf(noteCall)),
            listOf("Here ", "we go.") to ModelReply("Here we go.", emptyList()),
        )
        val events = mutableListOf<String>()

        val result = agent(client).run(
            initial = teachingStart,
            onStreamDelta = { events += "delta:$it" },
            onStreamReset = { events += "reset" },
            onUpdate = { events += "update:${it.session.messages.size}" },
        )

        assertEquals(
            listOf(
                "reset",
                "delta:Thinking ",
                "delta:aloud",
                "reset",
                "update:3",
                "reset",
                "delta:Here ",
                "delta:we go.",
                "reset",
                "update:4",
            ),
            events,
        )
        assertEquals(SessionStatus.AwaitingLearner, result.session.status())
    }

    @Test
    fun batchedCheckQuestionsProgressLocallyThenResumeTeacher() = runTest {
        val step = PlanStep("s1", "Short waves scatter more")
        val inStep = teachingStart.copy(
            session = teachingStart.session
                .copy(plan = listOf(step))
                .withStepRunStarted(step, 100L),
        )
        val client = ScriptedClient(
            ModelReply(
                "Short wavelengths scatter more strongly.",
                listOf(
                    checkMcq("q1", "First check?", "A"),
                    checkMcq("q2", "Second check?", "B"),
                    checkMcq("q3", "Third check?", "C"),
                ),
            ),
            ModelReply("All three landed nicely.", emptyList()),
        )

        val afterBatch = agent(client).run(inStep) {}
        assertEquals(1, client.requests.size)
        assertTrue(afterBatch.session.messages.filterIsInstance<LhMessage.ToolResult>().isEmpty())

        val s1 = assertIs<SessionStatus.AwaitingAnswer>(afterBatch.session.status())
        assertEquals("q1", s1.question.callId)

        // Answer Q1 -> Q2 surfaces locally without a model call
        val afterQ1 = afterBatch.session.withAnswer(s1.question, LearnerAnswer("A", confidence = Confidence.CONFIDENT), json, now++)
        val s2 = assertIs<SessionStatus.AwaitingAnswer>(afterQ1.status())
        assertEquals("q2", s2.question.callId)
        agent(client).run(afterBatch.copy(session = afterQ1)) {}
        assertEquals(1, client.requests.size)

        // Answer Q2 -> Q3 surfaces locally without a model call
        val afterQ2 = afterQ1.withAnswer(s2.question, LearnerAnswer("B", confidence = Confidence.UNSURE), json, now++)
        val s3 = assertIs<SessionStatus.AwaitingAnswer>(afterQ2.status())
        assertEquals("q3", s3.question.callId)
        agent(client).run(afterBatch.copy(session = afterQ2)) {}
        assertEquals(1, client.requests.size)

        // Answer Q3 -> NeedsTeacher and teacher resumes with all 3 answers
        val afterQ3 = afterQ2.withAnswer(s3.question, LearnerAnswer("C", confidence = Confidence.CONFIDENT), json, now++)
        assertEquals(SessionStatus.NeedsTeacher, afterQ3.status())

        val resumed = agent(client).run(afterBatch.copy(session = afterQ3)) {}
        assertEquals(2, client.requests.size)
        val sentResults = client.requests[1].takeLast(3).filterIsInstance<LhMessage.ToolResult>()
        assertEquals(listOf("q1", "q2", "q3"), sentResults.map { it.callId })
        assertEquals(SessionStatus.AwaitingLearner, resumed.session.status())
    }

    @Test
    fun batchedCheckQuestionsRejectMoreThanThree() = runTest {
        val step = PlanStep("s1", "Step 1")
        val inStep = teachingStart.copy(
            session = teachingStart.session
                .copy(plan = listOf(step))
                .withStepRunStarted(step, 100L),
        )
        val client = ScriptedClient(
            ModelReply(
                "Quick checks.",
                listOf(
                    checkMcq("q1", "One?"),
                    checkMcq("q2", "Two?"),
                    checkMcq("q3", "Three?"),
                    checkMcq("q4", "Four?"),
                ),
            ),
        )

        val result = agent(client).run(inStep) {}
        val errors = result.session.messages.filterIsInstance<LhMessage.ToolResult>()
        assertEquals(1, errors.size)
        assertEquals("q4", errors.single().callId)
        assertTrue(errors.single().isError)
        assertEquals("q1", assertIs<SessionStatus.AwaitingAnswer>(result.session.status()).question.callId)
    }

    @Test
    fun rejectsAskQuestionPairedWithSetStepStatusDoneInEitherOrder() = runTest {
        val step = PlanStep("s1", "Step 1")
        val inStep = teachingStart.copy(
            session = teachingStart.session
                .copy(plan = listOf(step))
                .withStepRunStarted(step, 100L),
        )
        val done = call("d1", TeacherTools.SET_STEP_STATUS) {
            put("step_id", "s1")
            put("status", "done")
        }

        // Order 1: ask_question BEFORE set_step_status done
        val res1 = agent(ScriptedClient(ModelReply("", listOf(checkMcq("q1", "Check?"), done)))).run(inStep) {}
        val q1Err = res1.session.messages.filterIsInstance<LhMessage.ToolResult>().first { it.callId == "q1" }
        assertTrue(q1Err.isError)
        assertEquals(StepStatus.DONE, res1.session.plan.single().status)
        assertEquals(null, res1.session.pendingQuestion())
        assertIs<LessonStage.Debrief>(res1.session.lessonStage())

        // Order 2: set_step_status done BEFORE ask_question
        val res2 = agent(ScriptedClient(ModelReply("", listOf(done, checkMcq("q2", "Check?"))))).run(inStep) {}
        val q2Err = res2.session.messages.filterIsInstance<LhMessage.ToolResult>().first { it.callId == "q2" }
        assertTrue(q2Err.isError)
        assertEquals(StepStatus.DONE, res2.session.plan.single().status)
        assertEquals(null, res2.session.pendingQuestion())
    }

    @Test
    fun batchedChecksRespectPerStepQuestionCapWithoutClosingWhileAcceptedPending() = runTest {
        val step = PlanStep("s1", "Step 1")
        val inStep = teachingStart.copy(
            session = teachingStart.session
                .copy(plan = listOf(step))
                .withStepRunStarted(step, 100L),
        )
        val client = ScriptedClient(
            ModelReply("", listOf(checkMcq("q1", "One?"), checkMcq("q2", "Two?"))),
            ModelReply("", listOf(checkMcq("q3", "Three?"), checkMcq("q4", "Four?"), checkMcq("q5", "Five?"))),
        )
        val cappedAgent = TeachingAgent(client, { now++ }, maxStepQuestions = 4)

        val turn1 = cappedAgent.run(inStep) {}
        val q1 = assertIs<SessionStatus.AwaitingAnswer>(turn1.session.status()).question
        val afterQ1 = turn1.session.withAnswer(q1, LearnerAnswer("A", confidence = Confidence.CONFIDENT), json, now++)
        val q2 = assertIs<SessionStatus.AwaitingAnswer>(afterQ1.status()).question
        val afterQ2 = afterQ1.withAnswer(q2, LearnerAnswer("A", confidence = Confidence.CONFIDENT), json, now++)

        // 2 questions asked so far; cap is 4. Batch of 3 should accept q3 & q4 and reject q5 without closing run.
        val turn2 = cappedAgent.run(turn1.copy(session = afterQ2)) {}
        val rejected = turn2.session.messages.filterIsInstance<LhMessage.ToolResult>().last()
        assertEquals("q5", rejected.callId)
        assertTrue(rejected.isError)
        assertIs<LessonStage.InStep>(turn2.session.lessonStage())
        assertEquals("q3", assertIs<SessionStatus.AwaitingAnswer>(turn2.session.status()).question.callId)
    }

    @Test
    fun practiceAndPredictRemainSingleQuestionPerTurn() = runTest {
        val (graph, prop) = KnowledgeGraph().add("Blue light scatters more", emptyList(), "s0", 1L)
        val practiceState = TeachingState(newPracticeSession("p1", listOf(prop.id), graph, 10L), graph)
        val practiceClient = ScriptedClient(
            ModelReply(
                "Try this.",
                listOf(
                    question("pq1", "Problem 1?", purpose = "practice"),
                    question("pq2", "Problem 2?", purpose = "practice"),
                ),
            ),
        )
        val practiceRes = agent(practiceClient).run(practiceState) {}
        val practiceErr = practiceRes.session.messages.filterIsInstance<LhMessage.ToolResult>().single()
        assertEquals("pq2", practiceErr.callId)
        assertTrue(practiceErr.isError)
        assertEquals("pq1", assertIs<SessionStatus.AwaitingAnswer>(practiceRes.session.status()).question.callId)

        // Predict during teaching also remains single-question
        val step = PlanStep("s1", "Step 1")
        val inStep = teachingStart.copy(
            session = teachingStart.session
                .copy(plan = listOf(step))
                .withStepRunStarted(step, 100L),
        )
        val predictClient = ScriptedClient(
            ModelReply(
                "Guess first.",
                listOf(
                    question("pr1", "Predict 1?", purpose = "predict"),
                    question("pr2", "Predict 2?", purpose = "predict"),
                ),
            ),
        )
        val predictRes = agent(predictClient).run(inStep) {}
        val predictErr = predictRes.session.messages.filterIsInstance<LhMessage.ToolResult>().single()
        assertEquals("pr2", predictErr.callId)
        assertTrue(predictErr.isError)
        assertEquals("pr1", assertIs<SessionStatus.AwaitingAnswer>(predictRes.session.status()).question.callId)
    }

    @Test
    fun rejectsWrittenQuestionsWhenDisabledAndDisallowsBatchingWritten() = runTest {
        val disabledClient = ScriptedClient(
            ModelReply("", listOf(question("q1", "Explain in words?", purpose = "probe"))),
            ModelReply("Let's use choices.", listOf(checkMcq("q2", "Pick one?"))),
        )
        val res1 = agent(disabledClient, allowWrittenQuestions = false).run(start) {}
        val err1 = res1.session.messages.filterIsInstance<LhMessage.ToolResult>().first { it.callId == "q1" }
        assertTrue(err1.isError)
        assertTrue(err1.content.contains("tapping", ignoreCase = true))

        val step = PlanStep("s1", "Step 1")
        val inStep = teachingStart.copy(
            session = teachingStart.session.copy(plan = listOf(step)).withStepRunStarted(step, 100L),
        )
        val batchWithWritten = ScriptedClient(
            ModelReply(
                "",
                listOf(
                    checkMcq("c1", "First check?"),
                    question("w1", "Explain why?", purpose = "check"),
                ),
            ),
        )
        val res2 = agent(batchWithWritten, allowWrittenQuestions = true).run(inStep) {}
        val w1Err = res2.session.messages.filterIsInstance<LhMessage.ToolResult>().single()
        assertEquals("w1", w1Err.callId)
        assertTrue(w1Err.isError)
        assertTrue(w1Err.content.contains("on its own", ignoreCase = true))
    }

    @Test
    fun validatesMultiChoiceAndGlobalPreferencePickQuestions() = runTest {
        val step = PlanStep("s1", "Step 1")
        val inStep = teachingStart.copy(
            session = teachingStart.session.copy(plan = listOf(step)).withStepRunStarted(step, 100L),
        )
        val badMultiChoice = call("mc_bad", TeacherTools.ASK_QUESTION) {
            put("prompt", "Select all that apply")
            put("purpose", "check")
            put("kind", "multi_choice")
            putJsonArray("options") { add("A"); add("B"); add("C"); add("D") }
            putJsonArray("correct_options") { add("A") } // fewer than 2
        }
        val badPickCheck = call("pick_bad", TeacherTools.ASK_QUESTION) {
            put("prompt", "Pick one?")
            put("purpose", "check")
            put("kind", "pick")
            putJsonArray("options") { add("A"); add("B") }
        }
        val goodPrefPick = call("pref_ok", TeacherTools.ASK_QUESTION) {
            put("prompt", "Which area next?")
            put("purpose", "preference")
            put("kind", "multi_pick")
            putJsonArray("options") { add("LaunchedEffect"); add("DisposableEffect"); add("SideEffect") }
        }
        val client = ScriptedClient(
            ModelReply("", listOf(badMultiChoice)),
            ModelReply("", listOf(badPickCheck)),
            ModelReply("Your choice.", listOf(goodPrefPick)),
        )

        val result = agent(client, allowWrittenQuestions = false).run(inStep) {}
        val errors = result.session.messages.filterIsInstance<LhMessage.ToolResult>()
        assertEquals(2, errors.size)
        assertTrue(errors.all { it.isError })
        val pending = assertIs<SessionStatus.AwaitingAnswer>(result.session.status()).question
        assertEquals("pref_ok", pending.callId)
        assertEquals(QuestionKind.MULTI_PICK, pending.kind)
        assertEquals(QuestionPurpose.PREFERENCE, pending.purpose)
    }

    @Test
    fun gradeAnswerValidatesTargetAndCanCoexistWithProbeDone() = runTest {
        val writtenProbe = question("wq1", "What is a wave?", purpose = "probe")
        val gradeBadTarget = call("g_bad", TeacherTools.GRADE_ANSWER) {
            put("call_id", "missing_id")
            put("verdict", "correct")
            put("got_right", "Everything")
        }
        val gradeGood = call("g_ok", TeacherTools.GRADE_ANSWER) {
            put("call_id", "wq1")
            put("verdict", "partial")
            put("got_right", "Mentioned oscillation.")
            put("missing", "Missed energy transfer.")
            put("model_answer", "A wave transfers energy via oscillation.")
        }
        val probeDone = call("pd1", TeacherTools.PROBE_DONE) {
            put("summary", "Understands oscillation, needs energy transfer.")
        }
        val plan = call("p1", TeacherTools.SET_PLAN) {
            putJsonArray("steps") { addJsonObject { put("id", "s1"); put("title", "Energy transfer") } }
        }
        val client = ScriptedClient(
            ModelReply("", listOf(writtenProbe)),
            ModelReply("", listOf(gradeBadTarget)),
            ModelReply("", listOf(gradeGood, probeDone)),
            ModelReply("", listOf(plan)),
        )

        val first = agent(client, allowWrittenQuestions = true).run(start) {}
        val q = assertIs<SessionStatus.AwaitingAnswer>(first.session.status()).question
        val answered = first.session.withAnswer(q, LearnerAnswer("It oscillates", confidence = Confidence.UNSURE), json, now++)

        val finished = agent(client, allowWrittenQuestions = true).run(first.copy(session = answered)) {}

        val toolResults = finished.session.messages.filterIsInstance<LhMessage.ToolResult>().associateBy { it.callId }
        assertTrue(toolResults.getValue("g_bad").isError)
        assertFalse(toolResults.getValue("g_ok").isError)
        assertFalse(toolResults.getValue("pd1").isError)
        assertEquals(SessionPhase.TEACHING, finished.session.phase)
        assertEquals(AnswerVerdict.PARTIAL, finished.session.writtenGrades().getValue("wq1").verdict)
    }

    @Test
    fun rejectsDuplicateOrSingleOptionQuestions() = runTest {
        val dupChoice = call("dc1", TeacherTools.ASK_QUESTION) {
            put("prompt", "Which word has first-syllable stress?")
            put("purpose", "probe")
            put("kind", "choice")
            putJsonArray("options") {
                add("photograph"); add("photograph"); add("photograph"); add("photograph")
            }
            put("correct_option", "photograph")
        }
        val dupTurkish = call("dc2", TeacherTools.ASK_QUESTION) {
            put("prompt", "Dative suffix for ev?")
            put("purpose", "check")
            put("kind", "choice")
            putJsonArray("options") { add("eve"); add("evdi"); add("evde"); add("evdi") }
            put("correct_option", "eve")
        }
        val dupMultiChoice = call("dmc1", TeacherTools.ASK_QUESTION) {
            put("prompt", "Select two")
            put("purpose", "check")
            put("kind", "multi_choice")
            putJsonArray("options") { add("Alpha"); add("alpha"); add("Beta"); add("Gamma") }
            putJsonArray("correct_options") { add("Alpha"); add("Beta") }
        }
        val dupPick = call("dp1", TeacherTools.ASK_QUESTION) {
            put("prompt", "Pick one")
            put("purpose", "preference")
            put("kind", "pick")
            putJsonArray("options") { add("Grammar"); add("grammar") }
        }
        val dupMultiPick = call("dmp1", TeacherTools.ASK_QUESTION) {
            put("prompt", "Pick any")
            put("purpose", "preference")
            put("kind", "multi_pick")
            putJsonArray("options") { add("Reading"); add("Writing"); add("reading") }
        }
        val singleOptionChoice = call("sc1", TeacherTools.ASK_QUESTION) {
            put("prompt", "Only one?")
            put("purpose", "probe")
            put("kind", "choice")
            putJsonArray("options") { add("Only") }
            put("correct_option", "Only")
        }

        val client = ScriptedClient(
            ModelReply("", listOf(dupChoice)),
            ModelReply("", listOf(dupTurkish)),
            ModelReply("", listOf(dupMultiChoice)),
            ModelReply("", listOf(dupPick)),
            ModelReply("", listOf(dupMultiPick)),
            ModelReply("", listOf(singleOptionChoice)),
            ModelReply("Good question.", listOf(checkMcq("ok1", "Valid question?", "A"))),
        )
        val step = PlanStep("s1", "Step 1")
        val inStep = teachingStart.copy(
            session = teachingStart.session.copy(plan = listOf(step)).withStepRunStarted(step, 100L),
        )

        val result = agent(client).run(inStep) {}
        val toolResults = result.session.messages.filterIsInstance<LhMessage.ToolResult>().associateBy { it.callId }
        listOf("dc1", "dc2", "dmc1", "dp1", "dmp1", "sc1").forEach { id ->
            assertTrue(toolResults.getValue(id).isError, "Expected $id to be rejected")
        }
        assertEquals("ok1", assertIs<SessionStatus.AwaitingAnswer>(result.session.status()).question.callId)
    }

    @Test
    fun silentlyRetriesWhenModelWritesChoicesInPlainTextWithoutAskQuestion() = runTest {
        val leakedTurn = """
            The subject is "list," a singular noun.

            Which sentence is correct?
            A) The team of players are winning the game.
            B) The team of players is winning the game.

            A)  B)
        """.trimIndent()
        val fixedQuestion = call("q_fixed", TeacherTools.ASK_QUESTION) {
            put("prompt", "Which sentence is correct?")
            put("purpose", "check")
            put("kind", "choice")
            putJsonArray("options") {
                add("The team of players are winning the game.")
                add("The team of players is winning the game.")
                add("The team of players were winning the game.")
                add("The team of players be winning the game.")
            }
            put("correct_option", "The team of players is winning the game.")
            put("explanation", "\"Team\" is singular here, so it takes \"is\".")
        }
        val client = ScriptedClient(
            ModelReply(leakedTurn, emptyList(), usage = TokenUsage(input = 100, output = 40)),
            ModelReply("The subject is \"list,\" a singular noun.", listOf(fixedQuestion), usage = TokenUsage(input = 120, output = 30)),
        )
        val step = PlanStep("s1", "Subject-verb agreement")
        val inStep = teachingStart.copy(
            session = teachingStart.session.copy(plan = listOf(step)).withStepRunStarted(step, 100L),
        )
        val updates = mutableListOf<TeachingState>()

        val result = agent(client).run(inStep) { updates += it }

        assertEquals(2, client.requests.size)
        assertEquals(1, updates.size)
        assertTrue(
            client.requests[1].any { it is LhMessage.User && it.text.contains("ask_question", ignoreCase = true) },
        )
        assertTrue(
            result.session.messages.none { it is LhMessage.Assistant && it.text.contains("A)  B)") },
        )
        val pending = assertIs<SessionStatus.AwaitingAnswer>(result.session.status()).question
        assertEquals("q_fixed", pending.callId)
        assertEquals(2, result.session.usage.requests)
        assertEquals(220, result.session.usage.inputTokens)
    }

    @Test
    fun fallsBackCleanlyAfterInlineQuestionRetriesAreExhausted() = runTest {
        val leaked = "Which?\nA) One\nB) Two"
        val client = ScriptedClient(
            ModelReply(leaked, emptyList()),
            ModelReply(leaked, emptyList()),
            ModelReply(leaked, emptyList()),
        )

        val result = agent(client).run(teachingStart) {}

        assertEquals(3, client.requests.size)
        assertEquals(SessionStatus.AwaitingLearner, result.session.status())
        assertTrue(result.session.messages.last() is LhMessage.Assistant)
    }

    @Test
    fun retriesBulletedInlineCheckQuestionAndStripsDuplicatedMessageTail() = runTest {
        val leakedScreenshotTurn = """
            Perplexity is the exponential of the average negative log-likelihood per token. In simple terms, it tells you how “surprised” the model is on average when it predicts the very next token in a piece of text.
            ---
            **Check question:**
            Which of the following best describes perplexity?
            - How many parameters the model has
            - How fast the model can generate tokens
            - A measure of how surprised the model is on average when predicting the next token in a sequence
            - The temperature setting used during sampling
            (When you're ready, tap the option you think is correct.)
        """.trimIndent()
        val markActive = call("s_act", TeacherTools.SET_STEP_STATUS) {
            put("step_id", "s1")
            put("status", "active")
        }
        val fixedPerplexityQuestion = call("q_perp", TeacherTools.ASK_QUESTION) {
            put("prompt", "Which of the following best describes perplexity?")
            put("purpose", "check")
            put("kind", "choice")
            putJsonArray("options") {
                add("How many parameters the model has")
                add("How fast the model can generate tokens")
                add("A measure of how surprised the model is on average when predicting the next token in a sequence")
                add("The temperature setting used during sampling")
            }
            put(
                "correct_option",
                "A measure of how surprised the model is on average when predicting the next token in a sequence",
            )
            put("explanation", "Perplexity exponentiates average negative log-likelihood, measuring next-token surprise.")
        }
        val client = ScriptedClient(
            ModelReply(leakedScreenshotTurn, listOf(markActive)),
            ModelReply(leakedScreenshotTurn, listOf(fixedPerplexityQuestion)),
        )
        val step = PlanStep("s1", "Perplexity as next-token uncertainty")
        val inStep = teachingStart.copy(
            session = teachingStart.session.copy(plan = listOf(step)).withStepRunStarted(step, 100L),
        )

        val result = agent(client, allowWrittenQuestions = false).run(inStep) {}

        assertEquals(2, client.requests.size)
        val pending = assertIs<SessionStatus.AwaitingAnswer>(result.session.status()).question
        assertEquals("q_perp", pending.callId)
        assertEquals(4, pending.options.size)
        val assistantMessages = result.session.messages.filterIsInstance<LhMessage.Assistant>()
        assertEquals(1, assistantMessages.size)
        assertEquals(
            "Perplexity is the exponential of the average negative log-likelihood per token. In simple terms, it tells you how “surprised” the model is on average when it predicts the very next token in a piece of text.",
            assistantMessages.single().text,
        )
    }

    @Test
    fun retriesDirectPlainTextQuestionInTapOnlyMode() = runTest {
        val leakedDirectQuestion = "Perplexity measures next-token surprise. When a model is more certain, does perplexity go up or down?"
        val fixedQuestion = checkMcq("q_tap", "When a model is more certain about the next token, what happens to perplexity?", "A")
        val client = ScriptedClient(
            ModelReply(leakedDirectQuestion, emptyList()),
            ModelReply("Perplexity measures next-token surprise.", listOf(fixedQuestion)),
        )
        val step = PlanStep("s1", "Perplexity as next-token uncertainty")
        val inStep = teachingStart.copy(
            session = teachingStart.session.copy(plan = listOf(step)).withStepRunStarted(step, 100L),
        )

        val result = agent(client, allowWrittenQuestions = false).run(inStep) {}

        assertEquals(2, client.requests.size)
        val pending = assertIs<SessionStatus.AwaitingAnswer>(result.session.status()).question
        assertEquals("q_tap", pending.callId)
        assertTrue(result.session.messages.none { it is LhMessage.Assistant && it.text.contains("go up or down?") })
    }
}
