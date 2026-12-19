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

object StringsFr : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "Retour"
    override val cancel = "Annuler"
    override val close = "Fermer"
    override val delete = "Supprimer"
    override val remove = "Retirer"
    override val retry = "Réessayer"
    override val continueLabel = "Continuer"
    override val done = "Terminé"
    override val settings = "Paramètres"
    override val openSettings = "Ouvrir les paramètres"
    override val send = "Envoyer"
    override val copy = "Copier"
    override val copied = "Copié"
    override val codeFallbackLabel = "code"
    override val show = "Afficher"
    override val hide = "Masquer"

    override val onboardingSkip = "Ignorer"
    override val onboardingNext = "Suivant"
    override val onboardingBack = "Retour"
    override val onboardingAddApiKey = "Ajouter une clé API"
    override val onboardingPage1Title = "Apprendre par le questionnement"
    override val onboardingPage1Body =
        "Indiquez ce que vous voulez comprendre. L'enseignant évalue d'abord ce que vous savez déjà, puis vous guide par des questions. Évaluez votre confiance pour retravailler les notions fragiles."
    override val onboardingPage2Title = "Apportez votre propre clé API"
    override val onboardingPage2Body =
        "Ajoutez une clé de votre fournisseur de modèles dans les Paramètres. Elle est stockée chiffrée sur cet appareil et envoyée uniquement à ce fournisseur."
    override val onboardingPage3Title = "Vos données restent sur cet appareil"
    override val onboardingPage3Body =
        "Vos sessions et votre graphe de connaissances sont enregistrés localement. Ils ne quittent l'appareil que si vous activez la synchronisation GitHub, et les appels ne vont qu'à votre fournisseur."

    override val homePractice = "Pratiquer"
    override val homeGraph = "Graphe"
    override val homeNewSession = "Nouvelle session"
    override val homeSearchSessions = "Rechercher des sessions"
    override fun homeNoMatchingSessions(query: String) = "Aucune session ne correspond à « $query »."
    override val homeDeleteSessionTitle = "Supprimer la session ?"
    override val homeDeleteSessionBody =
        "La conversation est supprimée. Les idées ajoutées restent dans votre graphe de connaissances."
    override val homeDeleteSessionContentDesc = "Supprimer la session"
    override val homeSetupTitle = "Connecter un modèle"
    override val homeSetupBadge = "Configuration requise"
    override val homeSetupBody =
        "LearnFarMore utilise votre propre clé API. Elle est stockée chiffrée sur cet appareil et envoyée uniquement à votre fournisseur."
    override val homeEmptyTitle = "Que voulez-vous comprendre ?"
    override val homeEmptyBody =
        "Démarrez une session avec un objectif. L'enseignant identifie d'abord où s'arrête votre compréhension, trace le plus court chemin, puis enseigne étape par étape en vérifiant chacune. Vos acquis restent dans votre graphe."
    override val homeEmptyStartButton = "Démarrer votre première session"
    override val homeSessionsHeader = "Vos sessions d'étude"
    override val homeDueForReviewTitle = "À réviser"
    override val homeReviewNow = "Réviser"
    override fun dueReviewLabel(dueCount: Int) =
        if (dueCount == 1) "1 idée à réviser" else "$dueCount idées à réviser"

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "$sessions ${if (sessions == 1) "session" else "sessions"}",
        "$ideas ${if (ideas == 1) "idée acquise" else "idées acquises"}",
        "$checksAnswered ${if (checksAnswered == 1) "vérification" else "vérifications"}",
    ).joinToString(" · ")

    override val lastActivityJustNow = "À l'instant"
    override fun lastActivityMinutesAgo(minutes: Long) = "Il y a $minutes min"
    override fun lastActivityHoursAgo(hours: Long) = "Il y a $hours h"
    override fun lastActivityDaysAgo(days: Long) = "Il y a $days j"
    override val homeNewSessionSheetTitle = "Nouvelle session d'étude"
    override val homeNewSessionGoalLabel = "Que voulez-vous comprendre ?"
    override val homeNewSessionGoalPlaceholder = "ex. Pourquoi la glace flotte-t-elle ?"
    override val homeExampleGoals = listOf(
        "Pourquoi la glace flotte-t-elle ?",
        "Comment fonctionnent les rotations AVL ?",
    )
    override val homeStartSession = "Démarrer la session"
    override val sessionStatusCompleted = "Terminée"
    override val sessionStatusInProgress = "En cours"
    override val sessionStatusNotStarted = "Non démarrée"
    override val sessionStatusFormingInquiry = "Exploration initiale"
    override val progressPracticeSession = "Session de pratique"
    override fun progressAllStepsDone(total: Int) = "$total sur $total étapes terminées"
    override fun progressStepOfTotal(step: Int, total: Int) = "Étape $step sur $total"
    override val progressNotStarted = "Non démarrée"
    override val progressFindingStartingPoint = "Recherche de votre point de départ"
    override fun percentFormatted(percent: Int) = "$percent %"

    override val settingsTitle = "Paramètres"
    override val settingsProvidersTitle = "Fournisseurs d'IA et clés"
    override val settingsAppearanceTitle = "Apparence et langue"
    override val settingsStudyAndSyncTitle = "Étude et synchronisation"
    override val settingsHubStudyAndSyncTitle = "Étude, enseignant et synchro"
    override val settingsSavedMessage = "Paramètres enregistrés"
    override val settingsTokenAdded = "Jeton ajouté"
    override val settingsProviderAdded = "Fournisseur ajouté"
    override val settingsProviderUpdated = "Fournisseur mis à jour"
    override val settingsAddAction = "+ Ajouter"
    override val settingsSavedKeyFallback = "Clé enregistrée"
    override val settingsNoProviderConfigured = "Aucun fournisseur · Appuyez pour ajouter"
    override fun settingsSavedCountBadge(count: Int) = "$count enregistrés"
    override fun settingsProbeLimitLabel(limit: String) = "Limite d'exploration : $limit"
    override val settingsDefaultProbing = "Exploration par défaut"
    override val settingsGitHubSyncOff = "Synchro GitHub désactivée"
    override fun settingsGitHubSyncingRepo(repo: String) = "Synchro de $repo"
    override val settingsGitHubConnected = "GitHub connecté"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount jetons"
    override val settingsNoUsageYet = "Aucune utilisation"
    override val settingsCloudAboutTitle = "LearnFarMore Cloud et À propos"
    override val settingsCloudAboutBody =
        "Envie d'utiliser LearnFarMore sans gérer de clés API ni de synchro GitHub ? Rejoignez la liste d'attente Cloud ou donnez votre avis."
    override val settingsJoinCloudWaitlist = "Rejoindre la liste d'attente Cloud"
    override val settingsSourceCode = "Code source (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "Les clés API, choix de modèles et préférences d'étude restent chiffrés localement sur cet appareil."

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "Compatible OpenAI"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Laissez vide pour api.anthropic.com."
        ProviderKind.OPENAI_COMPATIBLE ->
            "Laissez vide pour api.openai.com, ou saisissez une URL de base HTTPS compatible comme https://openrouter.ai/api/v1."
        ProviderKind.GROK -> "Laissez vide pour api.x.ai."
    }

    override val providersHint =
        "Appuyez sur un profil enregistré pour changer de fournisseur immédiatement. Chaque profil garde sa clé API, son modèle, son modèle rapide et son point d'accès."
    override val providersEmptyTitle = "Aucun fournisseur enregistré"
    override val providersEmptyBody =
        "Ajoutez un profil Anthropic, compatible OpenAI ou Grok pour commencer à apprendre."
    override val providersActiveProfile = "PROFIL ACTIF"
    override val providersSavedProfiles = "PROFILS ENREGISTRÉS"
    override val providersAddButton = "Ajouter un fournisseur"
    override val providersRemoveTitle = "Retirer le profil fournisseur ?"
    override fun providersRemoveBody(titleWithHint: String) =
        "Retirer $titleWithHint ? Vos autres profils enregistrés resteront intacts."
    override fun providersFastModelPrefix(fastModel: String) = "Rapide : $fastModel"
    override val providersEditContentDesc = "Modifier le fournisseur"
    override val providersRemoveContentDesc = "Retirer le fournisseur"
    override val providerEditorEditTitle = "Modifier le fournisseur"
    override val providerEditorAddTitle = "Ajouter un fournisseur"
    override val providerEditorProfileNameLabel = "Nom du profil (optionnel)"
    override val providerEditorProfileNamePlaceholder = "ex. Anthropic Travail, Ollama local"
    override val providerEditorApiKeyLabel = "Clé API"
    override val providerEditorApiKeyKeepPlaceholder = "Laisser vide pour conserver la clé actuelle"
    override val providerEditorApiKeyOptionalPlaceholder = "Optionnel pour un serveur local compatible OpenAI"
    override val providerEditorApiKeyPastePlaceholder = "Collez votre clé API"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "Clé actuelle : $hint · Stockée chiffrée sur cet appareil."
    override val providerEditorEncryptedHint = "Stockée chiffrée localement sur cet appareil."
    override val providerEditorModelLabel = "Modèle"
    override val providerEditorFastModelLabel = "Modèle rapide (optionnel)"
    override val providerEditorFastModelSupporting =
        "Utilisé pour les bilans, l'extraction de connaissances et le compactage. Laissez vide pour utiliser le modèle principal."
    override val providerEditorEndpointLabel = "Point d'accès (optionnel)"
    override val providerEditorSaveChanges = "Enregistrer"
    override val providerEditorSaveProvider = "Enregistrer le fournisseur"
    override val appearanceThemeStyleSection = "Style du thème"
    override val appearanceNormalThemeColors = "Couleurs du thème normal"
    override val appearanceDisplaySection = "Affichage et typographie"
    override val appearanceModeLabel = "Mode d'apparence"
    override val appearanceFontSizeLabel = "Taille de police"
    override val appearanceLanguageSection = "Langue"
    override val appearanceSelectedThemeContentDesc = "Thème sélectionné"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "$accentName sélectionné"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "Système"
        ThemeMode.LIGHT -> "Clair"
        ThemeMode.DARK -> "Sombre"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Normal"
        ThemeStyle.DIGITAL_ART -> "Art numérique"
        ThemeStyle.SCI_FI -> "Sci-Fi"
        ThemeStyle.HIGH_CONTRAST -> "Contraste élevé"
        ThemeStyle.FOCUS -> "Concentration"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Étude chaleureuse · Papier"
        ThemeStyle.DIGITAL_ART -> "Studio chroma · Vibrant"
        ThemeStyle.SCI_FI -> "HUD orbital · Néon"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · Contrasté"
        ThemeStyle.FOCUS -> "Focus profond · Ardoise"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "Pécan"
        NormalAccentColor.SAGE_MOSS -> "Sauge"
        NormalAccentColor.OCEAN_SLATE -> "Océan"
        NormalAccentColor.TERRACOTTA_CLAY -> "Terre cuite"
        NormalAccentColor.AMBER_OCHRE -> "Ocre"
        NormalAccentColor.DEEP_PLUM -> "Prune"
        NormalAccentColor.COBALT_INK -> "Cobalt"
        NormalAccentColor.CHARCOAL_STONE -> "Charbon"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "Petit"
        FontSizePreset.DEFAULT -> "Par défaut"
        FontSizePreset.LARGE -> "Grand"
    }

    override val studyPreferencesSection = "Préférences d'étude"
    override val studyDefaultSessionView = "Vue de session par défaut"
    override val studyProbeLimitFieldLabel = "Limite de questions d'exploration (test)"
    override val studyProbeLimitSupporting = "Laissez vide pour que l'enseignant décide quand arrêter."
    override val studyViewTeacherInstructions = "Voir les instructions de l'enseignant"
    override val studyTeacherInstructionsTitle = "Instructions de l'enseignant"
    override val studyUsageSection = "Utilisation sur les sessions"
    override val studyUsageEmpty =
        "Aucune requête enregistrée. L'utilisation des jetons et le cache s'afficheront après le prochain tour."

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String {
        val sessionsLabel = "$sessionCount ${if (sessionCount == 1) "session" else "sessions"}"
        return "$totalTokensFormatted au total · $requestsFormatted sur $sessionsLabel"
    }

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String {
        val sessionsLabel = "$sessionCount ${if (sessionCount == 1) "session" else "sessions"}"
        return "$requestsFormatted sur $sessionsLabel · jetons non signalés par le fournisseur"
    }

    override val studyGitHubSyncSection = "Synchronisation GitHub"
    override val studyGitHubSyncDescription =
        "Envoie vos discussions et votre graphe d'apprentissage vers le dépôt GitHub de votre choix. Utilisez un dépôt privé."
    override fun studyGitHubEnterCode(code: String) = "Saisissez le code $code sur GitHub."
    override val studyGitHubOpen = "Ouvrir GitHub"
    override val studyGitHubConnect = "Connecter GitHub"
    override val studyGitHubRepoLabel = "Dépôt (owner/name)"
    override val studyGitHubSaveRepo = "Enregistrer le dépôt"
    override val studyGitHubSyncToggle = "Synchroniser les données"
    override val studyGitHubSyncNow = "Synchroniser maintenant"
    override fun studyGitHubLastSynced(timestamp: String) = "Dernière synchro $timestamp"
    override val studyGitHubDisconnect = "Déconnecter GitHub"

    override val sessionNotFound = "Cette session n'existe plus."
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Focus"
        SessionDisplayMode.CARDS -> "Cartes"
        SessionDisplayMode.CHAT -> "Chat"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Vue Focus"
        SessionDisplayMode.CARDS -> "Vue Cartes"
        SessionDisplayMode.CHAT -> "Vue Chat"
    }

    override val sessionSwitchViewModeDesc = "Changer de mode d'affichage"
    override val sessionBackToRoadmap = "Retour au parcours"
    override val sessionRoadmap = "Parcours"
    override val sessionTrail = "Journal"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "Étape $step sur $total : $title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "$done sur $total étapes terminées"
    override fun sessionStepOfTotal(step: Int, total: Int) = "Étape $step sur $total"
    override val sessionComposerPlaceholder = "Répondez ou demandez une précision"
    override val sessionYourAnswerLabel = "Votre réponse"
    override val sessionAddNoteOptional = "Ajouter une note (optionnel)"
    override val sessionThinkOutLoudOptional = "Réfléchir à voix haute (optionnel)"
    override val sessionHowSureAreYou = "Quel est votre degré de certitude ?"
    override val sessionSubmitAnswer = "Valider la réponse"
    override val dontKnowOption = "Je ne sais pas"
    override val sessionSelectOptionToContinue = "Sélectionnez une option pour continuer"
    override val sessionThinking = "Réflexion…"
    override fun sessionAddedToGraph(statement: String) = "Ajouté au graphe : $statement"
    override val sessionCorrectUpper = "CORRECT"
    override val sessionNotQuiteUpper = "PAS TOUT À FAIT"
    override val sessionWhyUpper = "POURQUOI"
    override val sessionExplanationUpper = "EXPLICATION"
    override val sessionYourReasoning = "Votre raisonnement"
    override val sessionExpandDetails = "Afficher les détails"
    override val sessionCollapseDetails = "Masquer les détails"
    override val sessionCorrectOptionDesc = "Bonne option"
    override val sessionSelectedOptionDesc = "Option sélectionnée"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "Où en êtes-vous ?"
        QuestionPurpose.PREDICT -> "Prédire"
        QuestionPurpose.CHECK -> "Vérifier"
        QuestionPurpose.PRACTICE -> "Pratiquer"
        QuestionPurpose.PREFERENCE -> "Préférence"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "Au hasard"
        Confidence.UNSURE -> "Incertain"
        Confidence.CONFIDENT -> "Confiant"
    }

    override val feedbackCorrect = "Correct"
    override fun feedbackDontKnow(rightAnswer: String) = "Pas de souci. La réponse est : $rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "Pas tout à fait. La bonne réponse est : $rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) =
        "Pratique terminée : $passed sur $total réussies"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel. Les idées échouées restent marquées comme fragiles sur le graphe."
    override fun summarySessionComplete(totalSteps: Int) =
        "Session terminée : $totalSteps sur $totalSteps étapes faites"
    override fun summaryAnsweredCount(count: Int) =
        "$count ${if (count == 1) "question répondue" else "questions répondues"}"
    override fun summaryIdeasAdded(count: Int) =
        "$count ${if (count == 1) "idée ajoutée" else "idées ajoutées"} au graphe"
    override fun summaryGuessesWorthPractice(count: Int) =
        "$count ${if (count == 1) "réponse au hasard" else "réponses au hasard"}, à retravailler"
    override fun summaryTokenUsage(usageText: String) = "Jetons utilisés : $usageText"
    override fun formatRequestCount(requests: Int) =
        "$requests ${if (requests == 1) "requête" else "requêtes"}"
    override fun formatTokensIn(formatted: String) = "$formatted entrée"
    override fun formatTokensOut(formatted: String) = "$formatted sortie"
    override fun formatTokensCached(percent: Int) = "$percent % en cache"

    override val lessonAskSideQuestionDesc = "Poser une question annexe"
    override val lessonExpandHeaderLabel = "Déplier l'en-tête de la leçon"
    override fun lessonAnsweredCount(count: Int) = "$count répondues"
    override val lessonPreparing = "Préparation de votre leçon…"
    override val lessonContext = "Contexte"
    override val lessonExpanded = "Déplié"
    override val lessonCollapsed = "Replié"
    override val lessonPreviousCard = "Carte précédente"
    override val lessonNextCard = "Carte suivante"
    override val tangentTitle = "Question annexe"
    override val tangentSubtitle = "N'affecte pas votre progression"
    override val tangentCloseDesc = "Fermer la question annexe"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "Posez une brève question pour clarifier « $stepTitle »."
    override val tangentPlaceholder = "Posez une question annexe…"
    override val tangentSendDesc = "Envoyer la question annexe"
    override fun debriefAttempt(attempt: Int) = "Tentative $attempt"
    override val debriefRetryStep = "Réessayer l'étape"
    override val debriefContinueAnyway = "Continuer quand même"
    override val debriefRetrySummary = "Réessayer le résumé"
    override val debriefGeneratingSummary = "Génération du résumé de l'étape"
    override val debriefHeld = "Acquis"
    override val debriefToWatch = "À surveiller"
    override fun debriefIdeasAddedToGraph(count: Int) =
        "$count ${if (count == 1) "idée ajoutée" else "idées ajoutées"} au Graphe de connaissances →"
    override fun debriefIdeasAddedToGraphDesc(count: Int) =
        "$count ${if (count == 1) "idée ajoutée" else "idées ajoutées"} au Graphe de connaissances"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "Solide"
        Knowledge.PARTIAL -> "Partiel"
        Knowledge.SHAKY -> "Fragile"
    }

    override val roadmapChat = "Chat"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done sur $total"
    override val roadmapPracticeShakyIdeas = "Pratiquer les idées fragiles"
    override val roadmapResume = "Reprendre"
    override val roadmapFinishEarlierFirst = "Terminez d'abord les étapes précédentes"
    override val roadmapFindStartingPoint = "Trouvez votre point de départ"
    override val roadmapGoalTitle = "Objectif"
    override val roadmapZoomOutDesc = "Dézoomer"
    override val roadmapZoomInDesc = "Zoomer"
    override val roadmapFit = "Ajuster"
    override val roadmapOneToOne = "1:1"
    override val roadmapResetZoomDesc = "Réinitialiser le zoom à 100 pour cent"
    override val roadmapFitToScreenDesc = "Ajuster le parcours à l'écran"
    override fun roadmapMasteryPercent(percent: Int) = "$percent % maîtrise"
    override fun roadmapInProgressAttempt(attempt: Int) = "En cours · Tentative $attempt"
    override fun roadmapYouPrefix(text: String) = "Vous : $text"
    override fun roadmapQuestionPrefix(text: String) = "Q : $text"
    override fun roadmapAnswerPrefix(text: String) = "R : $text"
    override val roadmapReview = "Revoir"
    override val roadmapHideReview = "Masquer"

    override val graphTitle = "Graphe de connaissances"
    override val graphResetViewDesc = "Réinitialiser la vue"
    override val graphEmptyTitle = "Aucune idée pour l'instant"
    override val graphEmptyBody =
        "Les idées que vous acquérez lors de vos sessions apparaissent ici, reliées à celles dont elles découlent."
    override val graphTabMap = "Carte"
    override val graphTabList = "Liste"
    override val graphLegendDesc = "Légende : idées acquises, idées fragiles, étapes terminées, étapes actives"
    override val graphLegendHeld = "Acquise"
    override val graphLegendShaky = "Fragile"
    override val graphLegendDone = "Terminée"
    override val graphLegendActive = "Active"
    override fun graphStats(nodes: Int, links: Int) = "$nodes nœuds • $links liens"
    override val graphResetZoomCenterDesc = "Réinitialiser le zoom et centrer le graphe"
    override fun graphInspectorEmpty(shownCount: Int) =
        "$shownCount idées · Touchez un nœud pour voir ses prémisses et preuves, ou pincez pour zoomer."
    override val graphShakyNeedsPractice = "FRAGILE · À PRATIQUER"
    override val graphHeldProposition = "PROPOSITION ACQUISE"
    override val graphLinkedPremises = "Prémisses et fondations liées"
    override fun graphPriorsCount(count: Int) = "$count ${if (count == 1) "prémisse" else "prémisses"}"
    override val graphInspectPremiseLabel = "Inspecter la prémisse"
    override fun graphLeadsToConclusions(count: Int) =
        "Mène à $count ${if (count == 1) "conclusion dérivée" else "conclusions dérivées"}"
    override val graphInspectConclusionLabel = "Inspecter la conclusion"
    override val graphReasoningChain = "Chaîne de raisonnement"
    override val graphInspectIdeaLabel = "Inspecter l'idée"
    override val graphWhyWeThinkYouHoldThis = "Pourquoi nous pensons que vous maîtrisez ceci"
    override val graphOpenRelatedSession = "Ouvrir la session associée"
    override val graphFoundationsOnly = "Fondations uniquement"
    override val graphAllSessions = "Toutes les sessions"
    override val graphFoundation = "Fondation"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "Fondation"
        1 -> "Découle de 1 idée"
        else -> "Découle de $count idées"
    }

    override val trailTitle = "Ce que pense l'enseignant"
    override val trailEmpty =
        "Les notes sur ce que l'enseignant perçoit, les ajustements du plan et vos réponses apparaissent ici."
    override val trailTeachersNote = "Note de l'enseignant"
    override val trailPlanSet = "Plan défini"
    override val trailStepDone = "Étape terminée"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "Étape terminée"
        StepStatus.ACTIVE -> "Étape active"
        StepStatus.PENDING -> "Étape en attente"
    }
    override val trailWaitingForAnswer = "En attente de votre réponse"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "Vous : $answer ($confidenceLabel)"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "Point de départ"
        QuestionPurpose.PREDICT -> "Prédiction"
        QuestionPurpose.CHECK -> "Vérification"
        QuestionPurpose.PRACTICE -> "Pratique"
        QuestionPurpose.PREFERENCE -> "Préférence"
    }

    override fun a11yRoadmapStart(title: String) = "Départ : $title"
    override val a11yRoadmapGoal = "Objectif"
    override fun a11yRoadmapGoalWithTitle(title: String) = "Objectif : $title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "Étape $step sur $total : $title"
    override fun a11yRoadmapStep(title: String) = "Étape : $title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "Terminée"
        RoadmapNodeState.CURRENT -> "Actuelle"
        RoadmapNodeState.OPEN -> "Ouverte"
        RoadmapNodeState.LOCKED -> "Verrouillée"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel, $percent % de maîtrise"

    override fun a11yRoadmapProgress(done: Int, total: Int): String {
        val unit = if (total == 1) "étape" else "étapes"
        return "$done sur $total $unit terminées"
    }

    override fun a11yStreakCorrect(correct: Int, graded: Int): String {
        val unit = if (graded == 1) "vérification" else "vérifications"
        return "$correct sur $graded $unit correctes"
    }

    override fun a11yStreakAnswered(answered: Int): String {
        val unit = if (answered == 1) "question" else "questions"
        return "$answered $unit répondues"
    }

    override fun a11yStreakZeroOfTotal(total: Int): String {
        val unit = if (total == 1) "vérification" else "vérifications"
        return "0 sur $total $unit répondues"
    }

    override val a11yStreakNoChecks = "Aucune vérification"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "Maîtrise : $percent %, $knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "Maîtrise : $percent %"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "Maîtrise : $knowledgeLabel"
    override val a11yMasteryStepComplete = "Étape terminée"
    override val a11yMasteryUnavailable = "Maîtrise indisponible"
    override val a11yFocusNoCards = "Aucune carte"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "Carte $position sur $total"

    override fun a11yGraphStats(nodes: Int, links: Int): String {
        val nodeUnit = if (nodes == 1) "nœud" else "nœuds"
        val linkUnit = if (links == 1) "lien" else "liens"
        return "$nodes $nodeUnit, $links $linkUnit"
    }

    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val propUnit = if (propositionCount == 1) "idée" else "idées"
        val planPart = if (planStepCount > 0) {
            val planUnit = if (planStepCount == 1) "étape du plan" else "étapes du plan"
            " et $planStepCount $planUnit"
        } else {
            ""
        }
        return "Carte du graphe de connaissances avec $propositionCount $propUnit$planPart. Passez en vue Liste pour tout parcourir."
    }
}
