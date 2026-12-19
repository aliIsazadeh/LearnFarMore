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

object StringsDe : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "Zurück"
    override val cancel = "Abbrechen"
    override val close = "Schließen"
    override val delete = "Löschen"
    override val remove = "Entfernen"
    override val retry = "Erneut versuchen"
    override val continueLabel = "Weiter"
    override val done = "Fertig"
    override val settings = "Einstellungen"
    override val openSettings = "Einstellungen öffnen"
    override val send = "Senden"
    override val copy = "Kopieren"
    override val copied = "Kopiert"
    override val codeFallbackLabel = "Code"
    override val show = "Anzeigen"
    override val hide = "Ausblenden"

    override val onboardingSkip = "Überspringen"
    override val onboardingNext = "Weiter"
    override val onboardingBack = "Zurück"
    override val onboardingAddApiKey = "API-Schlüssel hinzufügen"
    override val onboardingPage1Title = "Durch gezielte Fragen lernen"
    override val onboardingPage1Body =
        "Nenne, was du verstehen möchtest. Die Lehrkraft prüft zuerst dein Vorwissen und führt dich dann mit Fragen weiter. Bewerte deine Sicherheit je Antwort, damit unsichere Ideen geübt werden."
    override val onboardingPage2Title = "Eigenen API-Schlüssel nutzen"
    override val onboardingPage2Body =
        "Hinterlege einen Schlüssel deines Modellanbieters in den Einstellungen. Er wird verschlüsselt auf diesem Gerät gespeichert und nur an diesen Anbieter gesendet."
    override val onboardingPage3Title = "Deine Daten bleiben auf diesem Gerät"
    override val onboardingPage3Body =
        "Sitzungen und dein Wissensgraph werden lokal gespeichert. Sie verlassen das Gerät nur, wenn du die GitHub-Synchronisierung aktivierst, und Modellaufrufe gehen nur an deinen Anbieter."

    override val homePractice = "Üben"
    override val homeGraph = "Graph"
    override val homeNewSession = "Neue Sitzung"
    override val homeSearchSessions = "Sitzungen suchen"
    override fun homeNoMatchingSessions(query: String) = "Keine Sitzungen passend zu „$query“."
    override val homeDeleteSessionTitle = "Sitzung löschen?"
    override val homeDeleteSessionBody =
        "Der Gesprächsverlauf wird entfernt. Hinzugefügte Ideen bleiben in deinem Wissensgraphen erhalten."
    override val homeDeleteSessionContentDesc = "Sitzung löschen"
    override val homeSetupTitle = "Modell verbinden"
    override val homeSetupBadge = "Einrichtung nötig"
    override val homeSetupBody =
        "LearnFarMore nutzt deinen eigenen API-Schlüssel. Er wird verschlüsselt auf diesem Gerät gespeichert und nur an deinen Anbieter gesendet."
    override val homeEmptyTitle = "Was möchtest du verstehen?"
    override val homeEmptyBody =
        "Starte eine Sitzung mit einem Lernziel. Die Lehrkraft ermittelt zuerst, wo dein Verständnis endet, plant den kürzesten Weg und vermittelt Schritt für Schritt jeden Gedankengang. Gelerntes bleibt in deinem Wissensgraphen."
    override val homeEmptyStartButton = "Erste Sitzung starten"
    override val homeSessionsHeader = "Deine Lernsitzungen"
    override val homeDueForReviewTitle = "Zur Wiederholung fällig"
    override val homeReviewNow = "Jetzt wiederholen"
    override fun dueReviewLabel(dueCount: Int) =
        if (dueCount == 1) "1 Idee zur Wiederholung fällig" else "$dueCount Ideen zur Wiederholung fällig"

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "$sessions ${if (sessions == 1) "Sitzung" else "Sitzungen"}",
        "$ideas ${if (ideas == 1) "Idee" else "Ideen"} gefestigt",
        "$checksAnswered ${if (checksAnswered == 1) "Prüfung" else "Prüfungen"} beantwortet",
    ).joinToString(" · ")

    override val lastActivityJustNow = "Gerade eben"
    override fun lastActivityMinutesAgo(minutes: Long) = "vor $minutes Min."
    override fun lastActivityHoursAgo(hours: Long) = "vor $hours Std."
    override fun lastActivityDaysAgo(days: Long) = "vor $days T."
    override val homeNewSessionSheetTitle = "Neue Lernsitzung"
    override val homeNewSessionGoalLabel = "Was möchtest du verstehen?"
    override val homeNewSessionGoalPlaceholder = "z. B. Warum schwimmt Eis?"
    override val homeExampleGoals = listOf(
        "Warum schwimmt Eis?",
        "Wie funktionieren AVL-Rotationen?",
    )
    override val homeStartSession = "Sitzung starten"
    override val sessionStatusCompleted = "Abgeschlossen"
    override val sessionStatusInProgress = "Laufend"
    override val sessionStatusNotStarted = "Nicht begonnen"
    override val sessionStatusFormingInquiry = "Einstieg klären"
    override val progressPracticeSession = "Übungssitzung"
    override fun progressAllStepsDone(total: Int) = "$total von $total Schritten erledigt"
    override fun progressStepOfTotal(step: Int, total: Int) = "Schritt $step von $total"
    override val progressNotStarted = "Nicht begonnen"
    override val progressFindingStartingPoint = "Ausgangspunkt wird ermittelt"
    override fun percentFormatted(percent: Int) = "$percent %"

    override val settingsTitle = "Einstellungen"
    override val settingsProvidersTitle = "KI-Anbieter & Schlüssel"
    override val settingsAppearanceTitle = "Darstellung & Sprache"
    override val settingsStudyAndSyncTitle = "Lernen & Sync"
    override val settingsHubStudyAndSyncTitle = "Lernen, Lehrkraft & Sync"
    override val settingsSavedMessage = "Einstellungen gespeichert"
    override val settingsTokenAdded = "Token hinzugefügt"
    override val settingsProviderAdded = "Anbieter hinzugefügt"
    override val settingsProviderUpdated = "Anbieter aktualisiert"
    override val settingsAddAction = "+ Hinzufügen"
    override val settingsSavedKeyFallback = "Schlüssel gespeichert"
    override val settingsNoProviderConfigured = "Kein Anbieter konfiguriert · Zum Hinzufügen tippen"
    override fun settingsSavedCountBadge(count: Int) = "$count gespeichert"
    override fun settingsProbeLimitLabel(limit: String) = "Vorwissen-Limit: $limit"
    override val settingsDefaultProbing = "Standard-Einstufung"
    override val settingsGitHubSyncOff = "GitHub-Sync aus"
    override fun settingsGitHubSyncingRepo(repo: String) = "Synchronisiere $repo"
    override val settingsGitHubConnected = "GitHub verbunden"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount Token"
    override val settingsNoUsageYet = "Noch keine Nutzung"
    override val settingsCloudAboutTitle = "LearnFarMore Cloud & Info"
    override val settingsCloudAboutBody =
        "LearnFarMore ohne eigene API-Schlüssel oder GitHub-Sync nutzen? Tritt der Cloud-Warteliste bei oder gib Feedback."
    override val settingsJoinCloudWaitlist = "Cloud-Warteliste & Feedback"
    override val settingsSourceCode = "Quellcode (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "API-Schlüssel, Modellwahl und Lernpräferenzen bleiben lokal verschlüsselt auf diesem Gerät."

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "OpenAI-kompatibel"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Leer lassen für api.anthropic.com."
        ProviderKind.OPENAI_COMPATIBLE ->
            "Leer lassen für api.openai.com oder kompatible HTTPS-Basis-URL wie https://openrouter.ai/api/v1 eingeben."
        ProviderKind.GROK -> "Leer lassen für api.x.ai."
    }

    override val providersHint =
        "Tippe auf ein gespeichertes Profil, um den Anbieter sofort zu wechseln. Jedes Profil speichert eigenen API-Schlüssel, Modell, Schnellmodell und Endpunkt."
    override val providersEmptyTitle = "Noch keine Anbieter gespeichert"
    override val providersEmptyBody =
        "Füge ein Anthropic-, OpenAI-kompatibles oder Grok-Profil hinzu, um mit dem Lernen zu beginnen."
    override val providersActiveProfile = "AKTIVES PROFIL"
    override val providersSavedProfiles = "GESPEICHERTE PROFILE"
    override val providersAddButton = "Anbieter hinzufügen"
    override val providersRemoveTitle = "Anbieterprofil entfernen?"
    override fun providersRemoveBody(titleWithHint: String) =
        "$titleWithHint entfernen? Deine anderen gespeicherten Profile bleiben erhalten."
    override fun providersFastModelPrefix(fastModel: String) = "Schnell: $fastModel"
    override val providersEditContentDesc = "Anbieter bearbeiten"
    override val providersRemoveContentDesc = "Anbieter entfernen"
    override val providerEditorEditTitle = "Anbieter bearbeiten"
    override val providerEditorAddTitle = "Anbieter hinzufügen"
    override val providerEditorProfileNameLabel = "Profilname (optional)"
    override val providerEditorProfileNamePlaceholder = "z. B. Anthropic Arbeit, Lokales Ollama"
    override val providerEditorApiKeyLabel = "API-Schlüssel"
    override val providerEditorApiKeyKeepPlaceholder = "Leer lassen, um aktuellen Schlüssel zu behalten"
    override val providerEditorApiKeyOptionalPlaceholder = "Optional für lokalen OpenAI-kompatiblen Server"
    override val providerEditorApiKeyPastePlaceholder = "API-Schlüssel einfügen"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "Aktueller Schlüssel: $hint · Verschlüsselt auf diesem Gerät gespeichert."
    override val providerEditorEncryptedHint = "Lokal verschlüsselt auf diesem Gerät gespeichert."
    override val providerEditorModelLabel = "Modell"
    override val providerEditorFastModelLabel = "Schnellmodell (optional)"
    override val providerEditorFastModelSupporting =
        "Für Zusammenfassungen, Wissensextraktion und Komprimierung. Leer lassen für Hauptmodell."
    override val providerEditorEndpointLabel = "Endpunkt (optional)"
    override val providerEditorSaveChanges = "Änderungen speichern"
    override val providerEditorSaveProvider = "Anbieter speichern"
    override val appearanceThemeStyleSection = "Designstil"
    override val appearanceNormalThemeColors = "Farben des Normal-Designs"
    override val appearanceDisplaySection = "Anzeige & Typografie"
    override val appearanceModeLabel = "Erscheinungsbild"
    override val appearanceFontSizeLabel = "Schriftgröße"
    override val appearanceLanguageSection = "Sprache"
    override val appearanceSelectedThemeContentDesc = "Ausgewähltes Design"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "$accentName ausgewählt"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "System"
        ThemeMode.LIGHT -> "Hell"
        ThemeMode.DARK -> "Dunkel"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Normal"
        ThemeStyle.DIGITAL_ART -> "Digital Art"
        ThemeStyle.SCI_FI -> "Sci-Fi"
        ThemeStyle.HIGH_CONTRAST -> "Hoher Kontrast"
        ThemeStyle.FOCUS -> "Fokus"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Warmes Papier · Ruhig"
        ThemeStyle.DIGITAL_ART -> "Chroma-Studio · Lebendig"
        ThemeStyle.SCI_FI -> "Orbital-HUD · Neon"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · Kräftig"
        ThemeStyle.FOCUS -> "Tiefer Fokus · Schiefer"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "Pekannuss"
        NormalAccentColor.SAGE_MOSS -> "Salbei"
        NormalAccentColor.OCEAN_SLATE -> "Ozean"
        NormalAccentColor.TERRACOTTA_CLAY -> "Terrakotta"
        NormalAccentColor.AMBER_OCHRE -> "Ocker"
        NormalAccentColor.DEEP_PLUM -> "Pflaume"
        NormalAccentColor.COBALT_INK -> "Kobalt"
        NormalAccentColor.CHARCOAL_STONE -> "Anthrazit"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "Klein"
        FontSizePreset.DEFAULT -> "Standard"
        FontSizePreset.LARGE -> "Groß"
    }

    override val studyPreferencesSection = "Lernpräferenzen"
    override val studyDefaultSessionView = "Standard-Sitzungsansicht"
    override val studyProbeLimitFieldLabel = "Limit für Einstufungsfragen (Test)"
    override val studyProbeLimitSupporting = "Leer lassen, damit die Lehrkraft das Ende bestimmt."
    override val studyViewTeacherInstructions = "Anweisungen der Lehrkraft ansehen"
    override val studyTeacherInstructionsTitle = "Anweisungen der Lehrkraft"
    override val studyUsageSection = "Nutzung über Sitzungen"
    override val studyUsageEmpty =
        "Noch keine Anfragen erfasst. Token-Verbrauch und Cache-Ersparnis erscheinen nach dem nächsten Schritt."

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String {
        val sessionsLabel = "$sessionCount ${if (sessionCount == 1) "Sitzung" else "Sitzungen"}"
        return "$totalTokensFormatted gesamt · $requestsFormatted in $sessionsLabel"
    }

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String {
        val sessionsLabel = "$sessionCount ${if (sessionCount == 1) "Sitzung" else "Sitzungen"}"
        return "$requestsFormatted in $sessionsLabel · Anbieter hat keine Token-Zahlen gemeldet"
    }

    override val studyGitHubSyncSection = "GitHub-Synchronisierung"
    override val studyGitHubSyncDescription =
        "Lädt deine Chats und deinen Lern-Graphen in ein gewähltes GitHub-Repository hoch. Nutze ein privates Repository."
    override fun studyGitHubEnterCode(code: String) = "Gib den Code $code auf GitHub ein."
    override val studyGitHubOpen = "GitHub öffnen"
    override val studyGitHubConnect = "GitHub verbinden"
    override val studyGitHubRepoLabel = "Repository (owner/name)"
    override val studyGitHubSaveRepo = "Repository speichern"
    override val studyGitHubSyncToggle = "Lerndaten synchronisieren"
    override val studyGitHubSyncNow = "Jetzt synchronisieren"
    override fun studyGitHubLastSynced(timestamp: String) = "Zuletzt synchronisiert $timestamp"
    override val studyGitHubDisconnect = "GitHub trennen"

    override val sessionNotFound = "Diese Sitzung existiert nicht mehr."
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Fokus"
        SessionDisplayMode.CARDS -> "Karten"
        SessionDisplayMode.CHAT -> "Chat"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Fokus-Ansicht"
        SessionDisplayMode.CARDS -> "Karten-Ansicht"
        SessionDisplayMode.CHAT -> "Chat-Ansicht"
    }

    override val sessionSwitchViewModeDesc = "Ansichtsmodus wechseln"
    override val sessionBackToRoadmap = "Zurück zum Lernpfad"
    override val sessionRoadmap = "Lernpfad"
    override val sessionTrail = "Verlauf"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "Schritt $step von $total: $title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "$done von $total Schritten abgeschlossen"
    override fun sessionStepOfTotal(step: Int, total: Int) = "Schritt $step von $total"
    override val sessionComposerPlaceholder = "Antworten oder bei Unklarheiten nachfragen"
    override val sessionYourAnswerLabel = "Deine Antwort"
    override val sessionAddNoteOptional = "Notiz hinzufügen (optional)"
    override val sessionThinkOutLoudOptional = "Laut mitdenken (optional)"
    override val sessionHowSureAreYou = "Wie sicher bist du dir?"
    override val sessionSubmitAnswer = "Antwort absenden"
    override val dontKnowOption = "Ich weiß es nicht"
    override val sessionSelectOptionToContinue = "Wähle eine Option, um fortzufahren"
    override val sessionThinking = "Denkt nach…"
    override fun sessionAddedToGraph(statement: String) = "Zum Graphen hinzugefügt: $statement"
    override val sessionCorrectUpper = "RICHTIG"
    override val sessionNotQuiteUpper = "NICHT GANZ"
    override val sessionWhyUpper = "WARUM"
    override val sessionExplanationUpper = "ERKLÄRUNG"
    override val sessionYourReasoning = "Deine Begründung"
    override val sessionExpandDetails = "Details einblenden"
    override val sessionCollapseDetails = "Details ausblenden"
    override val sessionCorrectOptionDesc = "Richtige Option"
    override val sessionSelectedOptionDesc = "Ausgewählte Option"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "Wo stehst du?"
        QuestionPurpose.PREDICT -> "Vorhersage"
        QuestionPurpose.CHECK -> "Prüfung"
        QuestionPurpose.PRACTICE -> "Übung"
        QuestionPurpose.PREFERENCE -> "Auswahl"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "Geraten"
        Confidence.UNSURE -> "Unsicher"
        Confidence.CONFIDENT -> "Sicher"
    }

    override val feedbackCorrect = "Richtig"
    override fun feedbackDontKnow(rightAnswer: String) = "Kein Problem. Die Antwort lautet: $rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "Nicht ganz. Die richtige Antwort ist: $rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) =
        "Übung abgeschlossen: $passed von $total bestanden"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel. Nicht bestandene Ideen bleiben im Graphen als unsicher markiert."
    override fun summarySessionComplete(totalSteps: Int) =
        "Sitzung abgeschlossen: $totalSteps von $totalSteps Schritten erledigt"
    override fun summaryAnsweredCount(count: Int) =
        "$count ${if (count == 1) "Frage" else "Fragen"} beantwortet"
    override fun summaryIdeasAdded(count: Int) =
        "$count ${if (count == 1) "Idee" else "Ideen"} zum Graphen hinzugefügt"
    override fun summaryGuessesWorthPractice(count: Int) =
        "$count ${if (count == 1) "geratene Antwort" else "geratene Antworten"}, lohnt sich zu üben"
    override fun summaryTokenUsage(usageText: String) = "Token-Nutzung: $usageText"
    override fun formatRequestCount(requests: Int) =
        "$requests ${if (requests == 1) "Anfrage" else "Anfragen"}"
    override fun formatTokensIn(formatted: String) = "$formatted rein"
    override fun formatTokensOut(formatted: String) = "$formatted raus"
    override fun formatTokensCached(percent: Int) = "$percent % Cache"

    override val lessonAskSideQuestionDesc = "Zwischenfrage stellen"
    override val lessonExpandHeaderLabel = "Lektionskopf ausklappen"
    override fun lessonAnsweredCount(count: Int) = "$count beantwortet"
    override val lessonPreparing = "Lektion wird vorbereitet…"
    override val lessonContext = "Kontext"
    override val lessonExpanded = "Ausgeklappt"
    override val lessonCollapsed = "Eingeklappt"
    override val lessonPreviousCard = "Vorherige Karte"
    override val lessonNextCard = "Nächste Karte"
    override val tangentTitle = "Zwischenfrage"
    override val tangentSubtitle = "Beeinflusst deinen Lernfortschritt nicht"
    override val tangentCloseDesc = "Zwischenfrage schließen"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "Stelle eine kurze Verständnisfrage zu „$stepTitle“."
    override val tangentPlaceholder = "Kurze Zwischenfrage stellen…"
    override val tangentSendDesc = "Zwischenfrage senden"
    override fun debriefAttempt(attempt: Int) = "Versuch $attempt"
    override val debriefRetryStep = "Schritt wiederholen"
    override val debriefContinueAnyway = "Trotzdem weiter"
    override val debriefRetrySummary = "Zusammenfassung erneut versuchen"
    override val debriefGeneratingSummary = "Schritt-Zusammenfassung wird erstellt"
    override val debriefHeld = "Sitzend"
    override val debriefToWatch = "Im Blick behalten"
    override fun debriefIdeasAddedToGraph(count: Int) =
        "$count ${if (count == 1) "Idee" else "Ideen"} zum Wissensgraphen hinzugefügt →"
    override fun debriefIdeasAddedToGraphDesc(count: Int) =
        "$count ${if (count == 1) "Idee" else "Ideen"} zum Wissensgraphen hinzugefügt"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "Sicher"
        Knowledge.PARTIAL -> "Teilweise"
        Knowledge.SHAKY -> "Unsicher"
    }

    override val roadmapChat = "Chat"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done von $total"
    override val roadmapPracticeShakyIdeas = "Unsichere Ideen üben"
    override val roadmapResume = "Fortsetzen"
    override val roadmapFinishEarlierFirst = "Schließe zuerst frühere Schritte ab"
    override val roadmapFindStartingPoint = "Startpunkt finden"
    override val roadmapGoalTitle = "Ziel"
    override val roadmapZoomOutDesc = "Verkleinern"
    override val roadmapZoomInDesc = "Vergrößern"
    override val roadmapFit = "Anpassen"
    override val roadmapOneToOne = "1:1"
    override val roadmapResetZoomDesc = "Zoom auf 100 Prozent zurücksetzen"
    override val roadmapFitToScreenDesc = "Lernpfad an Bildschirm anpassen"
    override fun roadmapMasteryPercent(percent: Int) = "$percent % Beherrschung"
    override fun roadmapInProgressAttempt(attempt: Int) = "In Arbeit · Versuch $attempt"
    override fun roadmapYouPrefix(text: String) = "Du: $text"
    override fun roadmapQuestionPrefix(text: String) = "F: $text"
    override fun roadmapAnswerPrefix(text: String) = "A: $text"
    override val roadmapReview = "Rückblick"
    override val roadmapHideReview = "Ausblenden"

    override val graphTitle = "Wissensgraph"
    override val graphResetViewDesc = "Ansicht zurücksetzen"
    override val graphEmptyTitle = "Noch keine Ideen"
    override val graphEmptyBody =
        "Ideen, die du in deinen Sitzungen verstehst, erscheinen hier – verknüpft mit ihren Grundlagen."
    override val graphTabMap = "Karte"
    override val graphTabList = "Liste"
    override val graphLegendDesc = "Legende: Gefestigte Ideen, Unsichere Ideen, Erledigte Schritte, Aktive Schritte"
    override val graphLegendHeld = "Gefestigt"
    override val graphLegendShaky = "Unsicher"
    override val graphLegendDone = "Erledigt"
    override val graphLegendActive = "Aktiv"
    override fun graphStats(nodes: Int, links: Int) = "$nodes Knoten • $links Verbindungen"
    override val graphResetZoomCenterDesc = "Zoom zurücksetzen und Graph zentrieren"
    override fun graphInspectorEmpty(shownCount: Int) =
        "$shownCount Ideen · Tippe auf einen Knoten für Prämissen und Belege oder zoome mit zwei Fingern."
    override val graphShakyNeedsPractice = "UNSICHER · ÜBUNG NÖTIG"
    override val graphHeldProposition = "GEFESTIGTE AUSSAGE"
    override val graphLinkedPremises = "Verknüpfte Prämissen & Grundlagen"
    override fun graphPriorsCount(count: Int) = "$count ${if (count == 1) "Voraussetzung" else "Voraussetzungen"}"
    override val graphInspectPremiseLabel = "Prämisse prüfen"
    override fun graphLeadsToConclusions(count: Int) =
        "Führt zu $count ${if (count == 1) "abgeleiteten Schlussfolgerung" else "abgeleiteten Schlussfolgerungen"}"
    override val graphInspectConclusionLabel = "Schlussfolgerung prüfen"
    override val graphReasoningChain = "Gedankenkette"
    override val graphInspectIdeaLabel = "Idee prüfen"
    override val graphWhyWeThinkYouHoldThis = "Warum wir annehmen, dass du das beherrschst"
    override val graphOpenRelatedSession = "Zugehörige Sitzung öffnen"
    override val graphFoundationsOnly = "Nur Grundlagen"
    override val graphAllSessions = "Alle Sitzungen"
    override val graphFoundation = "Grundlage"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "Grundlage"
        1 -> "Folgt aus 1 Idee"
        else -> "Folgt aus $count Ideen"
    }

    override val trailTitle = "Sicht der Lehrkraft"
    override val trailEmpty =
        "Notizen dazu, was die Lehrkraft über deinen Stand annimmt, Planänderungen und deine Antworten erscheinen hier."
    override val trailTeachersNote = "Notiz der Lehrkraft"
    override val trailPlanSet = "Plan festgelegt"
    override val trailStepDone = "Schritt erledigt"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "Schritt erledigt"
        StepStatus.ACTIVE -> "Schritt aktiv"
        StepStatus.PENDING -> "Schritt ausstehend"
    }
    override val trailWaitingForAnswer = "Wartet auf deine Antwort"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "Du: $answer ($confidenceLabel)"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "Ausgangspunkt"
        QuestionPurpose.PREDICT -> "Vorhersage"
        QuestionPurpose.CHECK -> "Prüfung"
        QuestionPurpose.PRACTICE -> "Übung"
        QuestionPurpose.PREFERENCE -> "Auswahl"
    }

    override fun a11yRoadmapStart(title: String) = "Start: $title"
    override val a11yRoadmapGoal = "Ziel"
    override fun a11yRoadmapGoalWithTitle(title: String) = "Ziel: $title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "Schritt $step von $total: $title"
    override fun a11yRoadmapStep(title: String) = "Schritt: $title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "Abgeschlossen"
        RoadmapNodeState.CURRENT -> "Aktuell"
        RoadmapNodeState.OPEN -> "Offen"
        RoadmapNodeState.LOCKED -> "Gesperrt"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel, $percent % Beherrschung"

    override fun a11yRoadmapProgress(done: Int, total: Int): String {
        val unit = if (total == 1) "Schritt" else "Schritte"
        return "$done von $total $unit abgeschlossen"
    }

    override fun a11yStreakCorrect(correct: Int, graded: Int): String {
        val unit = if (graded == 1) "Prüfung" else "Prüfungen"
        return "$correct von $graded $unit richtig"
    }

    override fun a11yStreakAnswered(answered: Int): String {
        val unit = if (answered == 1) "Frage" else "Fragen"
        return "$answered $unit beantwortet"
    }

    override fun a11yStreakZeroOfTotal(total: Int): String {
        val unit = if (total == 1) "Prüfung" else "Prüfungen"
        return "0 von $total $unit beantwortet"
    }

    override val a11yStreakNoChecks = "Noch keine Prüfungen"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "Beherrschung: $percent %, $knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "Beherrschung: $percent %"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "Beherrschung: $knowledgeLabel"
    override val a11yMasteryStepComplete = "Schritt abgeschlossen"
    override val a11yMasteryUnavailable = "Beherrschung nicht verfügbar"
    override val a11yFocusNoCards = "Keine Karten"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "Karte $position von $total"

    override fun a11yGraphStats(nodes: Int, links: Int): String {
        val linkUnit = if (links == 1) "Verbindung" else "Verbindungen"
        return "$nodes Knoten, $links $linkUnit"
    }

    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val propUnit = if (propositionCount == 1) "Idee" else "Ideen"
        val planPart = if (planStepCount > 0) {
            val planUnit = if (planStepCount == 1) "Planschritt" else "Planschritte"
            " und $planStepCount $planUnit"
        } else {
            ""
        }
        return "Wissensgraph-Karte mit $propositionCount $propUnit$planPart. Wechsle zur Listenansicht, um alle Ideen zu durchsuchen."
    }
}
