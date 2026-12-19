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

object StringsZh : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "返回"
    override val cancel = "取消"
    override val close = "关闭"
    override val delete = "删除"
    override val remove = "移除"
    override val retry = "重试"
    override val continueLabel = "继续"
    override val done = "完成"
    override val settings = "设置"
    override val openSettings = "打开设置"
    override val send = "发送"
    override val copy = "复制"
    override val copied = "已复制"
    override val codeFallbackLabel = "代码"
    override val show = "显示"
    override val hide = "隐藏"

    override val onboardingSkip = "跳过"
    override val onboardingNext = "下一步"
    override val onboardingBack = "上一步"
    override val onboardingAddApiKey = "添加 API 密钥"
    override val onboardingPage1Title = "在提问中学习"
    override val onboardingPage1Body =
        "写下你想理解的主题。老师会先探测你已掌握的知识，再通过提问引导你深入学习。为每次回答评估把握度，薄弱概念会得到巩固练习。"
    override val onboardingPage2Title = "使用你自己的 API 密钥"
    override val onboardingPage2Body =
        "在设置中添加模型提供商的密钥。密钥会加密保存在本设备本地，且仅发送至该提供商。"
    override val onboardingPage3Title = "你的数据留在本地设备"
    override val onboardingPage3Body =
        "学习会话与知识图谱均保存在本地。除非你开启 GitHub 同步，否则数据不会离开设备；模型调用也仅发送至你的提供商。"

    override val homePractice = "练习"
    override val homeGraph = "图谱"
    override val homeNewSession = "新建会话"
    override val homeSearchSessions = "搜索会话"
    override fun homeNoMatchingSessions(query: String) = "没有匹配“$query”的会话。"
    override val homeDeleteSessionTitle = "删除会话？"
    override val homeDeleteSessionBody =
        "对话记录将被删除，但已加入知识图谱的观点会保留。"
    override val homeDeleteSessionContentDesc = "删除会话"
    override val homeSetupTitle = "连接模型"
    override val homeSetupBadge = "需要设置"
    override val homeSetupBody =
        "LearnFarMore 使用你自己的 API 密钥。密钥会加密保存在本设备本地，仅发送至你的提供商。"
    override val homeEmptyTitle = "你想理解什么？"
    override val homeEmptyBody =
        "带着学习目标开始一次会话。老师会先找到你理解的边界，规划最短学习路径，再一步步讲解并检验每个推理环节。所学内容会保留在你的知识图谱中。"
    override val homeEmptyStartButton = "开始第一次学习"
    override val homeSessionsHeader = "你的学习会话"
    override val homeDueForReviewTitle = "待复习"
    override val homeReviewNow = "立即复习"
    override fun dueReviewLabel(dueCount: Int) = "$dueCount 个观点待复习"

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "$sessions 次会话",
        "掌握 $ideas 个观点",
        "完成 $checksAnswered 次检验",
    ).joinToString(" · ")

    override val lastActivityJustNow = "刚刚"
    override fun lastActivityMinutesAgo(minutes: Long) = "${minutes} 分钟前"
    override fun lastActivityHoursAgo(hours: Long) = "${hours} 小时前"
    override fun lastActivityDaysAgo(days: Long) = "${days} 天前"
    override val homeNewSessionSheetTitle = "新建学习会话"
    override val homeNewSessionGoalLabel = "你想理解什么？"
    override val homeNewSessionGoalPlaceholder = "例如：为什么冰会浮在水面上？"
    override val homeExampleGoals = listOf(
        "为什么冰会浮在水面上？",
        "AVL 树旋转是如何工作的？",
    )
    override val homeStartSession = "开始会话"
    override val sessionStatusCompleted = "已完成"
    override val sessionStatusInProgress = "进行中"
    override val sessionStatusNotStarted = "未开始"
    override val sessionStatusFormingInquiry = "正在评估起点"
    override val progressPracticeSession = "练习会话"
    override fun progressAllStepsDone(total: Int) = "已完成 $total / $total 步"
    override fun progressStepOfTotal(step: Int, total: Int) = "第 $step / $total 步"
    override val progressNotStarted = "未开始"
    override val progressFindingStartingPoint = "正在寻找学习起点"
    override fun percentFormatted(percent: Int) = "$percent%"

    override val settingsTitle = "设置"
    override val settingsProvidersTitle = "AI 提供商与密钥"
    override val settingsAppearanceTitle = "外观与语言"
    override val settingsStudyAndSyncTitle = "学习与同步"
    override val settingsHubStudyAndSyncTitle = "学习、教师与同步"
    override val settingsSavedMessage = "设置已保存"
    override val settingsTokenAdded = "已添加令牌"
    override val settingsProviderAdded = "已添加提供商"
    override val settingsProviderUpdated = "已更新提供商"
    override val settingsAddAction = "+ 添加"
    override val settingsSavedKeyFallback = "已保存密钥"
    override val settingsNoProviderConfigured = "未配置提供商 · 点击添加"
    override fun settingsSavedCountBadge(count: Int) = "已保存 $count 个"
    override fun settingsProbeLimitLabel(limit: String) = "探测上限：$limit"
    override val settingsDefaultProbing = "默认探测"
    override val settingsGitHubSyncOff = "GitHub 同步已关闭"
    override fun settingsGitHubSyncingRepo(repo: String) = "正在同步 $repo"
    override val settingsGitHubConnected = "已连接 GitHub"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount tokens"
    override val settingsNoUsageYet = "暂无用量"
    override val settingsCloudAboutTitle = "LearnFarMore Cloud 与关于"
    override val settingsCloudAboutBody =
        "不想自己管理 API 密钥或 GitHub 同步？加入 Cloud 候补名单或分享反馈。"
    override val settingsJoinCloudWaitlist = "加入 Cloud 候补名单与反馈"
    override val settingsSourceCode = "源代码 (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "API 密钥、模型选择与学习偏好均加密保存在本设备本地。"

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "OpenAI 兼容"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "留空则使用 api.anthropic.com。"
        ProviderKind.OPENAI_COMPATIBLE ->
            "留空则使用 api.openai.com，或输入兼容的 HTTPS 基础地址，例如 https://openrouter.ai/api/v1。"
        ProviderKind.GROK -> "留空则使用 api.x.ai。"
    }

    override val providersHint =
        "点击任意已保存的配置即可立即切换提供商。每个配置独立保存其 API 密钥、模型、快速模型与端点。"
    override val providersEmptyTitle = "尚未保存任何提供商"
    override val providersEmptyBody =
        "添加 Anthropic、OpenAI 兼容或 Grok 配置即可开始学习。"
    override val providersActiveProfile = "当前配置"
    override val providersSavedProfiles = "已保存的配置"
    override val providersAddButton = "添加提供商"
    override val providersRemoveTitle = "移除提供商配置？"
    override fun providersRemoveBody(titleWithHint: String) =
        "移除 $titleWithHint？其他已保存的配置不会受影响。"
    override fun providersFastModelPrefix(fastModel: String) = "快速模型：$fastModel"
    override val providersEditContentDesc = "编辑提供商"
    override val providersRemoveContentDesc = "移除提供商"
    override val providerEditorEditTitle = "编辑提供商"
    override val providerEditorAddTitle = "添加提供商"
    override val providerEditorProfileNameLabel = "配置名称（可选）"
    override val providerEditorProfileNamePlaceholder = "例如：工作 Anthropic、本地 Ollama"
    override val providerEditorApiKeyLabel = "API 密钥"
    override val providerEditorApiKeyKeepPlaceholder = "留空以保留现有密钥"
    override val providerEditorApiKeyOptionalPlaceholder = "本地 OpenAI 兼容服务器可不填"
    override val providerEditorApiKeyPastePlaceholder = "粘贴你的 API 密钥"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "当前密钥：$hint · 已加密保存在本设备。"
    override val providerEditorEncryptedHint = "加密保存在本设备本地。"
    override val providerEditorModelLabel = "模型"
    override val providerEditorFastModelLabel = "快速模型（可选）"
    override val providerEditorFastModelSupporting =
        "用于课后总结、知识提取和上下文压缩。留空则使用主模型。"
    override val providerEditorEndpointLabel = "端点地址（可选）"
    override val providerEditorSaveChanges = "保存更改"
    override val providerEditorSaveProvider = "保存提供商"
    override val appearanceThemeStyleSection = "主题风格"
    override val appearanceNormalThemeColors = "常规主题配色"
    override val appearanceDisplaySection = "显示与排版"
    override val appearanceModeLabel = "外观模式"
    override val appearanceFontSizeLabel = "字体大小"
    override val appearanceLanguageSection = "语言"
    override val appearanceSelectedThemeContentDesc = "已选主题"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "已选择$accentName"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "跟随系统"
        ThemeMode.LIGHT -> "浅色"
        ThemeMode.DARK -> "深色"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "常规"
        ThemeStyle.DIGITAL_ART -> "数字艺术"
        ThemeStyle.SCI_FI -> "科幻"
        ThemeStyle.HIGH_CONTRAST -> "高对比度"
        ThemeStyle.FOCUS -> "专注"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "大地书斋 · 暖纸"
        ThemeStyle.DIGITAL_ART -> "色彩工作室 · 鲜明"
        ThemeStyle.SCI_FI -> "轨道 HUD · 霓虹"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · 醒目"
        ThemeStyle.FOCUS -> "深度专注 · 静谧板岩"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "胡桃棕"
        NormalAccentColor.SAGE_MOSS -> "鼠尾草"
        NormalAccentColor.OCEAN_SLATE -> "海岩蓝"
        NormalAccentColor.TERRACOTTA_CLAY -> "赤陶红"
        NormalAccentColor.AMBER_OCHRE -> "琥珀赭"
        NormalAccentColor.DEEP_PLUM -> "深梅紫"
        NormalAccentColor.COBALT_INK -> "钴墨蓝"
        NormalAccentColor.CHARCOAL_STONE -> "炭石灰"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "小"
        FontSizePreset.DEFAULT -> "默认"
        FontSizePreset.LARGE -> "大"
    }

    override val studyPreferencesSection = "学习偏好"
    override val studyDefaultSessionView = "默认会话视图"
    override val studyProbeLimitFieldLabel = "探测问题上限（测试用）"
    override val studyProbeLimitSupporting = "留空则由老师决定何时结束探测。"
    override val studyViewTeacherInstructions = "查看教师指令"
    override val studyTeacherInstructionsTitle = "教师指令"
    override val studyUsageSection = "跨会话用量"
    override val studyUsageEmpty =
        "暂无请求记录。下次导师回复后将显示 token 用量与缓存节省情况。"

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String =
        "总计 $totalTokensFormatted · $requestsFormatted（共 $sessionCount 次会话）"

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String =
        "$requestsFormatted（共 $sessionCount 次会话）· 提供商未返回 token 计数"

    override val studyGitHubSyncSection = "GitHub 同步"
    override val studyGitHubSyncDescription =
        "将你的对话和学习图谱上传到你选择的 GitHub 仓库。请使用私有仓库。"
    override fun studyGitHubEnterCode(code: String) = "请在 GitHub 上输入代码 $code。"
    override val studyGitHubOpen = "打开 GitHub"
    override val studyGitHubConnect = "连接 GitHub"
    override val studyGitHubRepoLabel = "仓库 (owner/name)"
    override val studyGitHubSaveRepo = "保存仓库"
    override val studyGitHubSyncToggle = "同步学习数据"
    override val studyGitHubSyncNow = "立即同步"
    override fun studyGitHubLastSynced(timestamp: String) = "上次同步：$timestamp"
    override val studyGitHubDisconnect = "断开 GitHub"

    override val sessionNotFound = "此会话已不存在。"
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "专注"
        SessionDisplayMode.CARDS -> "卡片"
        SessionDisplayMode.CHAT -> "对话"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "专注视图"
        SessionDisplayMode.CARDS -> "卡片视图"
        SessionDisplayMode.CHAT -> "对话视图"
    }

    override val sessionSwitchViewModeDesc = "切换视图模式"
    override val sessionBackToRoadmap = "返回路线图"
    override val sessionRoadmap = "路线图"
    override val sessionTrail = "轨迹"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "第 $step / $total 步：$title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "已完成 $done / $total 步"
    override fun sessionStepOfTotal(step: Int, total: Int) = "第 $step / $total 步"
    override val sessionComposerPlaceholder = "回答或提出任何不清楚的地方"
    override val sessionYourAnswerLabel = "你的回答"
    override val sessionAddNoteOptional = "添加笔记（可选）"
    override val sessionThinkOutLoudOptional = "写下思考过程（可选）"
    override val sessionHowSureAreYou = "你有多大把握？"
    override val sessionSubmitAnswer = "提交回答"
    override val dontKnowOption = "我不知道"
    override val sessionSelectOptionToContinue = "请选择一个选项以继续"
    override val sessionThinking = "正在思考…"
    override fun sessionAddedToGraph(statement: String) = "已加入图谱：$statement"
    override val sessionCorrectUpper = "正确"
    override val sessionNotQuiteUpper = "不太准确"
    override val sessionWhyUpper = "原因"
    override val sessionExplanationUpper = "讲解"
    override val sessionYourReasoning = "你的思路"
    override val sessionExpandDetails = "展开详情"
    override val sessionCollapseDetails = "收起详情"
    override val sessionCorrectOptionDesc = "正确选项"
    override val sessionSelectedOptionDesc = "已选选项"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "当前基础"
        QuestionPurpose.PREDICT -> "预测"
        QuestionPurpose.CHECK -> "检验"
        QuestionPurpose.PRACTICE -> "练习"
        QuestionPurpose.PREFERENCE -> "偏好"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "猜测"
        Confidence.UNSURE -> "不确定"
        Confidence.CONFIDENT -> "确定"
    }

    override val feedbackCorrect = "正确"
    override fun feedbackDontKnow(rightAnswer: String) = "没关系。正确答案是：$rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "还差一点。正确答案是：$rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) =
        "练习完成：通过 $passed / $total"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel。未通过的观点在图谱上仍会标记为薄弱。"
    override fun summarySessionComplete(totalSteps: Int) =
        "会话完成：已完成 $totalSteps / $totalSteps 步"
    override fun summaryAnsweredCount(count: Int) = "已回答 $count 个问题"
    override fun summaryIdeasAdded(count: Int) = "已向图谱添加 $count 个观点"
    override fun summaryGuessesWorthPractice(count: Int) = "有 $count 次猜测，值得再练一轮"
    override fun summaryTokenUsage(usageText: String) = "Token 用量：$usageText"
    override fun formatRequestCount(requests: Int) = "$requests 次请求"
    override fun formatTokensIn(formatted: String) = "输入 $formatted"
    override fun formatTokensOut(formatted: String) = "输出 $formatted"
    override fun formatTokensCached(percent: Int) = "缓存 $percent%"

    override val lessonAskSideQuestionDesc = "提出旁白问题"
    override val lessonExpandHeaderLabel = "展开课程顶部栏"
    override fun lessonAnsweredCount(count: Int) = "已答 $count 题"
    override val lessonPreparing = "正在准备课程…"
    override val lessonContext = "背景"
    override val lessonExpanded = "已展开"
    override val lessonCollapsed = "已收起"
    override val lessonPreviousCard = "上一张卡片"
    override val lessonNextCard = "下一张卡片"
    override val tangentTitle = "旁白提问"
    override val tangentSubtitle = "不会影响你的课程进度"
    override val tangentCloseDesc = "关闭旁白提问"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "针对“$stepTitle”提一个简短的澄清问题。"
    override val tangentPlaceholder = "提一个简短的旁白问题…"
    override val tangentSendDesc = "发送旁白问题"
    override fun debriefAttempt(attempt: Int) = "第 $attempt 次尝试"
    override val debriefRetryStep = "重做此步"
    override val debriefContinueAnyway = "仍然继续"
    override val debriefRetrySummary = "重试总结"
    override val debriefGeneratingSummary = "正在生成本步总结"
    override val debriefHeld = "已掌握"
    override val debriefToWatch = "需留意"
    override fun debriefIdeasAddedToGraph(count: Int) = "已将 $count 个观点加入知识图谱 →"
    override fun debriefIdeasAddedToGraphDesc(count: Int) = "已将 $count 个观点加入知识图谱"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "扎实"
        Knowledge.PARTIAL -> "部分掌握"
        Knowledge.SHAKY -> "薄弱"
    }

    override val roadmapChat = "对话"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done / $total"
    override val roadmapPracticeShakyIdeas = "练习薄弱观点"
    override val roadmapResume = "继续"
    override val roadmapFinishEarlierFirst = "请先完成前面的步骤"
    override val roadmapFindStartingPoint = "找到你的起点"
    override val roadmapGoalTitle = "目标"
    override val roadmapZoomOutDesc = "缩小"
    override val roadmapZoomInDesc = "放大"
    override val roadmapFit = "适应"
    override val roadmapOneToOne = "1:1"
    override val roadmapResetZoomDesc = "重置缩放为 100%"
    override val roadmapFitToScreenDesc = "使路线图适应屏幕"
    override fun roadmapMasteryPercent(percent: Int) = "掌握度 $percent%"
    override fun roadmapInProgressAttempt(attempt: Int) = "进行中 · 第 $attempt 次尝试"
    override fun roadmapYouPrefix(text: String) = "你：$text"
    override fun roadmapQuestionPrefix(text: String) = "问：$text"
    override fun roadmapAnswerPrefix(text: String) = "答：$text"
    override val roadmapReview = "回顾"
    override val roadmapHideReview = "收起回顾"

    override val graphTitle = "知识图谱"
    override val graphResetViewDesc = "重置视图"
    override val graphEmptyTitle = "暂无观点"
    override val graphEmptyBody =
        "你在会话中掌握的观点会出现在这里，并与它们所依据的前提相连。"
    override val graphTabMap = "图谱"
    override val graphTabList = "列表"
    override val graphLegendDesc = "图例：已掌握观点、薄弱观点、已完成步骤、当前步骤"
    override val graphLegendHeld = "已掌握"
    override val graphLegendShaky = "薄弱"
    override val graphLegendDone = "已完成"
    override val graphLegendActive = "进行中"
    override fun graphStats(nodes: Int, links: Int) = "$nodes 个节点 • $links 条连线"
    override val graphResetZoomCenterDesc = "重置缩放并居中图谱"
    override fun graphInspectorEmpty(shownCount: Int) =
        "共 $shownCount 个观点 · 点击任意节点查看其前提与证据，或双指缩放。"
    override val graphShakyNeedsPractice = "薄弱 · 需要练习"
    override val graphHeldProposition = "已掌握命题"
    override val graphLinkedPremises = "关联的前提与基础"
    override fun graphPriorsCount(count: Int) = "$count 个前置"
    override val graphInspectPremiseLabel = "查看前提"
    override fun graphLeadsToConclusions(count: Int) = "推导出 $count 个结论"
    override val graphInspectConclusionLabel = "查看结论"
    override val graphReasoningChain = "推理链"
    override val graphInspectIdeaLabel = "查看观点"
    override val graphWhyWeThinkYouHoldThis = "为什么我们认为你已掌握"
    override val graphOpenRelatedSession = "打开相关会话"
    override val graphFoundationsOnly = "仅看基础"
    override val graphAllSessions = "全部会话"
    override val graphFoundation = "基础"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "基础"
        else -> "基于 $count 个观点推导"
    }

    override val trailTitle = "教师的判断"
    override val trailEmpty =
        "随着会话推进，老师对你的了解、学习计划调整以及你的回答记录都会显示在这里。"
    override val trailTeachersNote = "教师笔记"
    override val trailPlanSet = "已制定计划"
    override val trailStepDone = "步骤完成"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "步骤完成"
        StepStatus.ACTIVE -> "当前步骤"
        StepStatus.PENDING -> "待学步骤"
    }
    override val trailWaitingForAnswer = "等待你的回答"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "你：$answer（$confidenceLabel）"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "起点"
        QuestionPurpose.PREDICT -> "预测"
        QuestionPurpose.CHECK -> "检验"
        QuestionPurpose.PRACTICE -> "练习"
        QuestionPurpose.PREFERENCE -> "偏好"
    }

    override fun a11yRoadmapStart(title: String) = "起点：$title"
    override val a11yRoadmapGoal = "目标"
    override fun a11yRoadmapGoalWithTitle(title: String) = "目标：$title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "第 $step / $total 步：$title"
    override fun a11yRoadmapStep(title: String) = "步骤：$title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "已完成"
        RoadmapNodeState.CURRENT -> "当前"
        RoadmapNodeState.OPEN -> "可学习"
        RoadmapNodeState.LOCKED -> "已锁定"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel，掌握度 $percent%"

    override fun a11yRoadmapProgress(done: Int, total: Int) =
        "已完成 $done / $total 步"

    override fun a11yStreakCorrect(correct: Int, graded: Int) =
        "$graded 次检验中答对 $correct 次"

    override fun a11yStreakAnswered(answered: Int) = "已回答 $answered 个问题"
    override fun a11yStreakZeroOfTotal(total: Int) = "$total 次检验中已答 0 次"
    override val a11yStreakNoChecks = "暂无检验"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "掌握度：$percent%，$knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "掌握度：$percent%"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "掌握度：$knowledgeLabel"
    override val a11yMasteryStepComplete = "步骤已完成"
    override val a11yMasteryUnavailable = "暂无掌握度数据"
    override val a11yFocusNoCards = "暂无卡片"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "第 $position / $total 张卡片"
    override fun a11yGraphStats(nodes: Int, links: Int) = "$nodes 个节点，$links 条连线"
    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val planPart = if (planStepCount > 0) "和 $planStepCount 个计划步骤" else ""
        return "知识图谱视图，包含 $propositionCount 个观点$planPart。可切换到列表视图浏览全部观点。"
    }
}
