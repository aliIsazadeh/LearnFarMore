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
import com.esum.learnfarmore.agent.Question
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.agent.isCorrect
import com.esum.learnfarmore.domain.LearnerAnswer
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.StringsEn

data class AnswerFeedback(
    val correct: Boolean,
    val text: String,
    val explanation: String? = null,
)

/** Graded locally from the question itself, so it never waits for the teacher or the graph. Null when ungraded. */
fun answerFeedback(
    question: Question,
    answer: LearnerAnswer,
    strings: AppStrings = StringsEn,
): AnswerFeedback? {
    val correct = question.isCorrect(answer.answer) ?: return null
    val right = question.correctOption.orEmpty()
    val explanation = question.explanation
    return when {
        correct -> AnswerFeedback(true, strings.feedbackCorrect, explanation)
        answer.answer.trim() == TeacherTools.DONT_KNOW -> AnswerFeedback(false, strings.feedbackDontKnow(right), explanation)
        else -> AnswerFeedback(false, strings.feedbackNotQuite(right), explanation)
    }
}

@Composable
fun AnswerFeedbackBanner(feedback: AnswerFeedback, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = if (feedback.correct) colors.tertiaryContainer else colors.errorContainer,
    ) {
        Text(
            text = feedback.text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (feedback.correct) colors.onTertiaryContainer else colors.onErrorContainer,
        )
    }
}
