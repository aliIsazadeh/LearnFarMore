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

object StringsFa : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "بازگشت"
    override val cancel = "لغو"
    override val close = "بستن"
    override val delete = "حذف"
    override val remove = "حذف"
    override val retry = "تلاش مجدد"
    override val continueLabel = "ادامه"
    override val done = "انجام شد"
    override val settings = "تنظیمات"
    override val openSettings = "باز کردن تنظیمات"
    override val send = "ارسال"
    override val copy = "کپی"
    override val copied = "کپی شد"
    override val codeFallbackLabel = "کد"
    override val show = "نمایش"
    override val hide = "پنهان"

    override val onboardingSkip = "رد کردن"
    override val onboardingNext = "بعدی"
    override val onboardingBack = "قبلی"
    override val onboardingAddApiKey = "افزودن کلید API"
    override val onboardingPage1Title = "یادگیری با پرسش و پاسخ"
    override val onboardingPage1Body =
        "موضوعی را که می‌خواهید درک کنید بنویسید. معلم ابتدا می‌سنجد چه چیزهایی را از قبل می‌دانید، سپس با پرسش‌های هدفمند آموزش می‌دهد. میزان اطمینان هر پاسخ را مشخص کنید تا مفاهیم ناپایدار دوباره تمرین شوند."
    override val onboardingPage2Title = "کلید API خودتان را بیاورید"
    override val onboardingPage2Body =
        "کلید ارائه‌دهنده مدل خود را در تنظیمات وارد کنید. این کلید به‌صورت رمزنگاری‌شده روی دستگاه ذخیره می‌شود و فقط به همان ارائه‌دهنده ارسال می‌گردد."
    override val onboardingPage3Title = "داده‌های شما روی دستگاه می‌ماند"
    override val onboardingPage3Body =
        "جلسات و گراف دانش شما به‌صورت محلی ذخیره می‌شوند. تنها در صورت فعال کردن همگام‌سازی GitHub از دستگاه خارج می‌شوند و تماس‌های مدل فقط به ارائه‌دهنده شما ارسال می‌گردد."

    override val homePractice = "تمرین"
    override val homeGraph = "گراف"
    override val homeNewSession = "جلسه جدید"
    override val homeSearchSessions = "جستجوی جلسات"
    override fun homeNoMatchingSessions(query: String) = "هیچ جلسه‌ای با «$query» مطابقت ندارد."
    override val homeDeleteSessionTitle = "جلسه حذف شود؟"
    override val homeDeleteSessionBody =
        "گفتگو حذف می‌شود، اما ایده‌هایی که اضافه کرده در گراف دانش شما باقی می‌مانند."
    override val homeDeleteSessionContentDesc = "حذف جلسه"
    override val homeSetupTitle = "اتصال یک مدل"
    override val homeSetupBadge = "نیاز به راه‌اندازی"
    override val homeSetupBody =
        "LearnFarMore از کلید API شخصی شما استفاده می‌کند. کلید به‌صورت رمزنگاری‌شده روی دستگاه ذخیره شده و فقط به ارائه‌دهنده شما ارسال می‌شود."
    override val homeEmptyTitle = "چه چیزی می‌خواهید یاد بگیرید؟"
    override val homeEmptyBody =
        "یک جلسه با هدف مشخص شروع کنید. معلم ابتدا مرز درک فعلی شما را پیدا می‌کند، کوتاه‌ترین مسیر را می‌چیند، و سپس گام‌به‌گام آموزش می‌دهد و هر گام را می‌سنجد. آموخته‌های شما در گراف دانش ذخیره می‌شود."
    override val homeEmptyStartButton = "شروع اولین جلسه"
    override val homeSessionsHeader = "جلسات مطالعه شما"
    override val homeDueForReviewTitle = "آماده مرور"
    override val homeReviewNow = "مرور کنید"
    override fun dueReviewLabel(dueCount: Int) =
        if (dueCount == 1) "۱ ایده آماده مرور است" else "$dueCount ایده آماده مرور هستند"

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "$sessions جلسه",
        "$ideas ایده ثبت‌شده",
        "$checksAnswered آزمون پاسخ‌داده‌شده",
    ).joinToString(" · ")

    override val lastActivityJustNow = "هم‌اکنون"
    override fun lastActivityMinutesAgo(minutes: Long) = "$minutes دقیقه پیش"
    override fun lastActivityHoursAgo(hours: Long) = "$hours ساعت پیش"
    override fun lastActivityDaysAgo(days: Long) = "$days روز پیش"
    override val homeNewSessionSheetTitle = "جلسه مطالعه جدید"
    override val homeNewSessionGoalLabel = "چه چیزی می‌خواهید یاد بگیرید؟"
    override val homeNewSessionGoalPlaceholder = "مثلاً چرا یخ روی آب شناور می‌ماند؟"
    override val homeExampleGoals = listOf(
        "چرا یخ روی آب شناور می‌ماند؟",
        "چرخش‌های درخت AVL چگونه کار می‌کنند؟",
    )
    override val homeStartSession = "شروع جلسه"
    override val sessionStatusCompleted = "تکمیل‌شده"
    override val sessionStatusInProgress = "در حال انجام"
    override val sessionStatusNotStarted = "شروع‌نشده"
    override val sessionStatusFormingInquiry = "در حال شکل‌گیری پرسش"
    override val progressPracticeSession = "جلسه تمرین"
    override fun progressAllStepsDone(total: Int) = "$total از $total گام انجام شد"
    override fun progressStepOfTotal(step: Int, total: Int) = "گام $step از $total"
    override val progressNotStarted = "شروع‌نشده"
    override val progressFindingStartingPoint = "در حال یافتن نقطه شروع"
    override fun percentFormatted(percent: Int) = "$percent٪"

    override val settingsTitle = "تنظیمات"
    override val settingsProvidersTitle = "ارائه‌دهندگان هوش مصنوعی و کلیدها"
    override val settingsAppearanceTitle = "ظاهر و زبان"
    override val settingsStudyAndSyncTitle = "مطالعه و همگام‌سازی"
    override val settingsHubStudyAndSyncTitle = "مطالعه، معلم و همگام‌سازی"
    override val settingsSavedMessage = "تنظیمات ذخیره شد"
    override val settingsTokenAdded = "توکن اضافه شد"
    override val settingsProviderAdded = "ارائه‌دهنده اضافه شد"
    override val settingsProviderUpdated = "ارائه‌دهنده به‌روزرسانی شد"
    override val settingsAddAction = "+ افزودن"
    override val settingsSavedKeyFallback = "کلید ذخیره‌شده"
    override val settingsNoProviderConfigured = "ارائه‌دهنده‌ای تنظیم نشده · برای افزودن لمس کنید"
    override fun settingsSavedCountBadge(count: Int) = "$count ذخیره‌شده"
    override fun settingsProbeLimitLabel(limit: String) = "محدودیت سنجش: $limit"
    override val settingsDefaultProbing = "سنجش پیش‌فرض"
    override val settingsGitHubSyncOff = "همگام‌سازی GitHub خاموش"
    override fun settingsGitHubSyncingRepo(repo: String) = "در حال همگام‌سازی $repo"
    override val settingsGitHubConnected = "GitHub متصل است"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount توکن"
    override val settingsNoUsageYet = "هنوز مصرفی ثبت نشده"
    override val settingsCloudAboutTitle = "ابری LearnFarMore و درباره"
    override val settingsCloudAboutBody =
        "می‌خواهید بدون مدیریت کلید API یا همگام‌سازی GitHub از LearnFarMore استفاده کنید؟ به فهرست انتظار نسخه ابری بپیوندید یا بازخورد بدهید."
    override val settingsJoinCloudWaitlist = "عضویت در فهرست انتظار ابری و بازخورد"
    override val settingsSourceCode = "کد منبع (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "کلیدهای API، انتخاب مدل‌ها و ترجیحات مطالعه به‌صورت رمزنگاری‌شده روی دستگاه شما باقی می‌مانند."

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "سازگار با OpenAI"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "برای api.anthropic.com خالی بگذارید."
        ProviderKind.OPENAI_COMPATIBLE ->
            "برای api.openai.com خالی بگذارید یا نشانی پایه HTTPS سازگار مانند https://openrouter.ai/api/v1 وارد کنید."
        ProviderKind.GROK -> "برای api.x.ai خالی بگذارید."
    }

    override val providersHint =
        "برای تغییر فوری ارائه‌دهنده، روی هر پروفایل ذخیره‌شده ضربه بزنید. هر پروفایل کلید API، مدل، مدل سریع و نشانی اختصاصی خود را نگه می‌دارد."
    override val providersEmptyTitle = "هنوز ارائه‌دهنده‌ای ذخیره نشده"
    override val providersEmptyBody =
        "برای شروع یادگیری یک پروفایل Anthropic، سازگار با OpenAI یا Grok اضافه کنید."
    override val providersActiveProfile = "پروفایل فعال"
    override val providersSavedProfiles = "پروفایل‌های ذخیره‌شده"
    override val providersAddButton = "افزودن ارائه‌دهنده"
    override val providersRemoveTitle = "پروفایل ارائه‌دهنده حذف شود؟"
    override fun providersRemoveBody(titleWithHint: String) =
        "پروفایل $titleWithHint حذف شود؟ سایر پروفایل‌های ذخیره‌شده دست‌نخورده می‌مانند."
    override fun providersFastModelPrefix(fastModel: String) = "سریع: $fastModel"
    override val providersEditContentDesc = "ویرایش ارائه‌دهنده"
    override val providersRemoveContentDesc = "حذف ارائه‌دهنده"
    override val providerEditorEditTitle = "ویرایش ارائه‌دهنده"
    override val providerEditorAddTitle = "افزودن ارائه‌دهنده"
    override val providerEditorProfileNameLabel = "نام پروفایل (اختیاری)"
    override val providerEditorProfileNamePlaceholder = "مثلاً Anthropic کاری، Ollama محلی"
    override val providerEditorApiKeyLabel = "کلید API"
    override val providerEditorApiKeyKeepPlaceholder = "برای حفظ کلید فعلی خالی بگذارید"
    override val providerEditorApiKeyOptionalPlaceholder = "برای سرور محلی سازگار با OpenAI اختیاری است"
    override val providerEditorApiKeyPastePlaceholder = "کلید API خود را جای‌گذاری کنید"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "کلید فعلی: $hint · به‌صورت رمزنگاری‌شده روی دستگاه ذخیره شده است."
    override val providerEditorEncryptedHint = "به‌صورت رمزنگاری‌شده روی این دستگاه ذخیره می‌شود."
    override val providerEditorModelLabel = "مدل"
    override val providerEditorFastModelLabel = "مدل سریع (اختیاری)"
    override val providerEditorFastModelSupporting =
        "برای جمع‌بندی، استخراج دانش و فشرده‌سازی استفاده می‌شود. برای استفاده از مدل اصلی خالی بگذارید."
    override val providerEditorEndpointLabel = "نشانی سرویس (اختیاری)"
    override val providerEditorSaveChanges = "ذخیره تغییرات"
    override val providerEditorSaveProvider = "ذخیره ارائه‌دهنده"
    override val appearanceThemeStyleSection = "سبک پوسته"
    override val appearanceNormalThemeColors = "رنگ‌های پوسته عادی"
    override val appearanceDisplaySection = "نمایش و تایپوگرافی"
    override val appearanceModeLabel = "حالت نمایش"
    override val appearanceFontSizeLabel = "اندازه قلم"
    override val appearanceLanguageSection = "زبان"
    override val appearanceSelectedThemeContentDesc = "پوسته انتخاب‌شده"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "$accentName انتخاب شد"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "سیستم"
        ThemeMode.LIGHT -> "روشن"
        ThemeMode.DARK -> "تیره"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "عادی"
        ThemeStyle.DIGITAL_ART -> "هنر دیجیتال"
        ThemeStyle.SCI_FI -> "علمی-تخیلی"
        ThemeStyle.HIGH_CONTRAST -> "کنتراست بالا"
        ThemeStyle.FOCUS -> "تمرکز"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "مطالعه خاکی · کاغذ گرم"
        ThemeStyle.DIGITAL_ART -> "استودیو رنگ · پرطراوت"
        ThemeStyle.SCI_FI -> "نمایشگر مداری · نئون"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · خوانا و پررنگ"
        ThemeStyle.FOCUS -> "تمرکز عمیق · آرامش‌بخش"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "گردویی"
        NormalAccentColor.SAGE_MOSS -> "مریم‌گلی"
        NormalAccentColor.OCEAN_SLATE -> "اقیانوسی"
        NormalAccentColor.TERRACOTTA_CLAY -> "سفالی"
        NormalAccentColor.AMBER_OCHRE -> "کهربایی"
        NormalAccentColor.DEEP_PLUM -> "آلویی"
        NormalAccentColor.COBALT_INK -> "کبالت"
        NormalAccentColor.CHARCOAL_STONE -> "ذغالی"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "کوچک"
        FontSizePreset.DEFAULT -> "پیش‌فرض"
        FontSizePreset.LARGE -> "بزرگ"
    }

    override val studyPreferencesSection = "ترجیحات مطالعه"
    override val studyDefaultSessionView = "نمای پیش‌فرض جلسه"
    override val studyProbeLimitFieldLabel = "محدودیت پرسش‌های سنجش (آزمایشی)"
    override val studyProbeLimitSupporting = "خالی گذاشتن اجازه می‌دهد معلم زمان پایان سنجش را تعیین کند."
    override val studyViewTeacherInstructions = "مشاهده دستورالعمل‌های معلم"
    override val studyTeacherInstructionsTitle = "دستورالعمل‌های معلم"
    override val studyUsageSection = "مصرف در جلسات"
    override val studyUsageEmpty =
        "هنوز درخواستی ثبت نشده است. آمار مصرف توکن و صرفه‌جویی کش پس از نوبت بعدی معلم نمایش داده می‌شود."

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String =
        "مجموع $totalTokensFormatted · $requestsFormatted در $sessionCount جلسه"

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String =
        "$requestsFormatted در $sessionCount جلسه · تعداد توکن توسط ارائه‌دهنده گزارش نشده است"

    override val studyGitHubSyncSection = "همگام‌سازی GitHub"
    override val studyGitHubSyncDescription =
        "گفتگوها و گراف یادگیری شما را در مخزن GitHub دلخواهتان بارگذاری می‌کند. از یک مخزن خصوصی استفاده کنید."
    override fun studyGitHubEnterCode(code: String) = "کد $code را در GitHub وارد کنید."
    override val studyGitHubOpen = "باز کردن GitHub"
    override val studyGitHubConnect = "اتصال به GitHub"
    override val studyGitHubRepoLabel = "مخزن (owner/name)"
    override val studyGitHubSaveRepo = "ذخیره مخزن"
    override val studyGitHubSyncToggle = "همگام‌سازی داده‌های یادگیری"
    override val studyGitHubSyncNow = "همگام‌سازی اکنون"
    override fun studyGitHubLastSynced(timestamp: String) = "آخرین همگام‌سازی $timestamp"
    override val studyGitHubDisconnect = "قطع اتصال GitHub"

    override val sessionNotFound = "این جلسه دیگر وجود ندارد."
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "تمرکز"
        SessionDisplayMode.CARDS -> "کارت‌ها"
        SessionDisplayMode.CHAT -> "گفتگو"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "نمای تمرکز"
        SessionDisplayMode.CARDS -> "نمای کارت‌ها"
        SessionDisplayMode.CHAT -> "نمای گفتگو"
    }

    override val sessionSwitchViewModeDesc = "تغییر حالت نمایش"
    override val sessionBackToRoadmap = "بازگشت به نقشه راه"
    override val sessionRoadmap = "نقشه راه"
    override val sessionTrail = "مسیر"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "گام $step از $total: $title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "$done از $total گام تکمیل شد"
    override fun sessionStepOfTotal(step: Int, total: Int) = "گام $step از $total"
    override val sessionComposerPlaceholder = "پاسخ دهید یا درباره موارد نامفهوم بپرسید"
    override val sessionYourAnswerLabel = "پاسخ شما"
    override val sessionAddNoteOptional = "افزودن یادداشت (اختیاری)"
    override val sessionThinkOutLoudOptional = "فکر خود را بنویسید (اختیاری)"
    override val sessionHowSureAreYou = "چقدر مطمئن هستید؟"
    override val sessionSubmitAnswer = "ثبت پاسخ"
    override val dontKnowOption = "نمی‌دانم"
    override val sessionSelectOptionToContinue = "برای ادامه یک گزینه را انتخاب کنید"
    override val sessionThinking = "در حال فکر کردن…"
    override fun sessionAddedToGraph(statement: String) = "به گراف اضافه شد: $statement"
    override val sessionCorrectUpper = "درست"
    override val sessionNotQuiteUpper = "نه کاملاً"
    override val sessionWhyUpper = "چرا"
    override val sessionExplanationUpper = "توضیح"
    override val sessionYourReasoning = "استدلال شما"
    override val sessionExpandDetails = "گشودن جزئیات"
    override val sessionCollapseDetails = "بستن جزئیات"
    override val sessionCorrectOptionDesc = "گزینه درست"
    override val sessionSelectedOptionDesc = "گزینه انتخاب‌شده"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "الان کجا هستید؟"
        QuestionPurpose.PREDICT -> "پیش‌بینی"
        QuestionPurpose.CHECK -> "سنجش"
        QuestionPurpose.PRACTICE -> "تمرین"
        QuestionPurpose.PREFERENCE -> "ترجیح"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "حدس"
        Confidence.UNSURE -> "مردد"
        Confidence.CONFIDENT -> "مطمئن"
    }

    override val feedbackCorrect = "درست است"
    override fun feedbackDontKnow(rightAnswer: String) = "اشکالی ندارد. پاسخ درست: $rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "نه کاملاً. پاسخ درست: $rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) =
        "تمرین کامل شد: $passed از $total موفق"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel. ایده‌های ناموفق در گراف به‌عنوان ناپایدار باقی می‌مانند."
    override fun summarySessionComplete(totalSteps: Int) =
        "جلسه کامل شد: $totalSteps از $totalSteps گام انجام شد"
    override fun summaryAnsweredCount(count: Int) = "$count پرسش پاسخ داده شد"
    override fun summaryIdeasAdded(count: Int) = "$count ایده به گراف اضافه شد"
    override fun summaryGuessesWorthPractice(count: Int) = "$count حدس، ارزشمند برای تمرین دوباره"
    override fun summaryTokenUsage(usageText: String) = "مصرف توکن: $usageText"
    override fun formatRequestCount(requests: Int) = "$requests درخواست"
    override fun formatTokensIn(formatted: String) = "$formatted ورودی"
    override fun formatTokensOut(formatted: String) = "$formatted خروجی"
    override fun formatTokensCached(percent: Int) = "$percent٪ کش‌شده"

    override val lessonAskSideQuestionDesc = "پرسش جانبی"
    override val lessonExpandHeaderLabel = "باز کردن سربرگ درس"
    override fun lessonAnsweredCount(count: Int) = "$count پاسخ‌داده‌شده"
    override val lessonPreparing = "در حال آماده‌سازی درس…"
    override val lessonContext = "زمینه"
    override val lessonExpanded = "بازشده"
    override val lessonCollapsed = "جمع‌شده"
    override val lessonPreviousCard = "کارت قبلی"
    override val lessonNextCard = "کارت بعدی"
    override val tangentTitle = "پرسش جانبی"
    override val tangentSubtitle = "بر پیشرفت درس شما تأثیری ندارد"
    override val tangentCloseDesc = "بستن پرسش جانبی"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "یک پرسش کوتاه برای روشن شدن «$stepTitle» بپرسید."
    override val tangentPlaceholder = "یک پرسش جانبی کوتاه بپرسید…"
    override val tangentSendDesc = "ارسال پرسش جانبی"
    override fun debriefAttempt(attempt: Int) = "تلاش $attempt"
    override val debriefRetryStep = "تکرار گام"
    override val debriefContinueAnyway = "ادامه به هر حال"
    override val debriefRetrySummary = "تلاش مجدد برای خلاصه"
    override val debriefGeneratingSummary = "در حال ساخت خلاصه گام"
    override val debriefHeld = "آموخته‌شده"
    override val debriefToWatch = "نیازمند توجه"
    override fun debriefIdeasAddedToGraph(count: Int) = "$count ایده به گراف دانش اضافه شد ←"
    override fun debriefIdeasAddedToGraphDesc(count: Int) = "$count ایده به گراف دانش اضافه شد"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "محکم"
        Knowledge.PARTIAL -> "نسبی"
        Knowledge.SHAKY -> "ناپایدار"
    }

    override val roadmapChat = "گفتگو"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done از $total"
    override val roadmapPracticeShakyIdeas = "تمرین ایده‌های ناپایدار"
    override val roadmapResume = "ادامه دادن"
    override val roadmapFinishEarlierFirst = "ابتدا گام‌های قبلی را به پایان برسانید"
    override val roadmapFindStartingPoint = "نقطه شروع خود را پیدا کنید"
    override val roadmapGoalTitle = "هدف"
    override val roadmapZoomOutDesc = "کوچک‌نمایی"
    override val roadmapZoomInDesc = "بزرگ‌نمایی"
    override val roadmapFit = "تنظیم"
    override val roadmapOneToOne = "۱:۱"
    override val roadmapResetZoomDesc = "بازنشانی بزرگ‌نمایی به ۱۰۰ درصد"
    override val roadmapFitToScreenDesc = "تنظیم نقشه راه در صفحه"
    override fun roadmapMasteryPercent(percent: Int) = "$percent٪ تسلط"
    override fun roadmapInProgressAttempt(attempt: Int) = "در حال انجام · تلاش $attempt"
    override fun roadmapYouPrefix(text: String) = "شما: $text"
    override fun roadmapQuestionPrefix(text: String) = "پرسش: $text"
    override fun roadmapAnswerPrefix(text: String) = "پاسخ: $text"
    override val roadmapReview = "مرور"
    override val roadmapHideReview = "پنهان کردن مرور"

    override val graphTitle = "گراف دانش"
    override val graphResetViewDesc = "بازنشانی نما"
    override val graphEmptyTitle = "هنوز ایده‌ای نیست"
    override val graphEmptyBody =
        "ایده‌هایی که در جلسات خود می‌آموزید اینجا نمایش داده می‌شوند و به ایده‌های پیش‌نیازشان متصل می‌گردند."
    override val graphTabMap = "نقشه"
    override val graphTabList = "فهرست"
    override val graphLegendDesc = "راهنما: ایده‌های آموخته‌شده، ایده‌های ناپایدار، گام‌های انجام‌شده، گام‌های فعال"
    override val graphLegendHeld = "آموخته‌شده"
    override val graphLegendShaky = "ناپایدار"
    override val graphLegendDone = "انجام‌شده"
    override val graphLegendActive = "فعال"
    override fun graphStats(nodes: Int, links: Int) = "$nodes گره • $links پیوند"
    override val graphResetZoomCenterDesc = "بازنشانی بزرگ‌نمایی و مرکز گراف"
    override fun graphInspectorEmpty(shownCount: Int) =
        "$shownCount ایده · برای بررسی پیش‌نیازها و شواهد روی هر گره ضربه بزنید یا برای بزرگ‌نمایی دو انگشت را باز کنید."
    override val graphShakyNeedsPractice = "ناپایدار · نیازمند تمرین"
    override val graphHeldProposition = "گزاره آموخته‌شده"
    override val graphLinkedPremises = "پیش‌نیازها و پایه‌های مرتبط"
    override fun graphPriorsCount(count: Int) = "$count پیش‌نیاز"
    override val graphInspectPremiseLabel = "بررسی پیش‌نیاز"
    override fun graphLeadsToConclusions(count: Int) = "منجر به $count نتیجه فرعی می‌شود"
    override val graphInspectConclusionLabel = "بررسی نتیجه"
    override val graphReasoningChain = "زنجیره استدلال"
    override val graphInspectIdeaLabel = "بررسی ایده"
    override val graphWhyWeThinkYouHoldThis = "چرا فکر می‌کنیم این را می‌دانید"
    override val graphOpenRelatedSession = "باز کردن جلسه مرتبط"
    override val graphFoundationsOnly = "فقط پایه‌ها"
    override val graphAllSessions = "همه جلسات"
    override val graphFoundation = "پایه"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "پایه"
        else -> "برگرفته از $count ایده"
    }

    override val trailTitle = "برداشت معلم"
    override val trailEmpty =
        "یادداشت‌هایی درباره برداشت معلم از شما، تغییرات برنامه و پاسخ‌های شما در طول جلسه اینجا ظاهر می‌شوند."
    override val trailTeachersNote = "یادداشت معلم"
    override val trailPlanSet = "برنامه تنظیم شد"
    override val trailStepDone = "گام انجام شد"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "گام انجام شد"
        StepStatus.ACTIVE -> "گام فعال"
        StepStatus.PENDING -> "گام در انتظار"
    }
    override val trailWaitingForAnswer = "در انتظار پاسخ شما"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "شما: $answer ($confidenceLabel)"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "نقطه شروع"
        QuestionPurpose.PREDICT -> "پیش‌بینی"
        QuestionPurpose.CHECK -> "سنجش"
        QuestionPurpose.PRACTICE -> "تمرین"
        QuestionPurpose.PREFERENCE -> "ترجیح"
    }

    override fun a11yRoadmapStart(title: String) = "شروع: $title"
    override val a11yRoadmapGoal = "هدف"
    override fun a11yRoadmapGoalWithTitle(title: String) = "هدف: $title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "گام $step از $total: $title"
    override fun a11yRoadmapStep(title: String) = "گام: $title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "تکمیل‌شده"
        RoadmapNodeState.CURRENT -> "فعلی"
        RoadmapNodeState.OPEN -> "باز"
        RoadmapNodeState.LOCKED -> "قفل‌شده"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel، $percent٪ تسلط"

    override fun a11yRoadmapProgress(done: Int, total: Int) =
        "$done از $total گام تکمیل شده است"

    override fun a11yStreakCorrect(correct: Int, graded: Int) =
        "$correct از $graded سنجش درست"

    override fun a11yStreakAnswered(answered: Int) = "$answered پرسش پاسخ داده شد"
    override fun a11yStreakZeroOfTotal(total: Int) = "0 از $total سنجش پاسخ داده شده"
    override val a11yStreakNoChecks = "هنوز سنجشی نیست"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "تسلط: $percent٪، $knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "تسلط: $percent٪"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "تسلط: $knowledgeLabel"
    override val a11yMasteryStepComplete = "گام تکمیل شد"
    override val a11yMasteryUnavailable = "تسلط در دسترس نیست"
    override val a11yFocusNoCards = "کارتی نیست"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "کارت $position از $total"
    override fun a11yGraphStats(nodes: Int, links: Int) = "$nodes گره، $links پیوند"
    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val planPart = if (planStepCount > 0) " و $planStepCount گام برنامه" else ""
        return "نقشه گراف دانش با $propositionCount ایده$planPart. برای مرور همه ایده‌ها به نمای فهرست بروید."
    }
}
