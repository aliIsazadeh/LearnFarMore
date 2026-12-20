package com.esum.learnfarmore.ui.session

import com.esum.learnfarmore.agent.QuestionPurpose
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.PlanStep
import com.esum.learnfarmore.domain.StepStatus
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.StringsEn

internal fun optionsWithDontKnow(options: List<String>): List<String> {
    if (options.isEmpty()) return emptyList()
    return if (TeacherTools.DONT_KNOW in options) options else options + TeacherTools.DONT_KNOW
}

internal fun purposeLabel(purpose: QuestionPurpose, strings: AppStrings = StringsEn): String =
    strings.purposeLabel(purpose)

internal fun confidenceLabel(confidence: Confidence, strings: AppStrings = StringsEn): String =
    strings.confidenceLabel(confidence)

internal fun planProgressFraction(plan: List<PlanStep>): Float =
    if (plan.isEmpty()) 0f else plan.count { it.status == StepStatus.DONE } / plan.size.toFloat()
