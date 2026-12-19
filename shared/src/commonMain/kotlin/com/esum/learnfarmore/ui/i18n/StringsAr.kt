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

object StringsAr : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "رجوع"
    override val cancel = "إلغاء"
    override val close = "إغلاق"
    override val delete = "حذف"
    override val remove = "إزالة"
    override val retry = "إعادة المحاولة"
    override val continueLabel = "متابعة"
    override val done = "تم"
    override val settings = "الإعدادات"
    override val openSettings = "فتح الإعدادات"
    override val send = "إرسال"
    override val copy = "نسخ"
    override val copied = "تم النسخ"
    override val codeFallbackLabel = "كود"
    override val show = "إظهار"
    override val hide = "إخفاء"

    override val onboardingSkip = "تخطي"
    override val onboardingNext = "التالي"
    override val onboardingBack = "السابق"
    override val onboardingAddApiKey = "إضافة مفتاح API"
    override val onboardingPage1Title = "تعلّم عبر طرح الأسئلة"
    override val onboardingPage1Body =
        "حدّد ما تريد فهمه. يستكشف المعلم أولاً ما تعرفه بالفعل، ثم يعلّمك عبر الأسئلة. قيّم ثقتك في كل إجابة لتُمارس الأفكار غير الراسخة."
    override val onboardingPage2Title = "أحضِر مفتاح API الخاص بك"
    override val onboardingPage2Body =
        "أضف مفتاحاً من مزوّد النماذج في الإعدادات. يُحفظ مشفّراً على هذا الجهاز ولا يُرسل إلا إلى ذلك المزوّد."
    override val onboardingPage3Title = "بياناتك تبقى على هذا الجهاز"
    override val onboardingPage3Body =
        "تُحفظ الجلسات ومخطط المعرفة محلياً. لا تغادر الجهاز إلا إذا فعّلت مزامنة GitHub، وتُرسل طلبات النماذج إلى مزوّدك فقط."

    override val homePractice = "تدريب"
    override val homeGraph = "المخطط"
    override val homeNewSession = "جلسة جديدة"
    override val homeSearchSessions = "البحث في الجلسات"
    override fun homeNoMatchingSessions(query: String) = "لا توجد جلسات تطابق \"$query\"."
    override val homeDeleteSessionTitle = "حذف الجلسة؟"
    override val homeDeleteSessionBody =
        "تُحذف المحادثة، وتبقى الأفكار التي أضافتها في مخطط المعرفة."
    override val homeDeleteSessionContentDesc = "حذف الجلسة"
    override val homeSetupTitle = "ربط نموذج"
    override val homeSetupBadge = "يتطلب إعداداً"
    override val homeSetupBody =
        "يستخدم LearnFarMore مفتاح API الخاص بك. يُحفظ مشفّراً على هذا الجهاز ويُرسل إلى مزوّدك فقط."
    override val homeEmptyTitle = "ماذا تريد أن تفهم؟"
    override val homeEmptyBody =
        "ابدأ جلسة بهدف واضح. يحدّد المعلم أولاً أين ينتهي فهمك، ويخطط أقصر طريق، ثم يعلّم خطوة استدلال واحدة في كل مرة ويتحقق من كل خطوة. ما تتعلمه يُحفظ في مخطط المعرفة."
    override val homeEmptyStartButton = "ابدأ جلستك الأولى"
    override val homeSessionsHeader = "جلسات دراستك"
    override val homeDueForReviewTitle = "مستحق للمراجعة"
    override val homeReviewNow = "راجع الآن"
    override fun dueReviewLabel(dueCount: Int) = when (dueCount) {
        1 -> "فكرة واحدة مستحقة للمراجعة"
        2 -> "فكرتان مستحقتان للمراجعة"
        else -> "$dueCount أفكار مستحقة للمراجعة"
    }

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "$sessions جلسة",
        "$ideas فكرة راسخة",
        "$checksAnswered تحقق مُجاب",
    ).joinToString(" · ")

    override val lastActivityJustNow = "الآن"
    override fun lastActivityMinutesAgo(minutes: Long) = "منذ $minutes د"
    override fun lastActivityHoursAgo(hours: Long) = "منذ $hours س"
    override fun lastActivityDaysAgo(days: Long) = "منذ $days ي"
    override val homeNewSessionSheetTitle = "جلسة دراسة جديدة"
    override val homeNewSessionGoalLabel = "ماذا تريد أن تفهم؟"
    override val homeNewSessionGoalPlaceholder = "مثال: لماذا يطفو الجليد؟"
    override val homeExampleGoals = listOf(
        "لماذا يطفو الجليد؟",
        "كيف تعمل دورانات شجرة AVL؟",
    )
    override val homeStartSession = "بدء الجلسة"
    override val sessionStatusCompleted = "مكتملة"
    override val sessionStatusInProgress = "قيد التقدم"
    override val sessionStatusNotStarted = "لم تبدأ"
    override val sessionStatusFormingInquiry = "صياغة الاستكشاف"
    override val progressPracticeSession = "جلسة تدريب"
    override fun progressAllStepsDone(total: Int) = "اكتملت $total من $total خطوات"
    override fun progressStepOfTotal(step: Int, total: Int) = "الخطوة $step من $total"
    override val progressNotStarted = "لم تبدأ"
    override val progressFindingStartingPoint = "جارٍ تحديد نقطة البداية"
    override fun percentFormatted(percent: Int) = "$percent%"

    override val settingsTitle = "الإعدادات"
    override val settingsProvidersTitle = "مزوّدو الذكاء الاصطناعي والمفاتيح"
    override val settingsAppearanceTitle = "المظهر واللغة"
    override val settingsStudyAndSyncTitle = "الدراسة والمزامنة"
    override val settingsHubStudyAndSyncTitle = "الدراسة والمعلم والمزامنة"
    override val settingsSavedMessage = "تم حفظ الإعدادات"
    override val settingsTokenAdded = "تمت إضافة الرمز"
    override val settingsProviderAdded = "تمت إضافة المزود"
    override val settingsProviderUpdated = "تم تحديث المزود"
    override val settingsAddAction = "+ إضافة"
    override val settingsSavedKeyFallback = "مفتاح محفوظ"
    override val settingsNoProviderConfigured = "لم يُعدّ مزوّد · انقر للإضافة"
    override fun settingsSavedCountBadge(count: Int) = "$count محفوظ"
    override fun settingsProbeLimitLabel(limit: String) = "حد الاستكشاف: $limit"
    override val settingsDefaultProbing = "استكشاف افتراضي"
    override val settingsGitHubSyncOff = "مزامنة GitHub متوقفة"
    override fun settingsGitHubSyncingRepo(repo: String) = "مزامنة $repo"
    override val settingsGitHubConnected = "GitHub متصل"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount رمز"
    override val settingsNoUsageYet = "لا يوجد استخدام بعد"
    override val settingsCloudAboutTitle = "LearnFarMore Cloud وحول التطبيق"
    override val settingsCloudAboutBody =
        "هل تريد LearnFarMore دون إدارة مفاتيح API أو مزامنة GitHub؟ انضم إلى قائمة انتظار السحابة أو شارك ملاحظاتك."
    override val settingsJoinCloudWaitlist = "الانضمام لقائمة انتظار السحابة والملاحظات"
    override val settingsSourceCode = "الشيفرة المصدرية (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "تبقى مفاتيح API واختيارات النماذج وتفضيلات الدراسة مشفّرة محلياً على هذا الجهاز."

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "متوافق مع OpenAI"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "اتركه فارغاً لاستخدام api.anthropic.com."
        ProviderKind.OPENAI_COMPATIBLE ->
            "اتركه فارغاً لاستخدام api.openai.com، أو أدخل أي رابط HTTPS متوافق مثل https://openrouter.ai/api/v1."
        ProviderKind.GROK -> "اتركه فارغاً لاستخدام api.x.ai."
    }

    override val providersHint =
        "انقر على أي ملف تعريف محفوظ للتبديل فوراً. يحتفظ كل ملف بمفتاح API والنموذج والنموذج السريع ونقطة النهاية الخاصة به."
    override val providersEmptyTitle = "لا توجد ملفات مزوّدين محفوظة"
    override val providersEmptyBody =
        "أضف ملف Anthropic أو متوافق مع OpenAI أو Grok لبدء التعلم."
    override val providersActiveProfile = "الملف النشط"
    override val providersSavedProfiles = "الملفات المحفوظة"
    override val providersAddButton = "إضافة مزوّد"
    override val providersRemoveTitle = "إزالة ملف المزوّد؟"
    override fun providersRemoveBody(titleWithHint: String) =
        "إزالة $titleWithHint؟ ستبقى ملفاتك المحفوظة الأخرى دون تغيير."
    override fun providersFastModelPrefix(fastModel: String) = "السريع: $fastModel"
    override val providersEditContentDesc = "تعديل المزوّد"
    override val providersRemoveContentDesc = "إزالة المزوّد"
    override val providerEditorEditTitle = "تعديل المزوّد"
    override val providerEditorAddTitle = "إضافة مزوّد"
    override val providerEditorProfileNameLabel = "اسم الملف (اختياري)"
    override val providerEditorProfileNamePlaceholder = "مثال: Anthropic للعمل، Ollama محلي"
    override val providerEditorApiKeyLabel = "مفتاح API"
    override val providerEditorApiKeyKeepPlaceholder = "اتركه فارغاً للاحتفاظ بالمفتاح الحالي"
    override val providerEditorApiKeyOptionalPlaceholder = "اختياري لخادم محلي متوافق مع OpenAI"
    override val providerEditorApiKeyPastePlaceholder = "ألصق مفتاح API الخاص بك"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "المفتاح الحالي: $hint · محفوظ مشفّراً على هذا الجهاز."
    override val providerEditorEncryptedHint = "محفوظ مشفّراً محلياً على هذا الجهاز."
    override val providerEditorModelLabel = "النموذج"
    override val providerEditorFastModelLabel = "النموذج السريع (اختياري)"
    override val providerEditorFastModelSupporting =
        "يُستخدم للملخصات واستخلاص المعرفة والضغط. اتركه فارغاً لاستخدام النموذج الرئيسي."
    override val providerEditorEndpointLabel = "نقطة النهاية (اختياري)"
    override val providerEditorSaveChanges = "حفظ التغييرات"
    override val providerEditorSaveProvider = "حفظ المزوّد"
    override val appearanceThemeStyleSection = "نمط السمة"
    override val appearanceNormalThemeColors = "ألوان السمة العادية"
    override val appearanceDisplaySection = "العرض والخطوط"
    override val appearanceModeLabel = "وضع المظهر"
    override val appearanceFontSizeLabel = "حجم الخط"
    override val appearanceLanguageSection = "اللغة"
    override val appearanceSelectedThemeContentDesc = "السمة المحددة"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "تم تحديد $accentName"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "النظام"
        ThemeMode.LIGHT -> "فاتح"
        ThemeMode.DARK -> "داكن"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "عادي"
        ThemeStyle.DIGITAL_ART -> "فن رقمي"
        ThemeStyle.SCI_FI -> "خيال علمي"
        ThemeStyle.HIGH_CONTRAST -> "تباين عالٍ"
        ThemeStyle.FOCUS -> "تركيز"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "دراسة دافئة · ورق طبيعي"
        ThemeStyle.DIGITAL_ART -> "استوديو لوني · نابض"
        ThemeStyle.SCI_FI -> "واجهة مدارية · نيون"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · واضح"
        ThemeStyle.FOCUS -> "تركيز عميق · هادئ"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "جوزي"
        NormalAccentColor.SAGE_MOSS -> "مريمي"
        NormalAccentColor.OCEAN_SLATE -> "محيطي"
        NormalAccentColor.TERRACOTTA_CLAY -> "فخاري"
        NormalAccentColor.AMBER_OCHRE -> "كهرماني"
        NormalAccentColor.DEEP_PLUM -> "برقوقي"
        NormalAccentColor.COBALT_INK -> "كوبالت"
        NormalAccentColor.CHARCOAL_STONE -> "فحمي"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "صغير"
        FontSizePreset.DEFAULT -> "افتراضي"
        FontSizePreset.LARGE -> "كبير"
    }

    override val studyPreferencesSection = "تفضيلات الدراسة"
    override val studyDefaultSessionView = "عرض الجلسة الافتراضي"
    override val studyProbeLimitFieldLabel = "حد أسئلة الاستكشاف (تجريبي)"
    override val studyProbeLimitSupporting = "تركه فارغاً يتيح للمعلم تحديد متى ينتهي الاستكشاف."
    override val studyViewTeacherInstructions = "عرض تعليمات المعلم"
    override val studyTeacherInstructionsTitle = "تعليمات المعلم"
    override val studyUsageSection = "الاستخدام عبر الجلسات"
    override val studyUsageEmpty =
        "لم تُسجّل طلبات بعد. يظهر استخدام الرموز وتوفير الذاكرة المؤقتة بعد دور المعلم التالي."

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String =
        "الإجمالي $totalTokensFormatted · $requestsFormatted عبر $sessionCount جلسة"

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String =
        "$requestsFormatted عبر $sessionCount جلسة · المزوّد لم يُبلغ عن عدد الرموز"

    override val studyGitHubSyncSection = "مزامنة GitHub"
    override val studyGitHubSyncDescription =
        "يرفع محادثاتك ومخطط المعرفة إلى مستودع GitHub تختاره. استخدم مستودعاً خاصاً."
    override fun studyGitHubEnterCode(code: String) = "أدخل الرمز $code في GitHub."
    override val studyGitHubOpen = "فتح GitHub"
    override val studyGitHubConnect = "ربط GitHub"
    override val studyGitHubRepoLabel = "المستودع (owner/name)"
    override val studyGitHubSaveRepo = "حفظ المستودع"
    override val studyGitHubSyncToggle = "مزامنة بيانات التعلم"
    override val studyGitHubSyncNow = "مزامنة الآن"
    override fun studyGitHubLastSynced(timestamp: String) = "آخر مزامنة $timestamp"
    override val studyGitHubDisconnect = "فصل GitHub"

    override val sessionNotFound = "لم تعد هذه الجلسة موجودة."
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "تركيز"
        SessionDisplayMode.CARDS -> "بطاقات"
        SessionDisplayMode.CHAT -> "محادثة"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "عرض التركيز"
        SessionDisplayMode.CARDS -> "عرض البطاقات"
        SessionDisplayMode.CHAT -> "عرض المحادثة"
    }

    override val sessionSwitchViewModeDesc = "تبديل وضع العرض"
    override val sessionBackToRoadmap = "العودة إلى الخارطة"
    override val sessionRoadmap = "الخارطة"
    override val sessionTrail = "المسار"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "الخطوة $step من $total: $title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "اكتمل $done من $total خطوات"
    override fun sessionStepOfTotal(step: Int, total: Int) = "الخطوة $step من $total"
    override val sessionComposerPlaceholder = "أجب أو اسأل عن أي نقطة غير واضحة"
    override val sessionYourAnswerLabel = "إجابتك"
    override val sessionAddNoteOptional = "إضافة ملاحظة (اختياري)"
    override val sessionThinkOutLoudOptional = "فكّر بصوت عالٍ (اختياري)"
    override val sessionHowSureAreYou = "ما مدى ثقتك؟"
    override val sessionSubmitAnswer = "إرسال الإجابة"
    override val dontKnowOption = "لا أعرف"
    override val sessionSelectOptionToContinue = "اختر إجابة للمتابعة"
    override val sessionThinking = "يفكّر…"
    override fun sessionAddedToGraph(statement: String) = "أُضيف إلى المخطط: $statement"
    override val sessionCorrectUpper = "صحيح"
    override val sessionNotQuiteUpper = "ليس تماماً"
    override val sessionWhyUpper = "السبب"
    override val sessionExplanationUpper = "الشرح"
    override val sessionYourReasoning = "تبريرك"
    override val sessionExpandDetails = "توسيع التفاصيل"
    override val sessionCollapseDetails = "طي التفاصيل"
    override val sessionCorrectOptionDesc = "الخيار الصحيح"
    override val sessionSelectedOptionDesc = "الخيار المحدد"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "أين تقف الآن؟"
        QuestionPurpose.PREDICT -> "توقّع"
        QuestionPurpose.CHECK -> "تحقق"
        QuestionPurpose.PRACTICE -> "تدريب"
        QuestionPurpose.PREFERENCE -> "تفضيل"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "تخمين"
        Confidence.UNSURE -> "غير متأكد"
        Confidence.CONFIDENT -> "واثق"
    }

    override val feedbackCorrect = "صحيح"
    override fun feedbackDontKnow(rightAnswer: String) = "لا بأس. الإجابة الصحيحة: $rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "ليس تماماً. الإجابة الصحيحة: $rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) =
        "اكتمل التدريب: نجح $passed من $total"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel. تبقى الأفكار التي لم تنجح مُعلّمة كمهتزة في المخطط."
    override fun summarySessionComplete(totalSteps: Int) =
        "اكتملت الجلسة: $totalSteps من $totalSteps خطوات"
    override fun summaryAnsweredCount(count: Int) = "تمت الإجابة على $count سؤال"
    override fun summaryIdeasAdded(count: Int) = "أُضيفت $count فكرة إلى المخطط"
    override fun summaryGuessesWorthPractice(count: Int) = "$count تخمين يستحق جولة تدريب"
    override fun summaryTokenUsage(usageText: String) = "استخدام الرموز: $usageText"
    override fun formatRequestCount(requests: Int) = "$requests طلب"
    override fun formatTokensIn(formatted: String) = "$formatted إدخال"
    override fun formatTokensOut(formatted: String) = "$formatted إخراج"
    override fun formatTokensCached(percent: Int) = "$percent% مخبّأ"

    override val lessonAskSideQuestionDesc = "طرح سؤال جانبي"
    override val lessonExpandHeaderLabel = "توسيع رأس الدرس"
    override fun lessonAnsweredCount(count: Int) = "$count مُجاب"
    override val lessonPreparing = "جارٍ تحضير درسك…"
    override val lessonContext = "السياق"
    override val lessonExpanded = "موسّع"
    override val lessonCollapsed = "مطوي"
    override val lessonPreviousCard = "البطاقة السابقة"
    override val lessonNextCard = "البطاقة التالية"
    override val tangentTitle = "سؤال جانبي"
    override val tangentSubtitle = "لا يؤثر على تقدمك في الدرس"
    override val tangentCloseDesc = "إغلاق السؤال الجانبي"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "اطرح سؤالاً توضيحياً سريعاً حول \"$stepTitle\"."
    override val tangentPlaceholder = "اطرح سؤالاً جانبياً سريعاً…"
    override val tangentSendDesc = "إرسال السؤال الجانبي"
    override fun debriefAttempt(attempt: Int) = "المحاولة $attempt"
    override val debriefRetryStep = "إعادة الخطوة"
    override val debriefContinueAnyway = "المتابعة على أي حال"
    override val debriefRetrySummary = "إعادة محاولة الملخص"
    override val debriefGeneratingSummary = "جارٍ إنشاء ملخص الخطوة"
    override val debriefHeld = "مكتسب"
    override val debriefToWatch = "للمتابعة"
    override fun debriefIdeasAddedToGraph(count: Int) = "أُضيفت $count فكرة إلى مخطط المعرفة ←"
    override fun debriefIdeasAddedToGraphDesc(count: Int) = "أُضيفت $count فكرة إلى مخطط المعرفة"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "راسخ"
        Knowledge.PARTIAL -> "جزئي"
        Knowledge.SHAKY -> "مهتز"
    }

    override val roadmapChat = "محادثة"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done من $total"
    override val roadmapPracticeShakyIdeas = "تدريب الأفكار المهتزة"
    override val roadmapResume = "استئناف"
    override val roadmapFinishEarlierFirst = "أنهِ الخطوات السابقة أولاً"
    override val roadmapFindStartingPoint = "حدّد نقطة البداية"
    override val roadmapGoalTitle = "الهدف"
    override val roadmapZoomOutDesc = "تصغير"
    override val roadmapZoomInDesc = "تكبير"
    override val roadmapFit = "ملاءمة"
    override val roadmapOneToOne = "1:1"
    override val roadmapResetZoomDesc = "إعادة التكبير إلى 100 بالمئة"
    override val roadmapFitToScreenDesc = "ملاءمة الخارطة للشاشة"
    override fun roadmapMasteryPercent(percent: Int) = "$percent% إتقان"
    override fun roadmapInProgressAttempt(attempt: Int) = "قيد التقدم · المحاولة $attempt"
    override fun roadmapYouPrefix(text: String) = "أنت: $text"
    override fun roadmapQuestionPrefix(text: String) = "س: $text"
    override fun roadmapAnswerPrefix(text: String) = "ج: $text"
    override val roadmapReview = "مراجعة"
    override val roadmapHideReview = "إخفاء المراجعة"

    override val graphTitle = "مخطط المعرفة"
    override val graphResetViewDesc = "إعادة ضبط العرض"
    override val graphEmptyTitle = "لا توجد أفكار بعد"
    override val graphEmptyBody =
        "تظهر هنا الأفكار التي تكتسبها في جلساتك، مرتبطةً بالأفكار التي تقوم عليها."
    override val graphTabMap = "خريطة"
    override val graphTabList = "قائمة"
    override val graphLegendDesc = "الدليل: أفكار راسخة، أفكار مهتزة، خطوات منجزة، خطوات نشطة"
    override val graphLegendHeld = "راسخة"
    override val graphLegendShaky = "مهتزة"
    override val graphLegendDone = "منجزة"
    override val graphLegendActive = "نشطة"
    override fun graphStats(nodes: Int, links: Int) = "$nodes عقدة • $links رابط"
    override val graphResetZoomCenterDesc = "إعادة ضبط التكبير وتوسيط المخطط"
    override fun graphInspectorEmpty(shownCount: Int) =
        "$shownCount فكرة · انقر على أي عقدة لفحص مقدماتها وأدلتها، أو قرّب باللمس."
    override val graphShakyNeedsPractice = "مهتز · يحتاج لتدريب"
    override val graphHeldProposition = "قضية راسخة"
    override val graphLinkedPremises = "المقدمات والأسس المرتبطة"
    override fun graphPriorsCount(count: Int) = "$count سابقة"
    override val graphInspectPremiseLabel = "فحص المقدمة"
    override fun graphLeadsToConclusions(count: Int) = "تؤدي إلى $count نتيجة مستخلصة"
    override val graphInspectConclusionLabel = "فحص النتيجة"
    override val graphReasoningChain = "سلسلة الاستدلال"
    override val graphInspectIdeaLabel = "فحص الفكرة"
    override val graphWhyWeThinkYouHoldThis = "لماذا نعتقد أنك تتقن هذا"
    override val graphOpenRelatedSession = "فتح الجلسة المرتبطة"
    override val graphFoundationsOnly = "الأسس فقط"
    override val graphAllSessions = "كل الجلسات"
    override val graphFoundation = "أساس"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "أساس"
        else -> "تتبع من $count أفكار"
    }

    override val trailTitle = "ما يعتقده المعلم"
    override val trailEmpty =
        "تظهر هنا ملاحظات حول ما يعتقده المعلم عنك وتغييرات الخطة وإجاباتك أثناء سير الجلسة."
    override val trailTeachersNote = "ملاحظة المعلم"
    override val trailPlanSet = "تم وضع الخطة"
    override val trailStepDone = "اكتملت الخطوة"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "اكتملت الخطوة"
        StepStatus.ACTIVE -> "خطوة نشطة"
        StepStatus.PENDING -> "خطوة معلّقة"
    }
    override val trailWaitingForAnswer = "بانتظار إجابتك"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "أنت: $answer ($confidenceLabel)"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "نقطة البداية"
        QuestionPurpose.PREDICT -> "توقّع"
        QuestionPurpose.CHECK -> "تحقق"
        QuestionPurpose.PRACTICE -> "تدريب"
        QuestionPurpose.PREFERENCE -> "تفضيل"
    }

    override fun a11yRoadmapStart(title: String) = "البداية: $title"
    override val a11yRoadmapGoal = "الهدف"
    override fun a11yRoadmapGoalWithTitle(title: String) = "الهدف: $title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "الخطوة $step من $total: $title"
    override fun a11yRoadmapStep(title: String) = "الخطوة: $title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "مكتملة"
        RoadmapNodeState.CURRENT -> "حالية"
        RoadmapNodeState.OPEN -> "متاحة"
        RoadmapNodeState.LOCKED -> "مقفلة"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel، $percent% إتقان"

    override fun a11yRoadmapProgress(done: Int, total: Int) =
        "اكتمل $done من $total خطوات"

    override fun a11yStreakCorrect(correct: Int, graded: Int) =
        "$correct من $graded تحقق صحيح"

    override fun a11yStreakAnswered(answered: Int) = "تمت الإجابة على $answered سؤال"
    override fun a11yStreakZeroOfTotal(total: Int) = "0 من $total تحقق مُجاب"
    override val a11yStreakNoChecks = "لا توجد تحققات بعد"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "الإتقان: $percent%، $knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "الإتقان: $percent%"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "الإتقان: $knowledgeLabel"
    override val a11yMasteryStepComplete = "الخطوة مكتملة"
    override val a11yMasteryUnavailable = "الإتقان غير متاح"
    override val a11yFocusNoCards = "لا توجد بطاقات"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "بطاقة $position من $total"
    override fun a11yGraphStats(nodes: Int, links: Int) = "$nodes عقدة، $links رابط"
    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val planPart = if (planStepCount > 0) " و$planStepCount خطوات خطة" else ""
        return "خريطة مخطط المعرفة تضم $propositionCount فكرة$planPart. انتقل إلى عرض القائمة لتصفح جميع الأفكار."
    }
}
