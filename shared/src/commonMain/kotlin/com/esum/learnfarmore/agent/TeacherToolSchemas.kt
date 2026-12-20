package com.esum.learnfarmore.agent

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/** JSON schema definitions for the tool specifications exposed in [TeacherTools]. */
internal object TeacherToolSchemas {
    val gradeAnswerSpec = ToolSpec(
        name = TeacherTools.GRADE_ANSWER,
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
            name = TeacherTools.ASK_QUESTION,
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
            name = TeacherTools.SET_PLAN,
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
            name = TeacherTools.NOTE_LEARNER_MODEL,
            description = "Write what you now believe about the learner after an answer: what they hold or misunderstand, and why. " +
                "The learner can read these notes in the trail screen, so write plainly and respectfully.",
            parameters = objectSchema(
                required = listOf("note"),
                "note" to stringSchema("One or two sentences, no more."),
            ),
        ),
        ToolSpec(
            name = TeacherTools.SET_STEP_STATUS,
            description = "Mark a plan step active when you start it or done when its check succeeds.",
            parameters = objectSchema(
                required = listOf("step_id", "status"),
                "step_id" to stringSchema("Id of the plan step."),
                "status" to stringSchema("New status.", enum = listOf("pending", "active", "done")),
            ),
        ),
        gradeAnswerSpec,
    )

    val probeDoneSpec = ToolSpec(
        name = TeacherTools.PROBE_DONE,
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
        name = TeacherTools.LIST_SESSIONS,
        description = "List sessions that contributed propositions to the learner's knowledge graph, most recent first. " +
            "Call this before probing strands that may already be covered. Use each id with list_propositions.",
        parameters = objectSchema(required = emptyList()),
    )

    val listPropositionsSpec = ToolSpec(
        name = TeacherTools.LIST_PROPOSITIONS,
        description = "List propositions born in one knowledge-graph session (id and statement). " +
            "Pass a session id exactly as list_sessions reported it.",
        parameters = objectSchema(
            required = listOf("session_id"),
            "session_id" to stringSchema("Session id from list_sessions."),
        ),
    )

    val proberSpecs: List<ToolSpec> = listOf(specs.first(), gradeAnswerSpec, probeDoneSpec, listSessionsSpec, listPropositionsSpec)

    val giveHintSpec = ToolSpec(
        name = TeacherTools.GIVE_HINT,
        description = "Give one adaptive hint after a wrong or low-confidence practice answer. Never before the first answer on a problem.",
        parameters = objectSchema(
            required = listOf("hint"),
            "hint" to stringSchema("A short nudge toward the idea, without stating the target proposition."),
        ),
    )

    val recordPracticeResultSpec = ToolSpec(
        name = TeacherTools.RECORD_PRACTICE_RESULT,
        description = "Record whether the learner recalled a target proposition on this practice problem.",
        parameters = objectSchema(
            required = listOf("proposition_id", "outcome"),
            "proposition_id" to stringSchema("Id of the graph proposition being practiced."),
            "outcome" to stringSchema("passed if they showed they hold it; failed otherwise.", enum = listOf("passed", "failed")),
        ),
    )

    val practiceSpecs: List<ToolSpec> = listOf(
        specs.first(),
        gradeAnswerSpec,
        giveHintSpec,
        recordPracticeResultSpec,
        listSessionsSpec,
        listPropositionsSpec,
    )

    val recordPropositionSpec = ToolSpec(
        name = TeacherTools.RECORD_PROPOSITION,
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

    val recordStepDebriefSpec = ToolSpec(
        name = TeacherTools.RECORD_STEP_DEBRIEF,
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
