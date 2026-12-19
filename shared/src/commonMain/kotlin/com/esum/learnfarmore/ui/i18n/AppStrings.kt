package com.esum.learnfarmore.ui.i18n

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.esum.learnfarmore.agent.QuestionPurpose
import com.esum.learnfarmore.agent.RoadmapNodeState
import com.esum.learnfarmore.agent.TeacherTools
import com.esum.learnfarmore.data.AppLanguage
import com.esum.learnfarmore.data.FontSizePreset
import com.esum.learnfarmore.data.NormalAccentColor
import com.esum.learnfarmore.data.ProviderKind
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.data.ThemeMode
import com.esum.learnfarmore.data.ThemeStyle
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.Knowledge
import com.esum.learnfarmore.domain.StepStatus

/**
 * Contract for all user-visible UI strings and pure formatting helpers in LearnFarMore.
 * Implemented per [AppLanguage] and provided via [LocalStrings].
 */
interface AppStrings {
    // Common / Navigation / Actions
    val appName: String
    val back: String
    val cancel: String
    val close: String
    val delete: String
    val remove: String
    val retry: String
    val continueLabel: String
    val done: String
    val settings: String
    val openSettings: String
    val send: String
    val copy: String
    val copied: String
    val codeFallbackLabel: String
    val show: String
    val hide: String

    // Onboarding
    val onboardingSkip: String
    val onboardingNext: String
    val onboardingBack: String
    val onboardingAddApiKey: String
    val onboardingPage1Title: String
    val onboardingPage1Body: String
    val onboardingPage2Title: String
    val onboardingPage2Body: String
    val onboardingPage3Title: String
    val onboardingPage3Body: String

    // Home
    val homePractice: String
    val homeGraph: String
    val homeNewSession: String
    val homeSearchSessions: String
    fun homeNoMatchingSessions(query: String): String
    val homeDeleteSessionTitle: String
    val homeDeleteSessionBody: String
    val homeDeleteSessionContentDesc: String
    val homeSetupTitle: String
    val homeSetupBadge: String
    val homeSetupBody: String
    val homeEmptyTitle: String
    val homeEmptyBody: String
    val homeEmptyStartButton: String
    val homeSessionsHeader: String
    val homeDueForReviewTitle: String
    val homeReviewNow: String
    fun dueReviewLabel(dueCount: Int): String
    fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String
    val lastActivityJustNow: String
    fun lastActivityMinutesAgo(minutes: Long): String
    fun lastActivityHoursAgo(hours: Long): String
    fun lastActivityDaysAgo(days: Long): String
    val homeNewSessionSheetTitle: String
    val homeNewSessionGoalLabel: String
    val homeNewSessionGoalPlaceholder: String
    val homeExampleGoals: List<String>
    val homeStartSession: String
    val sessionStatusCompleted: String
    val sessionStatusInProgress: String
    val sessionStatusNotStarted: String
    val sessionStatusFormingInquiry: String
    val progressPracticeSession: String
    fun progressAllStepsDone(total: Int): String
    fun progressStepOfTotal(step: Int, total: Int): String
    val progressNotStarted: String
    val progressFindingStartingPoint: String
    fun percentFormatted(percent: Int): String

