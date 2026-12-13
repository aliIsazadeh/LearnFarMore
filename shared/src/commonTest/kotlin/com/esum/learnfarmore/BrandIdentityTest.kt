package com.esum.learnfarmore

import com.esum.learnfarmore.agent.PracticePrompt
import com.esum.learnfarmore.agent.TeachingPrompt
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.domain.SessionKind
import com.esum.learnfarmore.domain.SessionPhase
import com.esum.learnfarmore.sync.GitHubSync
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BrandIdentityTest {

    @Test
    fun manifestJsonUsesLearnFarMoreBrand() {
        assertTrue(GitHubSync.MANIFEST_JSON.contains("LearnFarMore"))
        assertFalse(GitHubSync.MANIFEST_JSON.contains("LearnHarness", ignoreCase = true))
    }

    @Test
    fun proberAndTeacherPromptsUseLearnFarMoreBrand() {
        val probingSession = Session(
            id = "s-probe",
            goal = "Understand HTTP caching",
            createdAt = 1L,
            updatedAt = 1L,
            phase = SessionPhase.PROBING,
        )
        val teachingSession = probingSession.copy(id = "s-teach", phase = SessionPhase.TEACHING)

        val proberStable = TeachingPrompt.parts(probingSession).stable
        val teacherStable = TeachingPrompt.parts(teachingSession).stable
        val method = TeachingPrompt.method()

        assertTrue(proberStable.contains("LearnFarMore"))
        assertFalse(proberStable.contains("LearnHarness", ignoreCase = true))
        assertTrue(teacherStable.contains("LearnFarMore"))
        assertFalse(teacherStable.contains("LearnHarness", ignoreCase = true))
        assertTrue(method.contains("LearnFarMore"))
        assertFalse(method.contains("LearnHarness", ignoreCase = true))
    }

    @Test
    fun practicePromptUsesLearnFarMoreBrand() {
        val practiceSession = Session(
            id = "s-practice",
            goal = "Practice HTTP caching",
            createdAt = 1L,
            updatedAt = 1L,
            kind = SessionKind.PRACTICE,
        )
        val stable = PracticePrompt.parts(practiceSession).stable
        assertTrue(stable.contains("LearnFarMore"))
        assertFalse(stable.contains("LearnHarness", ignoreCase = true))
    }
}
