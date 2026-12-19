package com.esum.learnfarmore.ui.i18n

import com.esum.learnfarmore.agent.QuestionPurpose
import com.esum.learnfarmore.agent.RoadmapNodeState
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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class AppStringsTest {

    @Test
    fun stringsForReturnsExpectedImplementationForAllLanguages() {
        assertSame(StringsEn, stringsFor(AppLanguage.ENGLISH))
        assertSame(StringsFa, stringsFor(AppLanguage.PERSIAN))
        assertSame(StringsAr, stringsFor(AppLanguage.ARABIC))
        assertSame(StringsEs, stringsFor(AppLanguage.SPANISH))
        assertSame(StringsFr, stringsFor(AppLanguage.FRENCH))
        assertSame(StringsDe, stringsFor(AppLanguage.GERMAN))
        assertSame(StringsRu, stringsFor(AppLanguage.RUSSIAN))
        assertSame(StringsZh, stringsFor(AppLanguage.CHINESE))
        assertSame(StringsJa, stringsFor(AppLanguage.JAPANESE))
        assertSame(StringsKo, stringsFor(AppLanguage.KOREAN))
        assertEquals(10, AppLanguage.entries.size)
    }

    @Test
    fun allLanguagesHaveNonBlankStringsAndFormatters() {
        for (lang in AppLanguage.entries) {
            val s = stringsFor(lang)
            val samples = collectAllStringSamples(s)
            for ((name, value) in samples) {
                assertTrue(value.isNotBlank(), "Blank string for $lang.$name")
            }
            assertTrue(s.homeExampleGoals.isNotEmpty(), "Empty homeExampleGoals for $lang")
            s.homeExampleGoals.forEachIndexed { idx, goal ->
                assertTrue(goal.isNotBlank(), "Blank homeExampleGoals[$idx] for $lang")
            }
        }
    }

    @Test
    fun nonEnglishImplementationsAreDistinctFromEnglish() {
        for (lang in AppLanguage.entries) {
            if (lang == AppLanguage.ENGLISH) continue
            val s = stringsFor(lang)
            assertNotEquals(StringsEn.back, s.back, "$lang.back should be translated")
            assertNotEquals(StringsEn.settings, s.settings, "$lang.settings should be translated")
            assertNotEquals(StringsEn.homeNewSession, s.homeNewSession, "$lang.homeNewSession should be translated")
            assertNotEquals(
                StringsEn.onboardingPage1Title,
                s.onboardingPage1Title,
                "$lang.onboardingPage1Title should be translated",
            )
            assertNotEquals(StringsEn.graphTitle, s.graphTitle, "$lang.graphTitle should be translated")
            assertNotEquals(StringsEn.trailTitle, s.trailTitle, "$lang.trailTitle should be translated")
            assertNotEquals(
                StringsEn.homeEmptyStartButton,
                s.homeEmptyStartButton,
                "$lang.homeEmptyStartButton should be translated",
            )
        }
    }

    private fun collectAllStringSamples(s: AppStrings): List<Pair<String, String>> = buildList {
        // Common
        add("appName" to s.appName)
        add("back" to s.back)
        add("cancel" to s.cancel)
        add("close" to s.close)
        add("delete" to s.delete)
        add("remove" to s.remove)
        add("retry" to s.retry)
        add("continueLabel" to s.continueLabel)
        add("done" to s.done)
        add("settings" to s.settings)
        add("openSettings" to s.openSettings)
        add("send" to s.send)
        add("copy" to s.copy)
        add("copied" to s.copied)
        add("codeFallbackLabel" to s.codeFallbackLabel)
        add("show" to s.show)
        add("hide" to s.hide)

        // Onboarding
        add("onboardingSkip" to s.onboardingSkip)
        add("onboardingNext" to s.onboardingNext)
        add("onboardingBack" to s.onboardingBack)
        add("onboardingAddApiKey" to s.onboardingAddApiKey)
        add("onboardingPage1Title" to s.onboardingPage1Title)
        add("onboardingPage1Body" to s.onboardingPage1Body)
        add("onboardingPage2Title" to s.onboardingPage2Title)
        add("onboardingPage2Body" to s.onboardingPage2Body)
        add("onboardingPage3Title" to s.onboardingPage3Title)
        add("onboardingPage3Body" to s.onboardingPage3Body)

        // Home
        add("homePractice" to s.homePractice)
        add("homeGraph" to s.homeGraph)
        add("homeNewSession" to s.homeNewSession)
        add("homeSearchSessions" to s.homeSearchSessions)
        add("homeNoMatchingSessions" to s.homeNoMatchingSessions("ice"))
        add("homeDeleteSessionTitle" to s.homeDeleteSessionTitle)
        add("homeDeleteSessionBody" to s.homeDeleteSessionBody)
        add("homeDeleteSessionContentDesc" to s.homeDeleteSessionContentDesc)
        add("homeSetupTitle" to s.homeSetupTitle)
        add("homeSetupBadge" to s.homeSetupBadge)
        add("homeSetupBody" to s.homeSetupBody)
        add("homeEmptyTitle" to s.homeEmptyTitle)
        add("homeEmptyBody" to s.homeEmptyBody)
        add("homeEmptyStartButton" to s.homeEmptyStartButton)
        add("homeSessionsHeader" to s.homeSessionsHeader)
        add("homeDueForReviewTitle" to s.homeDueForReviewTitle)
        add("homeReviewNow" to s.homeReviewNow)
        add("dueReviewLabel(1)" to s.dueReviewLabel(1))
        add("dueReviewLabel(3)" to s.dueReviewLabel(3))
        add("homeProgressLine" to s.homeProgressLine(2, 5, 8))
        add("lastActivityJustNow" to s.lastActivityJustNow)
        add("lastActivityMinutesAgo" to s.lastActivityMinutesAgo(5))
        add("lastActivityHoursAgo" to s.lastActivityHoursAgo(3))
        add("lastActivityDaysAgo" to s.lastActivityDaysAgo(2))
        add("homeNewSessionSheetTitle" to s.homeNewSessionSheetTitle)
        add("homeNewSessionGoalLabel" to s.homeNewSessionGoalLabel)
        add("homeNewSessionGoalPlaceholder" to s.homeNewSessionGoalPlaceholder)
        add("homeStartSession" to s.homeStartSession)
        add("sessionStatusCompleted" to s.sessionStatusCompleted)
        add("sessionStatusInProgress" to s.sessionStatusInProgress)
        add("sessionStatusNotStarted" to s.sessionStatusNotStarted)
        add("sessionStatusFormingInquiry" to s.sessionStatusFormingInquiry)
        add("progressPracticeSession" to s.progressPracticeSession)
        add("progressAllStepsDone" to s.progressAllStepsDone(4))
        add("progressStepOfTotal" to s.progressStepOfTotal(2, 4))
        add("progressNotStarted" to s.progressNotStarted)
        add("progressFindingStartingPoint" to s.progressFindingStartingPoint)
        add("percentFormatted" to s.percentFormatted(80))

        // Settings
        add("settingsTitle" to s.settingsTitle)
        add("settingsProvidersTitle" to s.settingsProvidersTitle)
        add("settingsAppearanceTitle" to s.settingsAppearanceTitle)
        add("settingsStudyAndSyncTitle" to s.settingsStudyAndSyncTitle)
        add("settingsHubStudyAndSyncTitle" to s.settingsHubStudyAndSyncTitle)
        add("settingsSavedMessage" to s.settingsSavedMessage)
        add("settingsTokenAdded" to s.settingsTokenAdded)
        add("settingsProviderAdded" to s.settingsProviderAdded)
        add("settingsProviderUpdated" to s.settingsProviderUpdated)
        add("settingsAddAction" to s.settingsAddAction)
        add("settingsSavedKeyFallback" to s.settingsSavedKeyFallback)
        add("settingsNoProviderConfigured" to s.settingsNoProviderConfigured)
        add("settingsSavedCountBadge" to s.settingsSavedCountBadge(2))
        add("settingsProbeLimitLabel" to s.settingsProbeLimitLabel("4"))
        add("settingsDefaultProbing" to s.settingsDefaultProbing)
        add("settingsGitHubSyncOff" to s.settingsGitHubSyncOff)
        add("settingsGitHubSyncingRepo" to s.settingsGitHubSyncingRepo("user/repo"))
        add("settingsGitHubConnected" to s.settingsGitHubConnected)
        add("settingsTokensCount" to s.settingsTokensCount("12.4k"))
        add("settingsNoUsageYet" to s.settingsNoUsageYet)
        add("settingsCloudAboutTitle" to s.settingsCloudAboutTitle)
        add("settingsCloudAboutBody" to s.settingsCloudAboutBody)
        add("settingsJoinCloudWaitlist" to s.settingsJoinCloudWaitlist)
        add("settingsSourceCode" to s.settingsSourceCode)
        add("settingsPrivacyFooter" to s.settingsPrivacyFooter)
        ProviderKind.entries.forEach { p ->
            add("providerLabel($p)" to s.providerLabel(p))
            add("endpointHint($p)" to s.endpointHint(p))
        }
        add("providersHint" to s.providersHint)
        add("providersEmptyTitle" to s.providersEmptyTitle)
        add("providersEmptyBody" to s.providersEmptyBody)
        add("providersActiveProfile" to s.providersActiveProfile)
        add("providersSavedProfiles" to s.providersSavedProfiles)
        add("providersAddButton" to s.providersAddButton)
        add("providersRemoveTitle" to s.providersRemoveTitle)
        add("providersRemoveBody" to s.providersRemoveBody("Work"))
        add("providersFastModelPrefix" to s.providersFastModelPrefix("haiku"))
        add("providersEditContentDesc" to s.providersEditContentDesc)
        add("providersRemoveContentDesc" to s.providersRemoveContentDesc)
        add("providerEditorEditTitle" to s.providerEditorEditTitle)
        add("providerEditorAddTitle" to s.providerEditorAddTitle)
        add("providerEditorProfileNameLabel" to s.providerEditorProfileNameLabel)
        add("providerEditorProfileNamePlaceholder" to s.providerEditorProfileNamePlaceholder)
        add("providerEditorApiKeyLabel" to s.providerEditorApiKeyLabel)
        add("providerEditorApiKeyKeepPlaceholder" to s.providerEditorApiKeyKeepPlaceholder)
        add("providerEditorApiKeyOptionalPlaceholder" to s.providerEditorApiKeyOptionalPlaceholder)
        add("providerEditorApiKeyPastePlaceholder" to s.providerEditorApiKeyPastePlaceholder)
        add("providerEditorCurrentKeyHint" to s.providerEditorCurrentKeyHint("••••1234"))
        add("providerEditorEncryptedHint" to s.providerEditorEncryptedHint)
        add("providerEditorModelLabel" to s.providerEditorModelLabel)
        add("providerEditorFastModelLabel" to s.providerEditorFastModelLabel)
        add("providerEditorFastModelSupporting" to s.providerEditorFastModelSupporting)
        add("providerEditorEndpointLabel" to s.providerEditorEndpointLabel)
        add("providerEditorSaveChanges" to s.providerEditorSaveChanges)
        add("providerEditorSaveProvider" to s.providerEditorSaveProvider)
        add("appearanceThemeStyleSection" to s.appearanceThemeStyleSection)
        add("appearanceNormalThemeColors" to s.appearanceNormalThemeColors)
        add("appearanceDisplaySection" to s.appearanceDisplaySection)
        add("appearanceModeLabel" to s.appearanceModeLabel)
        add("appearanceFontSizeLabel" to s.appearanceFontSizeLabel)
        add("appearanceLanguageSection" to s.appearanceLanguageSection)
        add("appearanceSelectedThemeContentDesc" to s.appearanceSelectedThemeContentDesc)
        add("appearanceAccentSelectedContentDesc" to s.appearanceAccentSelectedContentDesc("Sage"))
        ThemeMode.entries.forEach { add("themeModeLabel($it)" to s.themeModeLabel(it)) }
        ThemeStyle.entries.forEach {
            add("themeStyleName($it)" to s.themeStyleName(it))
            add("themeStyleSubtitle($it)" to s.themeStyleSubtitle(it))
        }
        NormalAccentColor.entries.forEach { add("normalAccentName($it)" to s.normalAccentName(it)) }
        FontSizePreset.entries.forEach { add("fontSizeLabel($it)" to s.fontSizeLabel(it)) }
        add("studyPreferencesSection" to s.studyPreferencesSection)
        add("studyDefaultSessionView" to s.studyDefaultSessionView)
        add("studyProbeLimitFieldLabel" to s.studyProbeLimitFieldLabel)
        add("studyProbeLimitSupporting" to s.studyProbeLimitSupporting)
        add("studyViewTeacherInstructions" to s.studyViewTeacherInstructions)
        add("studyTeacherInstructionsTitle" to s.studyTeacherInstructionsTitle)
        add("studyUsageSection" to s.studyUsageSection)
        add("studyUsageEmpty" to s.studyUsageEmpty)
        add("studyUsageDetail" to s.studyUsageDetail("10k", "5 requests", 2))
        add("studyUsageNoCounts" to s.studyUsageNoCounts("5 requests", 2))
        add("studyGitHubSyncSection" to s.studyGitHubSyncSection)
        add("studyGitHubSyncDescription" to s.studyGitHubSyncDescription)
        add("studyGitHubEnterCode" to s.studyGitHubEnterCode("ABCD-1234"))
        add("studyGitHubOpen" to s.studyGitHubOpen)
        add("studyGitHubConnect" to s.studyGitHubConnect)
        add("studyGitHubRepoLabel" to s.studyGitHubRepoLabel)
        add("studyGitHubSaveRepo" to s.studyGitHubSaveRepo)
        add("studyGitHubSyncToggle" to s.studyGitHubSyncToggle)
        add("studyGitHubSyncNow" to s.studyGitHubSyncNow)
        add("studyGitHubLastSynced" to s.studyGitHubLastSynced("2026-01-01"))
        add("studyGitHubDisconnect" to s.studyGitHubDisconnect)

        // Session & Lesson
        add("sessionNotFound" to s.sessionNotFound)
        SessionDisplayMode.entries.forEach {
            add("sessionModeLabel($it)" to s.sessionModeLabel(it))
            add("sessionModeViewLabel($it)" to s.sessionModeViewLabel(it))
        }
        add("sessionSwitchViewModeDesc" to s.sessionSwitchViewModeDesc)
        add("sessionBackToRoadmap" to s.sessionBackToRoadmap)
        add("sessionRoadmap" to s.sessionRoadmap)
        add("sessionTrail" to s.sessionTrail)
        add("sessionStepOfTotalWithTitle" to s.sessionStepOfTotalWithTitle(1, 3, "Basics"))
        add("sessionCompletedSteps" to s.sessionCompletedSteps(3, 3))
        add("sessionStepOfTotal" to s.sessionStepOfTotal(1, 3))
        add("sessionComposerPlaceholder" to s.sessionComposerPlaceholder)
        add("sessionYourAnswerLabel" to s.sessionYourAnswerLabel)
        add("sessionAddNoteOptional" to s.sessionAddNoteOptional)
        add("sessionThinkOutLoudOptional" to s.sessionThinkOutLoudOptional)
        add("sessionHowSureAreYou" to s.sessionHowSureAreYou)
        add("sessionSubmitAnswer" to s.sessionSubmitAnswer)
        add("dontKnowOption" to s.dontKnowOption)
        add("sessionSelectOptionToContinue" to s.sessionSelectOptionToContinue)
        add("sessionThinking" to s.sessionThinking)
        add("sessionAddedToGraph" to s.sessionAddedToGraph("Ice is less dense"))
        add("sessionCorrectUpper" to s.sessionCorrectUpper)
        add("sessionNotQuiteUpper" to s.sessionNotQuiteUpper)
        add("sessionWhyUpper" to s.sessionWhyUpper)
        add("sessionExplanationUpper" to s.sessionExplanationUpper)
        add("sessionYourReasoning" to s.sessionYourReasoning)
        add("sessionExpandDetails" to s.sessionExpandDetails)
        add("sessionCollapseDetails" to s.sessionCollapseDetails)
        add("sessionCorrectOptionDesc" to s.sessionCorrectOptionDesc)
        add("sessionSelectedOptionDesc" to s.sessionSelectedOptionDesc)
        QuestionPurpose.entries.forEach { add("purposeLabel($it)" to s.purposeLabel(it)) }
        Confidence.entries.forEach { add("confidenceLabel($it)" to s.confidenceLabel(it)) }
        add("feedbackCorrect" to s.feedbackCorrect)
        add("feedbackDontKnow" to s.feedbackDontKnow("Hydrogen bonds"))
        add("feedbackNotQuite" to s.feedbackNotQuite("Hydrogen bonds"))
        add("summaryPracticeComplete" to s.summaryPracticeComplete(2, 3))
        add("summaryPracticeDetail" to s.summaryPracticeDetail("3 questions answered"))
        add("summarySessionComplete" to s.summarySessionComplete(4))
        add("summaryAnsweredCount(1)" to s.summaryAnsweredCount(1))
        add("summaryAnsweredCount(3)" to s.summaryAnsweredCount(3))
        add("summaryIdeasAdded(1)" to s.summaryIdeasAdded(1))
        add("summaryIdeasAdded(3)" to s.summaryIdeasAdded(3))
        add("summaryGuessesWorthPractice(1)" to s.summaryGuessesWorthPractice(1))
        add("summaryGuessesWorthPractice(2)" to s.summaryGuessesWorthPractice(2))
        add("summaryTokenUsage" to s.summaryTokenUsage("1.2k in · 300 out"))
        add("formatRequestCount(1)" to s.formatRequestCount(1))
        add("formatRequestCount(4)" to s.formatRequestCount(4))
        add("formatTokensIn" to s.formatTokensIn("1.2k"))
        add("formatTokensOut" to s.formatTokensOut("300"))
        add("formatTokensCached" to s.formatTokensCached(70))
        add("lessonAskSideQuestionDesc" to s.lessonAskSideQuestionDesc)
        add("lessonExpandHeaderLabel" to s.lessonExpandHeaderLabel)
        add("lessonAnsweredCount" to s.lessonAnsweredCount(2))
        add("lessonPreparing" to s.lessonPreparing)
        add("lessonContext" to s.lessonContext)
        add("lessonExpanded" to s.lessonExpanded)
        add("lessonCollapsed" to s.lessonCollapsed)
        add("lessonPreviousCard" to s.lessonPreviousCard)
        add("lessonNextCard" to s.lessonNextCard)
        add("tangentTitle" to s.tangentTitle)
        add("tangentSubtitle" to s.tangentSubtitle)
        add("tangentCloseDesc" to s.tangentCloseDesc)
        add("tangentEmptyPrompt" to s.tangentEmptyPrompt("Density"))
        add("tangentPlaceholder" to s.tangentPlaceholder)
        add("tangentSendDesc" to s.tangentSendDesc)
        add("debriefAttempt" to s.debriefAttempt(2))
        add("debriefRetryStep" to s.debriefRetryStep)
        add("debriefContinueAnyway" to s.debriefContinueAnyway)
        add("debriefRetrySummary" to s.debriefRetrySummary)
        add("debriefGeneratingSummary" to s.debriefGeneratingSummary)
        add("debriefHeld" to s.debriefHeld)
        add("debriefToWatch" to s.debriefToWatch)
        add("debriefIdeasAddedToGraph(1)" to s.debriefIdeasAddedToGraph(1))
        add("debriefIdeasAddedToGraph(3)" to s.debriefIdeasAddedToGraph(3))
        add("debriefIdeasAddedToGraphDesc(1)" to s.debriefIdeasAddedToGraphDesc(1))
        add("debriefIdeasAddedToGraphDesc(3)" to s.debriefIdeasAddedToGraphDesc(3))
        Knowledge.entries.forEach { add("knowledgeLabel($it)" to s.knowledgeLabel(it)) }

        // Roadmap
        add("roadmapChat" to s.roadmapChat)
        add("roadmapDoneOfTotal" to s.roadmapDoneOfTotal(2, 5))
        add("roadmapPracticeShakyIdeas" to s.roadmapPracticeShakyIdeas)
        add("roadmapResume" to s.roadmapResume)
        add("roadmapFinishEarlierFirst" to s.roadmapFinishEarlierFirst)
        add("roadmapFindStartingPoint" to s.roadmapFindStartingPoint)
        add("roadmapGoalTitle" to s.roadmapGoalTitle)
        add("roadmapZoomOutDesc" to s.roadmapZoomOutDesc)
        add("roadmapZoomInDesc" to s.roadmapZoomInDesc)
        add("roadmapFit" to s.roadmapFit)
        add("roadmapOneToOne" to s.roadmapOneToOne)
        add("roadmapResetZoomDesc" to s.roadmapResetZoomDesc)
        add("roadmapFitToScreenDesc" to s.roadmapFitToScreenDesc)
        add("roadmapMasteryPercent" to s.roadmapMasteryPercent(85))
        add("roadmapInProgressAttempt" to s.roadmapInProgressAttempt(2))
        add("roadmapYouPrefix" to s.roadmapYouPrefix("Answer"))
        add("roadmapQuestionPrefix" to s.roadmapQuestionPrefix("Why?"))
        add("roadmapAnswerPrefix" to s.roadmapAnswerPrefix("Because"))
        add("roadmapReview" to s.roadmapReview)
        add("roadmapHideReview" to s.roadmapHideReview)

        // Graph
        add("graphTitle" to s.graphTitle)
        add("graphResetViewDesc" to s.graphResetViewDesc)
        add("graphEmptyTitle" to s.graphEmptyTitle)
        add("graphEmptyBody" to s.graphEmptyBody)
        add("graphTabMap" to s.graphTabMap)
        add("graphTabList" to s.graphTabList)
        add("graphLegendDesc" to s.graphLegendDesc)
        add("graphLegendHeld" to s.graphLegendHeld)
        add("graphLegendShaky" to s.graphLegendShaky)
        add("graphLegendDone" to s.graphLegendDone)
        add("graphLegendActive" to s.graphLegendActive)
        add("graphStats" to s.graphStats(4, 3))
        add("graphResetZoomCenterDesc" to s.graphResetZoomCenterDesc)
        add("graphInspectorEmpty" to s.graphInspectorEmpty(4))
        add("graphShakyNeedsPractice" to s.graphShakyNeedsPractice)
        add("graphHeldProposition" to s.graphHeldProposition)
        add("graphLinkedPremises" to s.graphLinkedPremises)
        add("graphPriorsCount(1)" to s.graphPriorsCount(1))
        add("graphPriorsCount(2)" to s.graphPriorsCount(2))
        add("graphInspectPremiseLabel" to s.graphInspectPremiseLabel)
        add("graphLeadsToConclusions(1)" to s.graphLeadsToConclusions(1))
        add("graphLeadsToConclusions(2)" to s.graphLeadsToConclusions(2))
        add("graphInspectConclusionLabel" to s.graphInspectConclusionLabel)
        add("graphReasoningChain" to s.graphReasoningChain)
        add("graphInspectIdeaLabel" to s.graphInspectIdeaLabel)
        add("graphWhyWeThinkYouHoldThis" to s.graphWhyWeThinkYouHoldThis)
        add("graphOpenRelatedSession" to s.graphOpenRelatedSession)
        add("graphFoundationsOnly" to s.graphFoundationsOnly)
        add("graphAllSessions" to s.graphAllSessions)
        add("graphFoundation" to s.graphFoundation)
        add("graphFollowsFromIdeas(0)" to s.graphFollowsFromIdeas(0))
        add("graphFollowsFromIdeas(1)" to s.graphFollowsFromIdeas(1))
        add("graphFollowsFromIdeas(3)" to s.graphFollowsFromIdeas(3))

        // Trail
        add("trailTitle" to s.trailTitle)
        add("trailEmpty" to s.trailEmpty)
        add("trailTeachersNote" to s.trailTeachersNote)
        add("trailPlanSet" to s.trailPlanSet)
        add("trailStepDone" to s.trailStepDone)
        StepStatus.entries.forEach { add("trailStepStatus($it)" to s.trailStepStatus(it)) }
        add("trailWaitingForAnswer" to s.trailWaitingForAnswer)
        add("trailYouAnswer" to s.trailYouAnswer("42", "Confident"))
        QuestionPurpose.entries.forEach { add("trailPurposeLabel($it)" to s.trailPurposeLabel(it)) }

        // Accessibility
        add("a11yRoadmapStart" to s.a11yRoadmapStart("Start"))
        add("a11yRoadmapGoal" to s.a11yRoadmapGoal)
        add("a11yRoadmapGoalWithTitle" to s.a11yRoadmapGoalWithTitle("Goal"))
        add("a11yRoadmapStepWithNumber" to s.a11yRoadmapStepWithNumber(1, 3, "Step"))
        add("a11yRoadmapStep" to s.a11yRoadmapStep("Step"))
        RoadmapNodeState.entries.forEach { add("roadmapNodeStateLabel($it)" to s.roadmapNodeStateLabel(it)) }
        add("a11yRoadmapNodeStateWithMastery" to s.a11yRoadmapNodeStateWithMastery("Completed", 90))
        add("a11yRoadmapProgress(1, 1)" to s.a11yRoadmapProgress(1, 1))
        add("a11yRoadmapProgress(2, 4)" to s.a11yRoadmapProgress(2, 4))
        add("a11yStreakCorrect(1, 1)" to s.a11yStreakCorrect(1, 1))
        add("a11yStreakCorrect(2, 3)" to s.a11yStreakCorrect(2, 3))
        add("a11yStreakAnswered(1)" to s.a11yStreakAnswered(1))
        add("a11yStreakAnswered(3)" to s.a11yStreakAnswered(3))
        add("a11yStreakZeroOfTotal(1)" to s.a11yStreakZeroOfTotal(1))
        add("a11yStreakZeroOfTotal(3)" to s.a11yStreakZeroOfTotal(3))
        add("a11yStreakNoChecks" to s.a11yStreakNoChecks)
        add("a11yMasteryPercentAndKnowledge" to s.a11yMasteryPercentAndKnowledge(80, "Solid"))
        add("a11yMasteryPercent" to s.a11yMasteryPercent(80))
        add("a11yMasteryKnowledge" to s.a11yMasteryKnowledge("Solid"))
        add("a11yMasteryStepComplete" to s.a11yMasteryStepComplete)
        add("a11yMasteryUnavailable" to s.a11yMasteryUnavailable)
        add("a11yFocusNoCards" to s.a11yFocusNoCards)
        add("a11yFocusCardOfTotal" to s.a11yFocusCardOfTotal(1, 5))
        add("a11yGraphStats(1, 1)" to s.a11yGraphStats(1, 1))
        add("a11yGraphStats(4, 3)" to s.a11yGraphStats(4, 3))
        add("a11yGraphCanvas(1, 0)" to s.a11yGraphCanvas(1, 0))
        add("a11yGraphCanvas(3, 2)" to s.a11yGraphCanvas(3, 2))
    }
}
