package com.esum.learnfarmore.ui.home

import com.esum.learnfarmore.agent.currentStep
import com.esum.learnfarmore.domain.Session
import com.esum.learnfarmore.domain.SessionKind
import com.esum.learnfarmore.domain.StepStatus
import com.esum.learnfarmore.ui.i18n.AppStrings
import com.esum.learnfarmore.ui.i18n.StringsEn

internal fun progressLabel(session: Session, strings: AppStrings = StringsEn): String = when {
    session.kind == SessionKind.PRACTICE -> strings.progressPracticeSession
    session.plan.isNotEmpty() && session.plan.all { it.status == StepStatus.DONE } ->
        strings.progressAllStepsDone(session.plan.size)
    session.plan.isNotEmpty() -> {
        val current = session.currentStep()
        val index = if (current != null) session.plan.indexOfFirst { it.id == current.id } else -1
        val stepNumber = if (index >= 0) index + 1 else (session.plan.count { it.status == StepStatus.DONE } + 1).coerceAtMost(session.plan.size)
        strings.progressStepOfTotal(stepNumber, session.plan.size)
    }
    session.messages.size <= 1 -> strings.progressNotStarted
    else -> strings.progressFindingStartingPoint
}

internal fun sessionProgressFraction(session: Session): Float? {
    if (session.plan.isEmpty()) return null
    val done = session.plan.count { it.status == StepStatus.DONE }
    return done.toFloat() / session.plan.size.toFloat()
}

internal fun sessionStatusLabel(session: Session, strings: AppStrings = StringsEn): String = when {
    session.plan.isNotEmpty() && session.plan.all { it.status == StepStatus.DONE } -> strings.sessionStatusCompleted
    session.plan.isNotEmpty() -> strings.sessionStatusInProgress
    session.messages.size <= 1 -> strings.sessionStatusNotStarted
    else -> strings.sessionStatusFormingInquiry
}
