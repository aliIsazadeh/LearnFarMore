package com.esum.learnfarmore.agent

import com.esum.learnfarmore.domain.ToolCall
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

object TeacherTools {
    /** Added by the app to every multiple-choice question; the model must not write it. */
    const val DONT_KNOW = "I don't know"
    const val ASK_QUESTION = "ask_question"
    const val PROBE_DONE = "probe_done"
    const val NOTE_LEARNER_MODEL = "note_learner_model"
    const val SET_PLAN = "set_plan"
    const val SET_STEP_STATUS = "set_step_status"
    const val RECORD_PROPOSITION = "record_proposition"
    const val RECORD_STEP_DEBRIEF = "record_step_debrief"
    const val GIVE_HINT = "give_hint"
    const val RECORD_PRACTICE_RESULT = "record_practice_result"
    const val LIST_SESSIONS = "list_sessions"
    const val LIST_PROPOSITIONS = "list_propositions"
    const val GRADE_ANSWER = "grade_answer"

    val gradeAnswerSpec: ToolSpec get() = TeacherToolSchemas.gradeAnswerSpec
    val specs: List<ToolSpec> get() = TeacherToolSchemas.specs

    /** Ends probing. Only the prober may call it; the teacher then starts from its summary. */
    val probeDoneSpec: ToolSpec get() = TeacherToolSchemas.probeDoneSpec
    val listSessionsSpec: ToolSpec get() = TeacherToolSchemas.listSessionsSpec
    val listPropositionsSpec: ToolSpec get() = TeacherToolSchemas.listPropositionsSpec

    /** Tools for the probing phase: questions, grading written probe answers, handoff, and on-demand graph reads. */
    val proberSpecs: List<ToolSpec> get() = TeacherToolSchemas.proberSpecs
    val giveHintSpec: ToolSpec get() = TeacherToolSchemas.giveHintSpec
    val recordPracticeResultSpec: ToolSpec get() = TeacherToolSchemas.recordPracticeResultSpec

    /** Tools for practice sessions: problems, hints, grading, outcomes, and on-demand graph reads. */
    val practiceSpecs: List<ToolSpec> get() = TeacherToolSchemas.practiceSpecs

    /** Used only by [GraphExtractor]; the teacher does not record propositions during a lesson. */
    val recordPropositionSpec: ToolSpec get() = TeacherToolSchemas.recordPropositionSpec

    /** Used only by [StepDebriefer] after a step run closes. */
    val recordStepDebriefSpec: ToolSpec get() = TeacherToolSchemas.recordStepDebriefSpec
}

enum class QuestionPurpose(val wireName: String) {
    PROBE("probe"),
    PREDICT("predict"),
    CHECK("check"),
    PRACTICE("practice"),
    PREFERENCE("preference"),
}

enum class QuestionKind(val wireName: String) {
    CHOICE("choice"),
    MULTI_CHOICE("multi_choice"),
    PICK("pick"),
    MULTI_PICK("multi_pick"),
    WRITTEN("written"),
}

enum class AnswerVerdict(val wireName: String) {
    CORRECT("correct"),
    PARTIAL("partial"),
    INCORRECT("incorrect"),
}

data class WrittenGrade(
    val callId: String,
    val verdict: AnswerVerdict,
    val gotRight: String = "",
    val missing: String = "",
    val modelAnswer: String = "",
)

data class Question(
    val callId: String,
    val prompt: String,
    val purpose: QuestionPurpose,
    val options: List<String>,
    /** One of [options], set only when the model named it; null for free-text / pick / multi-choice questions. */
    val correctOption: String? = null,
    /** Concise inline rationale shown immediately when a graded answer is missed; null for legacy/free-text/pick questions. */
    val explanation: String? = null,
    val kind: QuestionKind = QuestionKind.CHOICE,
    /** Two or more exact strings from [options] when [kind] is [QuestionKind.MULTI_CHOICE]. */
    val correctOptions: List<String> = emptyList(),
)

/** True or false for a graded single-choice answer; null when the question has no single graded option. */
fun Question.isCorrect(answer: String): Boolean? = when (kind) {
    QuestionKind.CHOICE -> correctOption?.let { it.trim().lowercase() == answer.trim().lowercase() }
    QuestionKind.MULTI_CHOICE -> {
        if (answer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)) {
            false
        } else if (correctOptions.size >= 2) {
            val picked = answer.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
            val expected = correctOptions.map { it.trim().lowercase() }.toSet()
            picked.isNotEmpty() && picked == expected
        } else {
            null
        }
    }
    QuestionKind.PICK, QuestionKind.MULTI_PICK, QuestionKind.WRITTEN -> null
}

/** True or false for a graded answer; null when ungraded ([QuestionKind.PICK], [QuestionKind.MULTI_PICK], [QuestionKind.WRITTEN]). */
fun Question.isCorrect(answer: com.esum.learnfarmore.domain.LearnerAnswer): Boolean? = when (kind) {
    QuestionKind.CHOICE -> isCorrect(answer.answer)
    QuestionKind.MULTI_CHOICE -> {
        if (answer.answer.trim().equals(TeacherTools.DONT_KNOW, ignoreCase = true)) {
            false
        } else if (correctOptions.size >= 2) {
            val rawSelections = if (answer.selections.isNotEmpty()) {
                answer.selections
            } else {
                answer.answer.split(",")
            }
            val picked = rawSelections.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
            val expected = correctOptions.map { it.trim().lowercase() }.toSet()
            picked.isNotEmpty() && picked == expected
        } else {
            null
        }
    }
    QuestionKind.PICK, QuestionKind.MULTI_PICK, QuestionKind.WRITTEN -> null
}

