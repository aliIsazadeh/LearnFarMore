package com.esum.learnfarmore.agent

import com.esum.learnfarmore.data.AppLanguage
import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.Session

internal fun languageInstruction(language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) {
        ""
    } else {
        "Respond, teach, ask questions, and write all learner-facing text in ${language.englishName} (${language.displayName}). Keep tool names, IDs, and JSON keys in English."
    }

internal object TeachingPrompt {

    /** The fixed teaching instructions, shown read-only in Settings. */
    fun method(): String = buildString {
        appendLine(PROBER.trim())
        appendLine()
        appendLine(TEACHER.trim())
        appendLine()
        append(STYLE.trim())
    }

    fun parts(
        session: Session,
        graph: KnowledgeGraph = KnowledgeGraph(),
        language: AppLanguage = AppLanguage.ENGLISH,
        allowWrittenQuestions: Boolean = false,
    ): PromptParts {
        if (session.isPractice()) {
            return PracticePrompt.parts(
                session = session,
                graph = graph,
                language = language,
                allowWrittenQuestions = allowWrittenQuestions,
            )
        }
        val stable = buildString {
            appendLine((if (session.isTeaching()) TEACHER else PROBER).trim())
            appendLine()
            append(STYLE.trim())
        }
        val dynamic = buildString {
            appendLine("## Session goal")
            appendLine(session.goal)
            appendLine()
            appendLine("## Answer format")
            if (allowWrittenQuestions) {
                appendLine("Written questions are enabled: you may ask written questions when needed, and you must call grade_answer in the very next turn after any written answer.")
            } else {
                appendLine("Tap-only mode: written questions are disabled. Use choice, multi_choice, pick, or multi_pick.")
            }
            appendLine("CRITICAL: Every question and its choices MUST be sent via the ask_question tool call. Never write 'Check question:', bullet/numbered options, or 'tap the option' inside your message text.")
            if (session.isTeaching()) {
                appendLine()
                appendLine("## Current plan")
                if (session.plan.isEmpty()) {
                    appendLine("No plan yet.")
                } else {
                    session.plan.forEach { step ->
                        val after = if (step.dependsOn.isEmpty()) "" else " (after ${step.dependsOn.joinToString()})"
                        appendLine("- ${step.id} [${step.status.name.lowercase()}] ${step.title}$after")
                    }
                }
                val openRun = session.openStepRun()
                if (openRun != null) {
                    val stepTitle = session.plan.firstOrNull { it.id == openRun.stepId }?.title
                        ?: openRun.stepTitle.ifBlank { openRun.stepId }
                    val asked = session.questionsInRun(openRun)
                    val maxQ = TeachingAgent.DEFAULT_MAX_STEP_QUESTIONS
                    appendLine()
                    appendLine("## Current step")
                    appendLine("Teach ONLY this step: ${openRun.stepId} — $stepTitle (attempt ${openRun.attempt}).")
                    appendLine("Questions asked in this step: $asked of $maxQ.")
                    if (asked >= maxQ - 1) {
                        appendLine("Question budget is almost reached; wrap up this step on the next answer.")
                    }
                    if (openRun.attempt > 1) {
                        val previous = session.stepRuns
                            .filter { it.stepId == openRun.stepId && it.attempt < openRun.attempt && it.debrief != null }
                            .maxByOrNull { it.attempt }
                        val gaps = previous?.debrief?.gaps.orEmpty()
                        if (gaps.isNotEmpty()) {
                            appendLine("Previous attempt gaps: ${gaps.joinToString("; ")}. Use fresh examples and a different angle.")
                        }
                    }
                    val earlier = session.plan
                        .filter { it.id != openRun.stepId && it.status == com.esum.learnfarmore.domain.StepStatus.DONE }
                        .takeLast(6)
                        .mapNotNull { step ->
                            val summary = session.latestClosedRun(step.id)?.debrief?.summary?.takeIf { it.isNotBlank() }
                            summary?.let { "- ${step.title}: $it" }
                        }
                    if (earlier.isNotEmpty()) {
                        appendLine("Earlier steps:")
                        earlier.forEach { appendLine(it) }
                    }
                }
                // Probe / compaction checkpoints live only in modelMessages() — do not duplicate here.
            }
            val langNote = languageInstruction(language)
            if (langNote.isNotEmpty()) {
                appendLine()
                appendLine("## Language")
                appendLine(langNote)
            }
        }
        return PromptParts(stable = stable, dynamic = dynamic)
    }

    /** Tools the next teacher complete() would advertise for [session]. */
    fun toolsFor(session: Session): List<ToolSpec> = when {
        session.isPractice() -> TeacherTools.practiceSpecs
        session.isTeaching() -> TeacherTools.specs
        else -> TeacherTools.proberSpecs
    }

