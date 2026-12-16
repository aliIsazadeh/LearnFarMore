package com.esum.learnfarmore.ui.lesson

import com.esum.learnfarmore.agent.AnswerVerdict
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.QuestionPurpose
import com.esum.learnfarmore.agent.SessionStatus
import com.esum.learnfarmore.agent.WrittenGrade
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.ui.session.TranscriptItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FocusDeckTest {

    private fun mcqQuestion(id: String = "q1", correct: String = "B") = Question(
        callId = id,
        prompt = "Which option?",
        options = listOf("A", "B", "C"),
        correctOption = correct,
        purpose = QuestionPurpose.CHECK,
    )

    @Test
    fun buildFocusCardsPairsExplanationAndFoldsRecordedNotes() {
        val items = listOf(
            TranscriptItem.Teacher("t1", "First explanation"),
            TranscriptItem.Recorded("r1", "Fact 1"),
            TranscriptItem.Asked("q1", mcqQuestion(), answer = null),
            TranscriptItem.Teacher("t2", "Second explanation"),
            TranscriptItem.Asked("q2", mcqQuestion("q2"), answer = null),
        )

        val cards = buildFocusCards(items)

        assertEquals(4, cards.size)
        assertEquals(listOf("Fact 1"), cards[0].recordedNotes)
        assertNull(cards[0].precedingExplanation)
        assertEquals("First explanation", cards[1].precedingExplanation)
        assertEquals("Second explanation", cards[3].precedingExplanation)
    }

    @Test
    fun buildFocusCardsHandlesRecordedOnlyList() {
        val items = listOf(
            TranscriptItem.Recorded("r1", "Fact 1"),
            TranscriptItem.Recorded("r2", "Fact 2"),
        )
        val cards = buildFocusCards(items)
        assertEquals(1, cards.size)
        assertIs<TranscriptItem.Recorded>(cards[0].item)
        assertEquals(listOf("Fact 2"), cards[0].recordedNotes)
    }

    @Test
    fun syncWithAutoAdvancesOnNewItemsAndPreservesPositionOnInPlaceUpdates() {
        val t1 = TranscriptItem.Teacher("t1", "Intro")
        val q1Pending = TranscriptItem.Asked("q1", mcqQuestion(), answer = null)
        val q1Answered = TranscriptItem.Asked(
            "q1",
            mcqQuestion(),
            answer = LearnerAnswer("B", "", Confidence.CONFIDENT, correct = true),
        )
        val t2 = TranscriptItem.Teacher("t2", "Follow-up")

        var deck = FocusDeckState().syncWith(listOf(t1, q1Pending))
        assertEquals(1, deck.currentIndex)
        assertEquals("2 / 2", deck.counterLabel)
        assertTrue(deck.isOnLatest)

        deck = deck.goPrevious()
        assertEquals(0, deck.currentIndex)
        assertEquals("1 / 2", deck.counterLabel)
        assertEquals(-1, deck.navigationDirection)
        assertFalse(deck.isOnLatest)

        // In-place update (question answered, card count unchanged) keeps current index.
        deck = deck.syncWith(listOf(t1, q1Answered))
        assertEquals(0, deck.currentIndex)

        // New item arriving auto-advances to the latest card.
        deck = deck.syncWith(listOf(t1, q1Answered, t2))
        assertEquals(2, deck.currentIndex)
        assertEquals("3 / 3", deck.counterLabel)
        assertEquals(1, deck.navigationDirection)
        assertTrue(deck.isOnLatest)
    }

    @Test
    fun navigationClampsAtBoundsAndEmptyResetsCleanly() {
        val items = listOf(
            TranscriptItem.Teacher("t1", "One"),
            TranscriptItem.Teacher("t2", "Two"),
            TranscriptItem.Teacher("t3", "Three"),
        )
        var deck = FocusDeckState().syncWith(items)
        assertEquals(2, deck.currentIndex)
        assertFalse(deck.canGoNext)
        assertTrue(deck.canGoPrevious)

        // No-op beyond end
        assertEquals(deck, deck.goNext())

        deck = deck.jumpTo(-5)
        assertEquals(0, deck.currentIndex)
        assertEquals(-1, deck.navigationDirection)
        assertFalse(deck.canGoPrevious)
        assertEquals(deck, deck.goPrevious())

        deck = deck.jumpToLatest()
        assertEquals(2, deck.currentIndex)
        assertEquals(1, deck.navigationDirection)

        val empty = deck.syncWith(emptyList())
        assertEquals(0, empty.totalCards)
        assertEquals("0 / 0", empty.counterLabel)
        assertNull(empty.currentCard)
    }

    @Test
    fun resolveFocusBottomBarHandlesAllStates() {
        val q = mcqQuestion()
        val t1 = TranscriptItem.Teacher("t1", "Intro")
        val qPending = TranscriptItem.Asked("q1", q, answer = null)
        val qAnswered = TranscriptItem.Asked(
            "q1",
            q,
            answer = LearnerAnswer("B", "", Confidence.CONFIDENT, correct = true),
        )

        val deckWithPending = FocusDeckState().syncWith(listOf(t1, qPending))
        assertIs<FocusBottomBarMode.AnswerQuestion>(
            resolveFocusBottomBar(
                deck = deckWithPending,
                status = SessionStatus.AwaitingAnswer(q),
                running = false,
                error = null,
                missingKey = false,
            ),
        )

        // Viewing an earlier card yields NextCard even if a question is pending
        assertIs<FocusBottomBarMode.NextCard>(
            resolveFocusBottomBar(
                deck = deckWithPending.goPrevious(),
                status = SessionStatus.AwaitingAnswer(q),
                running = false,
                error = null,
                missingKey = false,
            ),
        )

        // Answered MCQ while teacher is running shows instant verdict + thinking
        val deckAnswered = FocusDeckState().syncWith(listOf(t1, qAnswered))
        val feedbackMode = assertIs<FocusBottomBarMode.AnsweredFeedback>(
            resolveFocusBottomBar(
                deck = deckAnswered,
                status = SessionStatus.NeedsTeacher,
                running = true,
                error = null,
                missingKey = false,
            ),
        )
        assertTrue(feedbackMode.waitingForTeacher)
        assertEquals(true, feedbackMode.feedback?.correct)

        // Error on latest card
        val errMode = assertIs<FocusBottomBarMode.Error>(
            resolveFocusBottomBar(
                deck = deckAnswered,
                status = SessionStatus.NeedsTeacher,
                running = false,
                error = "Network failed",
                missingKey = true,
            ),
        )
        assertEquals("Network failed", errMode.message)
        assertTrue(errMode.missingKey)

        // AwaitingLearner -> Composer, NeedsTeacher -> Continue
        assertIs<FocusBottomBarMode.Composer>(
            resolveFocusBottomBar(deckAnswered, SessionStatus.AwaitingLearner, false, null, false),
        )
        assertIs<FocusBottomBarMode.Continue>(
            resolveFocusBottomBar(deckAnswered, SessionStatus.NeedsTeacher, false, null, false),
        )
    }

    @Test
    fun batchedCheckProgressionAdvancesSmoothlyWithoutThinkingFlicker() {
        val exp = TranscriptItem.Teacher("t1", "Short wavelengths scatter more.")
        val q1 = mcqQuestion("q1", correct = "B")
        val q2 = mcqQuestion("q2", correct = "A")
        val q3 = mcqQuestion("q3", correct = "C")
        val a1 = LearnerAnswer("B", "", Confidence.CONFIDENT, correct = true)
        val a2 = LearnerAnswer("B", "", Confidence.UNSURE, correct = false)
        val a3 = LearnerAnswer("C", "", Confidence.CONFIDENT, correct = true)

        // Initial batch: transcript surfaces Exp + Q1
        var deck = FocusDeckState().syncWith(listOf(exp, TranscriptItem.Asked("k1", q1, null)))
        assertEquals(1, deck.currentIndex)
        assertEquals("k1", deck.currentCard?.key)
        assertNull(deck.currentCard?.previousAnswerFeedback)
        assertEquals(
            FocusBottomBarMode.AnswerQuestion(q1),
            resolveFocusBottomBar(deck, SessionStatus.AwaitingAnswer(q1), running = false, error = null, missingKey = false),
        )

        // Answer Q1 locally -> Q2 appears with Q1's instant MCQ feedback and no Thinking state
        deck = deck.syncWith(
            listOf(
                exp,
                TranscriptItem.Asked("k1", q1, a1),
                TranscriptItem.Asked("k2", q2, null),
            ),
        )
        assertEquals(2, deck.currentIndex)
        assertEquals(1, deck.navigationDirection)
        assertEquals("k2", deck.currentCard?.key)
        assertEquals(true, deck.currentCard?.previousAnswerFeedback?.correct)
        assertEquals("Short wavelengths scatter more.", deck.currentCard?.precedingExplanation)
        assertEquals(
            FocusBottomBarMode.AnswerQuestion(q2),
            resolveFocusBottomBar(deck, SessionStatus.AwaitingAnswer(q2), running = false, error = null, missingKey = false),
        )

        // Answer Q2 (wrong) -> stays on Q2 with pendingReviewCardKey so learner sees inline Why explanation
        deck = deck.syncWith(
            listOf(
                exp,
                TranscriptItem.Asked("k1", q1, a1),
                TranscriptItem.Asked("k2", q2, a2),
                TranscriptItem.Asked("k3", q3, null),
            ),
        )
        assertEquals(2, deck.currentIndex)
        assertEquals("k2", deck.currentCard?.key)
        assertEquals("k2", deck.pendingReviewCardKey)
        assertEquals(
            FocusBottomBarMode.NextCard,
            resolveFocusBottomBar(deck, SessionStatus.AwaitingAnswer(q3), running = false, error = null, missingKey = false),
        )

        // Tapping Continue/Next clears review lock and advances to Q3
        deck = deck.goNext()
        assertEquals(3, deck.currentIndex)
        assertEquals(1, deck.navigationDirection)
        assertNull(deck.pendingReviewCardKey)
        assertEquals("k3", deck.currentCard?.key)
        assertEquals(false, deck.currentCard?.previousAnswerFeedback?.correct)
        assertEquals(
            FocusBottomBarMode.AnswerQuestion(q3),
            resolveFocusBottomBar(deck, SessionStatus.AwaitingAnswer(q3), running = false, error = null, missingKey = false),
        )

        // Answer Q3 -> teacher runs; bottom bar shows Q3's instant feedback + waitingForTeacher
        deck = deck.syncWith(
            listOf(
                exp,
                TranscriptItem.Asked("k1", q1, a1),
                TranscriptItem.Asked("k2", q2, a2),
                TranscriptItem.Asked("k3", q3, a3),
            ),
        )
        assertEquals(3, deck.currentIndex)
        val feedback = assertIs<FocusBottomBarMode.AnsweredFeedback>(
            resolveFocusBottomBar(deck, SessionStatus.NeedsTeacher, running = true, error = null, missingKey = false),
        )
        assertTrue(feedback.waitingForTeacher)
        assertEquals(true, feedback.feedback?.correct)
    }

    @Test
    fun syncWithLandsOnFirstUnansweredWhenGivenUnfilteredBatch() {
        val exp = TranscriptItem.Teacher("t1", "Explanation")
        val q1 = mcqQuestion("q1", correct = "B")
        val q2 = mcqQuestion("q2", correct = "A")
        val a1 = LearnerAnswer("B", "", Confidence.CONFIDENT, correct = true)

        var deck = FocusDeckState().syncWith(
            listOf(
                exp,
                TranscriptItem.Asked("k1", q1, null),
                TranscriptItem.Asked("k2", q2, null),
            ),
        )
        assertEquals(1, deck.currentIndex)
        assertEquals("k1", deck.currentCard?.key)

        deck = deck.syncWith(
            listOf(
                exp,
                TranscriptItem.Asked("k1", q1, a1),
                TranscriptItem.Asked("k2", q2, null),
            ),
        )
        assertEquals(2, deck.currentIndex)
        assertEquals("k2", deck.currentCard?.key)
    }

    @Test
    fun wrongAnswerStaysOnSameCardEvenWhenFollowUpTeacherCardArrives() {
        val q1 = mcqQuestion("q1", correct = "B")
        val wrong = LearnerAnswer("A", "", Confidence.UNSURE, correct = false)

        var deck = FocusDeckState().syncWith(listOf(TranscriptItem.Asked("k1", q1, null)))
        assertEquals(0, deck.currentIndex)

        // Wrong answer lands -> stays on k1 with pendingReviewCardKey set
        deck = deck.syncWith(listOf(TranscriptItem.Asked("k1", q1, wrong)))
        assertEquals(0, deck.currentIndex)
        assertEquals("k1", deck.pendingReviewCardKey)

        // Teacher follow-up message arrives -> deck MUST stay on k1 until user taps Next
        val followUp = TranscriptItem.Teacher("t2", "Next idea.")
        deck = deck.syncWith(listOf(TranscriptItem.Asked("k1", q1, wrong), followUp))
        assertEquals(0, deck.currentIndex)
        assertEquals("k1", deck.currentCard?.key)
        assertEquals("k1", deck.pendingReviewCardKey)
        assertEquals(
            FocusBottomBarMode.NextCard,
            resolveFocusBottomBar(deck, SessionStatus.AwaitingLearner, running = false, error = null, missingKey = false),
        )

        // User taps Next -> advances to followUp and clears pendingReviewCardKey
        deck = deck.goNext()
        assertEquals(1, deck.currentIndex)
        assertEquals("t2", deck.currentCard?.key)
        assertNull(deck.pendingReviewCardKey)
    }

    @Test
    fun writtenQuestionHoldsDuringCheckingAndForAllVerdictsIncludingCorrect() {
        val written = Question("w1", "Why does LaunchedEffect restart?", QuestionPurpose.CHECK, emptyList(), kind = QuestionKind.WRITTEN)
        val ans = LearnerAnswer("When keys change", "", Confidence.CONFIDENT)
        val correctGrade = WrittenGrade("w1", AnswerVerdict.CORRECT, gotRight = "Exact reason.")

        var deck = FocusDeckState().syncWith(listOf(TranscriptItem.Asked("k1", written, null)))
        assertFalse(deck.isAwaitingWrittenGrade())

        // Submit written answer -> pendingReviewCardKey set immediately, awaiting grade while teacher runs
        deck = deck.syncWith(listOf(TranscriptItem.Asked("k1", written, ans, writtenGrade = null)))
        assertEquals("k1", deck.pendingReviewCardKey)
        assertTrue(deck.isAwaitingWrittenGrade())
        val checkingBar = assertIs<FocusBottomBarMode.AnsweredFeedback>(
            resolveFocusBottomBar(deck, SessionStatus.NeedsTeacher, running = true, error = null, missingKey = false),
        )
        assertTrue(checkingBar.checkingWrittenAnswer)
        assertNull(checkingBar.feedback)

        // Teacher finishes with CORRECT verdict and a follow-up card -> stays on k1 until user taps Next
        val followUp = TranscriptItem.Teacher("t2", "Moving on.")
        deck = deck.syncWith(
            listOf(
                TranscriptItem.Asked("k1", written, ans, writtenGrade = correctGrade),
                followUp,
            ),
        )
        assertFalse(deck.isAwaitingWrittenGrade())
        assertEquals(0, deck.currentIndex)
        assertEquals("k1", deck.pendingReviewCardKey)
        assertEquals(
            FocusBottomBarMode.NextCard,
            resolveFocusBottomBar(deck, SessionStatus.AwaitingLearner, running = false, error = null, missingKey = false),
        )

        // User taps Next -> advances cleanly
        deck = deck.goNext()
        assertEquals(1, deck.currentIndex)
        assertNull(deck.pendingReviewCardKey)
    }

    @Test
    fun multiChoiceHoldsOnWrongAndPickAdvancesCleanly() {
        val mc = Question(
            callId = "mc1",
            prompt = "Select all.",
            purpose = QuestionPurpose.CHECK,
            options = listOf("A", "B", "C", "D"),
            kind = QuestionKind.MULTI_CHOICE,
            correctOptions = listOf("A", "B"),
        )
        val wrongMc = LearnerAnswer("A", "", Confidence.CONFIDENT, correct = false, selections = listOf("A"))
        var deck = FocusDeckState().syncWith(listOf(TranscriptItem.Asked("k1", mc, null)))
        deck = deck.syncWith(listOf(TranscriptItem.Asked("k1", mc, wrongMc)))
        assertEquals("k1", deck.pendingReviewCardKey)

        val pick = Question("p1", "Pick one", QuestionPurpose.PREFERENCE, listOf("X", "Y"), kind = QuestionKind.PICK)
        val pickAns = LearnerAnswer("X", selections = listOf("X"))
        var pickDeck = FocusDeckState().syncWith(listOf(TranscriptItem.Asked("kp1", pick, null)))
        pickDeck = pickDeck.syncWith(listOf(TranscriptItem.Asked("kp1", pick, pickAns)))
        assertNull(pickDeck.pendingReviewCardKey)
    }
}
