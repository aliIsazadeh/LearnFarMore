package com.esum.learnfarmore.agent

import com.esum.learnfarmore.domain.ToolCall
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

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

    val gradeAnswerSpec = ToolSpec(
        name = GRADE_ANSWER,
        description = "Grade the learner's latest written answer in the same turn as your reply. " +
            "Use once per written question immediately after it is answered.",
        parameters = objectSchema(
            required = listOf("call_id", "verdict", "got_right"),
            "call_id" to stringSchema("The ask_question tool call id of the written question."),
            "verdict" to stringSchema(
                "Overall verdict for the written answer.",
                enum = AnswerVerdict.entries.map { it.wireName },
            ),
            "got_right" to stringSchema("One concise sentence on what the learner got right, or empty if nothing yet."),
            "missing" to stringSchema("One concise sentence on what was missing or inaccurate. Empty when verdict is correct."),
            "model_answer" to stringSchema("A short strong model answer (1-2 sentences). Optional when verdict is correct."),
        ),
    )

    val specs: List<ToolSpec> = listOf(
        ToolSpec(
            name = ASK_QUESTION,
            description = "Show the learner one question and pause until they answer. The answer comes back as the tool result.",
            parameters = objectSchema(
                required = listOf("prompt", "purpose"),
                "prompt" to stringSchema("The question stem only, written for the learner. Never list answer choices or A/B/C/D labels here — put choices only in options."),
                "purpose" to stringSchema(
                    "probe: find where understanding ends. predict: ask before explaining. check: verify a step landed. " +
                        "practice: exercise a held idea without naming it. preference: ask what area, depth, or direction the learner prefers.",
                    enum = QuestionPurpose.entries.map { it.wireName },
                ),
                "kind" to stringSchema(
                    "choice: 4 options with 1 correct. multi_choice: 4-6 options with 2+ correct (select all that apply). " +
                        "pick: ungraded single pick (2-6 options). multi_pick: ungraded multi-select (2-8 options) for areas/preferences. " +
                        "written: free-text answer (only when enabled by the learner).",
                    enum = QuestionKind.entries.map { it.wireName },
                ),
                "options" to arraySchema(
                    stringSchema("One answer choice."),
                    "Distinct, full answer choices with no A)/B)/1. prefixes. Required for choice (4), multi_choice (4-6), pick (2-6), and multi_pick (2-8). " +
                        "Every option must be unique. Do not include \"I don't know\" or any \"not sure\" choice; the app adds that itself when needed. Omit for written.",
                ),
                "correct_option" to stringSchema(
                    "Required for choice: the exact text of the one correct choice, copied from options. " +
                        "The app grades the pick with it, shows the learner the verdict and the right answer at once, and " +
                        "returns \"correct\": true or false in the answer. Do not repeat the verdict at length in your next message.",
                ),
                "correct_options" to arraySchema(
                    stringSchema("One exact correct choice copied from options."),
                    "Required for multi_choice: 2 or more exact strings copied from options.",
                ),
                "explanation" to stringSchema(
                    "Required for choice and multi_choice: 1–2 concise plain sentences explaining why the correct option(s) are " +
                        "right and why the common wrong options miss the point. Shown immediately inline on the same card if " +
                        "the learner answers wrong or chooses I don't know.",
                ),
            ),
        ),
        ToolSpec(
            name = SET_PLAN,
            description = "Replace the lesson plan with steps from what the learner holds to the goal. " +
                "Match step count and branching to the goal's breadth; broad goals need a rich prerequisite DAG, not a short chain.",
            parameters = objectSchema(
                required = listOf("steps"),
                "steps" to arraySchema(
                    objectSchema(
                        required = listOf("id", "title"),
                        "id" to stringSchema("Short stable id, e.g. s1."),
                        "title" to stringSchema("What the learner will understand after this step."),
                        "depends_on" to arraySchema(stringSchema("Id of a prerequisite step."), "Prerequisite step ids."),
                    ),
                    "Ordered plan steps.",
                ),
            ),
        ),
        ToolSpec(
            name = NOTE_LEARNER_MODEL,
            description = "Write what you now believe about the learner after an answer: what they hold or misunderstand, and why. " +
                "The learner can read these notes in the trail screen, so write plainly and respectfully.",
            parameters = objectSchema(
                required = listOf("note"),
                "note" to stringSchema("One or two sentences, no more."),
            ),
        ),
        ToolSpec(
            name = SET_STEP_STATUS,
            description = "Mark a plan step active when you start it or done when its check succeeds.",
            parameters = objectSchema(
                required = listOf("step_id", "status"),
                "step_id" to stringSchema("Id of the plan step."),
                "status" to stringSchema("New status.", enum = listOf("pending", "active", "done")),
            ),
        ),
        gradeAnswerSpec,
    )

    /** Ends probing. Only the prober may call it; the teacher then starts from its summary. */
    val probeDoneSpec = ToolSpec(
        name = PROBE_DONE,
        description = "Finish probing once you know what the learner already holds and what exactly they want to understand. " +
            "A teacher takes over from your summary alone, so make it complete.",
        parameters = objectSchema(
            required = listOf("summary"),
            "summary" to stringSchema(
                "What the learner holds (with how confident they are), where it ends, and the concrete goal, in a few sentences.",
            ),
        ),
    )

    val listSessionsSpec = ToolSpec(
        name = LIST_SESSIONS,
        description = "List sessions that contributed propositions to the learner's knowledge graph, most recent first. " +
            "Call this before probing strands that may already be covered. Use each id with list_propositions.",
        parameters = objectSchema(required = emptyList()),
    )

    val listPropositionsSpec = ToolSpec(
        name = LIST_PROPOSITIONS,
        description = "List propositions born in one knowledge-graph session (id and statement). " +
            "Pass a session id exactly as list_sessions reported it.",
        parameters = objectSchema(
            required = listOf("session_id"),
            "session_id" to stringSchema("Session id from list_sessions."),
        ),
    )

    /** Tools for the probing phase: questions, grading written probe answers, handoff, and on-demand graph reads. */
    val proberSpecs: List<ToolSpec> = listOf(specs.first(), gradeAnswerSpec, probeDoneSpec, listSessionsSpec, listPropositionsSpec)

    val giveHintSpec = ToolSpec(
        name = GIVE_HINT,
        description = "Give one adaptive hint after a wrong or low-confidence practice answer. Never before the first answer on a problem.",
        parameters = objectSchema(
            required = listOf("hint"),
            "hint" to stringSchema("A short nudge toward the idea, without stating the target proposition."),
        ),
    )

    val recordPracticeResultSpec = ToolSpec(
        name = RECORD_PRACTICE_RESULT,
        description = "Record whether the learner recalled a target proposition on this practice problem.",
        parameters = objectSchema(
            required = listOf("proposition_id", "outcome"),
            "proposition_id" to stringSchema("Id of the graph proposition being practiced."),
            "outcome" to stringSchema("passed if they showed they hold it; failed otherwise.", enum = listOf("passed", "failed")),
        ),
    )

    /** Tools for practice sessions: problems, hints, grading, outcomes, and on-demand graph reads. */
    val practiceSpecs: List<ToolSpec> = listOf(
        specs.first(),
        gradeAnswerSpec,
        giveHintSpec,
        recordPracticeResultSpec,
        listSessionsSpec,
        listPropositionsSpec,
    )

    /** Used only by [GraphExtractor]; the teacher does not record propositions during a lesson. */
    val recordPropositionSpec = ToolSpec(
        name = RECORD_PROPOSITION,
        description = "Add a proposition the learner now holds to their knowledge graph. Returns its id.",
        parameters = objectSchema(
            required = listOf("statement"),
            "statement" to stringSchema("One self-contained claim, in plain words."),
            "premise_ids" to arraySchema(
                stringSchema("Id of an existing proposition, e.g. p3."),
                "Existing propositions this one follows from.",
            ),
            "evidence_call_ids" to arraySchema(
                stringSchema("Id shown in brackets after \"Teacher asked\", e.g. q3."),
                "Ids of the questions whose answers show the learner holds this claim.",
            ),
        ),
    )

    /** Used only by [StepDebriefer] after a step run closes. */
    val recordStepDebriefSpec = ToolSpec(
        name = RECORD_STEP_DEBRIEF,
        description = "Record a short honest debrief for the step run that just ended.",
        parameters = objectSchema(
            required = listOf("summary", "knowledge"),
            "summary" to stringSchema("Two plain sentences in second person summarizing how the step landed, without inventing percentages."),
            "knowledge" to stringSchema(
                "Coarse read of how solid this step is.",
                enum = listOf("solid", "partial", "shaky"),
            ),
            "strengths" to arraySchema(stringSchema("One concrete thing the learner demonstrated."), "Up to 2 strengths."),
            "gaps" to arraySchema(stringSchema("One concrete gap or hesitation to watch."), "Up to 2 gaps."),
            "next_tip" to stringSchema("One short practical tip for the next step or a retry."),
        ),
    )

    private fun stringSchema(description: String, enum: List<String>? = null): JsonObject = buildJsonObject {
        put("type", "string")
        put("description", description)
        if (enum != null) putJsonArray("enum") { enum.forEach { add(it) } }
    }

    private fun arraySchema(items: JsonObject, description: String): JsonObject = buildJsonObject {
        put("type", "array")
        put("description", description)
        put("items", items)
    }

    private fun objectSchema(required: List<String>, vararg properties: Pair<String, JsonObject>): JsonObject =
        buildJsonObject {
            put("type", "object")
            putJsonObject("properties") { properties.forEach { (name, schema) -> put(name, schema) } }
            putJsonArray("required") { required.forEach { add(it) } }
        }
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