    // Settings
    val settingsTitle: String
    val settingsProvidersTitle: String
    val settingsAppearanceTitle: String
    val settingsStudyAndSyncTitle: String
    val settingsHubStudyAndSyncTitle: String
    val settingsSavedMessage: String
    val settingsTokenAdded: String
    val settingsProviderAdded: String
    val settingsProviderUpdated: String
    val settingsAddAction: String
    val settingsSavedKeyFallback: String
    val settingsNoProviderConfigured: String
    fun settingsSavedCountBadge(count: Int): String
    fun settingsProbeLimitLabel(limit: String): String
    val settingsDefaultProbing: String
    val settingsGitHubSyncOff: String
    fun settingsGitHubSyncingRepo(repo: String): String
    val settingsGitHubConnected: String
    fun settingsTokensCount(formattedCount: String): String
    val settingsNoUsageYet: String
    val settingsCloudAboutTitle: String
    val settingsCloudAboutBody: String
    val settingsJoinCloudWaitlist: String
    val settingsSourceCode: String
    val settingsPrivacyFooter: String
    fun providerLabel(provider: ProviderKind): String
    fun endpointHint(provider: ProviderKind): String
    val providersHint: String
    val providersEmptyTitle: String
    val providersEmptyBody: String
    val providersActiveProfile: String
    val providersSavedProfiles: String
    val providersAddButton: String
    val providersRemoveTitle: String
    fun providersRemoveBody(titleWithHint: String): String
    fun providersFastModelPrefix(fastModel: String): String
    val providersEditContentDesc: String
    val providersRemoveContentDesc: String
    val providerEditorEditTitle: String
    val providerEditorAddTitle: String
    val providerEditorProfileNameLabel: String
    val providerEditorProfileNamePlaceholder: String
    val providerEditorApiKeyLabel: String
    val providerEditorApiKeyKeepPlaceholder: String
    val providerEditorApiKeyOptionalPlaceholder: String
    val providerEditorApiKeyPastePlaceholder: String
    fun providerEditorCurrentKeyHint(hint: String): String
    val providerEditorEncryptedHint: String
    val providerEditorModelLabel: String
    val providerEditorFastModelLabel: String
    val providerEditorFastModelSupporting: String
    val providerEditorEndpointLabel: String
    val providerEditorSaveChanges: String
    val providerEditorSaveProvider: String
    val appearanceThemeStyleSection: String
    val appearanceNormalThemeColors: String
    val appearanceDisplaySection: String
    val appearanceModeLabel: String
    val appearanceFontSizeLabel: String
    val appearanceLanguageSection: String
    val appearanceSelectedThemeContentDesc: String
    fun appearanceAccentSelectedContentDesc(accentName: String): String
    fun themeModeLabel(mode: ThemeMode): String
    fun themeStyleName(style: ThemeStyle): String
    fun themeStyleSubtitle(style: ThemeStyle): String
    fun normalAccentName(accent: NormalAccentColor): String
    fun fontSizeLabel(preset: FontSizePreset): String
    val studyPreferencesSection: String
    val studyDefaultSessionView: String
    val studyProbeLimitFieldLabel: String
    val studyProbeLimitSupporting: String
    val studyViewTeacherInstructions: String
    val studyTeacherInstructionsTitle: String
    val studyUsageSection: String
    val studyUsageEmpty: String
    fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String
    fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String
    val studyGitHubSyncSection: String
    val studyGitHubSyncDescription: String
    fun studyGitHubEnterCode(code: String): String
    val studyGitHubOpen: String
    val studyGitHubConnect: String
    val studyGitHubRepoLabel: String
    val studyGitHubSaveRepo: String
    val studyGitHubSyncToggle: String
    val studyGitHubSyncNow: String
    fun studyGitHubLastSynced(timestamp: String): String
    val studyGitHubDisconnect: String

