package com.esum.learnfarmore.ui.session

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.agent.AnswerVerdict
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.QuestionKind
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.WrittenGrade
import com.esum.learnfarmore.agent.isCorrect
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.StringsEn

data class AnswerFeedback(
    val verdict: AnswerVerdict,
    val text: String,
    val explanation: String? = null,
    val gotRight: String? = null,
    val missing: String? = null,
    val modelAnswer: String? = null,
) {
    val correct: Boolean get() = verdict == AnswerVerdict.CORRECT
}

/**
 * Graded feedback for [question] + [answer]:
 * - [QuestionKind.CHOICE] / [QuestionKind.MULTI_CHOICE]: computed locally.
 * - [QuestionKind.WRITTEN]: computed from [writtenGrade] when present; null while pending or ungraded.
 * - [QuestionKind.PICK] / [QuestionKind.MULTI_PICK]: always null.
 */
fun answerFeedback(
    question: Question,
    answer: LearnerAnswer,
    writtenGrade: WrittenGrade? = null,
    strings: AppStrings = StringsEn,
): AnswerFeedback? = when (question.kind) {
    QuestionKind.CHOICE -> {
        val correct = question.isCorrect(answer) ?: return null
        val right = question.correctOption.orEmpty()
        val explanation = question.explanation
        when {
            correct -> AnswerFeedback(AnswerVerdict.CORRECT, strings.feedbackCorrect, explanation)
            answer.answer.trim() == TeacherTools.DONT_KNOW ->
                AnswerFeedback(AnswerVerdict.INCORRECT, strings.feedbackDontKnow(right), explanation)
            else -> AnswerFeedback(AnswerVerdict.INCORRECT, strings.feedbackNotQuite(right), explanation)
        }
    }
    QuestionKind.MULTI_CHOICE -> {
        val correct = question.isCorrect(answer) ?: return null
        val rightList = question.correctOptions.joinToString(", ")
        val explanation = question.explanation
        when {
            correct -> AnswerFeedback(AnswerVerdict.CORRECT, "Correct", explanation)
            answer.answer.trim() == TeacherTools.DONT_KNOW ->
                AnswerFeedback(AnswerVerdict.INCORRECT, "No problem. The answers are: $rightList", explanation)
            else -> AnswerFeedback(AnswerVerdict.INCORRECT, "Not quite. Review the right answers below.", explanation)
        }
    }
    QuestionKind.WRITTEN -> writtenGrade?.let { grade ->
        val label = when (grade.verdict) {
            AnswerVerdict.CORRECT -> "Correct"
            AnswerVerdict.PARTIAL -> "Partially right"
            AnswerVerdict.INCORRECT -> "Not quite"
        }
        AnswerFeedback(
            verdict = grade.verdict,
            text = label,
            gotRight = grade.gotRight.takeIf { it.isNotBlank() },
            missing = grade.missing.takeIf { it.isNotBlank() },
            modelAnswer = grade.modelAnswer.takeIf { it.isNotBlank() },
        )
    }
    QuestionKind.PICK, QuestionKind.MULTI_PICK -> null
}

@Composable
fun AnswerFeedbackBanner(feedback: AnswerFeedback, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val container = when (feedback.verdict) {
        AnswerVerdict.CORRECT -> colors.tertiaryContainer
        AnswerVerdict.PARTIAL -> colors.secondaryContainer
        AnswerVerdict.INCORRECT -> colors.errorContainer
    }
    val content = when (feedback.verdict) {
        AnswerVerdict.CORRECT -> colors.onTertiaryContainer
        AnswerVerdict.PARTIAL -> colors.onSecondaryContainer
        AnswerVerdict.INCORRECT -> colors.onErrorContainer
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = container,
    ) {
        Text(
            text = feedback.text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = content,
        )
    }
}
