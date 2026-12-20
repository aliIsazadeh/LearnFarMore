package com.esum.learnfarmore.agent

import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.ToolCall

internal data class QuestionValidationContext(
    val teaching: Boolean,
    val practice: Boolean,
    val hasOpenRun: Boolean,
    val planIsEmpty: Boolean,
    val hasClosedRun: Boolean,
    val marksStepDoneInTurn: Boolean,
    val probeFinished: Boolean,
    val stepQuestions: Int,
    val maxStepQuestions: Int,
    val acceptedQuestions: Int,
    val acceptedWritten: Boolean,
    val batchingChecks: Boolean,
    val maxBatchQuestions: Int,
    val allowWrittenQuestions: Boolean,
    val probes: Int,
    val maxProbes: Int?,
    val practiceTargets: List<String>,
    val graph: KnowledgeGraph,
)

internal sealed interface QuestionValidationResult {
    data object Accepted : QuestionValidationResult
    data class Rejected(
        val message: String,
        val closesRunForCap: Boolean = false,
    ) : QuestionValidationResult
}

/** Validates an `ask_question` tool call against the current turn and session rules. */
internal object QuestionValidator {
    fun validate(
        call: ToolCall,
        question: Question,
        ctx: QuestionValidationContext,
    ): QuestionValidationResult = when {
        ctx.hasClosedRun || ctx.marksStepDoneInTurn ->
            QuestionValidationResult.Rejected("Step finished. Stop.")
        ctx.probeFinished ->
            QuestionValidationResult.Rejected("Probing finished. Do not ask more questions.")
        ctx.teaching && !ctx.practice && !ctx.hasOpenRun && ctx.planIsEmpty ->
            QuestionValidationResult.Rejected("Call set_plan first before asking questions.")
        ctx.hasOpenRun && question.purpose != QuestionPurpose.PREFERENCE && ctx.stepQuestions >= ctx.maxStepQuestions ->
            QuestionValidationResult.Rejected(
                message = "Question limit reached for this step. Wrapping up.",
                closesRunForCap = ctx.acceptedQuestions == 0,
            )
        ctx.acceptedQuestions > 0 && (ctx.acceptedWritten || question.kind == QuestionKind.WRITTEN) ->
            QuestionValidationResult.Rejected("Not shown. Ask a written question on its own.")
        ctx.acceptedQuestions > 0 && (!ctx.batchingChecks || question.purpose != QuestionPurpose.CHECK) ->
            QuestionValidationResult.Rejected("Not shown. Ask one question at a time and wait for its answer.")
        ctx.acceptedQuestions >= ctx.maxBatchQuestions ->
            QuestionValidationResult.Rejected("Not shown. Ask at most ${ctx.maxBatchQuestions} check questions in one turn.")
        question.kind == QuestionKind.WRITTEN && !ctx.allowWrittenQuestions ->
            QuestionValidationResult.Rejected("Not shown. The learner answers by tapping; ask this as multiple choice.")
        ctx.practice && question.purpose != QuestionPurpose.PRACTICE &&
            !(question.purpose == QuestionPurpose.PREFERENCE && question.kind in listOf(QuestionKind.PICK, QuestionKind.MULTI_PICK)) ->
            QuestionValidationResult.Rejected("In practice, ask_question must use purpose practice or preference.")
        !ctx.practice && question.purpose == QuestionPurpose.PRACTICE ->
            QuestionValidationResult.Rejected("purpose practice is only for practice sessions.")
        question.purpose == QuestionPurpose.PREFERENCE && question.kind !in listOf(QuestionKind.PICK, QuestionKind.MULTI_PICK) ->
            QuestionValidationResult.Rejected("Not shown. Preference questions must use kind pick or multi_pick.")
        question.kind in listOf(QuestionKind.PICK, QuestionKind.MULTI_PICK) && question.purpose == QuestionPurpose.CHECK ->
            QuestionValidationResult.Rejected("Not shown. A check question must be gradable; use choice or multi_choice.")
        question.kind != QuestionKind.WRITTEN && QuestionSanitizer.hasDuplicateOptions(question.options) ->
            QuestionValidationResult.Rejected("Not shown. Every option must be distinct — do not repeat the same option text.")
        question.kind in listOf(QuestionKind.PICK, QuestionKind.MULTI_PICK) && question.options.size < 2 ->
            QuestionValidationResult.Rejected("Not shown. Pick questions need at least two options.")
        question.kind == QuestionKind.CHOICE && (question.options.size < 2 || question.correctOption == null) ->
            QuestionValidationResult.Rejected(
                "Not shown. A multiple-choice question needs at least two distinct options and correct_option: the exact text of the one correct option, copied from options.",
            )
        question.kind == QuestionKind.MULTI_CHOICE && (question.options.size < 2 || question.correctOptions.size < 2) ->
            QuestionValidationResult.Rejected("Not shown. A multi_choice question needs at least two correct_options copied from options.")
        question.kind == QuestionKind.MULTI_CHOICE && call.unmatchedMultiCorrectOptions().isNotEmpty() ->
            QuestionValidationResult.Rejected(
                "Not shown. Every entry in correct_options must match an option exactly. Unmatched: ${call.unmatchedMultiCorrectOptions().joinToString(", ")}.",
            )
        question.purpose == QuestionPurpose.PROBE && ctx.maxProbes != null && ctx.probes >= ctx.maxProbes ->
            QuestionValidationResult.Rejected("Probing is finished. Call probe_done now with your summary.")
        ctx.practice && ctx.practiceTargets.any { target ->
            val statement = ctx.graph.byId(target)?.statement.orEmpty()
            statement.isNotBlank() && question.prompt.contains(statement, ignoreCase = true)
        } ->
            QuestionValidationResult.Rejected("Do not name the target proposition in the problem.")
        else -> QuestionValidationResult.Accepted
    }
}
