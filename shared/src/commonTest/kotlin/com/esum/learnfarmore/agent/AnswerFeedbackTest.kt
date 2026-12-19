package com.esum.learnfarmore.agent

import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.domain.LhMessage
import com.esum.learnfarmore.domain.ToolCall
import com.esum.learnfarmore.ui.session.answerFeedback
import com.esum.learnfarmore.ui.session.transcript
import com.esum.learnfarmore.ui.session.TranscriptItem
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AnswerFeedbackTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val options = listOf("Less dense than water", "Heavier than water", "Magnetic", "Hollow")

    private fun askCall(
        id: String = "q1",
        correct: String? = "Less dense than water",
        withOptions: Boolean = true,
        explanation: String? = null,
    ) =
        ToolCall(id, TeacherTools.ASK_QUESTION, buildJsonObject {
            put("prompt", "Why does ice float?")
            put("purpose", "check")
            if (withOptions) putJsonArray("options") { options.forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) } }
            if (correct != null) put("correct_option", correct)
            if (explanation != null) put("explanation", explanation)
        })

    private class ScriptedClient(vararg replies: ModelReply) : ModelClient {
        private val queue = ArrayDeque(replies.toList())
        override suspend fun complete(prompt: PromptParts, messages: List<LhMessage>, tools: List<ToolSpec>): ModelReply =
            queue.removeFirst()
    }

    private fun agent(client: ModelClient) = TeachingAgent(client, { 1L })

    private fun pendingSession(call: ToolCall) = newSession("s1", "Ice", 0).copy(
        messages = listOf(LhMessage.User("I want to understand: Ice"), LhMessage.Assistant("", listOf(call))),
    )

    @Test
    fun correctOptionIsKeptOnlyWhenItMatchesAnOption() {
        assertEquals("Less dense than water", askCall(correct = "less dense than water ").toQuestion()?.correctOption)
        assertNull(askCall(correct = "Because of density").toQuestion()?.correctOption)
        assertNull(askCall(correct = null).toQuestion()?.correctOption)
        assertNull(askCall(withOptions = false, correct = "anything").toQuestion()?.correctOption)
    }

    @Test
    fun gradingIgnoresCaseAndSpacesAndTreatsDontKnowAsWrong() {
        val question = askCall().toQuestion()!!
        assertEquals(true, question.isCorrect("  less DENSE than water"))
        assertEquals(false, question.isCorrect("Heavier than water"))
        assertEquals(false, question.isCorrect(TeacherTools.DONT_KNOW))
        assertNull(askCall(withOptions = false, correct = null).toQuestion()!!.isCorrect("free text"))
    }

    @Test
    fun multipleChoiceWithoutValidCorrectOptionIsRejectedSoTheModelRetries() = runTest {
        val client = ScriptedClient(
            ModelReply("", listOf(askCall("q1", correct = null))),
            ModelReply("", listOf(askCall("q2", correct = "Not an option"))),
            ModelReply("", listOf(askCall("q3"))),
        )

        val result = agent(client).run(TeachingState(newSession("s1", "Ice", 0), KnowledgeGraph())) {}

        val rejected = result.session.messages.filterIsInstance<LhMessage.ToolResult>()
        assertEquals(listOf("q1", "q2"), rejected.map { it.callId })
        assertTrue(rejected.all { it.isError && it.content.contains("correct_option") })
        assertEquals("q3", assertIs<SessionStatus.AwaitingAnswer>(result.session.status()).question.callId)
    }

    @Test
    fun answerIsGradedWhenSavedWithoutAnyModelOrGraphWork() {
        val session = pendingSession(askCall())
        val question = session.pendingQuestion()!!

        val right = session.withAnswer(question, LearnerAnswer("Less dense than water", "", Confidence.CONFIDENT), json, 2L)
        val wrong = session.withAnswer(question, LearnerAnswer("Magnetic", "", Confidence.GUESS), json, 2L)

        fun graded(s: com.esum.learnfarmore.domain.Session) = json.decodeFromString(
            LearnerAnswer.serializer(), (s.messages.last() as LhMessage.ToolResult).content,
        ).correct
        assertEquals(true, graded(right))
        assertEquals(false, graded(wrong))
    }

    @Test
    fun learnerSeesVerdictAndCorrectAnswerStraightAfterAnswering() {
        val session = pendingSession(askCall())
        val question = session.pendingQuestion()!!
        val answered = session.withAnswer(question, LearnerAnswer("Magnetic", "", Confidence.UNSURE), json, 2L)

        val item = answered.transcript(json).filterIsInstance<TranscriptItem.Asked>().single()
        val feedback = assertNotNull(answerFeedback(item.question, assertNotNull(item.answer)))

        assertFalse(feedback.correct)
        assertTrue(feedback.text.contains("Less dense than water"))
    }

    @Test
    fun verdictWordingForCorrectWrongAndDontKnow() {
        val question = askCall().toQuestion()!!
        assertEquals("Correct", answerFeedback(question, LearnerAnswer("Less dense than water", "", Confidence.CONFIDENT))?.text)
        assertTrue(answerFeedback(question, LearnerAnswer("Hollow", "", Confidence.GUESS))!!.text.startsWith("Not quite"))
        assertTrue(answerFeedback(question, LearnerAnswer(TeacherTools.DONT_KNOW, "", Confidence.GUESS))!!.text.startsWith("No problem"))
    }

    @Test
    fun freeTextQuestionsGetNoVerdict() {
        val question = askCall(withOptions = false, correct = null).toQuestion()!!
        assertNull(answerFeedback(question, LearnerAnswer("Because density", "", Confidence.CONFIDENT)))
    }

    @Test
    fun explanationIsParsedAndPropagatedToAnswerFeedback() {
        val why = "Ice forms a crystalline lattice with more open space, making it less dense than liquid water."
        val parsed = askCall(explanation = "  $why  ").toQuestion()!!
        assertEquals(why, parsed.explanation)

        val feedback = assertNotNull(answerFeedback(parsed, LearnerAnswer("Heavier than water", "", Confidence.UNSURE)))
        assertFalse(feedback.correct)
        assertEquals(why, feedback.explanation)

        val blankExplanation = askCall(explanation = "   ").toQuestion()!!
        assertNull(blankExplanation.explanation)
        val legacyQuestion = askCall(explanation = null).toQuestion()!!
        assertNull(legacyQuestion.explanation)
    }

    @Test
    fun multiChoiceShowsTwoVerdictsOnlyAndPickKindsReturnNull() {
        val multiChoice = Question(
            callId = "mc1",
            prompt = "Select all side-effect APIs.",
            purpose = QuestionPurpose.CHECK,
            options = listOf("LaunchedEffect", "SideEffect", "Text", "Column"),
            explanation = "LaunchedEffect and SideEffect schedule side effects.",
            kind = QuestionKind.MULTI_CHOICE,
            correctOptions = listOf("LaunchedEffect", "SideEffect"),
        )
        val exact = LearnerAnswer(
            answer = "LaunchedEffect, SideEffect",
            confidence = Confidence.CONFIDENT,
            selections = listOf("LaunchedEffect", "SideEffect"),
            correct = true,
        )
        val partial = LearnerAnswer(
            answer = "LaunchedEffect",
            confidence = Confidence.CONFIDENT,
            selections = listOf("LaunchedEffect"),
            correct = false,
        )
        val exactFb = assertNotNull(answerFeedback(multiChoice, exact))
        assertEquals(AnswerVerdict.CORRECT, exactFb.verdict)
        assertTrue(exactFb.correct)

        val partialFb = assertNotNull(answerFeedback(multiChoice, partial))
        assertEquals(AnswerVerdict.INCORRECT, partialFb.verdict)
        assertFalse(partialFb.correct)
        assertTrue(partialFb.text.startsWith("Not quite"))

        val pick = Question("pk1", "Which next?", QuestionPurpose.PREFERENCE, listOf("A", "B"), kind = QuestionKind.PICK)
        val multiPick = Question("mp1", "Which areas?", QuestionPurpose.PREFERENCE, listOf("A", "B"), kind = QuestionKind.MULTI_PICK)
        assertNull(answerFeedback(pick, LearnerAnswer("A")))
        assertNull(answerFeedback(multiPick, LearnerAnswer("A, B", selections = listOf("A", "B"))))
    }

    @Test
    fun writtenQuestionsShowThreePartFeedbackWhenGraded() {
        val written = Question("w1", "Why does LaunchedEffect restart?", QuestionPurpose.CHECK, emptyList(), kind = QuestionKind.WRITTEN)
        val ans = LearnerAnswer("Because it reruns on recomposition", confidence = Confidence.UNSURE)

        assertNull(answerFeedback(written, ans, writtenGrade = null))

        val partialGrade = WrittenGrade(
            callId = "w1",
            verdict = AnswerVerdict.PARTIAL,
            gotRight = "Right that it cancels and restarts.",
            missing = "Only when a key changes, not every recomposition.",
            modelAnswer = "It cancels the old coroutine and restarts only when a key changes.",
        )
        val fb = assertNotNull(answerFeedback(written, ans, partialGrade))
        assertEquals(AnswerVerdict.PARTIAL, fb.verdict)
        assertFalse(fb.correct)
        assertEquals("Partially right", fb.text)
        assertEquals("Right that it cancels and restarts.", fb.gotRight)
        assertEquals("Only when a key changes, not every recomposition.", fb.missing)
        assertEquals("It cancels the old coroutine and restarts only when a key changes.", fb.modelAnswer)
    }
}
