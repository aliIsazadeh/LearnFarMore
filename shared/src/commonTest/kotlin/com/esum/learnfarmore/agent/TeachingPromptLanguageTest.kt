package com.esum.learnfarmore.agent

import com.esum.learnfarmore.data.AppLanguage
import com.esum.learnfarmore.domain.KnowledgeGraph
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TeachingPromptLanguageTest {

    @Test
    fun englishProducesNoLanguageInstruction() {
        assertEquals("", languageInstruction(AppLanguage.ENGLISH))
        val session = newSession("s1", "Why is the sky blue?", 0)
        val parts = TeachingPrompt.parts(session, KnowledgeGraph(), AppLanguage.ENGLISH)
        assertFalse(parts.dynamic.contains("Keep tool names, IDs, and JSON keys in English"))
        assertFalse(parts.stable.contains("Keep tool names, IDs, and JSON keys in English"))
    }

    @Test
    fun persianTeachingPromptInjectsLanguageInstructionInDynamic() {
        val session = newSession("s1", "Why is the sky blue?", 0)
        val englishParts = TeachingPrompt.parts(session, KnowledgeGraph(), AppLanguage.ENGLISH)
        val persianParts = TeachingPrompt.parts(session, KnowledgeGraph(), AppLanguage.PERSIAN)

        assertEquals(englishParts.stable, persianParts.stable)
        assertTrue(persianParts.dynamic.contains("Persian"))
        assertTrue(persianParts.dynamic.contains("فارسی"))
        assertTrue(persianParts.dynamic.contains("Keep tool names, IDs, and JSON keys in English"))
    }

    @Test
    fun koreanPracticePromptInjectsLanguageInstructionInDynamic() {
        val graph = KnowledgeGraph()
        val practiceSession = newPracticeSession("p1", emptyList(), graph, 0)
        val englishParts = PracticePrompt.parts(practiceSession, graph, AppLanguage.ENGLISH)
        val koreanParts = PracticePrompt.parts(practiceSession, graph, AppLanguage.KOREAN)

        assertEquals(englishParts.stable, koreanParts.stable)
        assertTrue(koreanParts.dynamic.contains("Korean"))
        assertTrue(koreanParts.dynamic.contains("한국어"))
        assertTrue(koreanParts.dynamic.contains("Keep tool names, IDs, and JSON keys in English"))
    }

    @Test
    fun tangentPromptInjectsLanguageInstructionInDynamic() {
        val englishParts = TangentResponder.promptFor("Step 1", "Goal", AppLanguage.ENGLISH)
        val persianParts = TangentResponder.promptFor("Step 1", "Goal", AppLanguage.PERSIAN)

        assertEquals(englishParts.stable, persianParts.stable)
        assertTrue(persianParts.dynamic.contains("Persian"))
        assertTrue(persianParts.dynamic.contains("فارسی"))
        assertFalse(englishParts.dynamic.contains("Keep tool names, IDs, and JSON keys in English"))
    }
}
