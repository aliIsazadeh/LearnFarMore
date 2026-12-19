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

object StringsKo : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "뒤로"
    override val cancel = "취소"
    override val close = "닫기"
    override val delete = "삭제"
    override val remove = "제거"
    override val retry = "다시 시도"
    override val continueLabel = "계속"
    override val done = "완료"
    override val settings = "설정"
    override val openSettings = "설정 열기"
    override val send = "보내기"
    override val copy = "복사"
    override val copied = "복사됨"
    override val codeFallbackLabel = "코드"
    override val show = "보기"
    override val hide = "숨기기"

    override val onboardingSkip = "건너뛰기"
    override val onboardingNext = "다음"
    override val onboardingBack = "이전"
    override val onboardingAddApiKey = "API 키 추가"
    override val onboardingPage1Title = "질문을 통해 배우기"
    override val onboardingPage1Body =
        "이해하고 싶은 주제를 입력하세요. 선생님이 먼저 이미 아는 내용을 파악한 뒤 질문을 통해 가르쳐 줍니다. 각 답변의 확신도를 평가해 흔들리는 개념을 다시 연습할 수 있습니다."
    override val onboardingPage2Title = "내 API 키 사용하기"
    override val onboardingPage2Body =
        "설정에서 모델 제공자의 키를 추가하세요. 키는 이 기기에 암호화되어 저장되며 해당 제공자에게만 전송됩니다."
    override val onboardingPage3Title = "데이터는 이 기기에 보관됩니다"
    override val onboardingPage3Body =
        "세션과 지식 그래프는 로컬에 저장됩니다. GitHub 동기화를 켜지 않는 한 기기 밖으로 나가지 않으며, 모델 호출도 지정한 제공자에게만 전송됩니다."

    override val homePractice = "연습"
    override val homeGraph = "그래프"
    override val homeNewSession = "새 세션"
    override val homeSearchSessions = "세션 검색"
    override fun homeNoMatchingSessions(query: String) = "\"$query\"와 일치하는 세션이 없습니다."
    override val homeDeleteSessionTitle = "세션을 삭제할까요?"
    override val homeDeleteSessionBody =
        "대화는 삭제되지만, 추가된 아이디어는 지식 그래프에 남습니다."
    override val homeDeleteSessionContentDesc = "세션 삭제"
    override val homeSetupTitle = "모델 연결"
    override val homeSetupBadge = "설정 필요"
    override val homeSetupBody =
        "LearnFarMore는 사용자의 API 키를 사용합니다. 키는 이 기기에 암호화되어 저장되며 선택한 제공자에게만 전송됩니다."
    override val homeEmptyTitle = "무엇을 이해하고 싶으신가요?"
    override val homeEmptyBody =
        "목표를 정해 세션을 시작하세요. 선생님이 먼저 이해의 경계를 찾고, 가장 짧은 경로를 설계한 뒤, 한 단계씩 사고 과정을 짚어 주며 확인합니다. 배운 내용은 지식 그래프에 남습니다."
    override val homeEmptyStartButton = "첫 세션 시작하기"
    override val homeSessionsHeader = "내 학습 세션"
    override val homeDueForReviewTitle = "복습할 항목"
    override val homeReviewNow = "지금 복습"
    override fun dueReviewLabel(dueCount: Int) = "복습할 아이디어 ${dueCount}개"

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "세션 ${sessions}개",
        "보유 아이디어 ${ideas}개",
        "확인 문제 ${checksAnswered}개 답변",
    ).joinToString(" · ")

    override val lastActivityJustNow = "방금 전"
    override fun lastActivityMinutesAgo(minutes: Long) = "${minutes}분 전"
    override fun lastActivityHoursAgo(hours: Long) = "${hours}시간 전"
    override fun lastActivityDaysAgo(days: Long) = "${days}일 전"
    override val homeNewSessionSheetTitle = "새 학습 세션"
    override val homeNewSessionGoalLabel = "무엇을 이해하고 싶으신가요?"
    override val homeNewSessionGoalPlaceholder = "예: 얼음은 왜 물에 뜨나요?"
    override val homeExampleGoals = listOf(
        "얼음은 왜 물에 뜨나요?",
        "AVL 트리 회전은 어떻게 동작하나요?",
    )
    override val homeStartSession = "세션 시작"
    override val sessionStatusCompleted = "완료됨"
    override val sessionStatusInProgress = "진행 중"
    override val sessionStatusNotStarted = "시작 안 함"
    override val sessionStatusFormingInquiry = "탐구 구성 중"
    override val progressPracticeSession = "연습 세션"
    override fun progressAllStepsDone(total: Int) = "${total}단계 중 ${total}단계 완료"
    override fun progressStepOfTotal(step: Int, total: Int) = "${total}단계 중 ${step}단계"
    override val progressNotStarted = "시작 안 함"
    override val progressFindingStartingPoint = "시작점 찾는 중"
    override fun percentFormatted(percent: Int) = "$percent%"

    override val settingsTitle = "설정"
    override val settingsProvidersTitle = "AI 제공자 및 키"
    override val settingsAppearanceTitle = "화면 및 언어"
    override val settingsStudyAndSyncTitle = "학습 및 동기화"
    override val settingsHubStudyAndSyncTitle = "학습, 선생님 및 동기화"
    override val settingsSavedMessage = "설정이 저장되었습니다"
    override val settingsTokenAdded = "토큰이 추가되었습니다"
    override val settingsProviderAdded = "공급자가 추가되었습니다"
    override val settingsProviderUpdated = "공급자가 업데이트되었습니다"
    override val settingsAddAction = "+ 추가"
    override val settingsSavedKeyFallback = "저장된 키"
    override val settingsNoProviderConfigured = "설정된 제공자 없음 · 탭하여 추가"
    override fun settingsSavedCountBadge(count: Int) = "${count}개 저장됨"
    override fun settingsProbeLimitLabel(limit: String) = "탐색 제한: $limit"
    override val settingsDefaultProbing = "기본 탐색"
    override val settingsGitHubSyncOff = "GitHub 동기화 꺼짐"
    override fun settingsGitHubSyncingRepo(repo: String) = "$repo 동기화 중"
    override val settingsGitHubConnected = "GitHub 연결됨"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount 토큰"
    override val settingsNoUsageYet = "아직 사용 내역 없음"
    override val settingsCloudAboutTitle = "LearnFarMore Cloud 및 정보"
    override val settingsCloudAboutBody =
        "API 키나 GitHub 동기화를 직접 관리하지 않고 LearnFarMore를 쓰고 싶으신가요? Cloud 대기자 명단에 등록하거나 피드백을 보내 주세요."
    override val settingsJoinCloudWaitlist = "Cloud 대기자 명단 및 피드백"
    override val settingsSourceCode = "소스 코드 (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "API 키, 모델 선택 및 학습 설정은 이 기기에 암호화되어 로컬로 보관됩니다."

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "OpenAI 호환"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "api.anthropic.com을 사용하려면 비워 두세요."
        ProviderKind.OPENAI_COMPATIBLE ->
            "api.openai.com을 사용하려면 비워 두거나, https://openrouter.ai/api/v1 같은 호환 HTTPS 기본 URL을 입력하세요."
        ProviderKind.GROK -> "api.x.ai를 사용하려면 비워 두세요."
    }

    override val providersHint =
        "저장된 프로필을 탭하면 즉시 제공자를 전환할 수 있습니다. 각 프로필은 API 키, 모델, 빠른 모델, 엔드포인트를 별도로 유지합니다."
    override val providersEmptyTitle = "저장된 제공자가 없습니다"
    override val providersEmptyBody =
        "학습을 시작하려면 Anthropic, OpenAI 호환 또는 Grok 프로필을 추가하세요."
    override val providersActiveProfile = "활성 프로필"
    override val providersSavedProfiles = "저장된 프로필"
    override val providersAddButton = "제공자 추가"
    override val providersRemoveTitle = "제공자 프로필을 제거할까요?"
    override fun providersRemoveBody(titleWithHint: String) =
        "$titleWithHint 프로필을 제거할까요? 다른 저장된 프로필은 그대로 유지됩니다."
    override fun providersFastModelPrefix(fastModel: String) = "빠른 모델: $fastModel"
    override val providersEditContentDesc = "제공자 편집"
    override val providersRemoveContentDesc = "제공자 제거"
    override val providerEditorEditTitle = "제공자 편집"
    override val providerEditorAddTitle = "제공자 추가"
    override val providerEditorProfileNameLabel = "프로필 이름 (선택)"
    override val providerEditorProfileNamePlaceholder = "예: 업무용 Anthropic, 로컬 Ollama"
    override val providerEditorApiKeyLabel = "API 키"
    override val providerEditorApiKeyKeepPlaceholder = "기존 키를 유지하려면 비워 두세요"
    override val providerEditorApiKeyOptionalPlaceholder = "로컬 OpenAI 호환 서버는 선택 사항"
    override val providerEditorApiKeyPastePlaceholder = "API 키를 붙여넣으세요"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "현재 키: $hint · 이 기기에 암호화되어 저장됨."
    override val providerEditorEncryptedHint = "이 기기에 암호화되어 로컬 저장됩니다."
    override val providerEditorModelLabel = "모델"
    override val providerEditorFastModelLabel = "빠른 모델 (선택)"
    override val providerEditorFastModelSupporting =
        "요약, 지식 추출 및 컨텍스트 압축에 사용됩니다. 비워 두면 기본 모델을 사용합니다."
    override val providerEditorEndpointLabel = "엔드포인트 (선택)"
    override val providerEditorSaveChanges = "변경 사항 저장"
    override val providerEditorSaveProvider = "제공자 저장"
    override val appearanceThemeStyleSection = "테마 스타일"
    override val appearanceNormalThemeColors = "기본 테마 색상"
    override val appearanceDisplaySection = "화면 및 글꼴"
    override val appearanceModeLabel = "화면 모드"
    override val appearanceFontSizeLabel = "글자 크기"
    override val appearanceLanguageSection = "언어"
    override val appearanceSelectedThemeContentDesc = "선택된 테마"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "$accentName 선택됨"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "시스템"
        ThemeMode.LIGHT -> "라이트"
        ThemeMode.DARK -> "다크"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "기본"
        ThemeStyle.DIGITAL_ART -> "디지털 아트"
        ThemeStyle.SCI_FI -> "SF"
        ThemeStyle.HIGH_CONTRAST -> "고대비"
        ThemeStyle.FOCUS -> "집중"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "따뜻한 종이 · 차분함"
        ThemeStyle.DIGITAL_ART -> "크로마 스튜디오 · 선명함"
        ThemeStyle.SCI_FI -> "오비탈 HUD · 네온"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · 또렷함"
        ThemeStyle.FOCUS -> "깊은 집중 · 슬레이트"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "피칸"
        NormalAccentColor.SAGE_MOSS -> "세이지"
        NormalAccentColor.OCEAN_SLATE -> "오션"
        NormalAccentColor.TERRACOTTA_CLAY -> "테라코타"
        NormalAccentColor.AMBER_OCHRE -> "오커"
        NormalAccentColor.DEEP_PLUM -> "플럼"
        NormalAccentColor.COBALT_INK -> "코발트"
        NormalAccentColor.CHARCOAL_STONE -> "차콜"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "작게"
        FontSizePreset.DEFAULT -> "기본"
        FontSizePreset.LARGE -> "크게"
    }

    override val studyPreferencesSection = "학습 설정"
    override val studyDefaultSessionView = "기본 세션 보기"
    override val studyProbeLimitFieldLabel = "탐색 질문 제한 (테스트용)"
    override val studyProbeLimitSupporting = "비워 두면 선생님이 탐색 종료 시점을 결정합니다."
    override val studyViewTeacherInstructions = "선생님 지침 보기"
    override val studyTeacherInstructionsTitle = "선생님 지침"
    override val studyUsageSection = "전체 세션 사용량"
    override val studyUsageEmpty =
        "아직 기록된 요청이 없습니다. 다음 튜터 응답 후 토큰 사용량과 캐시 절약량이 표시됩니다."

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String =
        "총 $totalTokensFormatted · 세션 ${sessionCount}개에서 $requestsFormatted"

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String =
        "세션 ${sessionCount}개에서 $requestsFormatted · 제공자가 토큰 수를 보고하지 않음"

    override val studyGitHubSyncSection = "GitHub 동기화"
    override val studyGitHubSyncDescription =
        "대화 내용과 학습 그래프를 선택한 GitHub 저장소에 업로드합니다. 비공개 저장소를 사용하세요."
    override fun studyGitHubEnterCode(code: String) = "GitHub에 코드 ${code}를 입력하세요."
    override val studyGitHubOpen = "GitHub 열기"
    override val studyGitHubConnect = "GitHub 연결"
    override val studyGitHubRepoLabel = "저장소 (owner/name)"
    override val studyGitHubSaveRepo = "저장소 저장"
    override val studyGitHubSyncToggle = "학습 데이터 동기화"
    override val studyGitHubSyncNow = "지금 동기화"
    override fun studyGitHubLastSynced(timestamp: String) = "마지막 동기화: $timestamp"
    override val studyGitHubDisconnect = "GitHub 연결 해제"

    override val sessionNotFound = "이 세션은 더 이상 존재하지 않습니다."
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "집중"
        SessionDisplayMode.CARDS -> "카드"
        SessionDisplayMode.CHAT -> "채팅"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "집중 보기"
        SessionDisplayMode.CARDS -> "카드 보기"
        SessionDisplayMode.CHAT -> "채팅 보기"
    }

    override val sessionSwitchViewModeDesc = "보기 모드 전환"
    override val sessionBackToRoadmap = "로드맵으로 돌아가기"
    override val sessionRoadmap = "로드맵"
    override val sessionTrail = "기록"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "${total}단계 중 ${step}단계: $title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "${total}단계 중 ${done}단계 완료"
    override fun sessionStepOfTotal(step: Int, total: Int) = "${total}단계 중 ${step}단계"
    override val sessionComposerPlaceholder = "답변하거나 이해되지 않는 부분을 물어보세요"
    override val sessionYourAnswerLabel = "내 답변"
    override val sessionAddNoteOptional = "메모 추가 (선택)"
    override val sessionThinkOutLoudOptional = "생각 적어보기 (선택)"
    override val sessionHowSureAreYou = "얼마나 확신하시나요?"
    override val sessionSubmitAnswer = "답변 제출"
    override val dontKnowOption = "모르겠어요"
    override val sessionSelectOptionToContinue = "계속하려면 보기를 선택하세요"
    override val sessionThinking = "생각하는 중…"
    override fun sessionAddedToGraph(statement: String) = "그래프에 추가됨: $statement"
    override val sessionCorrectUpper = "정답"
    override val sessionNotQuiteUpper = "아쉬움"
    override val sessionWhyUpper = "이유"
    override val sessionExplanationUpper = "설명"
    override val sessionYourReasoning = "내 추론"
    override val sessionExpandDetails = "세부 정보 펼치기"
    override val sessionCollapseDetails = "세부 정보 접기"
    override val sessionCorrectOptionDesc = "정답 보기"
    override val sessionSelectedOptionDesc = "선택한 보기"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "현재 수준은?"
        QuestionPurpose.PREDICT -> "예측"
        QuestionPurpose.CHECK -> "확인"
        QuestionPurpose.PRACTICE -> "연습"
        QuestionPurpose.PREFERENCE -> "선호"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "추측"
        Confidence.UNSURE -> "불확실"
        Confidence.CONFIDENT -> "확신"
    }

    override val feedbackCorrect = "정답"
    override fun feedbackDontKnow(rightAnswer: String) = "괜찮아요. 정답은: $rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "아쉽네요. 정답은: $rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) =
        "연습 완료: ${total}개 중 ${passed}개 통과"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel. 틀린 아이디어는 그래프에 흔들림으로 표시됩니다."
    override fun summarySessionComplete(totalSteps: Int) =
        "세션 완료: ${totalSteps}단계 중 ${totalSteps}단계 완료"
    override fun summaryAnsweredCount(count: Int) = "질문 ${count}개 답변"
    override fun summaryIdeasAdded(count: Int) = "그래프에 아이디어 ${count}개 추가됨"
    override fun summaryGuessesWorthPractice(count: Int) = "추측 ${count}개 — 다시 연습해 볼 만해요"
    override fun summaryTokenUsage(usageText: String) = "토큰 사용량: $usageText"
    override fun formatRequestCount(requests: Int) = "요청 ${requests}회"
    override fun formatTokensIn(formatted: String) = "입력 $formatted"
    override fun formatTokensOut(formatted: String) = "출력 $formatted"
    override fun formatTokensCached(percent: Int) = "캐시 $percent%"

    override val lessonAskSideQuestionDesc = "보조 질문하기"
    override val lessonExpandHeaderLabel = "레슨 헤더 펼치기"
    override fun lessonAnsweredCount(count: Int) = "${count}개 답변"
    override val lessonPreparing = "레슨을 준비하고 있습니다…"
    override val lessonContext = "맥락"
    override val lessonExpanded = "펼쳐짐"
    override val lessonCollapsed = "접힘"
    override val lessonPreviousCard = "이전 카드"
    override val lessonNextCard = "다음 카드"
    override val tangentTitle = "보조 질문"
    override val tangentSubtitle = "학습 진행률에는 영향을 주지 않습니다"
    override val tangentCloseDesc = "보조 질문 닫기"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "\"$stepTitle\"에 대해 궁금한 점을 가볍게 물어보세요."
    override val tangentPlaceholder = "짧은 보조 질문 입력…"
    override val tangentSendDesc = "보조 질문 보내기"
    override fun debriefAttempt(attempt: Int) = "${attempt}차 시도"
    override val debriefRetryStep = "단계 다시 풀기"
    override val debriefContinueAnyway = "그래도 계속하기"
    override val debriefRetrySummary = "요약 다시 시도"
    override val debriefGeneratingSummary = "단계 요약 생성 중"
    override val debriefHeld = "잘 이해함"
    override val debriefToWatch = "유의할 점"
    override fun debriefIdeasAddedToGraph(count: Int) = "지식 그래프에 아이디어 ${count}개 추가됨 →"
    override fun debriefIdeasAddedToGraphDesc(count: Int) = "지식 그래프에 아이디어 ${count}개 추가됨"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "탄탄함"
        Knowledge.PARTIAL -> "부분적"
        Knowledge.SHAKY -> "흔들림"
    }

    override val roadmapChat = "채팅"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done / $total"
    override val roadmapPracticeShakyIdeas = "흔들리는 아이디어 연습"
    override val roadmapResume = "이어하기"
    override val roadmapFinishEarlierFirst = "이전 단계를 먼저 완료하세요"
    override val roadmapFindStartingPoint = "시작 지점 찾기"
    override val roadmapGoalTitle = "목표"
    override val roadmapZoomOutDesc = "축소"
    override val roadmapZoomInDesc = "확대"
    override val roadmapFit = "맞춤"
    override val roadmapOneToOne = "1:1"
    override val roadmapResetZoomDesc = "배율을 100퍼센트로 재설정"
    override val roadmapFitToScreenDesc = "화면에 로드맵 맞추기"
    override fun roadmapMasteryPercent(percent: Int) = "숙련도 $percent%"
    override fun roadmapInProgressAttempt(attempt: Int) = "진행 중 · ${attempt}차 시도"
    override fun roadmapYouPrefix(text: String) = "나: $text"
    override fun roadmapQuestionPrefix(text: String) = "Q: $text"
    override fun roadmapAnswerPrefix(text: String) = "A: $text"
    override val roadmapReview = "복습"
    override val roadmapHideReview = "복습 숨기기"

    override val graphTitle = "지식 그래프"
    override val graphResetViewDesc = "보기 재설정"
    override val graphEmptyTitle = "아직 아이디어가 없습니다"
    override val graphEmptyBody =
        "세션에서 익힌 아이디어가 이곳에 나타나며, 바탕이 되는 아이디어들과 연결됩니다."
    override val graphTabMap = "지도"
    override val graphTabList = "목록"
    override val graphLegendDesc = "범례: 보유한 아이디어, 흔들리는 아이디어, 완료된 단계, 진행 중인 단계"
    override val graphLegendHeld = "보유"
    override val graphLegendShaky = "흔들림"
    override val graphLegendDone = "완료"
    override val graphLegendActive = "진행 중"
    override fun graphStats(nodes: Int, links: Int) = "노드 ${nodes}개 • 연결 ${links}개"
    override val graphResetZoomCenterDesc = "확대/축소를 재설정하고 그래프 가운데 정렬"
    override fun graphInspectorEmpty(shownCount: Int) =
        "아이디어 ${shownCount}개 · 노드를 탭해 전제와 근거를 확인하거나 두 손가락으로 확대/축소하세요."
    override val graphShakyNeedsPractice = "흔들림 · 연습 필요"
    override val graphHeldProposition = "보유한 명제"
    override val graphLinkedPremises = "연결된 전제 및 기초"
    override fun graphPriorsCount(count: Int) = "선행 ${count}개"
    override val graphInspectPremiseLabel = "전제 살펴보기"
    override fun graphLeadsToConclusions(count: Int) = "도출된 결론 ${count}개로 이어짐"
    override val graphInspectConclusionLabel = "결론 살펴보기"
    override val graphReasoningChain = "추론 사슬"
    override val graphInspectIdeaLabel = "아이디어 살펴보기"
    override val graphWhyWeThinkYouHoldThis = "이 내용을 이해했다고 보는 이유"
    override val graphOpenRelatedSession = "관련 세션 열기"
    override val graphFoundationsOnly = "기초만 보기"
    override val graphAllSessions = "모든 세션"
    override val graphFoundation = "기초"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "기초"
        else -> "아이디어 ${count}개에서 이어짐"
    }

    override val trailTitle = "선생님의 생각"
    override val trailEmpty =
        "선생님이 파악한 이해도, 계획 변경 사항, 그리고 답변 기록이 세션 진행에 따라 여기에 표시됩니다."
    override val trailTeachersNote = "선생님 메모"
    override val trailPlanSet = "계획 수립"
    override val trailStepDone = "단계 완료"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "단계 완료"
        StepStatus.ACTIVE -> "진행 중인 단계"
        StepStatus.PENDING -> "대기 중인 단계"
    }
    override val trailWaitingForAnswer = "답변을 기다리는 중"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "나: $answer ($confidenceLabel)"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "시작점"
        QuestionPurpose.PREDICT -> "예측"
        QuestionPurpose.CHECK -> "확인"
        QuestionPurpose.PRACTICE -> "연습"
        QuestionPurpose.PREFERENCE -> "선호"
    }

    override fun a11yRoadmapStart(title: String) = "시작: $title"
    override val a11yRoadmapGoal = "목표"
    override fun a11yRoadmapGoalWithTitle(title: String) = "목표: $title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "${total}단계 중 ${step}단계: $title"
    override fun a11yRoadmapStep(title: String) = "단계: $title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "완료됨"
        RoadmapNodeState.CURRENT -> "현재"
        RoadmapNodeState.OPEN -> "열림"
        RoadmapNodeState.LOCKED -> "잠김"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel, 숙련도 $percent%"

    override fun a11yRoadmapProgress(done: Int, total: Int) =
        "${total}단계 중 ${done}단계 완료됨"

    override fun a11yStreakCorrect(correct: Int, graded: Int) =
        "${graded}개 확인 중 ${correct}개 정답"

    override fun a11yStreakAnswered(answered: Int) = "질문 ${answered}개 답변됨"
    override fun a11yStreakZeroOfTotal(total: Int) = "${total}개 확인 중 0개 답변됨"
    override val a11yStreakNoChecks = "아직 확인 문제 없음"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "숙련도: $percent%, $knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "숙련도: $percent%"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "숙련도: $knowledgeLabel"
    override val a11yMasteryStepComplete = "단계 완료"
    override val a11yMasteryUnavailable = "숙련도 정보 없음"
    override val a11yFocusNoCards = "카드 없음"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "${total}장 중 ${position}번째 카드"
    override fun a11yGraphStats(nodes: Int, links: Int) = "노드 ${nodes}개, 연결 ${links}개"
    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val planPart = if (planStepCount > 0) " 및 계획 단계 ${planStepCount}개" else ""
        return "아이디어 ${propositionCount}개${planPart}가 포함된 지식 그래프 지도입니다. 모든 아이디어를 보려면 목록 보기로 전환하세요."
    }
}
