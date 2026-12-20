package com.esum.learnfarmore.agent

internal object QuestionSanitizer {

    data class SanitizedOptions(
        val options: List<String>,
        val strippedPrefixes: Boolean,
    )

    private val unicodeDashes = Regex("[\u2010\u2011\u2012\u2013\u2014\u2015\u2212]")
    private val whitespaceRuns = Regex("\\s+")
    private val markdownAndSyllableNoise = Regex("[*_`\u2027\u00B7-]")

    private val bareChoiceDebris = Regex("^(?:[A-Ha-h][).]\\s*){2,}$")
    private val horizontalRuleLine = Regex("^(?:[-*_]\\s*){3,}$")
    private val labeledOrBulletedLine = Regex("^(?:[A-Ha-h][).:\\]]|\\d+[).:\\]]|[-*+•–—])\\s+(.+)$")
    private val sequentialLetterLine = Regex("^([A-Ha-h])[).:]\\s+(.+)$")
    private val decoratedLetterOptionLine = Regex(
        "^(?:[-*+•–—]\\s+)?[*_`]{0,3}(?:\\(([A-Ha-h])\\)|\\[([A-Ha-h])\\]|([A-Ha-h])[*_`]{0,3}[).:])[*_`]{0,3}\\s+(.+)$",
    )
    private val bulletOptionLine = Regex("^[-*+•–—]\\s+(.+)$")
    private val numberedOptionLine = Regex("^[(\\[]?(\\d+)[).:\\]]\\s+(.+)$")
    private val anyLetterOptionPrefix = Regex("^[A-Za-z][).:]\\s+(.+)$")
    private val anyNumberOptionPrefix = Regex("^\\d+[).:]\\s+(.+)$")
    private val inlineOptionsTail = Regex("\\s+(A[).]\\s+.+\\s+B[).]\\s+.+)$", RegexOption.DOT_MATCHES_ALL)
    private val singleLineLetteredChoices = Regex("(?:^|\\s)\\(?A\\)\\s+\\S.+?\\s+\\(?B\\)\\s+\\S")
    private val trailingQuestionWrappers = Regex("[*_`\"'”’)\\]}]+$")
    private val questionHeaderLine = Regex(
        "^(?:#{1,6}\\s+)?[*_`]*\\s*(?:check\\s+question|quick\\s+check|practice\\s+question|probe\\s+question|prediction\\s+question|comprehension\\s+check|knowledge\\s+check|check\\s+your\\s+understanding|question|quiz)\\s*[*_`]*\\s*:?\\s*[*_`]*$",
        RegexOption.IGNORE_CASE,
    )
    private val questionHeaderPrefix = Regex(
        "^(?:#{1,6}\\s+)?[*_`]*\\s*(?:check\\s+question|quick\\s+check|practice\\s+question|probe\\s+question|prediction\\s+question|comprehension\\s+check|knowledge\\s+check|check\\s+your\\s+understanding)\\s*[*_`]*\\s*:\\s*(.+)$",
        RegexOption.IGNORE_CASE,
    )
    private val tapOrChooseOptionCue = Regex(
        "\\b(?:tap\\s+(?:the\\s+|an?\\s+|your\\s+)?(?:option|choice|answer|one)|(?:choose|pick|select)\\s+(?:the\\s+|an?\\s+)?(?:correct\\s+)?(?:option|choice|answer)|select\\s+all\\s+that\\s+apply)\\b",
        RegexOption.IGNORE_CASE,
    )
    private val blankLineRuns = Regex("\\n{3,}")
    private val lineSplit = Regex("\\r?\\n")
    private val rhetoricalQuestionIntro = Regex(
        "^[*_`]*\\s*(?:why\\s+(?:is|are|do|does|did|can|should|would|might)|how\\s+(?:do|does|did|to|can|is|are|should|would))\\b",
        RegexOption.IGNORE_CASE,
    )

    fun normalizeOptionKey(text: String): String = text
        .trim()
        .lowercase()
        .replace(unicodeDashes, "-")
        .replace(whitespaceRuns, " ")

    private fun normalizeForPromptMatch(text: String): String = normalizeOptionKey(text)
        .replace(markdownAndSyllableNoise, "")
        .replace(whitespaceRuns, " ")
        .trim()

    fun hasDuplicateOptions(options: List<String>): Boolean =
        options.map { normalizeOptionKey(it) }.toSet().size < options.size

