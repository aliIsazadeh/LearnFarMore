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

object StringsEs : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "Atrás"
    override val cancel = "Cancelar"
    override val close = "Cerrar"
    override val delete = "Eliminar"
    override val remove = "Quitar"
    override val retry = "Reintentar"
    override val continueLabel = "Continuar"
    override val done = "Listo"
    override val settings = "Ajustes"
    override val openSettings = "Abrir ajustes"
    override val send = "Enviar"
    override val copy = "Copiar"
    override val copied = "Copiado"
    override val codeFallbackLabel = "código"
    override val show = "Mostrar"
    override val hide = "Ocultar"

    override val onboardingSkip = "Omitir"
    override val onboardingNext = "Siguiente"
    override val onboardingBack = "Atrás"
    override val onboardingAddApiKey = "Añadir clave API"
    override val onboardingPage1Title = "Aprende con preguntas"
    override val onboardingPage1Body =
        "Indica lo que quieres comprender. El profesor primero explora lo que ya sabes y luego enseña mediante preguntas. Evalúa tu confianza en cada respuesta para practicar las ideas poco firmes."
    override val onboardingPage2Title = "Usa tu propia clave API"
    override val onboardingPage2Body =
        "Añade una clave de tu proveedor de modelos en Ajustes. Se guarda cifrada en este dispositivo y solo se envía a ese proveedor."
    override val onboardingPage3Title = "Tus datos permanecen en este dispositivo"
    override val onboardingPage3Body =
        "Las sesiones y tu grafo de conocimiento se guardan localmente. Solo salen del dispositivo si activas la sincronización con GitHub, y las llamadas al modelo van únicamente a tu proveedor."

    override val homePractice = "Practicar"
    override val homeGraph = "Grafo"
    override val homeNewSession = "Nueva sesión"
    override val homeSearchSessions = "Buscar sesiones"
    override fun homeNoMatchingSessions(query: String) = "Ninguna sesión coincide con \"$query\"."
    override val homeDeleteSessionTitle = "¿Eliminar sesión?"
    override val homeDeleteSessionBody =
        "Se elimina la conversación. Las ideas añadidas permanecen en tu grafo de conocimiento."
    override val homeDeleteSessionContentDesc = "Eliminar sesión"
    override val homeSetupTitle = "Conectar un modelo"
    override val homeSetupBadge = "Requiere configuración"
    override val homeSetupBody =
        "LearnFarMore usa tu propia clave API. Se guarda cifrada en este dispositivo y solo se envía a tu proveedor."
    override val homeEmptyTitle = "¿Qué quieres comprender?"
    override val homeEmptyBody =
        "Inicia una sesión con un objetivo. El profesor primero detecta hasta dónde llega tu comprensión, traza la ruta más corta y luego enseña paso a paso comprobando cada razonamiento. Lo aprendido se guarda en tu grafo de conocimiento."
    override val homeEmptyStartButton = "Iniciar tu primera sesión"
    override val homeSessionsHeader = "Tus sesiones de estudio"
    override val homeDueForReviewTitle = "Pendiente de repaso"
    override val homeReviewNow = "Repasar ahora"
    override fun dueReviewLabel(dueCount: Int) =
        if (dueCount == 1) "1 idea pendiente de repaso" else "$dueCount ideas pendientes de repaso"

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "$sessions ${if (sessions == 1) "sesión" else "sesiones"}",
        "$ideas ${if (ideas == 1) "idea" else "ideas"} asimiladas",
        "$checksAnswered ${if (checksAnswered == 1) "comprobación" else "comprobaciones"} respondidas",
    ).joinToString(" · ")

    override val lastActivityJustNow = "Ahora mismo"
    override fun lastActivityMinutesAgo(minutes: Long) = "Hace $minutes min"
    override fun lastActivityHoursAgo(hours: Long) = "Hace $hours h"
    override fun lastActivityDaysAgo(days: Long) = "Hace $days d"
    override val homeNewSessionSheetTitle = "Nueva sesión de estudio"
    override val homeNewSessionGoalLabel = "¿Qué quieres comprender?"
    override val homeNewSessionGoalPlaceholder = "p. ej., ¿Por qué flota el hielo?"
    override val homeExampleGoals = listOf(
        "¿Por qué flota el hielo?",
        "¿Cómo funcionan las rotaciones AVL?",
    )
    override val homeStartSession = "Iniciar sesión"
    override val sessionStatusCompleted = "Completada"
    override val sessionStatusInProgress = "En curso"
    override val sessionStatusNotStarted = "Sin iniciar"
    override val sessionStatusFormingInquiry = "Formulando consulta"
    override val progressPracticeSession = "Sesión de práctica"
    override fun progressAllStepsDone(total: Int) = "$total de $total pasos completados"
    override fun progressStepOfTotal(step: Int, total: Int) = "Paso $step de $total"
    override val progressNotStarted = "Sin iniciar"
    override val progressFindingStartingPoint = "Buscando tu punto de partida"
    override fun percentFormatted(percent: Int) = "$percent%"

    override val settingsTitle = "Ajustes"
    override val settingsProvidersTitle = "Proveedores de IA y claves"
    override val settingsAppearanceTitle = "Apariencia e idioma"
    override val settingsStudyAndSyncTitle = "Estudio y sincronización"
    override val settingsHubStudyAndSyncTitle = "Estudio, profesor y sincronización"
    override val settingsSavedMessage = "Ajustes guardados"
    override val settingsTokenAdded = "Token añadido"
    override val settingsProviderAdded = "Proveedor añadido"
    override val settingsProviderUpdated = "Proveedor actualizado"
    override val settingsAddAction = "+ Añadir"
    override val settingsSavedKeyFallback = "Clave guardada"
    override val settingsNoProviderConfigured = "Sin proveedor · Toca para añadir"
    override fun settingsSavedCountBadge(count: Int) = "$count guardados"
    override fun settingsProbeLimitLabel(limit: String) = "Límite de sondeo: $limit"
    override val settingsDefaultProbing = "Sondeo predeterminado"
    override val settingsGitHubSyncOff = "Sincronización con GitHub desactivada"
    override fun settingsGitHubSyncingRepo(repo: String) = "Sincronizando $repo"
    override val settingsGitHubConnected = "GitHub conectado"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount tokens"
    override val settingsNoUsageYet = "Sin uso todavía"
    override val settingsCloudAboutTitle = "LearnFarMore Cloud y Acerca de"
    override val settingsCloudAboutBody =
        "¿Quieres LearnFarMore sin gestionar claves API ni sincronización con GitHub? Únete a la lista de espera de Cloud o envía comentarios."
    override val settingsJoinCloudWaitlist = "Unirse a la lista de espera de Cloud"
    override val settingsSourceCode = "Código fuente (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "Las claves API, elecciones de modelo y preferencias de estudio permanecen cifradas localmente en este dispositivo."

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "Compatible con OpenAI"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Déjalo vacío para api.anthropic.com."
        ProviderKind.OPENAI_COMPATIBLE ->
            "Déjalo vacío para api.openai.com, o introduce cualquier URL base HTTPS compatible como https://openrouter.ai/api/v1."
        ProviderKind.GROK -> "Déjalo vacío para api.x.ai."
    }

    override val providersHint =
        "Toca cualquier perfil guardado para cambiar de proveedor al instante. Cada perfil conserva su clave API, modelo, modelo rápido y punto de conexión."
    override val providersEmptyTitle = "Aún no hay proveedores guardados"
    override val providersEmptyBody =
        "Añade un perfil de Anthropic, compatible con OpenAI o Grok para empezar a aprender."
    override val providersActiveProfile = "PERFIL ACTIVO"
    override val providersSavedProfiles = "PERFILES GUARDADOS"
    override val providersAddButton = "Añadir proveedor"
    override val providersRemoveTitle = "¿Quitar perfil de proveedor?"
    override fun providersRemoveBody(titleWithHint: String) =
        "¿Quitar $titleWithHint? Tus otros perfiles guardados permanecerán intactos."
    override fun providersFastModelPrefix(fastModel: String) = "Rápido: $fastModel"
    override val providersEditContentDesc = "Editar proveedor"
    override val providersRemoveContentDesc = "Quitar proveedor"
    override val providerEditorEditTitle = "Editar proveedor"
    override val providerEditorAddTitle = "Añadir proveedor"
    override val providerEditorProfileNameLabel = "Nombre del perfil (opcional)"
    override val providerEditorProfileNamePlaceholder = "p. ej., Anthropic trabajo, Ollama local"
    override val providerEditorApiKeyLabel = "Clave API"
    override val providerEditorApiKeyKeepPlaceholder = "Déjalo vacío para mantener la clave actual"
    override val providerEditorApiKeyOptionalPlaceholder = "Opcional para servidor local compatible con OpenAI"
    override val providerEditorApiKeyPastePlaceholder = "Pega tu clave API"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "Clave actual: $hint · Guardada cifrada en este dispositivo."
    override val providerEditorEncryptedHint = "Guardada cifrada localmente en este dispositivo."
    override val providerEditorModelLabel = "Modelo"
    override val providerEditorFastModelLabel = "Modelo rápido (opcional)"
    override val providerEditorFastModelSupporting =
        "Se usa para resúmenes, extracción de conocimiento y compactación. Déjalo vacío para usar el modelo principal."
    override val providerEditorEndpointLabel = "Punto de conexión (opcional)"
    override val providerEditorSaveChanges = "Guardar cambios"
    override val providerEditorSaveProvider = "Guardar proveedor"
    override val appearanceThemeStyleSection = "Estilo de tema"
    override val appearanceNormalThemeColors = "Colores del tema normal"
    override val appearanceDisplaySection = "Pantalla y tipografía"
    override val appearanceModeLabel = "Modo de apariencia"
    override val appearanceFontSizeLabel = "Tamaño de fuente"
    override val appearanceLanguageSection = "Idioma"
    override val appearanceSelectedThemeContentDesc = "Tema seleccionado"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "$accentName seleccionado"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "Sistema"
        ThemeMode.LIGHT -> "Claro"
        ThemeMode.DARK -> "Oscuro"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Normal"
        ThemeStyle.DIGITAL_ART -> "Arte digital"
        ThemeStyle.SCI_FI -> "Ciencia ficción"
        ThemeStyle.HIGH_CONTRAST -> "Alto contraste"
        ThemeStyle.FOCUS -> "Enfoque"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Estudio cálido · Papel"
        ThemeStyle.DIGITAL_ART -> "Estudio croma · Vibrante"
        ThemeStyle.SCI_FI -> "HUD orbital · Neón"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · Marcado"
        ThemeStyle.FOCUS -> "Enfoque profundo · Pizarra"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "Pacana"
        NormalAccentColor.SAGE_MOSS -> "Salvia"
        NormalAccentColor.OCEAN_SLATE -> "Océano"
        NormalAccentColor.TERRACOTTA_CLAY -> "Terracota"
        NormalAccentColor.AMBER_OCHRE -> "Ocre"
        NormalAccentColor.DEEP_PLUM -> "Ciruela"
        NormalAccentColor.COBALT_INK -> "Cobalto"
        NormalAccentColor.CHARCOAL_STONE -> "Carbón"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "Pequeño"
        FontSizePreset.DEFAULT -> "Predeterminado"
        FontSizePreset.LARGE -> "Grande"
    }

    override val studyPreferencesSection = "Preferencias de estudio"
    override val studyDefaultSessionView = "Vista de sesión predeterminada"
    override val studyProbeLimitFieldLabel = "Límite de preguntas de sondeo (pruebas)"
    override val studyProbeLimitSupporting = "En blanco permite que el profesor decida cuándo termina el sondeo."
    override val studyViewTeacherInstructions = "Ver las instrucciones del profesor"
    override val studyTeacherInstructionsTitle = "Instrucciones del profesor"
    override val studyUsageSection = "Uso entre sesiones"
    override val studyUsageEmpty =
        "Aún no hay solicitudes registradas. El uso de tokens y el ahorro en caché aparecerán tras el próximo turno."

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String {
        val sessionsLabel = "$sessionCount ${if (sessionCount == 1) "sesión" else "sesiones"}"
        return "$totalTokensFormatted en total · $requestsFormatted en $sessionsLabel"
    }

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String {
        val sessionsLabel = "$sessionCount ${if (sessionCount == 1) "sesión" else "sesiones"}"
        return "$requestsFormatted en $sessionsLabel · el proveedor no informó el recuento de tokens"
    }

    override val studyGitHubSyncSection = "Sincronización con GitHub"
    override val studyGitHubSyncDescription =
        "Sube tus chats y tu grafo de aprendizaje a un repositorio de GitHub que elijas. Usa un repositorio privado."
    override fun studyGitHubEnterCode(code: String) = "Introduce el código $code en GitHub."
    override val studyGitHubOpen = "Abrir GitHub"
    override val studyGitHubConnect = "Conectar GitHub"
    override val studyGitHubRepoLabel = "Repositorio (owner/name)"
    override val studyGitHubSaveRepo = "Guardar repositorio"
    override val studyGitHubSyncToggle = "Sincronizar datos de estudio"
    override val studyGitHubSyncNow = "Sincronizar ahora"
    override fun studyGitHubLastSynced(timestamp: String) = "Última sincronización $timestamp"
    override val studyGitHubDisconnect = "Desconectar GitHub"

    override val sessionNotFound = "Esta sesión ya no existe."
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Enfoque"
        SessionDisplayMode.CARDS -> "Tarjetas"
        SessionDisplayMode.CHAT -> "Chat"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Vista enfoque"
        SessionDisplayMode.CARDS -> "Vista tarjetas"
        SessionDisplayMode.CHAT -> "Vista chat"
    }

    override val sessionSwitchViewModeDesc = "Cambiar modo de vista"
    override val sessionBackToRoadmap = "Volver al mapa"
    override val sessionRoadmap = "Mapa"
    override val sessionTrail = "Registro"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "Paso $step de $total: $title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "Completados $done de $total pasos"
    override fun sessionStepOfTotal(step: Int, total: Int) = "Paso $step de $total"
    override val sessionComposerPlaceholder = "Responde o pregunta sobre lo que no esté claro"
    override val sessionYourAnswerLabel = "Tu respuesta"
    override val sessionAddNoteOptional = "Añadir nota (opcional)"
    override val sessionThinkOutLoudOptional = "Piensa en voz alta (opcional)"
    override val sessionHowSureAreYou = "¿Qué tan seguro estás?"
    override val sessionSubmitAnswer = "Enviar respuesta"
    override val dontKnowOption = "No lo sé"
    override val sessionSelectOptionToContinue = "Selecciona una opción para continuar"
    override val sessionThinking = "Pensando…"
    override fun sessionAddedToGraph(statement: String) = "Añadido al grafo: $statement"
    override val sessionCorrectUpper = "CORRECTO"
    override val sessionNotQuiteUpper = "CASI"
    override val sessionWhyUpper = "POR QUÉ"
    override val sessionExplanationUpper = "EXPLICACIÓN"
    override val sessionYourReasoning = "Tu razonamiento"
    override val sessionExpandDetails = "Expandir detalles"
    override val sessionCollapseDetails = "Contraer detalles"
    override val sessionCorrectOptionDesc = "Opción correcta"
    override val sessionSelectedOptionDesc = "Opción seleccionada"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "¿Dónde estás ahora?"
        QuestionPurpose.PREDICT -> "Predecir"
        QuestionPurpose.CHECK -> "Comprobar"
        QuestionPurpose.PRACTICE -> "Practicar"
        QuestionPurpose.PREFERENCE -> "Preferencia"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "Adivinanza"
        Confidence.UNSURE -> "Dudoso"
        Confidence.CONFIDENT -> "Seguro"
    }

    override val feedbackCorrect = "Correcto"
    override fun feedbackDontKnow(rightAnswer: String) = "No pasa nada. La respuesta es: $rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "No del todo. La respuesta correcta es: $rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) =
        "Práctica completada: $passed de $total superadas"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel. Las ideas falladas siguen marcadas como poco firmes en el grafo."
    override fun summarySessionComplete(totalSteps: Int) =
        "Sesión completada: $totalSteps de $totalSteps pasos hechos"
    override fun summaryAnsweredCount(count: Int) =
        "$count ${if (count == 1) "pregunta" else "preguntas"} respondidas"
    override fun summaryIdeasAdded(count: Int) =
        "$count ${if (count == 1) "idea" else "ideas"} añadidas al grafo"
    override fun summaryGuessesWorthPractice(count: Int) =
        "$count ${if (count == 1) "acierto por azar" else "aciertos por azar"}, conviene practicarlos"
    override fun summaryTokenUsage(usageText: String) = "Uso de tokens: $usageText"
    override fun formatRequestCount(requests: Int) =
        "$requests ${if (requests == 1) "solicitud" else "solicitudes"}"
    override fun formatTokensIn(formatted: String) = "$formatted entrada"
    override fun formatTokensOut(formatted: String) = "$formatted salida"
    override fun formatTokensCached(percent: Int) = "$percent% en caché"

    override val lessonAskSideQuestionDesc = "Hacer una pregunta aparte"
    override val lessonExpandHeaderLabel = "Expandir cabecera de lección"
    override fun lessonAnsweredCount(count: Int) = "$count respondidas"
    override val lessonPreparing = "Preparando tu lección…"
    override val lessonContext = "Contexto"
    override val lessonExpanded = "Expandido"
    override val lessonCollapsed = "Contraído"
    override val lessonPreviousCard = "Tarjeta anterior"
    override val lessonNextCard = "Tarjeta siguiente"
    override val tangentTitle = "Pregunta aparte"
    override val tangentSubtitle = "No afecta al progreso de tu lección"
    override val tangentCloseDesc = "Cerrar pregunta aparte"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "Haz una pregunta rápida para aclarar \"$stepTitle\"."
    override val tangentPlaceholder = "Haz una pregunta rápida aparte…"
    override val tangentSendDesc = "Enviar pregunta aparte"
    override fun debriefAttempt(attempt: Int) = "Intento $attempt"
    override val debriefRetryStep = "Reintentar paso"
    override val debriefContinueAnyway = "Continuar de todos modos"
    override val debriefRetrySummary = "Reintentar resumen"
    override val debriefGeneratingSummary = "Generando resumen del paso"
    override val debriefHeld = "Consolidado"
    override val debriefToWatch = "A vigilar"
    override fun debriefIdeasAddedToGraph(count: Int) =
        "$count ${if (count == 1) "idea" else "ideas"} añadidas al Grafo de conocimiento →"
    override fun debriefIdeasAddedToGraphDesc(count: Int) =
        "$count ${if (count == 1) "idea" else "ideas"} añadidas al Grafo de conocimiento"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "Sólido"
        Knowledge.PARTIAL -> "Parcial"
        Knowledge.SHAKY -> "Poco firme"
    }

    override val roadmapChat = "Chat"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done de $total"
    override val roadmapPracticeShakyIdeas = "Practicar ideas poco firmes"
    override val roadmapResume = "Reanudar"
    override val roadmapFinishEarlierFirst = "Termina primero los pasos anteriores"
    override val roadmapFindStartingPoint = "Encuentra tu punto de partida"
    override val roadmapGoalTitle = "Objetivo"
    override val roadmapZoomOutDesc = "Alejar"
    override val roadmapZoomInDesc = "Acercar"
    override val roadmapFit = "Ajustar"
    override val roadmapOneToOne = "1:1"
    override val roadmapResetZoomDesc = "Restablecer zoom al 100 por ciento"
    override val roadmapFitToScreenDesc = "Ajustar mapa a la pantalla"
    override fun roadmapMasteryPercent(percent: Int) = "$percent% dominio"
    override fun roadmapInProgressAttempt(attempt: Int) = "En curso · Intento $attempt"
    override fun roadmapYouPrefix(text: String) = "Tú: $text"
    override fun roadmapQuestionPrefix(text: String) = "P: $text"
    override fun roadmapAnswerPrefix(text: String) = "R: $text"
    override val roadmapReview = "Repasar"
    override val roadmapHideReview = "Ocultar repaso"

    override val graphTitle = "Grafo de conocimiento"
    override val graphResetViewDesc = "Restablecer vista"
    override val graphEmptyTitle = "Aún no hay ideas"
    override val graphEmptyBody =
        "Las ideas que consolides en tus sesiones aparecerán aquí, vinculadas a las ideas de las que parten."
    override val graphTabMap = "Mapa"
    override val graphTabList = "Lista"
    override val graphLegendDesc = "Leyenda: ideas consolidadas, ideas poco firmes, pasos hechos, pasos activos"
    override val graphLegendHeld = "Consolidada"
    override val graphLegendShaky = "Poco firme"
    override val graphLegendDone = "Hecho"
    override val graphLegendActive = "Activo"
    override fun graphStats(nodes: Int, links: Int) = "$nodes nodos • $links enlaces"
    override val graphResetZoomCenterDesc = "Restablecer zoom y centrar grafo"
    override fun graphInspectorEmpty(shownCount: Int) =
        "$shownCount ideas · Toca cualquier nodo para inspeccionar sus premisas y evidencia, o pellizca para hacer zoom."
    override val graphShakyNeedsPractice = "POCO FIRME · NECESITA PRÁCTICA"
    override val graphHeldProposition = "PROPOSICIÓN CONSOLIDADA"
    override val graphLinkedPremises = "Premisas y fundamentos vinculados"
    override fun graphPriorsCount(count: Int) = "$count ${if (count == 1) "previa" else "previas"}"
    override val graphInspectPremiseLabel = "Inspeccionar premisa"
    override fun graphLeadsToConclusions(count: Int) =
        "Lleva a $count ${if (count == 1) "conclusión derivada" else "conclusiones derivadas"}"
    override val graphInspectConclusionLabel = "Inspeccionar conclusión"
    override val graphReasoningChain = "Cadena de razonamiento"
    override val graphInspectIdeaLabel = "Inspeccionar idea"
    override val graphWhyWeThinkYouHoldThis = "Por qué creemos que lo dominas"
    override val graphOpenRelatedSession = "Abrir sesión relacionada"
    override val graphFoundationsOnly = "Solo fundamentos"
    override val graphAllSessions = "Todas las sesiones"
    override val graphFoundation = "Fundamento"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "Fundamento"
        1 -> "Se deduce de 1 idea"
        else -> "Se deduce de $count ideas"
    }

    override val trailTitle = "Lo que piensa el profesor"
    override val trailEmpty =
        "Las notas sobre lo que el profesor cree que sabes, los cambios de plan y tus respuestas aparecerán aquí durante la sesión."
    override val trailTeachersNote = "Nota del profesor"
    override val trailPlanSet = "Plan establecido"
    override val trailStepDone = "Paso completado"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "Paso completado"
        StepStatus.ACTIVE -> "Paso activo"
        StepStatus.PENDING -> "Paso pendiente"
    }
    override val trailWaitingForAnswer = "Esperando tu respuesta"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "Tú: $answer ($confidenceLabel)"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "Punto de partida"
        QuestionPurpose.PREDICT -> "Predicción"
        QuestionPurpose.CHECK -> "Comprobación"
        QuestionPurpose.PRACTICE -> "Práctica"
        QuestionPurpose.PREFERENCE -> "Preferencia"
    }

    override fun a11yRoadmapStart(title: String) = "Inicio: $title"
    override val a11yRoadmapGoal = "Objetivo"
    override fun a11yRoadmapGoalWithTitle(title: String) = "Objetivo: $title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "Paso $step de $total: $title"
    override fun a11yRoadmapStep(title: String) = "Paso: $title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "Completado"
        RoadmapNodeState.CURRENT -> "Actual"
        RoadmapNodeState.OPEN -> "Disponible"
        RoadmapNodeState.LOCKED -> "Bloqueado"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel, $percent% de dominio"

    override fun a11yRoadmapProgress(done: Int, total: Int): String {
        val unit = if (total == 1) "paso" else "pasos"
        return "$done de $total $unit completados"
    }

    override fun a11yStreakCorrect(correct: Int, graded: Int): String {
        val unit = if (graded == 1) "comprobación" else "comprobaciones"
        return "$correct de $graded $unit correctas"
    }

    override fun a11yStreakAnswered(answered: Int): String {
        val unit = if (answered == 1) "pregunta" else "preguntas"
        return "$answered $unit respondidas"
    }

    override fun a11yStreakZeroOfTotal(total: Int): String {
        val unit = if (total == 1) "comprobación" else "comprobaciones"
        return "0 de $total $unit respondidas"
    }

    override val a11yStreakNoChecks = "Sin comprobaciones aún"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "Dominio: $percent%, $knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "Dominio: $percent%"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "Dominio: $knowledgeLabel"
    override val a11yMasteryStepComplete = "Paso completado"
    override val a11yMasteryUnavailable = "Dominio no disponible"
    override val a11yFocusNoCards = "Sin tarjetas"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "Tarjeta $position de $total"

    override fun a11yGraphStats(nodes: Int, links: Int): String {
        val nodeUnit = if (nodes == 1) "nodo" else "nodos"
        val linkUnit = if (links == 1) "enlace" else "enlaces"
        return "$nodes $nodeUnit, $links $linkUnit"
    }

    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val propUnit = if (propositionCount == 1) "idea" else "ideas"
        val planPart = if (planStepCount > 0) {
            val planUnit = if (planStepCount == 1) "paso del plan" else "pasos del plan"
            " y $planStepCount $planUnit"
        } else {
            ""
        }
        return "Mapa del grafo de conocimiento con $propositionCount $propUnit$planPart. Cambia a la vista Lista para explorar todas las ideas."
    }
}
