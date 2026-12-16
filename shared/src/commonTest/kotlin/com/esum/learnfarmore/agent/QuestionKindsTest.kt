package com.esum.learnfarmore.agent

import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.domain.LhMessage
import com.esum.learnfarmore.domain.ToolCall
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class QuestionKindsTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun askCall(
        id: String = "q1",
        purpose: String = "probe",
        kind: String? = null,
        options: List<String> = emptyList(),
        correctOption: String? = null,
        correctOptions: List<String> = emptyList(),
        explanation: String? = null,
    ) = ToolCall(
        id = id,
        name = TeacherTools.ASK_QUESTION,
        arguments = buildJsonObject {
            put("prompt", "Which areas or answers?")
            put("purpose", purpose)
            if (kind != null) put("kind", kind)
            if (options.isNotEmpty()) putJsonArray("options") { options.forEach { add(it) } }
            if (correctOption != null) put("correct_option", correctOption)
            if (correctOptions.isNotEmpty()) putJsonArray("correct_options") { correctOptions.forEach { add(it) } }
            if (explanation != null) put("explanation", explanation)
        },
    )

    @Test
    fun legacyLearnerAnswerJsonDecodesWithDefaultsAndNullConfidence() {
        val oldJson = """{"answer":"Yes","thinking":"Because","confidence":"CONFIDENT","correct":true}"""
        val decodedOld = json.decodeFromString(LearnerAnswer.serializer(), oldJson)
        assertEquals("Yes", decodedOld.answer)
        assertEquals(Confidence.CONFIDENT, decodedOld.confidence)
        assertEquals(true, decodedOld.correct)
        assertTrue(decodedOld.selections.isEmpty())
        assertEquals("", decodedOld.other)
        assertEquals(false, decodedOld.letTutorPick)

        val ungradedPickJson = """{"answer":"LaunchedEffect, SideEffect","selections":["LaunchedEffect","SideEffect"]}"""
        val decodedPick = json.decodeFromString(LearnerAnswer.serializer(), ungradedPickJson)
        assertNull(decodedPick.confidence)
        assertEquals(listOf("LaunchedEffect", "SideEffect"), decodedPick.selections)
    }

    @Test
    fun toQuestionParsesExplicitKindsAndInfersLegacyKinds() {
        val explicitMultiPick = askCall(
            kind = "multi_pick",
            purpose = "preference",
            options = listOf("LaunchedEffect", "DisposableEffect", "SideEffect"),
        ).toQuestion()!!
        assertEquals(QuestionKind.MULTI_PICK, explicitMultiPick.kind)
        assertEquals(QuestionPurpose.PREFERENCE, explicitMultiPick.purpose)
        assertTrue(explicitMultiPick.correctOptions.isEmpty())

        val inferredMultiChoice = askCall(
            purpose = "check",
            options = listOf("LaunchedEffect", "SideEffect", "remember", "Text"),
            correctOptions = listOf("launchedeffect", "SIDEeffect "),
            explanation = "Both handle side effects.",
        ).toQuestion()!!
        assertEquals(QuestionKind.MULTI_CHOICE, inferredMultiChoice.kind)
        assertEquals(listOf("LaunchedEffect", "SideEffect"), inferredMultiChoice.correctOptions)

        val inferredProbePick = askCall(
            purpose = "probe",
            options = listOf("Option 1", "Option 2", "Option 3"),
        ).toQuestion()!!
        assertEquals(QuestionKind.PICK, inferredProbePick.kind)

        val inferredCheckMissingCorrect = askCall(
            purpose = "check",
            options = listOf("A", "B", "C", "D"),
        ).toQuestion()!!
        assertEquals(QuestionKind.CHOICE, inferredCheckMissingCorrect.kind)
        assertNull(inferredCheckMissingCorrect.correctOption)

        val inferredWritten = askCall(purpose = "check").toQuestion()!!
        assertEquals(QuestionKind.WRITTEN, inferredWritten.kind)
    }

    @Test
    fun multiChoiceRequiresExactSetMatchAndTreatsDontKnowAsFalse() {
        val q = askCall(
            kind = "multi_choice",
            purpose = "check",
            options = listOf("LaunchedEffect", "DisposableEffect", "Text", "Column"),
            correctOptions = listOf("LaunchedEffect", "DisposableEffect"),
            explanation = "Both are Compose side-effect APIs.",
        ).toQuestion()!!

        val exact = LearnerAnswer(
            answer = "LaunchedEffect, DisposableEffect",
            confidence = Confidence.CONFIDENT,
            selections = listOf("disposableeffect", "LaunchedEffect"),
        )
        val partial = LearnerAnswer(
            answer = "LaunchedEffect",
            confidence = Confidence.CONFIDENT,
            selections = listOf("LaunchedEffect"),
        )
        val superset = LearnerAnswer(
            answer = "LaunchedEffect, DisposableEffect, Text",
            confidence = Confidence.CONFIDENT,
            selections = listOf("LaunchedEffect", "DisposableEffect", "Text"),
        )
        val dontKnow = LearnerAnswer(
            answer = TeacherTools.DONT_KNOW,
            confidence = Confidence.GUESS,
        )

        assertEquals(true, q.isCorrect(exact))
        assertEquals(false, q.isCorrect(partial))
        assertEquals(false, q.isCorrect(superset))
        assertEquals(false, q.isCorrect(dontKnow))
    }

    @Test
    fun displayOptionsPreserveOrderWithoutDontKnowForPicksAndShuffleWithDontKnowForChoice() {
        val opts = listOf("First", "Second", "Third", "Fourth")
        val pick = askCall(kind = "pick", purpose = "preference", options = opts).toQuestion()!!
        val multiPick = askCall(kind = "multi_pick", purpose = "probe", options = opts).toQuestion()!!
        val multiChoice = askCall(
            kind = "multi_choice",
            purpose = "check",
            options = opts,
            correctOptions = listOf("First", "Second"),
        ).toQuestion()!!
        val written = askCall(kind = "written", purpose = "check").toQuestion()!!

        assertEquals(opts, pick.displayOptions())
        assertEquals(opts, multiPick.displayOptions())

        val multiChoiceDisplay = multiChoice.displayOptions()
        assertEquals(5, multiChoiceDisplay.size)
        assertEquals(TeacherTools.DONT_KNOW, multiChoiceDisplay.last())
        assertEquals(opts.toSet(), multiChoiceDisplay.dropLast(1).toSet())

        assertTrue(written.displayOptions().isEmpty())
    }

    @Test
    fun writtenGradesAreCollectedFromNonErrorGradeAnswerCalls() {
        val gradeCall = ToolCall(
            id = "g1",
            name = TeacherTools.GRADE_ANSWER,
            arguments = buildJsonObject {
                put("call_id", "q1")
                put("verdict", "partial")
                put("got_right", "Mentioned coroutine restart.")
                put("missing", "Missed that it only restarts when keys change.")
                put("model_answer", "LaunchedEffect cancels and relaunches only when a key changes.")
            },
        )
        val badGradeCall = ToolCall(
            id = "g2",
            name = TeacherTools.GRADE_ANSWER,
            arguments = buildJsonObject {
                put("call_id", "q2")
                put("verdict", "incorrect")
                put("got_right", "")
            },
        )
        val session = newSession("s1", "Compose", 0).copy(
            messages = listOf(
                LhMessage.Assistant("", listOf(gradeCall, badGradeCall)),
                LhMessage.ToolResult("g1", "Graded."),
                LhMessage.ToolResult("g2", "Rejected", isError = true),
            ),
        )

        val grades = session.writtenGrades()
        assertEquals(setOf("q1"), grades.keys)
        val grade = grades.getValue("q1")
        assertEquals(AnswerVerdict.PARTIAL, grade.verdict)
        assertEquals("Mentioned coroutine restart.", grade.gotRight)
        assertEquals("Missed that it only restarts when keys change.", grade.missing)
        assertEquals("LaunchedEffect cancels and relaunches only when a key changes.", grade.modelAnswer)
    }
}