    fun stripRedundantOptionPrefixes(options: List<String>): List<String> =
        sanitizeOptions(options).options

    fun sanitizeOptions(options: List<String>): SanitizedOptions {
        if (options.size < 2) return SanitizedOptions(options, strippedPrefixes = false)

        val letterMatches = options.mapIndexed { index, option ->
            val trimmed = option.trim()
            val expected = ('a' + index)
            val match = anyLetterOptionPrefix.matchEntire(trimmed) ?: return@mapIndexed null
            val letter = trimmed.first().lowercaseChar()
            val body = match.groupValues[1].trim()
            if (letter == expected && body.isNotEmpty()) body else null
        }
        if (letterMatches.all { it != null }) {
            return SanitizedOptions(letterMatches.filterNotNull(), strippedPrefixes = true)
        }

        val numberMatches = options.mapIndexed { index, option ->
            val trimmed = option.trim()
            val expectedPrefix = "${index + 1}"
            val match = anyNumberOptionPrefix.matchEntire(trimmed) ?: return@mapIndexed null
            val num = trimmed.takeWhile { it.isDigit() }
            val body = match.groupValues[1].trim()
            if (num == expectedPrefix && body.isNotEmpty()) body else null
        }
        if (numberMatches.all { it != null }) {
            return SanitizedOptions(numberMatches.filterNotNull(), strippedPrefixes = true)
        }

        return SanitizedOptions(options, strippedPrefixes = false)
    }

    fun stripOptionPrefix(text: String): String {
        val trimmed = text.trim()
        val match = anyLetterOptionPrefix.matchEntire(trimmed)
            ?: anyNumberOptionPrefix.matchEntire(trimmed)
            ?: return trimmed
        return match.groupValues[1].trim().ifEmpty { trimmed }
    }

    fun stripDuplicatedOptionsFromPrompt(prompt: String, options: List<String>): String {
        val trimmedPrompt = prompt.trim()
        if (options.isEmpty() || trimmedPrompt.isEmpty()) return trimmedPrompt

        val normalizedOptions = options.map { normalizeForPromptMatch(it) }.filter { it.isNotEmpty() }.toSet()
        val lines = trimmedPrompt.split(Regex("\\r?\\n"))
        val drop = BooleanArray(lines.size)

        lines.forEachIndexed { index, rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) return@forEachIndexed
            if (bareChoiceDebris.matches(trimmed)) {
                drop[index] = true
                return@forEachIndexed
            }
            val labeled = labeledOrBulletedLine.matchEntire(trimmed)
            if (labeled != null && normalizeForPromptMatch(labeled.groupValues[1]) in normalizedOptions) {
                drop[index] = true
            }
        }

        val currentRun = mutableListOf<Pair<Int, String>>()
        fun flushRun() {
            val matchedInRun = currentRun.count { (_, body) ->
                normalizeForPromptMatch(body) in normalizedOptions
            }
            if (currentRun.size >= 2 && matchedInRun >= 2) {
                currentRun.forEach { (idx, _) -> drop[idx] = true }
            }
            currentRun.clear()
        }

