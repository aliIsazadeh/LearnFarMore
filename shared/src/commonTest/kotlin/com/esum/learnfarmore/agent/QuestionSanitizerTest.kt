package com.esum.learnfarmore.agent

import com.esum.learnfarmore.domain.ToolCall
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QuestionSanitizerTest {

    @Test
    fun stripsLetteredOptionBlockFromPrompt() {
        val verbPrompt = """
            Which sentence uses the correct verb tense?  

            A) She walk to school every day.
            B) She walks to school every day.
            C) She walking to school every day.
            D) She walked to school every day yesterday.
        """.trimIndent()
        val verbOptions = listOf(
            "She walk to school every day.",
            "She walks to school every day.",
            "She walking to school every day.",
            "She walked to school every day yesterday.",
        )
        assertEquals(
            "Which sentence uses the correct verb tense?",
            QuestionSanitizer.stripDuplicatedOptionsFromPrompt(verbPrompt, verbOptions),
        )

        val synonymPrompt = """
            Which word is a synonym for "happy"?  

            A) sad
            B) angry
            C) joyful
            D) tired
        """.trimIndent()
        assertEquals(
            "Which word is a synonym for \"happy\"?",
            QuestionSanitizer.stripDuplicatedOptionsFromPrompt(
                synonymPrompt,
                listOf("sad", "angry", "joyful", "tired"),
            ),
        )
    }

    @Test
    fun stripsBulletedMultiPickOptionsFromPrompt() {
        val prompt = """
            What English language topics would you like to focus on? Pick all that apply from the list, or let me choose a path for you.

            - Grammar rules and sentence structure
            - Vocabulary building and word meanings
            - Pronunciation and speaking
            - Reading comprehension
            - Writing essays or stories
            - Verb tenses and forms
            - Parts of speech
            - Common errors and how to fix them
        """.trimIndent()
        val options = listOf(
            "Grammar rules and sentence structure",
            "Vocabulary building and word meanings",
            "Pronunciation and speaking",
            "Reading comprehension",
            "Writing essays or stories",
            "Verb tenses and forms",
            "Parts of speech",
            "Common errors and how to fix them",
        )
        assertEquals(
            "What English language topics would you like to focus on? Pick all that apply from the list, or let me choose a path for you.",
            QuestionSanitizer.stripDuplicatedOptionsFromPrompt(prompt, options),
        )
    }

    @Test
    fun stripsTrailingBareLabelsAndSyllableDotOptionBlocks() {
        val syllablePrompt = """
            Which word has the primary stress on the first syllable?  

            A) pho‧to‧graph
            B) pho‧to‧graph
            C) pho‧to‧graph
            D) pho‧to‧graph
        """.trimIndent()
        assertEquals(
            "Which word has the primary stress on the first syllable?",
            QuestionSanitizer.stripDuplicatedOptionsFromPrompt(
                syllablePrompt,
                listOf("photograph", "photograph", "photograph", "photograph"),
            ),
        )

        val debrisPrompt = """
            Which sentence is correct?
            A) The team of players are winning the game.
            B) The team of players is winning the game.
            A)  B)
        """.trimIndent()
        assertEquals(
            "Which sentence is correct?",
            QuestionSanitizer.stripDuplicatedOptionsFromPrompt(
                debrisPrompt,
                listOf(
                    "The team of players are winning the game.",
                    "The team of players is winning the game.",
                ),
            ),
        )
    }

    @Test
    fun stripsInlineLetteredOptionsAtEndOfPrompt() {
        val prompt = "Which verb completes it? A) is B) are C) was D) were"
        assertEquals(
            "Which verb completes it?",
            QuestionSanitizer.stripDuplicatedOptionsFromPrompt(prompt, listOf("is", "are", "was", "were")),
        )
    }

    @Test
    fun stripsSequentialPrefixesFromOptionsAndMatchesCorrectOption() {
        val call = ToolCall(
            id = "q_pref",
            name = TeacherTools.ASK_QUESTION,
            arguments = buildJsonObject {
                put("prompt", "Which one?")
                put("purpose", "check")
                put("kind", "choice")
                putJsonArray("options") {
                    add("A) First option")
                    add("B) Second option")
                    add("C) Third option")
                    add("D) Fourth option")
                }
                put("correct_option", "B) Second option")
            },
        )
        val parsed = call.toQuestion()!!
        assertEquals(
            listOf("First option", "Second option", "Third option", "Fourth option"),
            parsed.options,
        )
        assertEquals("Second option", parsed.correctOption)

        val numberedMulti = ToolCall(
            id = "q_num",
            name = TeacherTools.ASK_QUESTION,
            arguments = buildJsonObject {
                put("prompt", "Pick two")
                put("purpose", "check")
                put("kind", "multi_choice")
                putJsonArray("options") {
                    add("1. Alpha")
                    add("2. Beta")
                    add("3. Gamma")
                    add("4. Delta")
                }
                putJsonArray("correct_options") {
                    add("1. Alpha")
                    add("3. Gamma")
                }
            },
        ).toQuestion()!!
        assertEquals(listOf("Alpha", "Beta", "Gamma", "Delta"), numberedMulti.options)
        assertEquals(listOf("Alpha", "Gamma"), numberedMulti.correctOptions)

        // Non-sequential scientific names and bare letters A..D must remain untouched
        val organisms = listOf("A. thaliana", "E. coli", "S. cerevisiae", "D. melanogaster")
        assertEquals(organisms, QuestionSanitizer.stripRedundantOptionPrefixes(organisms))
        assertEquals(listOf("A", "B", "C", "D"), QuestionSanitizer.stripRedundantOptionPrefixes(listOf("A", "B", "C", "D")))
    }

    @Test
    fun preservesPromptWhenStrippingWouldLeaveEmptyOrForNonOptionBullets() {
        val onlyOptionsPrompt = """
            - Alpha
            - Beta
        """.trimIndent()
        assertEquals(
            onlyOptionsPrompt,
            QuestionSanitizer.stripDuplicatedOptionsFromPrompt(onlyOptionsPrompt, listOf("Alpha", "Beta")),
        )

        val stemWithContextBullets = """
            Given these facts:
            - Water boils at 100°C
            - Ice melts at 0°C
            Which phase change absorbs heat?
        """.trimIndent()
        assertEquals(
            stemWithContextBullets,
            QuestionSanitizer.stripDuplicatedOptionsFromPrompt(
                stemWithContextBullets,
                listOf("Freezing", "Melting", "Condensation", "Deposition"),
            ),
        )
    }

    @Test
    fun detectsDuplicateOptionsAcrossCaseWhitespaceAndUnicodeDashes() {
        assertTrue(QuestionSanitizer.hasDuplicateOptions(listOf("photograph", "photograph", "photograph", "photograph")))
        assertTrue(QuestionSanitizer.hasDuplicateOptions(listOf("eve", "evdi", "evde", "evdi")))
        assertTrue(QuestionSanitizer.hasDuplicateOptions(listOf("de\u2011scribe", "de-scribe", "de  scribe", "other")))
        assertTrue(QuestionSanitizer.hasDuplicateOptions(listOf("Alpha", "alpha", "Beta", "Gamma")))
        assertFalse(QuestionSanitizer.hasDuplicateOptions(listOf("sad", "angry", "joyful", "tired")))
    }

    @Test
    fun detectsLeakedInlineQuestionsWithoutFlaggingNormalLists() {
        val leakedScreenshot = """
            The subject is "list," a singular noun. The phrase "of items" is just a modifier; it doesn't change the subject. So the verb must be the singular "is," not "are."

            Let's try another one to make sure the idea sticks:

            **Which sentence is correct?**
            A) *The team of players **are** winning the game.*
            B) *The team of players **is** winning the game.*

            A)  B)
        """.trimIndent()
        assertTrue(QuestionSanitizer.looksLikeInlineQuestion(leakedScreenshot))

        val leakedFourChoice = """
            Which word is an antonym for "generous"?

            A) kind
            B) helpful
            C) selfish
            D) charitable
        """.trimIndent()
        assertTrue(QuestionSanitizer.looksLikeInlineQuestion(leakedFourChoice))

        val normalNumberedExplanation = """
            Three rules apply here:
            1. Find the main noun before "of".
            2. Ignore prepositional phrases when picking the verb.
            3. Match singular subjects with singular verbs.
        """.trimIndent()
        assertFalse(QuestionSanitizer.looksLikeInlineQuestion(normalNumberedExplanation))

        val normalBulletExplanation = """
            Keep these two clues in mind:
            - Singular nouns take "is" or "was".
            - Plural nouns take "are" or "were".
        """.trimIndent()
        assertFalse(QuestionSanitizer.looksLikeInlineQuestion(normalBulletExplanation))
    }

    @Test
    fun detectsBulletedAndMarkdownFormattedInlineQuestions() {
        val perplexityScreenshot = """
            Perplexity is the exponential of the average negative log-likelihood per token. In simple terms, it tells you how “surprised” the model is on average when it predicts the very next token in a piece of text.
            ---
            **Check question:**
            Which of the following best describes perplexity?
            - How many parameters the model has
            - How fast the model can generate tokens
            - A measure of how surprised the model is on average when predicting the next token in a sequence
            - The temperature setting used during sampling
            (When you're ready, tap the option you think is correct.)
        """.trimIndent()
        assertTrue(QuestionSanitizer.looksLikeInlineQuestion(perplexityScreenshot))

        val nonEnglishQuestionBullets = """
            پرپلکسیتی میزان شگفت‌زدگی مدل را نشان می‌دهد.

            کدام مورد بهترین توصیف برای perplexity است؟
            • تعداد پارامترهای مدل
            • سرعت تولید توکن‌ها
            • میانگین شگفت‌زدگی مدل هنگام پیش‌بینی توکن بعدی
            • دمای نمونه‌برداری
        """.trimIndent()
        assertTrue(QuestionSanitizer.looksLikeInlineQuestion(nonEnglishQuestionBullets))

        val sentenceCompletionWithHeader = """
            Quick check:
            Perplexity is best defined as:
            - Parameter count
            - Token generation speed
            - Exponential of average negative log-likelihood
            - Sampling temperature
        """.trimIndent()
        assertTrue(QuestionSanitizer.looksLikeInlineQuestion(sentenceCompletionWithHeader))

        val markdownBoldAndParenthesizedLetters = """
            Which option fits?
            - **A)** First choice
            - **B)** Second choice
        """.trimIndent()
        assertTrue(QuestionSanitizer.looksLikeInlineQuestion(markdownBoldAndParenthesizedLetters))
        assertTrue(QuestionSanitizer.looksLikeInlineQuestion("Pick one:\n(A) Alpha\n(B) Beta"))
        assertTrue(QuestionSanitizer.looksLikeInlineQuestion("Which verb fits? A) is B) are C) was D) were"))

        val earlierQuestionThenDeclarativeBullets = """
            Ever wondered why the sky looks blue at noon?

            Keep these two facts in mind:
            - Short wavelengths scatter more strongly.
            - Blue light has a shorter wavelength than red light.
        """.trimIndent()
        assertFalse(QuestionSanitizer.looksLikeInlineQuestion(earlierQuestionThenDeclarativeBullets))
    }

    @Test
    fun stripsDuplicatedQuestionAndOptionsFromAssistantExplanation() {
        val options = listOf(
            "How many parameters the model has",
            "How fast the model can generate tokens",
            "A measure of how surprised the model is on average when predicting the next token in a sequence",
            "The temperature setting used during sampling",
        )
        val question = Question(
            callId = "q_perp",
            prompt = "Which of the following best describes perplexity?",
            purpose = QuestionPurpose.CHECK,
            options = options,
            correctOption = options[2],
        )
        val duplicatedMessage = """
            Perplexity is the exponential of the average negative log-likelihood per token. In simple terms, it tells you how “surprised” the model is on average when it predicts the very next token in a piece of text.
            ---
            **Check question:**
            Which of the following best describes perplexity?
            - How many parameters the model has
            - How fast the model can generate tokens
            - A measure of how surprised the model is on average when predicting the next token in a sequence
            - The temperature setting used during sampling
            (When you're ready, tap the option you think is correct.)
        """.trimIndent()

        assertEquals(
            "Perplexity is the exponential of the average negative log-likelihood per token. In simple terms, it tells you how “surprised” the model is on average when it predicts the very next token in a piece of text.",
            QuestionSanitizer.stripDuplicatedQuestionFromMessage(duplicatedMessage, listOf(question)),
        )

        val onlyDuplicatedQuestion = """
            **Check question:**
            Which of the following best describes perplexity?
            - How many parameters the model has
            - How fast the model can generate tokens
            - A measure of how surprised the model is on average when predicting the next token in a sequence
            - The temperature setting used during sampling
        """.trimIndent()
        assertEquals(
            "",
            QuestionSanitizer.stripDuplicatedQuestionFromMessage(onlyDuplicatedQuestion, listOf(question)),
        )

        val cleanExplanation = "Perplexity is the exponential of the average negative log-likelihood per token."
        assertEquals(
            cleanExplanation,
            QuestionSanitizer.stripDuplicatedQuestionFromMessage(cleanExplanation, listOf(question)),
        )
    }

    @Test
    fun doesNotFlagRhetoricalQuestionsOrPlainProseMentioningOptions() {
        val whyExplanation = """
            Why does perplexity decrease as a model improves?
            - Better probability estimates reduce average negative log-likelihood.
            - Lower negative log-likelihood means a smaller exponential.
        """.trimIndent()
        assertFalse(QuestionSanitizer.looksLikeInlineQuestion(whyExplanation))

        val howToSteps = """
            How do you compute cross-entropy loss?
            1. Run softmax over the logits.
            2. Take the negative log of the target probability.
        """.trimIndent()
        assertFalse(QuestionSanitizer.looksLikeInlineQuestion(howToSteps))

        assertFalse(QuestionSanitizer.looksLikeInlineQuestion("Users tap the option they want in the menu."))
        assertFalse(QuestionSanitizer.looksLikeInlineQuestion("In multiple-choice tests, students choose the correct answer."))
    }

    @Test
    fun doesNotStripSingleMatchingShortBulletFromExplanation() {
        val yesNoQuestion = Question(
            callId = "q_yn",
            prompt = "Does gravity act on photons?",
            purpose = QuestionPurpose.CHECK,
            options = listOf("Yes", "No"),
            correctOption = "Yes",
        )
        val explanation = """
            Key takeaway:
            - Yes
            Light follows curved spacetime even without rest mass.
        """.trimIndent()
        assertEquals(
            explanation,
            QuestionSanitizer.stripDuplicatedQuestionFromMessage(explanation, listOf(yesNoQuestion)),
        )
    }
}
