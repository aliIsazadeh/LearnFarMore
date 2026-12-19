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
    private val labeledOrBulletedLine = Regex("^(?:[A-Ha-h][).:\\]]|\\d+[).:\\]]|[-*•–—])\\s+(.+)$")
    private val sequentialLetterLine = Regex("^([A-Ha-h])[).:]\\s+(.+)$")
    private val anyLetterOptionPrefix = Regex("^[A-Za-z][).:]\\s+(.+)$")
    private val anyNumberOptionPrefix = Regex("^\\d+[).:]\\s+(.+)$")
    private val inlineOptionsTail = Regex("\\s+(A[).]\\s+.+\\s+B[).]\\s+.+)$", RegexOption.DOT_MATCHES_ALL)
    private val blankLineRuns = Regex("\\n{3,}")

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

    fun looksLikeInlineQuestion(text: String): Boolean {
        if (text.isBlank()) return false
        val lines = text.split(Regex("\\r?\\n"))
        var sequentialCount = 0
        for (rawLine in lines) {
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) continue
            if (bareChoiceDebris.matches(trimmed)) return true
            val match = sequentialLetterLine.matchEntire(trimmed)
            if (match != null) {
                val letter = match.groupValues[1].first().lowercaseChar()
                val expected = ('a' + sequentialCount)
                if (letter == expected) {
                    sequentialCount++
                    if (sequentialCount >= 2) return true
                } else {
                    sequentialCount = if (letter == 'a') 1 else 0
                }
            } else {
                sequentialCount = 0
            }
        }
        return false
    }
}
