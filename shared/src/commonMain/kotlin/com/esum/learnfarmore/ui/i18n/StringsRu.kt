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

object StringsRu : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "Назад"
    override val cancel = "Отмена"
    override val close = "Закрыть"
    override val delete = "Удалить"
    override val remove = "Удалить"
    override val retry = "Повторить"
    override val continueLabel = "Продолжить"
    override val done = "Готово"
    override val settings = "Настройки"
    override val openSettings = "Открыть настройки"
    override val send = "Отправить"
    override val copy = "Копировать"
    override val copied = "Скопировано"
    override val codeFallbackLabel = "код"
    override val show = "Показать"
    override val hide = "Скрыть"

    override val onboardingSkip = "Пропустить"
    override val onboardingNext = "Далее"
    override val onboardingBack = "Назад"
    override val onboardingAddApiKey = "Добавить API-ключ"
    override val onboardingPage1Title = "Учитесь через вопросы"
    override val onboardingPage1Body =
        "Укажите, что хотите понять. Преподаватель сначала выяснит, что вы уже знаете, а затем обучит с помощью вопросов. Оценивайте уверенность в каждом ответе, чтобы закреплять шаткие знания."
    override val onboardingPage2Title = "Используйте свой API-ключ"
    override val onboardingPage2Body =
        "Добавьте ключ вашего провайдера моделей в Настройках. Он хранится в зашифрованном виде на устройстве и отправляется только этому провайдеру."
    override val onboardingPage3Title = "Ваши данные остаются на устройстве"
    override val onboardingPage3Body =
        "Сессии и граф знаний сохраняются локально. Они покидают устройство только при включении синхронизации с GitHub, а запросы к моделям идут только к вашему провайдеру."

    override val homePractice = "Практика"
    override val homeGraph = "Граф"
    override val homeNewSession = "Новая сессия"
    override val homeSearchSessions = "Поиск сессий"
    override fun homeNoMatchingSessions(query: String) = "Нет сессий, подходящих под «$query»."
    override val homeDeleteSessionTitle = "Удалить сессию?"
    override val homeDeleteSessionBody =
        "Переписка будет удалена. Добавленные идеи останутся в вашем графе знаний."
    override val homeDeleteSessionContentDesc = "Удалить сессию"
    override val homeSetupTitle = "Подключите модель"
    override val homeSetupBadge = "Нужна настройка"
    override val homeSetupBody =
        "LearnFarMore использует ваш собственный API-ключ. Он хранится зашифрованным на устройстве и отправляется только вашему провайдеру."
    override val homeEmptyTitle = "Что вы хотите понять?"
    override val homeEmptyBody =
        "Начните сессию с цели. Преподаватель сначала определит границу вашего понимания, наметит кратчайший путь и проведёт по каждому шагу рассуждения. Изученное сохранится в графе знаний."
    override val homeEmptyStartButton = "Начать первую сессию"
    override val homeSessionsHeader = "Ваши учебные сессии"
    override val homeDueForReviewTitle = "Пора повторить"
    override val homeReviewNow = "Повторить"
    override fun dueReviewLabel(dueCount: Int) =
        if (dueCount == 1) "1 идея ждёт повторения" else "Идей к повторению: $dueCount"

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "Сессий: $sessions",
        "Идей усвоено: $ideas",
        "Проверок пройдено: $checksAnswered",
    ).joinToString(" · ")

    override val lastActivityJustNow = "Только что"
    override fun lastActivityMinutesAgo(minutes: Long) = "$minutes мин назад"
    override fun lastActivityHoursAgo(hours: Long) = "$hours ч назад"
    override fun lastActivityDaysAgo(days: Long) = "$days дн назад"
    override val homeNewSessionSheetTitle = "Новая учебная сессия"
    override val homeNewSessionGoalLabel = "Что вы хотите понять?"
    override val homeNewSessionGoalPlaceholder = "например, Почему лёд плавает?"
    override val homeExampleGoals = listOf(
        "Почему лёд плавает?",
        "Как работают повороты AVL-дерева?",
    )
    override val homeStartSession = "Начать сессию"
    override val sessionStatusCompleted = "Завершена"
    override val sessionStatusInProgress = "В процессе"
    override val sessionStatusNotStarted = "Не начата"
    override val sessionStatusFormingInquiry = "Определение уровня"
    override val progressPracticeSession = "Практическая сессия"
    override fun progressAllStepsDone(total: Int) = "Выполнено $total из $total шагов"
    override fun progressStepOfTotal(step: Int, total: Int) = "Шаг $step из $total"
    override val progressNotStarted = "Не начата"
    override val progressFindingStartingPoint = "Поиск отправной точки"
    override fun percentFormatted(percent: Int) = "$percent%"

    override val settingsTitle = "Настройки"
    override val settingsProvidersTitle = "Провайдеры ИИ и ключи"
    override val settingsAppearanceTitle = "Оформление и язык"
    override val settingsStudyAndSyncTitle = "Обучение и синхронизация"
    override val settingsHubStudyAndSyncTitle = "Обучение, учитель и синхронизация"
    override val settingsSavedMessage = "Настройки сохранены"
    override val settingsTokenAdded = "Токен добавлен"
    override val settingsProviderAdded = "Провайдер добавлен"
    override val settingsProviderUpdated = "Провайдер обновлён"
    override val settingsAddAction = "+ Добавить"
    override val settingsSavedKeyFallback = "Сохранённый ключ"
    override val settingsNoProviderConfigured = "Провайдер не настроен · Нажмите, чтобы добавить"
    override fun settingsSavedCountBadge(count: Int) = "Сохранено: $count"
    override fun settingsProbeLimitLabel(limit: String) = "Лимит опроса: $limit"
    override val settingsDefaultProbing = "Стандартный опрос"
    override val settingsGitHubSyncOff = "Синхронизация GitHub выкл."
    override fun settingsGitHubSyncingRepo(repo: String) = "Синхронизация $repo"
    override val settingsGitHubConnected = "GitHub подключён"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount токенов"
    override val settingsNoUsageYet = "Пока нет расхода"
    override val settingsCloudAboutTitle = "LearnFarMore Cloud и о приложении"
    override val settingsCloudAboutBody =
        "Хотите использовать LearnFarMore без управления API-ключами и синхронизацией GitHub? Запишитесь в лист ожидания Cloud или оставьте отзыв."
    override val settingsJoinCloudWaitlist = "Лист ожидания Cloud и отзывы"
    override val settingsSourceCode = "Исходный код (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "API-ключи, выбор моделей и настройки обучения хранятся зашифрованными локально на этом устройстве."

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "OpenAI-совместимый"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Оставьте пустым для api.anthropic.com."
        ProviderKind.OPENAI_COMPATIBLE ->
            "Оставьте пустым для api.openai.com или укажите совместимый HTTPS URL, например https://openrouter.ai/api/v1."
        ProviderKind.GROK -> "Оставьте пустым для api.x.ai."
    }

    override val providersHint =
        "Нажмите на любой сохранённый профиль для мгновенного переключения. Каждый профиль хранит свой API-ключ, модель, быструю модель и адрес."
    override val providersEmptyTitle = "Пока нет сохранённых провайдеров"
    override val providersEmptyBody =
        "Добавьте профиль Anthropic, OpenAI-совместимый или Grok, чтобы начать обучение."
    override val providersActiveProfile = "АКТИВНЫЙ ПРОФИЛЬ"
    override val providersSavedProfiles = "СОХРАНЁННЫЕ ПРОФИЛИ"
    override val providersAddButton = "Добавить провайдера"
    override val providersRemoveTitle = "Удалить профиль провайдера?"
    override fun providersRemoveBody(titleWithHint: String) =
        "Удалить $titleWithHint? Остальные сохранённые профили останутся нетронутыми."
    override fun providersFastModelPrefix(fastModel: String) = "Быстрая: $fastModel"
    override val providersEditContentDesc = "Изменить провайдера"
    override val providersRemoveContentDesc = "Удалить провайдера"
    override val providerEditorEditTitle = "Изменить провайдера"
    override val providerEditorAddTitle = "Добавить провайдера"
    override val providerEditorProfileNameLabel = "Название профиля (необязательно)"
    override val providerEditorProfileNamePlaceholder = "например, Рабочий Anthropic, Локальный Ollama"
    override val providerEditorApiKeyLabel = "API-ключ"
    override val providerEditorApiKeyKeepPlaceholder = "Оставьте пустым, чтобы сохранить текущий ключ"
    override val providerEditorApiKeyOptionalPlaceholder = "Необязательно для локального OpenAI-сервера"
    override val providerEditorApiKeyPastePlaceholder = "Вставьте ваш API-ключ"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "Текущий ключ: $hint · Хранится зашифрованным на устройстве."
    override val providerEditorEncryptedHint = "Хранится в зашифрованном виде на этом устройстве."
    override val providerEditorModelLabel = "Модель"
    override val providerEditorFastModelLabel = "Быстрая модель (необязательно)"
    override val providerEditorFastModelSupporting =
        "Используется для итогов, извлечения знаний и сжатия контекста. Оставьте пустым для основной модели."
    override val providerEditorEndpointLabel = "Эндпоинт (необязательно)"
    override val providerEditorSaveChanges = "Сохранить изменения"
    override val providerEditorSaveProvider = "Сохранить провайдера"
    override val appearanceThemeStyleSection = "Стиль темы"
    override val appearanceNormalThemeColors = "Цвета обычной темы"
    override val appearanceDisplaySection = "Экран и типографика"
    override val appearanceModeLabel = "Режим оформления"
    override val appearanceFontSizeLabel = "Размер шрифта"
    override val appearanceLanguageSection = "Язык"
    override val appearanceSelectedThemeContentDesc = "Выбранная тема"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "Выбран цвет: $accentName"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "Системный"
        ThemeMode.LIGHT -> "Светлый"
        ThemeMode.DARK -> "Тёмный"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Обычный"
        ThemeStyle.DIGITAL_ART -> "Цифровое искусство"
        ThemeStyle.SCI_FI -> "Sci-Fi"
        ThemeStyle.HIGH_CONTRAST -> "Высокий контраст"
        ThemeStyle.FOCUS -> "Фокус"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "Тёплая бумага · Спокойный"
        ThemeStyle.DIGITAL_ART -> "Хрома-студия · Яркий"
        ThemeStyle.SCI_FI -> "Орбитальный HUD · Неон"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · Чёткий"
        ThemeStyle.FOCUS -> "Глубокий фокус · Сланец"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "Пекан"
        NormalAccentColor.SAGE_MOSS -> "Шалфей"
        NormalAccentColor.OCEAN_SLATE -> "Океан"
        NormalAccentColor.TERRACOTTA_CLAY -> "Терракота"
        NormalAccentColor.AMBER_OCHRE -> "Охра"
        NormalAccentColor.DEEP_PLUM -> "Слива"
        NormalAccentColor.COBALT_INK -> "Кобальт"
        NormalAccentColor.CHARCOAL_STONE -> "Уголь"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "Мелкий"
        FontSizePreset.DEFAULT -> "Обычный"
        FontSizePreset.LARGE -> "Крупный"
    }

    override val studyPreferencesSection = "Настройки обучения"
    override val studyDefaultSessionView = "Вид сессии по умолчанию"
    override val studyProbeLimitFieldLabel = "Лимит вопросов опроса (тест)"
    override val studyProbeLimitSupporting = "Если пусто, преподаватель сам решит, когда закончить опрос."
    override val studyViewTeacherInstructions = "Посмотреть инструкции преподавателя"
    override val studyTeacherInstructionsTitle = "Инструкции преподавателя"
    override val studyUsageSection = "Расход по сессиям"
    override val studyUsageEmpty =
        "Запросов пока нет. Расход токенов и экономия кэша появятся после следующего ответа."

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String =
        "Всего $totalTokensFormatted · $requestsFormatted за $sessionCount сесс."

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String =
        "$requestsFormatted за $sessionCount сесс. · провайдер не передал число токенов"

    override val studyGitHubSyncSection = "Синхронизация с GitHub"
    override val studyGitHubSyncDescription =
        "Загружает ваши диалоги и граф знаний в выбранный репозиторий GitHub. Используйте приватный репозиторий."
    override fun studyGitHubEnterCode(code: String) = "Введите код $code на GitHub."
    override val studyGitHubOpen = "Открыть GitHub"
    override val studyGitHubConnect = "Подключить GitHub"
    override val studyGitHubRepoLabel = "Репозиторий (owner/name)"
    override val studyGitHubSaveRepo = "Сохранить репозиторий"
    override val studyGitHubSyncToggle = "Синхронизировать данные обучения"
    override val studyGitHubSyncNow = "Синхронизировать сейчас"
    override fun studyGitHubLastSynced(timestamp: String) = "Последняя синхронизация: $timestamp"
    override val studyGitHubDisconnect = "Отключить GitHub"

    override val sessionNotFound = "Эта сессия больше не существует."
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Фокус"
        SessionDisplayMode.CARDS -> "Карточки"
        SessionDisplayMode.CHAT -> "Чат"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "Режим Фокус"
        SessionDisplayMode.CARDS -> "Режим Карточки"
        SessionDisplayMode.CHAT -> "Режим Чат"
    }

    override val sessionSwitchViewModeDesc = "Сменить режим просмотра"
    override val sessionBackToRoadmap = "К маршруту"
    override val sessionRoadmap = "Маршрут"
    override val sessionTrail = "Журнал"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "Шаг $step из $total: $title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "Завершено $done из $total шагов"
    override fun sessionStepOfTotal(step: Int, total: Int) = "Шаг $step из $total"
    override val sessionComposerPlaceholder = "Ответьте или спросите о том, что неясно"
    override val sessionYourAnswerLabel = "Ваш ответ"
    override val sessionAddNoteOptional = "Добавить заметку (необязательно)"
    override val sessionThinkOutLoudOptional = "Рассуждение вслух (необязательно)"
    override val sessionHowSureAreYou = "Насколько вы уверены?"
    override val sessionSubmitAnswer = "Отправить ответ"
    override val dontKnowOption = "Не знаю"
    override val sessionSelectOptionToContinue = "Выберите вариант, чтобы продолжить"
    override val sessionThinking = "Думает…"
    override fun sessionAddedToGraph(statement: String) = "Добавлено в граф: $statement"
    override val sessionCorrectUpper = "ВЕРНО"
    override val sessionNotQuiteUpper = "НЕ СОВСЕМ"
    override val sessionWhyUpper = "ПОЧЕМУ"
    override val sessionExplanationUpper = "ОБЪЯСНЕНИЕ"
    override val sessionYourReasoning = "Ваши рассуждения"
    override val sessionExpandDetails = "Развернуть детали"
    override val sessionCollapseDetails = "Свернуть детали"
    override val sessionCorrectOptionDesc = "Правильный вариант"
    override val sessionSelectedOptionDesc = "Выбранный вариант"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "С чего начнём?"
        QuestionPurpose.PREDICT -> "Прогноз"
        QuestionPurpose.CHECK -> "Проверка"
        QuestionPurpose.PRACTICE -> "Практика"
        QuestionPurpose.PREFERENCE -> "Выбор"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "Наугад"
        Confidence.UNSURE -> "Не уверен"
        Confidence.CONFIDENT -> "Уверен"
    }

    override val feedbackCorrect = "Верно"
    override fun feedbackDontKnow(rightAnswer: String) = "Ничего страшного. Правильный ответ: $rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "Не совсем. Правильный ответ: $rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) =
        "Практика завершена: пройдено $passed из $total"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel. Ошибочные идеи остаются отмеченными как шаткие на графе."
    override fun summarySessionComplete(totalSteps: Int) =
        "Сессия завершена: выполнено $totalSteps из $totalSteps шагов"
    override fun summaryAnsweredCount(count: Int) = "Ответов на вопросы: $count"
    override fun summaryIdeasAdded(count: Int) = "Идей добавлено в граф: $count"
    override fun summaryGuessesWorthPractice(count: Int) = "Угадано случайно: $count — стоит попрактиковать"
    override fun summaryTokenUsage(usageText: String) = "Расход токенов: $usageText"
    override fun formatRequestCount(requests: Int) = "запросов: $requests"
    override fun formatTokensIn(formatted: String) = "$formatted вх."
    override fun formatTokensOut(formatted: String) = "$formatted исх."
    override fun formatTokensCached(percent: Int) = "$percent% кэш"

    override val lessonAskSideQuestionDesc = "Задать побочный вопрос"
    override val lessonExpandHeaderLabel = "Развернуть заголовок урока"
    override fun lessonAnsweredCount(count: Int) = "ответов: $count"
    override val lessonPreparing = "Подготовка урока…"
    override val lessonContext = "Контекст"
    override val lessonExpanded = "Развёрнуто"
    override val lessonCollapsed = "Свёрнуто"
    override val lessonPreviousCard = "Предыдущая карточка"
    override val lessonNextCard = "Следующая карточка"
    override val tangentTitle = "Побочный вопрос"
    override val tangentSubtitle = "Не влияет на прогресс урока"
    override val tangentCloseDesc = "Закрыть побочный вопрос"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "Задайте короткий уточняющий вопрос по теме «$stepTitle»."
    override val tangentPlaceholder = "Задайте быстрый вопрос…"
    override val tangentSendDesc = "Отправить побочный вопрос"
    override fun debriefAttempt(attempt: Int) = "Попытка $attempt"
    override val debriefRetryStep = "Повторить шаг"
    override val debriefContinueAnyway = "Всё равно продолжить"
    override val debriefRetrySummary = "Повторить сводку"
    override val debriefGeneratingSummary = "Создание сводки шага"
    override val debriefHeld = "Усвоено"
    override val debriefToWatch = "Обратить внимание"
    override fun debriefIdeasAddedToGraph(count: Int) =
        "В граф знаний добавлено идей: $count →"
    override fun debriefIdeasAddedToGraphDesc(count: Int) =
        "В граф знаний добавлено идей: $count"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "Твёрдо"
        Knowledge.PARTIAL -> "Частично"
        Knowledge.SHAKY -> "Шатко"
    }

    override val roadmapChat = "Чат"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done из $total"
    override val roadmapPracticeShakyIdeas = "Повторить шаткие идеи"
    override val roadmapResume = "Продолжить"
    override val roadmapFinishEarlierFirst = "Сначала завершите предыдущие шаги"
    override val roadmapFindStartingPoint = "Найдите отправную точку"
    override val roadmapGoalTitle = "Цель"
    override val roadmapZoomOutDesc = "Уменьшить"
    override val roadmapZoomInDesc = "Увеличить"
    override val roadmapFit = "Вписать"
    override val roadmapOneToOne = "1:1"
    override val roadmapResetZoomDesc = "Сбросить масштаб до 100 процентов"
    override val roadmapFitToScreenDesc = "Вписать маршрут в экран"
    override fun roadmapMasteryPercent(percent: Int) = "Освоение: $percent%"
    override fun roadmapInProgressAttempt(attempt: Int) = "В процессе · Попытка $attempt"
    override fun roadmapYouPrefix(text: String) = "Вы: $text"
    override fun roadmapQuestionPrefix(text: String) = "В: $text"
    override fun roadmapAnswerPrefix(text: String) = "О: $text"
    override val roadmapReview = "Обзор"
    override val roadmapHideReview = "Скрыть обзор"

    override val graphTitle = "Граф знаний"
    override val graphResetViewDesc = "Сбросить вид"
    override val graphEmptyTitle = "Пока нет идей"
    override val graphEmptyBody =
        "Идеи, которые вы усваиваете на сессиях, появятся здесь и свяжутся с теми, из которых они следуют."
    override val graphTabMap = "Карта"
    override val graphTabList = "Список"
    override val graphLegendDesc = "Легенда: усвоенные идеи, шаткие идеи, выполненные шаги, активные шаги"
    override val graphLegendHeld = "Усвоено"
    override val graphLegendShaky = "Шатко"
    override val graphLegendDone = "Готово"
    override val graphLegendActive = "Активно"
    override fun graphStats(nodes: Int, links: Int) = "Узлов: $nodes • Связей: $links"
    override val graphResetZoomCenterDesc = "Сбросить масштаб и центрировать граф"
    override fun graphInspectorEmpty(shownCount: Int) =
        "Идей: $shownCount · Нажмите на узел, чтобы увидеть предпосылки и доказательства, или сведите пальцы для масштаба."
    override val graphShakyNeedsPractice = "ШАТКО · НУЖНА ПРАКТИКА"
    override val graphHeldProposition = "УСВОЕННОЕ УТВЕРЖДЕНИЕ"
    override val graphLinkedPremises = "Связанные предпосылки и основы"
    override fun graphPriorsCount(count: Int) = "предпосылок: $count"
    override val graphInspectPremiseLabel = "Открыть предпосылку"
    override fun graphLeadsToConclusions(count: Int) = "Ведёт к выводам: $count"
    override val graphInspectConclusionLabel = "Открыть вывод"
    override val graphReasoningChain = "Цепочка рассуждений"
    override val graphInspectIdeaLabel = "Открыть идею"
    override val graphWhyWeThinkYouHoldThis = "Почему мы считаем, что вы это знаете"
    override val graphOpenRelatedSession = "Открыть связанную сессию"
    override val graphFoundationsOnly = "Только основы"
    override val graphAllSessions = "Все сессии"
    override val graphFoundation = "Основа"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "Основа"
        else -> "Следует из идей: $count"
    }

    override val trailTitle = "Мнение преподавателя"
    override val trailEmpty =
        "Заметки о том, что преподаватель думает о вашем уровне, изменения плана и ваши ответы появляются здесь по ходу сессии."
    override val trailTeachersNote = "Заметка преподавателя"
    override val trailPlanSet = "План составлен"
    override val trailStepDone = "Шаг выполнен"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "Шаг выполнен"
        StepStatus.ACTIVE -> "Шаг активен"
        StepStatus.PENDING -> "Шаг в ожидании"
    }
    override val trailWaitingForAnswer = "Ожидание вашего ответа"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "Вы: $answer ($confidenceLabel)"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "Отправная точка"
        QuestionPurpose.PREDICT -> "Прогноз"
        QuestionPurpose.CHECK -> "Проверка"
        QuestionPurpose.PRACTICE -> "Практика"
        QuestionPurpose.PREFERENCE -> "Выбор"
    }

    override fun a11yRoadmapStart(title: String) = "Старт: $title"
    override val a11yRoadmapGoal = "Цель"
    override fun a11yRoadmapGoalWithTitle(title: String) = "Цель: $title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "Шаг $step из $total: $title"
    override fun a11yRoadmapStep(title: String) = "Шаг: $title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "Завершён"
        RoadmapNodeState.CURRENT -> "Текущий"
        RoadmapNodeState.OPEN -> "Доступен"
        RoadmapNodeState.LOCKED -> "Заблокирован"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel, освоение $percent%"

    override fun a11yRoadmapProgress(done: Int, total: Int) =
        "Выполнено $done из $total шагов"

    override fun a11yStreakCorrect(correct: Int, graded: Int) =
        "Верно $correct из $graded проверок"

    override fun a11yStreakAnswered(answered: Int) = "Ответов на вопросы: $answered"
    override fun a11yStreakZeroOfTotal(total: Int) = "0 из $total проверок пройдено"
    override val a11yStreakNoChecks = "Проверок пока нет"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "Освоение: $percent%, $knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "Освоение: $percent%"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "Освоение: $knowledgeLabel"
    override val a11yMasteryStepComplete = "Шаг завершён"
    override val a11yMasteryUnavailable = "Освоение недоступно"
    override val a11yFocusNoCards = "Нет карточек"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "Карточка $position из $total"
    override fun a11yGraphStats(nodes: Int, links: Int) = "Узлов: $nodes, связей: $links"
    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val planPart = if (planStepCount > 0) " и шагов плана: $planStepCount" else ""
        return "Карта графа знаний: идей $propositionCount$planPart. Переключитесь на список, чтобы просмотреть все идеи."
    }
}
