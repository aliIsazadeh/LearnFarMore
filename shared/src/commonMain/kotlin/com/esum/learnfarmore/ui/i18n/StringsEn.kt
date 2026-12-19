package com.esum.learnfarmore.ui.i18n

import com.esum.learnfarmore.agent.QuestionPurpose
import com.esum.learnfarmore.agent.RoadmapNodeState
import com.esum.learnfarmore.data.FontSizePreset
import com.esum.learnfarmore.data.NormalAccentColor
import com.esum.learnfarmore.data.ProviderKind
import com.esum.learnfarmore.data.SessionDisplayMode
import com.esum.learnfarmore.data.ThemeMode
import com.esum.learnfarmore.data.ThemeStyle
import com.esum.learnfarmore.domain.Confidence
import com.esum.learnfarmore.domain.Knowledge
import com.esum.learnfarmore.domain.StepStatus

object StringsEn : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "Back"
    override val cancel = "Cancel"
    override val close = "Close"
    override val delete = "Delete"
    override val remove = "Remove"
    override val retry = "Retry"
    override val continueLabel = "Continue"
    override val done = "Done"
    override val settings = "Settings"
    override val openSettings = "Open settings"
    override val send = "Send"
    override val copy = "Copy"
    override val copied = "Copied"
    override val codeFallbackLabel = "code"
    override val show = "Show"
    override val hide = "Hide"

    override val onboardingSkip = "Skip"
    override val onboardingNext = "Next"
    override val onboardingBack = "Back"
    override val onboardingAddApiKey = "Add API key"
    override val onboardingPage1Title = "Learn by being questioned"
    override val onboardingPage1Body =
        "Name what you want to understand. The teacher first probes what you already know, then teaches through questions. Rate each answer's confidence so shaky ideas get practiced."
    override val onboardingPage2Title = "Bring your own API key"
    override val onboardingPage2Body =
        "Add a key from your model provider in Settings. It's stored encrypted on this device and sent only to that provider."
    override val onboardingPage3Title = "Your data stays on this device"
    override val onboardingPage3Body =
        "Sessions and your knowledge graph are saved locally. They leave the device only if you turn on GitHub sync, and model calls go only to your provider."

    override val homePractice = "Practice"
    override val homeGraph = "Graph"
    override val homeNewSession = "New session"
    override val homeSearchSessions = "Search sessions"
    override fun homeNoMatchingSessions(query: String) = "No sessions match \"$query\"."
    override val homeDeleteSessionTitle = "Delete session?"
    override val homeDeleteSessionBody =
        "The conversation is removed. Ideas it added stay in your knowledge graph."
    override val homeDeleteSessionContentDesc = "Delete session"
    override val homeSetupTitle = "Connect a model"
    override val homeSetupBadge = "Setup needed"
    override val homeSetupBody =
        "LearnFarMore uses your own API key. It's stored encrypted on this device and sent only to your provider."
    override val homeEmptyTitle = "What do you want to understand?"
    override val homeEmptyBody =
        "Start a session with a goal. The teacher first finds where your understanding ends, plans the shortest " +
            "route, then teaches one reasoning step at a time and checks each one. What you learn is kept in your knowledge graph."
    override val homeEmptyStartButton = "Start your first session"
    override val homeSessionsHeader = "Your Study Sessions"
    override val homeDueForReviewTitle = "Due for review"
    override val homeReviewNow = "Review now"
    override fun dueReviewLabel(dueCount: Int) =
        if (dueCount == 1) "1 idea due for review" else "$dueCount ideas due for review"

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "$sessions ${if (sessions == 1) "session" else "sessions"}",
        "$ideas ${if (ideas == 1) "idea" else "ideas"} held",
        "$checksAnswered ${if (checksAnswered == 1) "check" else "checks"} answered",
    ).joinToString(" · ")

    override val lastActivityJustNow = "Just now"
    override fun lastActivityMinutesAgo(minutes: Long) = "$minutes min ago"
    override fun lastActivityHoursAgo(hours: Long) = "$hours h ago"
    override fun lastActivityDaysAgo(days: Long) = "$days d ago"
    override val homeNewSessionSheetTitle = "New study session"
    override val homeNewSessionGoalLabel = "What do you want to understand?"
    override val homeNewSessionGoalPlaceholder = "e.g. Why does ice float?"
    override val homeExampleGoals = listOf(
        "Why does ice float?",
        "How do AVL rotations work?",
    )
    override val homeStartSession = "Start Session"
    override val sessionStatusCompleted = "Completed"
    override val sessionStatusInProgress = "In Progress"
    override val sessionStatusNotStarted = "Not Started"
    override val sessionStatusFormingInquiry = "Forming Inquiry"
    override val progressPracticeSession = "Practice session"
    override fun progressAllStepsDone(total: Int) = "$total of $total steps done"
    override fun progressStepOfTotal(step: Int, total: Int) = "Step $step of $total"
    override val progressNotStarted = "Not started"
    override val progressFindingStartingPoint = "Finding your starting point"
    override fun percentFormatted(percent: Int) = "$percent%"

    override val settingsTitle = "Settings"
    override val settingsProvidersTitle = "AI Providers & Keys"
    override val settingsAppearanceTitle = "Appearance & Language"
    override val settingsStudyAndSyncTitle = "Study & Sync"
    override val settingsHubStudyAndSyncTitle = "Study, Teacher & Sync"
    override val settingsSavedMessage = "Settings saved"
    override val settingsTokenAdded = "Token added"
    override val settingsProviderAdded = "Provider added"
    override val settingsProviderUpdated = "Provider updated"
    override val settingsAddAction = "+ Add"
    override val settingsSavedKeyFallback = "Saved key"
    override val settingsNoProviderConfigured = "No provider configured · Tap to add"
    override fun settingsSavedCountBadge(count: Int) = "$count saved"
    override fun settingsProbeLimitLabel(limit: String) = "Probe limit: $limit"
    override val settingsDefaultProbing = "Default probing"
    override val settingsGitHubSyncOff = "GitHub sync off"
    override fun settingsGitHubSyncingRepo(repo: String) = "Syncing $repo"
    override val settingsGitHubConnected = "GitHub connected"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount tokens"
    override val settingsNoUsageYet = "No usage yet"
    override val settingsCloudAboutTitle = "LearnFarMore Cloud & About"
    override val settingsCloudAboutBody =
        "Want LearnFarMore without managing API keys or GitHub sync? Join the Cloud waitlist or share feedback."
    override val settingsJoinCloudWaitlist = "Join Cloud waitlist & feedback"
    override val settingsSourceCode = "Source code (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "API keys, model choices, and study preferences stay encrypted locally on this device."

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "OpenAI-compatible"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Leave empty for api.anthropic.com."
        ProviderKind.OPENAI_COMPATIBLE ->
            "Leave empty for api.openai.com, or enter any compatible HTTPS base URL such as https://openrouter.ai/api/v1."
        ProviderKind.GROK -> "Leave empty for api.x.ai."
    }

    override val providersHint =
        "Tap any saved profile to switch providers immediately. Each profile keeps its own API key, model, fast model, and endpoint."
    override val providersEmptyTitle = "No providers saved yet"
    override val providersEmptyBody =
        "Add an Anthropic, OpenAI-compatible, or Grok profile to start learning."
    override val providersActiveProfile = "ACTIVE PROFILE"
    override val providersSavedProfiles = "SAVED PROFILES"
    override val providersAddButton = "Add Provider"
    override val providersRemoveTitle = "Remove provider profile?"
    override fun providersRemoveBody(titleWithHint: String) =
        "Remove $titleWithHint? Your other saved profiles will stay untouched."
    override fun providersFastModelPrefix(fastModel: String) = "Fast: $fastModel"
    override val providersEditContentDesc = "Edit provider"
    override val providersRemoveContentDesc = "Remove provider"
    override val providerEditorEditTitle = "Edit Provider"
    override val providerEditorAddTitle = "Add Provider"
    override val providerEditorProfileNameLabel = "Profile name (optional)"
    override val providerEditorProfileNamePlaceholder = "e.g. Work Anthropic, Local Ollama"
    override val providerEditorApiKeyLabel = "API key"
    override val providerEditorApiKeyKeepPlaceholder = "Leave blank to keep existing key"
    override val providerEditorApiKeyOptionalPlaceholder = "Optional for local OpenAI-compatible server"
    override val providerEditorApiKeyPastePlaceholder = "Paste your API key"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "Current key: $hint · Stored encrypted on this device."
    override val providerEditorEncryptedHint = "Stored encrypted locally on this device."
    override val providerEditorModelLabel = "Model"
    override val providerEditorFastModelLabel = "Fast model (optional)"
    override val providerEditorFastModelSupporting =
        "Used for debriefs, knowledge extraction, and compaction. Leave blank to use the main model."
    override val providerEditorEndpointLabel = "Endpoint (optional)"
    override val providerEditorSaveChanges = "Save Changes"
    override val providerEditorSaveProvider = "Save Provider"
    override val appearanceThemeStyleSection = "Theme style"
    override val appearanceNormalThemeColors = "Normal theme colors"
    override val appearanceDisplaySection = "Display & typography"
    override val appearanceModeLabel = "Appearance mode"
    override val appearanceFontSizeLabel = "Font size"
    override val appearanceLanguageSection = "Language"
    override val appearanceSelectedThemeContentDesc = "Selected theme"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "$accentName selected"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "System"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Normal"
        ThemeStyle.DIGITAL_ART -> "Digital Art"
        ThemeStyle.SCI_FI -> "Sci-Fi"
        ThemeStyle.HIGH_CONTRAST -> "High Contrast"
        ThemeStyle.FOCUS -> "Focus"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Earth Study · Warm paper"
        ThemeStyle.DIGITAL_ART -> "Chroma Studio · Vibrant"
        ThemeStyle.SCI_FI -> "Orbital HUD · Neon"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · Bold"
        ThemeStyle.FOCUS -> "Deep Focus · Calm slate"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "Pecan"
        NormalAccentColor.SAGE_MOSS -> "Sage"
        NormalAccentColor.OCEAN_SLATE -> "Ocean"
        NormalAccentColor.TERRACOTTA_CLAY -> "Terracotta"
        NormalAccentColor.AMBER_OCHRE -> "Ochre"
        NormalAccentColor.DEEP_PLUM -> "Plum"
        NormalAccentColor.COBALT_INK -> "Cobalt"
        NormalAccentColor.CHARCOAL_STONE -> "Charcoal"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "Small"
        FontSizePreset.DEFAULT -> "Default"
        FontSizePreset.LARGE -> "Large"
    }

    override val studyPreferencesSection = "Study preferences"
    override val studyDefaultSessionView = "Default session view"
    override val studyProbeLimitFieldLabel = "Probe question limit (testing)"
    override val studyProbeLimitSupporting = "Blank lets the teacher decide when probing is done."
    override val studyViewTeacherInstructions = "View the teacher's instructions"
    override val studyTeacherInstructionsTitle = "Teacher instructions"
    override val studyUsageSection = "Usage across sessions"
    override val studyUsageEmpty =
        "No requests recorded yet. Token usage and cache savings appear here after your next tutor turn."

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String {
        val sessionsLabel = "$sessionCount ${if (sessionCount == 1) "session" else "sessions"}"
        return "$totalTokensFormatted total · $requestsFormatted across $sessionsLabel"
    }

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String {
        val sessionsLabel = "$sessionCount ${if (sessionCount == 1) "session" else "sessions"}"
        return "$requestsFormatted across $sessionsLabel · token counts not reported by provider"
    }

    override val studyGitHubSyncSection = "GitHub sync"
    override val studyGitHubSyncDescription =
        "Uploads your chats and learning graph to a GitHub repository you choose. Use a private repository."
    override fun studyGitHubEnterCode(code: String) = "Enter code $code on GitHub."
    override val studyGitHubOpen = "Open GitHub"
    override val studyGitHubConnect = "Connect GitHub"
    override val studyGitHubRepoLabel = "Repository (owner/name)"
    override val studyGitHubSaveRepo = "Save repository"
    override val studyGitHubSyncToggle = "Sync learning data"
    override val studyGitHubSyncNow = "Sync now"
    override fun studyGitHubLastSynced(timestamp: String) = "Last synced $timestamp"
    override val studyGitHubDisconnect = "Disconnect GitHub"

    override val sessionNotFound = "This session no longer exists."
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Focus"
        SessionDisplayMode.CARDS -> "Cards"
        SessionDisplayMode.CHAT -> "Chat"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Focus view"
        SessionDisplayMode.CARDS -> "Cards view"
        SessionDisplayMode.CHAT -> "Chat view"
    }

    override val sessionSwitchViewModeDesc = "Switch view mode"
    override val sessionBackToRoadmap = "Back to roadmap"
    override val sessionRoadmap = "Roadmap"
    override val sessionTrail = "Trail"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "Step $step of $total: $title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "Completed $done of $total steps"
    override fun sessionStepOfTotal(step: Int, total: Int) = "Step $step of $total"
    override val sessionComposerPlaceholder = "Reply or ask about anything unclear"
    override val sessionYourAnswerLabel = "Your answer"
    override val sessionAddNoteOptional = "Add a note (optional)"
    override val sessionThinkOutLoudOptional = "Think out loud (optional)"
    override val sessionHowSureAreYou = "How sure are you?"
    override val sessionSubmitAnswer = "Submit Answer"
    override val dontKnowOption = "I don't know"
    override val sessionSelectOptionToContinue = "Select an option to continue"
    override val sessionThinking = "Thinking…"
    override fun sessionAddedToGraph(statement: String) = "Added to graph: $statement"
    override val sessionCorrectUpper = "CORRECT"
    override val sessionNotQuiteUpper = "NOT QUITE"
    override val sessionWhyUpper = "WHY"
    override val sessionExplanationUpper = "EXPLANATION"
    override val sessionYourReasoning = "Your reasoning"
    override val sessionExpandDetails = "Expand details"
    override val sessionCollapseDetails = "Collapse details"
    override val sessionCorrectOptionDesc = "Correct option"
    override val sessionSelectedOptionDesc = "Selected option"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "Where are you now?"
        QuestionPurpose.PREDICT -> "Predict"
        QuestionPurpose.CHECK -> "Check"
        QuestionPurpose.PRACTICE -> "Practice"
        QuestionPurpose.PREFERENCE -> "Preference"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "Guess"
        Confidence.UNSURE -> "Unsure"
        Confidence.CONFIDENT -> "Confident"
    }

    override val feedbackCorrect = "Correct"
    override fun feedbackDontKnow(rightAnswer: String) = "No problem. The answer is: $rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "Not quite. The correct answer is: $rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) = "Practice complete: $passed of $total passed"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel. Failed ideas stay marked as shaky on the graph."
    override fun summarySessionComplete(totalSteps: Int) =
        "Session complete: $totalSteps of $totalSteps steps done"
    override fun summaryAnsweredCount(count: Int) =
        "$count ${if (count == 1) "question" else "questions"} answered"
    override fun summaryIdeasAdded(count: Int) =
        "$count ${if (count == 1) "idea" else "ideas"} added to the graph"
    override fun summaryGuessesWorthPractice(count: Int) =
        "$count ${if (count == 1) "guess" else "guesses"}, worth a practice round"
    override fun summaryTokenUsage(usageText: String) = "Token usage: $usageText"
    override fun formatRequestCount(requests: Int) =
        "$requests ${if (requests == 1) "request" else "requests"}"
    override fun formatTokensIn(formatted: String) = "$formatted in"
    override fun formatTokensOut(formatted: String) = "$formatted out"
    override fun formatTokensCached(percent: Int) = "$percent% cached"

    override val lessonAskSideQuestionDesc = "Ask a side question"
    override val lessonExpandHeaderLabel = "Expand lesson header"
    override fun lessonAnsweredCount(count: Int) = "$count answered"
    override val lessonPreparing = "Preparing your lesson…"
    override val lessonContext = "Context"
    override val lessonExpanded = "Expanded"
    override val lessonCollapsed = "Collapsed"
    override val lessonPreviousCard = "Previous card"
    override val lessonNextCard = "Next card"
    override val tangentTitle = "Side question"
    override val tangentSubtitle = "Doesn't affect your lesson progress"
    override val tangentCloseDesc = "Close side question"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "Ask a quick clarifying question about \"$stepTitle\"."
    override val tangentPlaceholder = "Ask a quick side question…"
    override val tangentSendDesc = "Send side question"
    override fun debriefAttempt(attempt: Int) = "Attempt $attempt"
    override val debriefRetryStep = "Retry step"
    override val debriefContinueAnyway = "Continue anyway"
    override val debriefRetrySummary = "Retry summary"
    override val debriefGeneratingSummary = "Generating step summary"
    override val debriefHeld = "Held"
    override val debriefToWatch = "To watch"
    override fun debriefIdeasAddedToGraph(count: Int) =
        "$count ${if (count == 1) "idea" else "ideas"} added to Knowledge Graph →"
    override fun debriefIdeasAddedToGraphDesc(count: Int) =
        "$count ${if (count == 1) "idea" else "ideas"} added to Knowledge Graph"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "Solid"
        Knowledge.PARTIAL -> "Partial"
        Knowledge.SHAKY -> "Shaky"
    }

    override val roadmapChat = "Chat"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done of $total"
    override val roadmapPracticeShakyIdeas = "Practice shaky ideas"
    override val roadmapResume = "Resume"
    override val roadmapFinishEarlierFirst = "Finish earlier steps first"
    override val roadmapFindStartingPoint = "Find your starting point"
    override val roadmapGoalTitle = "Goal"
    override val roadmapZoomOutDesc = "Zoom out"
    override val roadmapZoomInDesc = "Zoom in"
    override val roadmapFit = "Fit"
    override val roadmapOneToOne = "1:1"
    override val roadmapResetZoomDesc = "Reset zoom to 100 percent"
    override val roadmapFitToScreenDesc = "Fit roadmap to screen"
    override fun roadmapMasteryPercent(percent: Int) = "$percent% mastery"
    override fun roadmapInProgressAttempt(attempt: Int) = "In progress · Attempt $attempt"
    override fun roadmapYouPrefix(text: String) = "You: $text"
    override fun roadmapQuestionPrefix(text: String) = "Q: $text"
    override fun roadmapAnswerPrefix(text: String) = "A: $text"
    override val roadmapReview = "Review"
    override val roadmapHideReview = "Hide review"

    override val graphTitle = "Knowledge Graph"
    override val graphResetViewDesc = "Reset view"
    override val graphEmptyTitle = "No ideas yet"
    override val graphEmptyBody =
        "Ideas you come to hold in your sessions appear here, linked to the ideas they follow from."
    override val graphTabMap = "Map"
    override val graphTabList = "List"
    override val graphLegendDesc = "Legend: Held ideas, Shaky ideas, Done steps, Active steps"
    override val graphLegendHeld = "Held"
    override val graphLegendShaky = "Shaky"
    override val graphLegendDone = "Done"
    override val graphLegendActive = "Active"
    override fun graphStats(nodes: Int, links: Int) = "$nodes nodes • $links links"
    override val graphResetZoomCenterDesc = "Reset zoom and center graph"
    override fun graphInspectorEmpty(shownCount: Int) =
        "$shownCount ideas · Tap any node to inspect its premises and evidence, or pinch to zoom."
    override val graphShakyNeedsPractice = "SHAKY · NEEDS PRACTICE"
    override val graphHeldProposition = "HELD PROPOSITION"
    override val graphLinkedPremises = "Linked Premises & Foundations"
    override fun graphPriorsCount(count: Int) = "$count ${if (count == 1) "prior" else "priors"}"
    override val graphInspectPremiseLabel = "Inspect premise"
    override fun graphLeadsToConclusions(count: Int) =
        "Leads to $count derived ${if (count == 1) "conclusion" else "conclusions"}"
    override val graphInspectConclusionLabel = "Inspect conclusion"
    override val graphReasoningChain = "Reasoning chain"
    override val graphInspectIdeaLabel = "Inspect idea"
    override val graphWhyWeThinkYouHoldThis = "Why we think you hold this"
    override val graphOpenRelatedSession = "Open related session"
    override val graphFoundationsOnly = "Foundations only"
    override val graphAllSessions = "All sessions"
    override val graphFoundation = "Foundation"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "Foundation"
        1 -> "Follows from 1 idea"
        else -> "Follows from $count ideas"
    }

    override val trailTitle = "What the teacher thinks"
    override val trailEmpty =
        "Notes on what the teacher believes about you, plan changes, and your answers appear here as the session goes on."
    override val trailTeachersNote = "Teacher's note"
    override val trailPlanSet = "Plan set"
    override val trailStepDone = "Step done"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "Step done"
        StepStatus.ACTIVE -> "Step active"
        StepStatus.PENDING -> "Step pending"
    }
    override val trailWaitingForAnswer = "Waiting for your answer"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "You: $answer ($confidenceLabel)"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "Starting point"
        QuestionPurpose.PREDICT -> "Prediction"
        QuestionPurpose.CHECK -> "Check"
        QuestionPurpose.PRACTICE -> "Practice"
        QuestionPurpose.PREFERENCE -> "Preference"
    }

    override fun a11yRoadmapStart(title: String) = "Start: $title"
    override val a11yRoadmapGoal = "Goal"
    override fun a11yRoadmapGoalWithTitle(title: String) = "Goal: $title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "Step $step of $total: $title"
    override fun a11yRoadmapStep(title: String) = "Step: $title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "Completed"
        RoadmapNodeState.CURRENT -> "Current"
        RoadmapNodeState.OPEN -> "Open"
        RoadmapNodeState.LOCKED -> "Locked"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel, $percent% mastery"

    override fun a11yRoadmapProgress(done: Int, total: Int): String {
        val unit = if (total == 1) "step" else "steps"
        return "$done of $total $unit completed"
    }

    override fun a11yStreakCorrect(correct: Int, graded: Int): String {
        val unit = if (graded == 1) "check" else "checks"
        return "$correct of $graded $unit correct"
    }

    override fun a11yStreakAnswered(answered: Int): String {
        val unit = if (answered == 1) "question" else "questions"
        return "$answered $unit answered"
    }

    override fun a11yStreakZeroOfTotal(total: Int): String {
        val unit = if (total == 1) "check" else "checks"
        return "0 of $total $unit answered"
    }

    override val a11yStreakNoChecks = "No checks yet"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "Mastery: $percent%, $knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "Mastery: $percent%"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "Mastery: $knowledgeLabel"
    override val a11yMasteryStepComplete = "Step complete"
    override val a11yMasteryUnavailable = "Mastery unavailable"
    override val a11yFocusNoCards = "No cards"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "Card $position of $total"

    override fun a11yGraphStats(nodes: Int, links: Int): String {
        val nodeUnit = if (nodes == 1) "node" else "nodes"
        val linkUnit = if (links == 1) "link" else "links"
        return "$nodes $nodeUnit, $links $linkUnit"
    }

    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val propUnit = if (propositionCount == 1) "idea" else "ideas"
        val planPart = if (planStepCount > 0) {
            val planUnit = if (planStepCount == 1) "plan step" else "plan steps"
            " and $planStepCount $planUnit"
        } else {
            ""
        }
        return "Knowledge graph map with $propositionCount $propUnit$planPart. Switch to List view to browse all ideas."
    }
}