internal fun ToolCall.unmatchedMultiCorrectOptions(): List<String> {
    if (name != TeacherTools.ASK_QUESTION) return emptyList()
    val rawOptions = arguments.strings("options").map { it.trim() }.filter { it.isNotEmpty() }
    val sanitizedOptions = QuestionSanitizer.sanitizeOptions(rawOptions)
    val options = sanitizedOptions.options
    val namedMulti = arguments.strings("correct_options").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    if (namedMulti.isEmpty()) return emptyList()
    fun matchesOption(wanted: String): Boolean {
        if (options.any { it.trim().equals(wanted, ignoreCase = true) }) return true
        if (sanitizedOptions.strippedPrefixes) {
            val stripped = QuestionSanitizer.stripOptionPrefix(wanted)
            return options.any { it.trim().equals(stripped, ignoreCase = true) }
        }
        return false
    }
    return namedMulti.filterNot(::matchesOption)
}

/** Null when the call isn't a well-formed question. */
fun ToolCall.toQuestion(): Question? {
    if (name != TeacherTools.ASK_QUESTION) return null
    val rawPrompt = arguments.string("prompt")?.takeIf { it.isNotBlank() } ?: return null
    val purpose = QuestionPurpose.entries.firstOrNull { it.wireName == arguments.string("purpose") } ?: QuestionPurpose.CHECK
    val rawOptions = arguments.strings("options").map { it.trim() }.filter { it.isNotEmpty() }
    val sanitizedOptions = QuestionSanitizer.sanitizeOptions(rawOptions)
    val options = sanitizedOptions.options

    fun matchOption(wanted: String): String? {
        options.firstOrNull { it.trim().equals(wanted, ignoreCase = true) }?.let { return it }
        if (sanitizedOptions.strippedPrefixes) {
            val stripped = QuestionSanitizer.stripOptionPrefix(wanted)
            return options.firstOrNull { it.trim().equals(stripped, ignoreCase = true) }
        }
        return null
    }

    val named = arguments.string("correct_option")?.trim()
    val correct = named?.let(::matchOption)
    val namedMulti = arguments.strings("correct_options").map { it.trim() }.filter { it.isNotEmpty() }
    val resolvedMulti = namedMulti
        .mapNotNull(::matchOption)
        .distinct()
    val explicitKind = arguments.string("kind")?.trim()?.let { wire ->
        QuestionKind.entries.firstOrNull { it.wireName.equals(wire, ignoreCase = true) }
    }
    val kind = explicitKind ?: when {
        options.isNotEmpty() && resolvedMulti.size >= 2 -> QuestionKind.MULTI_CHOICE
        options.isNotEmpty() && correct != null -> QuestionKind.CHOICE
        options.isNotEmpty() && (purpose == QuestionPurpose.PROBE || purpose == QuestionPurpose.PREFERENCE) ->
            QuestionKind.PICK
        options.isNotEmpty() -> QuestionKind.CHOICE
        else -> QuestionKind.WRITTEN
    }
    val explanation = arguments.string("explanation")?.trim()?.takeIf { it.isNotBlank() }
    val cleanPrompt = QuestionSanitizer.stripDuplicatedOptionsFromPrompt(rawPrompt, options)
    return Question(
        callId = id,
        prompt = cleanPrompt,
        purpose = purpose,
        options = options,
        correctOption = if (kind == QuestionKind.CHOICE) correct else null,
        explanation = explanation,
        kind = kind,
        correctOptions = if (kind == QuestionKind.MULTI_CHOICE) resolvedMulti else emptyList(),
    )
}

fun ToolCall.toWrittenGrade(): WrittenGrade? {
    if (name != TeacherTools.GRADE_ANSWER) return null
    val targetCallId = arguments.string("call_id")?.trim()?.takeIf { it.isNotBlank() } ?: return null
    val verdictWire = arguments.string("verdict")?.trim()?.lowercase() ?: return null
    val verdict = AnswerVerdict.entries.firstOrNull { it.wireName == verdictWire } ?: return null
    val gotRight = arguments.string("got_right")?.trim().orEmpty()
    val missing = arguments.string("missing")?.trim().orEmpty()
    val modelAnswer = arguments.string("model_answer")?.trim().orEmpty()
    return WrittenGrade(
        callId = targetCallId,
        verdict = verdict,
        gotRight = gotRight,
        missing = missing,
        modelAnswer = modelAnswer,
    )
}

internal fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

internal fun JsonObject.strings(key: String): List<String> =
    (this[key] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()

internal fun JsonObject.objects(key: String): List<JsonObject> =
    (this[key] as? JsonArray)?.mapNotNull { it as? JsonObject }.orEmpty()