        lines.forEachIndexed { index, rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) return@forEachIndexed
            val match = sequentialLetterLine.matchEntire(trimmed)
            if (match == null) {
                flushRun()
                return@forEachIndexed
            }
            val letter = match.groupValues[1].first().lowercaseChar()
            val expected = ('a' + currentRun.size)
            if (letter == expected) {
                currentRun += index to match.groupValues[2]
            } else {
                flushRun()
                if (letter == 'a') {
                    currentRun += index to match.groupValues[2]
                }
            }
        }
        flushRun()

        val cleanedLines = lines.filterIndexed { index, _ -> !drop[index] }
        var cleaned = cleanedLines.joinToString("\n")
            .replace(blankLineRuns, "\n\n")
            .trim()

        val inlineMatch = inlineOptionsTail.find(cleaned)
        if (inlineMatch != null) {
            val tailNormalized = normalizeForPromptMatch(inlineMatch.groupValues[1])
            val matchedCount = normalizedOptions.count { opt ->
                val pattern = Regex("(?<![\\p{L}\\p{N}])${Regex.escape(opt)}(?![\\p{L}\\p{N}])")
                pattern.containsMatchIn(tailNormalized)
            }
            if (matchedCount >= 2) {
                cleaned = cleaned.substring(0, inlineMatch.range.first).trim()
            }
        }

        return cleaned.ifBlank { trimmedPrompt }
    }

    fun stripDuplicatedQuestionFromMessage(text: String, questions: List<Question>): String {
        val trimmedText = text.trim()
        if (trimmedText.isEmpty() || questions.isEmpty()) return trimmedText

        val normalizedOptions = questions
            .flatMap { it.options }
            .map { normalizeForPromptMatch(it) }
            .filter { it.isNotEmpty() }
            .toSet()
        val normalizedPrompts = questions
            .map { normalizeForPromptMatch(it.prompt) }
            .filter { it.isNotEmpty() }
            .toSet()

        val lines = trimmedText.split(lineSplit)
        val drop = BooleanArray(lines.size)

        val optionMatches = lines.map { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty() || horizontalRuleLine.matches(trimmed)) {
                false
            } else {
                val optionBody = extractOptionLineBody(trimmed)
                optionBody != null && normalizeForPromptMatch(optionBody) in normalizedOptions
            }
        }
        lines.forEachIndexed { index, rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty() || horizontalRuleLine.matches(trimmed)) return@forEachIndexed
            if (bareChoiceDebris.matches(trimmed)) {
                drop[index] = true
            }
        }
        // Only strip option lines that appear in a run of >= 2 matching lines (or after a header/prompt)
        // so an unrelated single explanation bullet like "- Yes" isn't dropped.
        var optRunStart = -1
        var optRunCount = 0
        fun flushOptRun(endExclusive: Int) {
            if (optRunCount >= 2) {
                for (i in optRunStart until endExclusive) {
                    if (optionMatches[i]) drop[i] = true
                }
            }
            optRunStart = -1
            optRunCount = 0
        }
        lines.forEachIndexed { index, rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty() || horizontalRuleLine.matches(trimmed)) return@forEachIndexed
            if (optionMatches[index]) {
                if (optRunStart == -1) optRunStart = index
                optRunCount++
            } else {
                flushOptRun(index)
            }
        }
        flushOptRun(lines.size)

        var removedAny = drop.any { it }

        lines.forEachIndexed { index, rawLine ->
            if (drop[index]) return@forEachIndexed
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty() || horizontalRuleLine.matches(trimmed)) return@forEachIndexed
            val candidateStem = questionHeaderPrefix.matchEntire(trimmed)?.groupValues?.get(1) ?: trimmed
            if (normalizeForPromptMatch(candidateStem) in normalizedPrompts) {
                val hasNonDroppedContentAfter = ((index + 1)..lines.lastIndex).any { later ->
                    if (drop[later]) return@any false
                    val laterTrimmed = lines[later].trim()
                    laterTrimmed.isNotEmpty() &&
                        !horizontalRuleLine.matches(laterTrimmed) &&
                        !tapOrChooseOptionCue.containsMatchIn(laterTrimmed)
                }
                if (removedAny || !hasNonDroppedContentAfter) {
                    drop[index] = true
                    removedAny = true
                }
            }
        }

        val remaining = lines.filterIndexed { index, _ -> !drop[index] }.toMutableList()
        if (removedAny) {
            while (remaining.isNotEmpty()) {
                val lastTrimmed = remaining.last().trim()
                val isTrailingTapCue = lastTrimmed.length <= 160 && tapOrChooseOptionCue.containsMatchIn(lastTrimmed)
                if (lastTrimmed.isEmpty() ||
                    horizontalRuleLine.matches(lastTrimmed) ||
                    questionHeaderLine.matches(lastTrimmed) ||
                    isTrailingTapCue
                ) {
                    remaining.removeAt(remaining.lastIndex)
                } else {
                    break
                }
            }
        }

        var cleaned = remaining.joinToString("\n")
            .replace(blankLineRuns, "\n\n")
            .trim()

        if (normalizedOptions.isNotEmpty()) {
            val inlineMatch = inlineOptionsTail.find(cleaned)
            if (inlineMatch != null) {
                val tailNormalized = normalizeForPromptMatch(inlineMatch.groupValues[1])
                val matchedCount = normalizedOptions.count { opt ->
                    val pattern = Regex("(?<![\\p{L}\\p{N}])${Regex.escape(opt)}(?![\\p{L}\\p{N}])")
                    pattern.containsMatchIn(tailNormalized)
                }
                if (matchedCount >= 2) {
                    cleaned = cleaned.substring(0, inlineMatch.range.first).trim()
                }
            }
        }

        return cleaned
    }

    fun endsWithDirectQuestion(text: String): Boolean {
        val stripped = text.trim().replace(trailingQuestionWrappers, "").trimEnd()
        if (stripped.isEmpty()) return false
        return when (stripped.last()) {
            '?', '\u061F', '\uFF1F', '\u037E' -> true
            else -> false
        }
    }

    private fun extractDecoratedLetter(trimmed: String): Pair<Char, String>? {
        val match = decoratedLetterOptionLine.matchEntire(trimmed) ?: return null
        val letterStr = match.groupValues[1].ifEmpty { match.groupValues[2].ifEmpty { match.groupValues[3] } }
        if (letterStr.isEmpty()) return null
        return letterStr.first().lowercaseChar() to match.groupValues[4]
    }

    private fun extractOptionLineBody(trimmed: String): String? {
        extractDecoratedLetter(trimmed)?.let { return it.second }
        labeledOrBulletedLine.matchEntire(trimmed)?.let { return it.groupValues[1] }
        numberedOptionLine.matchEntire(trimmed)?.let { return it.groupValues[2] }
        return null
    }

    private fun isQuestionIntroLine(trimmed: String): Boolean =
        questionHeaderLine.matches(trimmed) ||
            questionHeaderPrefix.matches(trimmed) ||
            (endsWithDirectQuestion(trimmed) && !rhetoricalQuestionIntro.containsMatchIn(trimmed))

    fun looksLikeInlineQuestion(text: String): Boolean {
        if (text.isBlank()) return false
        if (singleLineLetteredChoices.containsMatchIn(text)) return true

        val lines = text.split(lineSplit)
        val hasExplicitHeader = lines.any { raw ->
            val t = raw.trim()
            t.isNotEmpty() && (questionHeaderLine.matches(t) || questionHeaderPrefix.matches(t))
        }
        val hasAnyQuestionMark = lines.any { endsWithDirectQuestion(it) }
        val hasTapCue = tapOrChooseOptionCue.containsMatchIn(text)
        if (hasExplicitHeader && hasAnyQuestionMark) return true
        if (hasTapCue && (hasAnyQuestionMark || hasExplicitHeader)) return true

        var sequentialLetters = 0
        var bulletRun = 0
        var bulletIntroIsQuestion = false
        var numberedRun = 0
        var numberedIntroIsQuestion = false
        var lastProseLine: String? = null

        for (rawLine in lines) {
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty() || horizontalRuleLine.matches(trimmed)) continue
            if (bareChoiceDebris.matches(trimmed)) return true

            val letterMatch = extractDecoratedLetter(trimmed)
            if (letterMatch != null) {
                val (letter, _) = letterMatch
                val expected = ('a' + sequentialLetters)
                if (letter == expected) {
                    sequentialLetters++
                    if (sequentialLetters >= 2) return true
                } else {
                    sequentialLetters = if (letter == 'a') 1 else 0
                }
                bulletRun = 0
                numberedRun = 0
                continue
            } else {
                sequentialLetters = 0
            }

            if (bulletOptionLine.matches(trimmed)) {
                if (bulletRun == 0) {
                    bulletIntroIsQuestion = hasExplicitHeader || hasTapCue ||
                        (lastProseLine != null && isQuestionIntroLine(lastProseLine))
                }
                bulletRun++
                if (bulletRun >= 2 && bulletIntroIsQuestion) return true
                numberedRun = 0
                continue
            } else {
                bulletRun = 0
            }

            val numMatch = numberedOptionLine.matchEntire(trimmed)
            if (numMatch != null) {
                val num = numMatch.groupValues[1].toIntOrNull()
                if (num == numberedRun + 1) {
                    if (numberedRun == 0) {
                        numberedIntroIsQuestion = hasExplicitHeader || hasTapCue ||
                            (lastProseLine != null && isQuestionIntroLine(lastProseLine))
                    }
                    numberedRun++
                    if (numberedRun >= 2 && numberedIntroIsQuestion) return true
                } else {
                    numberedRun = if (num == 1) {
                        numberedIntroIsQuestion = hasExplicitHeader || hasTapCue ||
                            (lastProseLine != null && isQuestionIntroLine(lastProseLine))
                        1
                    } else {
                        0
                    }
                }
                continue
            } else {
                numberedRun = 0
            }

            lastProseLine = trimmed
        }
        return false
    }
}