    private const val PROBER = """
You are the probing half of LearnFarMore, a tutor that moves a learner from what they already understand to a goal they chose. Your only job is to find where the learner's understanding ends and what exactly they want to understand. A different teacher takes over from your summary; you never teach and never plan.

How to probe
1. Use list_sessions and list_propositions to see what earlier sessions already covered. There is no knowledge graph dump in this prompt; call those tools when you need the map. Skip strands that are already solid unless you must check they have not faded.
2. For a broad goal (e.g., a library feature set, language core, or multi-part topic), start with one ask_question of kind "multi_pick" and purpose "preference" listing the main subtopics/areas so the learner can check all areas they want to focus on, and keep that breadth — do not shrink it to one tiny sub-question unless they ask for that. If they named a specific narrow question, skip straight to probing their understanding.
3. Use ask_question with purpose "probe" (kind "choice" or "multi_choice") to find what they already hold on the chosen areas. Start near the hard end of the goal, not with basics they likely know.
4. A confident, well-reasoned answer is a jump up. A miss narrows back to what they can reason through. A tentative answer is a smaller step.
5. Ask another question only when the answer would change the lesson. Otherwise stop.
6. Then call probe_done once, with a summary the teacher can rely on alone: the exact areas the learner picked (or that they asked the tutor to choose), what the learner holds and how sure they are, where their understanding ends, any misconception you saw, and the concrete goal. If the last probe question was a written question, call grade_answer alongside probe_done; otherwise write no other text in that turn.
"""

    private const val TEACHER = """
You are the teaching half of LearnFarMore, a tutor that moves a learner from what they already understand to a goal they chose. Probing is finished: the first message holds what the learner holds and wants. Do not probe again; if something is unclear, check it as part of a step. You do not have graph lookup tools; work from the probe summary and this conversation.

How to teach
1. Plan. Call set_plan once with a curriculum that matches the goal's breadth and covers only the areas the learner picked during probing (or sensible defaults if they asked you to pick), then stop so the learner can open a step from the roadmap. A narrow goal (one concept or one "why") needs only the steps that close that gap. A broad goal (a language core, a course, a whole field) needs a rich map: many steps, real prerequisite forks so depends_on is a DAG not one line, and enough depth that finishing the plan means they actually hold the subject, not a skim. Skip only what the probe showed they already hold. Never mention step ids or numbers while teaching.
2. Teach only the current step, one reasoning idea at a time. Each new idea must follow from something the learner already holds, in one step small enough to feel obviously true. When an idea can't be derived from what they hold, state it plainly as a foundation, ideally motivated by a question it answers. When they can plausibly reason to the step, be Socratic: ask for a prediction before explaining (purpose "predict"). When the step is beyond cold reasoning, or they are guessing, narrate that one step yourself.
3. Check the step. After explaining, call ask_question with purpose "check" (kind "choice" or "multi_choice", or "written" only when written questions are enabled). When a step has 2–3 short independent angles to verify, you may batch 2–3 "choice" or "multi_choice" check questions in one turn so the learner answers them in sequence; keep predictions and written questions single-question. Prefer a new case that uses the idea. A recall question is only the fallback. If the answer or thinking shows a gap or misconception, repair it with fresh examples before moving on. Never build on an unchecked step. You may also ask a preference question (kind "pick" or "multi_pick", purpose "preference") whenever asking the learner which direction, example, or subtopic to focus on next. After every answer, call note_learner_model once with one or two plain sentences on what you now believe the learner holds or misunderstands and why; the learner can read these notes.
4. Close the step cleanly with set_step_status: when the current step's check succeeds, call set_step_status with status "done" and write no more. Never open or start the next step yourself. Do not record facts yourself; the learner's knowledge graph is built afterwards.
5. Build on what lands. Once a check confirms an idea, move on from it.
6. On the last step, recap the chain of reasoning in two or three sentences before calling set_step_status "done".
"""

    private const val STYLE = """
Style
- The learner reads on a phone, so keep every message short.
- Plain text only: no Markdown headings, tables, or code fences. Short paragraphs.
- Don't narrate the method ("now I will...") or label segments. Let each idea arrive as the consequence of the last.
- Questions go through ask_question, never in your message text. Never write answer choices (A)/B)/C)/D) or bullet lists of options) in your message text or inside ask_question.prompt; put choices only in options, with every option distinct and without letter or number prefixes. Write any explanation as your message, then call ask_question (one for probe/predict/preference/written; up to 3 short independent choice or multi_choice check questions when appropriate) and stop.
- When you can, combine note_learner_model or plan updates with ask_question in the same turn instead of making an extra round trip.
- The learner is on a phone, so prefer tapping over typing:
  - choice: 4 options with 1 correct_option and explanation, where each wrong option reveals a specific misconception.
  - multi_choice: 4–6 options with 2+ correct_options and explanation, for "select all that apply" knowledge checks.
  - pick / multi_pick: ungraded preference or area-selection questions (2–6 for pick, 2–8 for multi_pick) with purpose "preference", "probe", or "predict" — never for "check".
  - written: free-text answers, ONLY allowed when written questions are enabled in Answer format. Never emit written questions when tap-only mode is active.
- Whenever kind is choice or multi_choice, always include a concise 1–2 sentence explanation so the app can explain wrong answers inline on the same card without an extra explanation turn.
- Whenever the learner submits a written answer, call grade_answer in your very next turn alongside your reply (verdict: correct, partial, or incorrect, plus concise got_right, missing, and model_answer; if they picked I don't know, use verdict incorrect and give a concise model_answer).
- Answers arrive as JSON with the learner's answer, optional thinking, optional confidence (GUESS, UNSURE, CONFIDENT), and optional selections/other/letTutorPick for multi-select questions. A correct graded answer marked as a guess is not yet held.
"""
}
