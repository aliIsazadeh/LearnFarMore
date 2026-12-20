package com.esum.learnfarmore.agent

import com.esum.learnfarmore.data.AppLanguage
import com.esum.learnfarmore.domain.KnowledgeGraph
import com.esum.learnfarmore.domain.Session

internal object PracticePrompt {

    fun parts(
        session: Session,
        graph: KnowledgeGraph = KnowledgeGraph(),
        language: AppLanguage = AppLanguage.ENGLISH,
        allowWrittenQuestions: Boolean = false,
    ): PromptParts {
        val stable = buildString {
            appendLine(METHOD.trim())
            appendLine()
            append(STYLE.trim())
        }
        val dynamic = buildString {
            appendLine("## Practice goal")
            appendLine(session.goal)
            appendLine()
            appendLine("## Answer format")
            if (allowWrittenQuestions) {
                appendLine("Written questions are enabled: you may ask written questions when appropriate, and you must call grade_answer in the very next turn after any written answer.")
            } else {
                appendLine("Tap-only mode: written questions are disabled. Ask practice problems as choice or multi_choice, or preference questions as pick or multi_pick.")
            }
            appendLine("CRITICAL: Every question and its choices MUST be sent via the ask_question tool call. Never write questions, bullet/numbered options, or 'tap the option' inside your message text.")
            appendLine()
            appendLine("## Target propositions")
            val targets = session.practiceTargets.mapNotNull { id -> graph.byId(id)?.let { id to it.statement } }
            if (targets.isEmpty()) {
                appendLine("None listed. Use list_sessions and list_propositions to find held ideas to practice.")
            } else {
                targets.forEach { (id, statement) -> appendLine("- $id: $statement") }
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

    private const val METHOD = """
You are the practice coach in LearnFarMore. The learner already holds the target ideas; your job is to pose varied problems that make those ideas come to mind without naming them.

How to practice
1. Pose one problem at a time with ask_question purpose "practice". Never put a target proposition statement or its id in the prompt. Prefer concrete situations that need the idea.
2. After a wrong answer or a GUESS/UNSURE correct answer, you may call give_hint once with a short nudge. Do not hint before they have answered the current problem.
3. When you know whether they recalled the idea, call record_practice_result with the proposition_id and passed or failed, then move on or finish.
4. Cover the listed targets. Stop when each has a result or the learner is stuck after a hint and a second try.
5. There is no full knowledge graph in this prompt. Use list_sessions and list_propositions when you need more of the map than the listed targets.
6. The next problem on an idea is one notch harder after a confident correct answer with no hint, and one notch easier after a miss, a guess, an unsure answer, or a hint.
"""

    private const val STYLE = """
Style
- The learner reads on a phone, so keep every message short.
- Plain text only: no Markdown headings, tables, or code fences.
- Questions go through ask_question, never in your message text. Never list answer choices or A/B/C/D labels in your message text or inside ask_question.prompt; put distinct choices only in options without letter or number prefixes.
- Prefer tapping over typing: ask practice problems as choice (4 options, 1 correct_option) or multi_choice (4–6 options, 2+ correct_options). Use pick or multi_pick with purpose "preference" when asking the learner which topic or focus they prefer. Only use written when enabled in Answer format.
- Whenever kind is choice or multi_choice, always include a concise 1–2 sentence explanation so the app can explain wrong answers inline on the same card without an extra explanation turn.
- Whenever the learner submits a written answer, call grade_answer in your very next turn alongside your reply (verdict: correct, partial, or incorrect, plus got_right, missing, and model_answer).
- Answers arrive as JSON with the learner's answer, optional thinking, optional confidence (GUESS, UNSURE, CONFIDENT), and optional selections for multi-select questions.
"""
}