    // Session & Lesson
    val sessionNotFound: String
    fun sessionModeLabel(mode: SessionDisplayMode): String
    fun sessionModeViewLabel(mode: SessionDisplayMode): String
    val sessionSwitchViewModeDesc: String
    val sessionBackToRoadmap: String
    val sessionRoadmap: String
    val sessionTrail: String
    fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String): String
    fun sessionCompletedSteps(done: Int, total: Int): String
    fun sessionStepOfTotal(step: Int, total: Int): String
    val sessionComposerPlaceholder: String
    val sessionYourAnswerLabel: String
    val sessionAddNoteOptional: String
    val sessionThinkOutLoudOptional: String
    val sessionHowSureAreYou: String
    val sessionSubmitAnswer: String
    val dontKnowOption: String
    val sessionSelectOptionToContinue: String
    val sessionThinking: String
    fun sessionAddedToGraph(statement: String): String
    val sessionCorrectUpper: String
    val sessionNotQuiteUpper: String
    val sessionWhyUpper: String
    val sessionExplanationUpper: String
    val sessionYourReasoning: String
    val sessionExpandDetails: String
    val sessionCollapseDetails: String
    val sessionCorrectOptionDesc: String
    val sessionSelectedOptionDesc: String
    fun purposeLabel(purpose: QuestionPurpose): String
    fun confidenceLabel(confidence: Confidence): String
    val feedbackCorrect: String
    fun feedbackDontKnow(rightAnswer: String): String
    fun feedbackNotQuite(rightAnswer: String): String
    fun summaryPracticeComplete(passed: Int, total: Int): String
    fun summaryPracticeDetail(answeredLabel: String): String
    fun summarySessionComplete(totalSteps: Int): String
    fun summaryAnsweredCount(count: Int): String
    fun summaryIdeasAdded(count: Int): String
    fun summaryGuessesWorthPractice(count: Int): String
    fun summaryTokenUsage(usageText: String): String
    fun formatRequestCount(requests: Int): String
    fun formatTokensIn(formatted: String): String
    fun formatTokensOut(formatted: String): String
    fun formatTokensCached(percent: Int): String
    val lessonAskSideQuestionDesc: String
    val lessonExpandHeaderLabel: String
    fun lessonAnsweredCount(count: Int): String
    val lessonPreparing: String
    val lessonContext: String
    val lessonExpanded: String
    val lessonCollapsed: String
    val lessonPreviousCard: String
    val lessonNextCard: String
    val tangentTitle: String
    val tangentSubtitle: String
    val tangentCloseDesc: String
    fun tangentEmptyPrompt(stepTitle: String): String
    val tangentPlaceholder: String
    val tangentSendDesc: String
    fun debriefAttempt(attempt: Int): String
    val debriefRetryStep: String
    val debriefContinueAnyway: String
    val debriefRetrySummary: String
    val debriefGeneratingSummary: String
    val debriefHeld: String
    val debriefToWatch: String
    fun debriefIdeasAddedToGraph(count: Int): String
    fun debriefIdeasAddedToGraphDesc(count: Int): String
    fun knowledgeLabel(knowledge: Knowledge): String

    // Roadmap
    val roadmapChat: String
    fun roadmapDoneOfTotal(done: Int, total: Int): String
    val roadmapPracticeShakyIdeas: String
    val roadmapResume: String
    val roadmapFinishEarlierFirst: String
    val roadmapFindStartingPoint: String
    val roadmapGoalTitle: String
    val roadmapZoomOutDesc: String
    val roadmapZoomInDesc: String
    val roadmapFit: String
    val roadmapOneToOne: String
    val roadmapResetZoomDesc: String
    val roadmapFitToScreenDesc: String
    fun roadmapMasteryPercent(percent: Int): String
    fun roadmapInProgressAttempt(attempt: Int): String
    fun roadmapYouPrefix(text: String): String
    fun roadmapQuestionPrefix(text: String): String
    fun roadmapAnswerPrefix(text: String): String
    val roadmapReview: String
    val roadmapHideReview: String

    // Knowledge Graph
    val graphTitle: String
    val graphResetViewDesc: String
    val graphEmptyTitle: String
    val graphEmptyBody: String
    val graphTabMap: String
    val graphTabList: String
    val graphLegendDesc: String
    val graphLegendHeld: String
    val graphLegendShaky: String
    val graphLegendDone: String
    val graphLegendActive: String
    fun graphStats(nodes: Int, links: Int): String
    val graphResetZoomCenterDesc: String
    fun graphInspectorEmpty(shownCount: Int): String
    val graphShakyNeedsPractice: String
    val graphHeldProposition: String
    val graphLinkedPremises: String
    fun graphPriorsCount(count: Int): String
    val graphInspectPremiseLabel: String
    fun graphLeadsToConclusions(count: Int): String
    val graphInspectConclusionLabel: String
    val graphReasoningChain: String
    val graphInspectIdeaLabel: String
    val graphWhyWeThinkYouHoldThis: String
    val graphOpenRelatedSession: String
    val graphFoundationsOnly: String
    val graphAllSessions: String
    val graphFoundation: String
    fun graphFollowsFromIdeas(count: Int): String

    // Trail
    val trailTitle: String
    val trailEmpty: String
    val trailTeachersNote: String
    val trailPlanSet: String
    val trailStepDone: String
    fun trailStepStatus(status: StepStatus): String
    val trailWaitingForAnswer: String
    fun trailYouAnswer(answer: String, confidenceLabel: String): String
    fun trailPurposeLabel(purpose: QuestionPurpose): String

    // Accessibility
    fun a11yRoadmapStart(title: String): String
    val a11yRoadmapGoal: String
    fun a11yRoadmapGoalWithTitle(title: String): String
    fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String): String
    fun a11yRoadmapStep(title: String): String
    fun roadmapNodeStateLabel(state: RoadmapNodeState): String
    fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int): String
    fun a11yRoadmapProgress(done: Int, total: Int): String
    fun a11yStreakCorrect(correct: Int, graded: Int): String
    fun a11yStreakAnswered(answered: Int): String
    fun a11yStreakZeroOfTotal(total: Int): String
    val a11yStreakNoChecks: String
    fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String): String
    fun a11yMasteryPercent(percent: Int): String
    fun a11yMasteryKnowledge(knowledgeLabel: String): String
    val a11yMasteryStepComplete: String
    val a11yMasteryUnavailable: String
    val a11yFocusNoCards: String
    fun a11yFocusCardOfTotal(position: Int, total: Int): String
    fun a11yGraphStats(nodes: Int, links: Int): String
    fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> StringsEn
    AppLanguage.PERSIAN -> StringsFa
    AppLanguage.ARABIC -> StringsAr
    AppLanguage.SPANISH -> StringsEs
    AppLanguage.FRENCH -> StringsFr
    AppLanguage.GERMAN -> StringsDe
    AppLanguage.RUSSIAN -> StringsRu
    AppLanguage.CHINESE -> StringsZh
    AppLanguage.JAPANESE -> StringsJa
    AppLanguage.KOREAN -> StringsKo
}

val LocalStrings: ProvidableCompositionLocal<AppStrings> = staticCompositionLocalOf { StringsEn }

internal fun displayAnswerOption(value: String, strings: AppStrings): String =
    if (value.trim() == TeacherTools.DONT_KNOW) strings.dontKnowOption else value
