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

object StringsJa : AppStrings {
    override val appName = "LearnFarMore"
    override val back = "戻る"
    override val cancel = "キャンセル"
    override val close = "閉じる"
    override val delete = "削除"
    override val remove = "削除"
    override val retry = "再試行"
    override val continueLabel = "続ける"
    override val done = "完了"
    override val settings = "設定"
    override val openSettings = "設定を開く"
    override val send = "送信"
    override val copy = "コピー"
    override val copied = "コピーしました"
    override val codeFallbackLabel = "コード"
    override val show = "表示"
    override val hide = "隠す"

    override val onboardingSkip = "スキップ"
    override val onboardingNext = "次へ"
    override val onboardingBack = "戻る"
    override val onboardingAddApiKey = "APIキーを追加"
    override val onboardingPage1Title = "問いかけから学ぶ"
    override val onboardingPage1Body =
        "理解したいテーマを入力しましょう。先生はまずあなたが既に知っていることを確認し、質問を通じて教えてくれます。各回答の確信度を評価することで、不安定な知識を重点的に練習できます。"
    override val onboardingPage2Title = "ご自身のAPIキーを使用"
    override val onboardingPage2Body =
        "設定画面からモデルプロバイダーのキーを追加してください。キーはこの端末に暗号化して保存され、そのプロバイダーにのみ送信されます。"
    override val onboardingPage3Title = "データはこの端末に保存"
    override val onboardingPage3Body =
        "セッションと知識グラフはローカルに保存されます。GitHub同期を有効にしない限り端末外には送信されず、モデルへの通信も指定したプロバイダーのみと行われます。"

    override val homePractice = "練習"
    override val homeGraph = "グラフ"
    override val homeNewSession = "新しいセッション"
    override val homeSearchSessions = "セッションを検索"
    override fun homeNoMatchingSessions(query: String) = "「$query」に一致するセッションはありません。"
    override val homeDeleteSessionTitle = "セッションを削除しますか？"
    override val homeDeleteSessionBody =
        "会話は削除されますが、知識グラフに追加されたアイデアは残ります。"
    override val homeDeleteSessionContentDesc = "セッションを削除"
    override val homeSetupTitle = "モデルを接続"
    override val homeSetupBadge = "設定が必要"
    override val homeSetupBody =
        "LearnFarMore はあなた自身のAPIキーを使用します。キーはこの端末に暗号化して保存され、プロバイダーにのみ送信されます。"
    override val homeEmptyTitle = "何を理解したいですか？"
    override val homeEmptyBody =
        "目標を決めてセッションを始めましょう。先生はまず理解の境界を見つけ、最短ルートを設計し、1ステップずつ問いかけながら理解を確かめます。学んだことは知識グラフに蓄積されます。"
    override val homeEmptyStartButton = "最初のセッションを始める"
    override val homeSessionsHeader = "学習セッション"
    override val homeDueForReviewTitle = "復習の時期です"
    override val homeReviewNow = "今すぐ復習"
    override fun dueReviewLabel(dueCount: Int) = "${dueCount}件のアイデアが復習待ちです"

    override fun homeProgressLine(sessions: Int, ideas: Int, checksAnswered: Int): String = listOf(
        "セッション ${sessions}件",
        "定着アイデア ${ideas}件",
        "チェック回答 ${checksAnswered}件",
    ).joinToString(" · ")

    override val lastActivityJustNow = "たった今"
    override fun lastActivityMinutesAgo(minutes: Long) = "${minutes}分前"
    override fun lastActivityHoursAgo(hours: Long) = "${hours}時間前"
    override fun lastActivityDaysAgo(days: Long) = "${days}日前"
    override val homeNewSessionSheetTitle = "新しい学習セッション"
    override val homeNewSessionGoalLabel = "何を理解したいですか？"
    override val homeNewSessionGoalPlaceholder = "例：なぜ氷は水に浮くのか？"
    override val homeExampleGoals = listOf(
        "なぜ氷は水に浮くのか？",
        "AVL木の回転はどう動くのか？",
    )
    override val homeStartSession = "セッションを開始"
    override val sessionStatusCompleted = "完了"
    override val sessionStatusInProgress = "進行中"
    override val sessionStatusNotStarted = "未開始"
    override val sessionStatusFormingInquiry = "前提を確認中"
    override val progressPracticeSession = "練習セッション"
    override fun progressAllStepsDone(total: Int) = "${total}ステップ中${total}ステップ完了"
    override fun progressStepOfTotal(step: Int, total: Int) = "ステップ $step / $total"
    override val progressNotStarted = "未開始"
    override val progressFindingStartingPoint = "出発点を探しています"
    override fun percentFormatted(percent: Int) = "$percent%"

    override val settingsTitle = "設定"
    override val settingsProvidersTitle = "AIプロバイダーとキー"
    override val settingsAppearanceTitle = "外観と言語"
    override val settingsStudyAndSyncTitle = "学習と同期"
    override val settingsHubStudyAndSyncTitle = "学習・先生・同期"
    override val settingsSavedMessage = "設定を保存しました"
    override val settingsTokenAdded = "トークンを追加しました"
    override val settingsProviderAdded = "プロバイダーを追加しました"
    override val settingsProviderUpdated = "プロバイダーを更新しました"
    override val settingsAddAction = "+ 追加"
    override val settingsSavedKeyFallback = "保存済みキー"
    override val settingsNoProviderConfigured = "プロバイダー未設定 · タップして追加"
    override fun settingsSavedCountBadge(count: Int) = "${count}件保存"
    override fun settingsProbeLimitLabel(limit: String) = "探索上限: $limit"
    override val settingsDefaultProbing = "標準の探索"
    override val settingsGitHubSyncOff = "GitHub同期オフ"
    override fun settingsGitHubSyncingRepo(repo: String) = "$repo と同期中"
    override val settingsGitHubConnected = "GitHub接続済み"
    override fun settingsTokensCount(formattedCount: String) = "$formattedCount トークン"
    override val settingsNoUsageYet = "使用履歴なし"
    override val settingsCloudAboutTitle = "LearnFarMore Cloud とこのアプリについて"
    override val settingsCloudAboutBody =
        "APIキーやGitHub同期の管理なしで LearnFarMore を使いたいですか？Cloud ウェイトリストへの登録やフィードバックをお待ちしています。"
    override val settingsJoinCloudWaitlist = "Cloud ウェイトリスト・フィードバック"
    override val settingsSourceCode = "ソースコード (AGPL-3.0)"
    override val settingsPrivacyFooter =
        "APIキー、モデル選択、学習設定はこの端末内に暗号化して保存されます。"

    override fun providerLabel(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "Anthropic"
        ProviderKind.OPENAI_COMPATIBLE -> "OpenAI 互換"
        ProviderKind.GROK -> "Grok"
    }

    override fun endpointHint(provider: ProviderKind) = when (provider) {
        ProviderKind.ANTHROPIC -> "api.anthropic.com を使う場合は空欄にしてください。"
        ProviderKind.OPENAI_COMPATIBLE ->
            "api.openai.com を使う場合は空欄にするか、https://openrouter.ai/api/v1 などの互換 HTTPS ベース URL を入力してください。"
        ProviderKind.GROK -> "api.x.ai を使う場合は空欄にしてください。"
    }

    override val providersHint =
        "保存済みのプロフィールをタップすると即座にプロバイダーを切り替えられます。各プロフィールはAPIキー、モデル、高速モデル、エンドポイントを個別に保持します。"
    override val providersEmptyTitle = "保存されたプロバイダーはありません"
    override val providersEmptyBody =
        "学習を始めるには Anthropic、OpenAI互換、または Grok のプロフィールを追加してください。"
    override val providersActiveProfile = "有効なプロフィール"
    override val providersSavedProfiles = "保存済みプロフィール"
    override val providersAddButton = "プロバイダーを追加"
    override val providersRemoveTitle = "プロバイダープロフィールを削除しますか？"
    override fun providersRemoveBody(titleWithHint: String) =
        "$titleWithHint を削除しますか？他の保存済みプロフィールはそのまま残ります。"
    override fun providersFastModelPrefix(fastModel: String) = "高速: $fastModel"
    override val providersEditContentDesc = "プロバイダーを編集"
    override val providersRemoveContentDesc = "プロバイダーを削除"
    override val providerEditorEditTitle = "プロバイダーを編集"
    override val providerEditorAddTitle = "プロバイダーを追加"
    override val providerEditorProfileNameLabel = "プロフィール名（任意）"
    override val providerEditorProfileNamePlaceholder = "例：仕事用 Anthropic、ローカル Ollama"
    override val providerEditorApiKeyLabel = "APIキー"
    override val providerEditorApiKeyKeepPlaceholder = "現在のキーを維持する場合は空欄"
    override val providerEditorApiKeyOptionalPlaceholder = "ローカルのOpenAI互換サーバーでは任意"
    override val providerEditorApiKeyPastePlaceholder = "APIキーを貼り付け"
    override fun providerEditorCurrentKeyHint(hint: String) =
        "現在のキー: $hint · この端末に暗号化して保存されています。"
    override val providerEditorEncryptedHint = "この端末に暗号化してローカル保存されます。"
    override val providerEditorModelLabel = "モデル"
    override val providerEditorFastModelLabel = "高速モデル（任意）"
    override val providerEditorFastModelSupporting =
        "振り返り、知識抽出、要約圧縮に使用されます。空欄の場合はメインモデルを使用します。"
    override val providerEditorEndpointLabel = "エンドポイント（任意）"
    override val providerEditorSaveChanges = "変更を保存"
    override val providerEditorSaveProvider = "プロバイダーを保存"
    override val appearanceThemeStyleSection = "テーマスタイル"
    override val appearanceNormalThemeColors = "標準テーマの配色"
    override val appearanceDisplaySection = "表示とタイポグラフィ"
    override val appearanceModeLabel = "外観モード"
    override val appearanceFontSizeLabel = "文字サイズ"
    override val appearanceLanguageSection = "言語"
    override val appearanceSelectedThemeContentDesc = "選択中のテーマ"
    override fun appearanceAccentSelectedContentDesc(accentName: String) = "${accentName}を選択中"

    override fun themeModeLabel(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "システム"
        ThemeMode.LIGHT -> "ライト"
        ThemeMode.DARK -> "ダーク"
    }

    override fun themeStyleName(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "標準"
        ThemeStyle.DIGITAL_ART -> "デジタルアート"
        ThemeStyle.SCI_FI -> "SF"
        ThemeStyle.HIGH_CONTRAST -> "ハイコントラスト"
        ThemeStyle.FOCUS -> "集中"
    }

    override fun themeStyleSubtitle(style: ThemeStyle) = when (style) {
        ThemeStyle.NORMAL -> "温かな紙面 · 落ち着き"
        ThemeStyle.DIGITAL_ART -> "クロマスタジオ · 鮮やか"
        ThemeStyle.SCI_FI -> "オービタルHUD · ネオン"
        ThemeStyle.HIGH_CONTRAST -> "WCAG AAA · くっきり"
        ThemeStyle.FOCUS -> "ディープフォーカス · 静穏"
    }

    override fun normalAccentName(accent: NormalAccentColor) = when (accent) {
        NormalAccentColor.ROASTED_PECAN -> "ピーカン"
        NormalAccentColor.SAGE_MOSS -> "セージ"
        NormalAccentColor.OCEAN_SLATE -> "オーシャン"
        NormalAccentColor.TERRACOTTA_CLAY -> "テラコッタ"
        NormalAccentColor.AMBER_OCHRE -> "オーカー"
        NormalAccentColor.DEEP_PLUM -> "プラム"
        NormalAccentColor.COBALT_INK -> "コバルト"
        NormalAccentColor.CHARCOAL_STONE -> "チャコール"
    }

    override fun fontSizeLabel(preset: FontSizePreset) = when (preset) {
        FontSizePreset.SMALL -> "小"
        FontSizePreset.DEFAULT -> "標準"
        FontSizePreset.LARGE -> "大"
    }

    override val studyPreferencesSection = "学習設定"
    override val studyDefaultSessionView = "デフォルトのセッション表示"
    override val studyProbeLimitFieldLabel = "探索質問の上限（テスト用）"
    override val studyProbeLimitSupporting = "空欄にすると、先生が探索の終了を判断します。"
    override val studyViewTeacherInstructions = "先生の指示を見る"
    override val studyTeacherInstructionsTitle = "先生の指示"
    override val studyUsageSection = "セッション全体の使用量"
    override val studyUsageEmpty =
        "まだリクエストはありません。次の応答後にトークン使用量とキャッシュ節約が表示されます。"

    override fun studyUsageDetail(totalTokensFormatted: String, requestsFormatted: String, sessionCount: Int): String =
        "合計 $totalTokensFormatted · ${sessionCount}セッションで $requestsFormatted"

    override fun studyUsageNoCounts(requestsFormatted: String, sessionCount: Int): String =
        "${sessionCount}セッションで $requestsFormatted · プロバイダーからトークン数が報告されませんでした"

    override val studyGitHubSyncSection = "GitHub 同期"
    override val studyGitHubSyncDescription =
        "会話と学習グラフを指定した GitHub リポジトリにアップロードします。プライベートリポジトリをご使用ください。"
    override fun studyGitHubEnterCode(code: String) = "GitHub でコード $code を入力してください。"
    override val studyGitHubOpen = "GitHub を開く"
    override val studyGitHubConnect = "GitHub に接続"
    override val studyGitHubRepoLabel = "リポジトリ (owner/name)"
    override val studyGitHubSaveRepo = "リポジトリを保存"
    override val studyGitHubSyncToggle = "学習データを同期"
    override val studyGitHubSyncNow = "今すぐ同期"
    override fun studyGitHubLastSynced(timestamp: String) = "最終同期: $timestamp"
    override val studyGitHubDisconnect = "GitHub 接続を解除"

    override val sessionNotFound = "このセッションはもう存在しません。"
    override fun sessionModeLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "フォーカス"
        SessionDisplayMode.CARDS -> "カード"
        SessionDisplayMode.CHAT -> "チャット"
    }

    override fun sessionModeViewLabel(mode: SessionDisplayMode) = when (mode) {
        SessionDisplayMode.FOCUS -> "フォーカス表示"
        SessionDisplayMode.CARDS -> "カード表示"
        SessionDisplayMode.CHAT -> "チャット表示"
    }

    override val sessionSwitchViewModeDesc = "表示モードを切り替え"
    override val sessionBackToRoadmap = "ロードマップに戻る"
    override val sessionRoadmap = "ロードマップ"
    override val sessionTrail = "記録"
    override fun sessionStepOfTotalWithTitle(step: Int, total: Int, title: String) =
        "ステップ $step / $total: $title"
    override fun sessionCompletedSteps(done: Int, total: Int) = "${total}ステップ中${done}ステップ完了"
    override fun sessionStepOfTotal(step: Int, total: Int) = "ステップ $step / $total"
    override val sessionComposerPlaceholder = "返信するか、わからない点を質問しましょう"
    override val sessionYourAnswerLabel = "あなたの回答"
    override val sessionAddNoteOptional = "メモを追加（任意）"
    override val sessionThinkOutLoudOptional = "考えを書き出す（任意）"
    override val sessionHowSureAreYou = "どのくらい確信がありますか？"
    override val sessionSubmitAnswer = "回答を送信"
    override val dontKnowOption = "わかりません"
    override val sessionSelectOptionToContinue = "続けるには選択肢を選んでください"
    override val sessionThinking = "思考中…"
    override fun sessionAddedToGraph(statement: String) = "グラフに追加: $statement"
    override val sessionCorrectUpper = "正解"
    override val sessionNotQuiteUpper = "惜しい"
    override val sessionWhyUpper = "理由"
    override val sessionExplanationUpper = "解説"
    override val sessionYourReasoning = "あなたの理由"
    override val sessionExpandDetails = "詳細を開く"
    override val sessionCollapseDetails = "詳細を閉じる"
    override val sessionCorrectOptionDesc = "正解の選択肢"
    override val sessionSelectedOptionDesc = "選択した選択肢"

    override fun purposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "現在の理解"
        QuestionPurpose.PREDICT -> "予測"
        QuestionPurpose.CHECK -> "確認"
        QuestionPurpose.PRACTICE -> "練習"
        QuestionPurpose.PREFERENCE -> "好み"
    }

    override fun confidenceLabel(confidence: Confidence) = when (confidence) {
        Confidence.GUESS -> "勘"
        Confidence.UNSURE -> "自信なし"
        Confidence.CONFIDENT -> "自信あり"
    }

    override val feedbackCorrect = "正解"
    override fun feedbackDontKnow(rightAnswer: String) = "大丈夫です。正解は: $rightAnswer"
    override fun feedbackNotQuite(rightAnswer: String) = "惜しいです。正解は: $rightAnswer"
    override fun summaryPracticeComplete(passed: Int, total: Int) =
        "練習完了: ${total}問中${passed}問合格"
    override fun summaryPracticeDetail(answeredLabel: String) =
        "$answeredLabel。不合格のアイデアはグラフ上で不安定として残ります。"
    override fun summarySessionComplete(totalSteps: Int) =
        "セッション完了: ${totalSteps}ステップ中${totalSteps}ステップ完了"
    override fun summaryAnsweredCount(count: Int) = "${count}問に回答"
    override fun summaryIdeasAdded(count: Int) = "グラフに${count}件のアイデアを追加"
    override fun summaryGuessesWorthPractice(count: Int) = "勘での回答が${count}件あります。復習がおすすめです"
    override fun summaryTokenUsage(usageText: String) = "トークン使用量: $usageText"
    override fun formatRequestCount(requests: Int) = "${requests}回"
    override fun formatTokensIn(formatted: String) = "入力 $formatted"
    override fun formatTokensOut(formatted: String) = "出力 $formatted"
    override fun formatTokensCached(percent: Int) = "キャッシュ $percent%"

    override val lessonAskSideQuestionDesc = "脇道で質問する"
    override val lessonExpandHeaderLabel = "レッスンヘッダーを展開"
    override fun lessonAnsweredCount(count: Int) = "${count}問回答済み"
    override val lessonPreparing = "レッスンを準備中…"
    override val lessonContext = "文脈"
    override val lessonExpanded = "展開中"
    override val lessonCollapsed = "折りたたみ中"
    override val lessonPreviousCard = "前のカード"
    override val lessonNextCard = "次のカード"
    override val tangentTitle = "ちょっとした質問"
    override val tangentSubtitle = "レッスンの進捗には影響しません"
    override val tangentCloseDesc = "質問パネルを閉じる"
    override fun tangentEmptyPrompt(stepTitle: String) =
        "「$stepTitle」について気になる点を気軽に質問できます。"
    override val tangentPlaceholder = "気軽に質問してみてください…"
    override val tangentSendDesc = "質問を送信"
    override fun debriefAttempt(attempt: Int) = "${attempt}回目"
    override val debriefRetryStep = "このステップをやり直す"
    override val debriefContinueAnyway = "このまま進む"
    override val debriefRetrySummary = "要約を再取得"
    override val debriefGeneratingSummary = "ステップの要約を作成中"
    override val debriefHeld = "身についた点"
    override val debriefToWatch = "気をつける点"
    override fun debriefIdeasAddedToGraph(count: Int) = "${count}件のアイデアを知識グラフに追加 →"
    override fun debriefIdeasAddedToGraphDesc(count: Int) = "${count}件のアイデアを知識グラフに追加"
    override fun knowledgeLabel(knowledge: Knowledge) = when (knowledge) {
        Knowledge.SOLID -> "確実"
        Knowledge.PARTIAL -> "部分的"
        Knowledge.SHAKY -> "不安定"
    }

    override val roadmapChat = "チャット"
    override fun roadmapDoneOfTotal(done: Int, total: Int) = "$done / $total"
    override val roadmapPracticeShakyIdeas = "不安定なアイデアを練習"
    override val roadmapResume = "再開"
    override val roadmapFinishEarlierFirst = "先のステップを先に完了してください"
    override val roadmapFindStartingPoint = "スタート地点を見つける"
    override val roadmapGoalTitle = "目標"
    override val roadmapZoomOutDesc = "縮小"
    override val roadmapZoomInDesc = "拡大"
    override val roadmapFit = "全体"
    override val roadmapOneToOne = "1:1"
    override val roadmapResetZoomDesc = "ズームを100%に戻す"
    override val roadmapFitToScreenDesc = "ロードマップを画面に合わせる"
    override fun roadmapMasteryPercent(percent: Int) = "習得度 $percent%"
    override fun roadmapInProgressAttempt(attempt: Int) = "進行中 · ${attempt}回目"
    override fun roadmapYouPrefix(text: String) = "あなた: $text"
    override fun roadmapQuestionPrefix(text: String) = "Q: $text"
    override fun roadmapAnswerPrefix(text: String) = "A: $text"
    override val roadmapReview = "振り返り"
    override val roadmapHideReview = "振り返りを閉じる"

    override val graphTitle = "知識グラフ"
    override val graphResetViewDesc = "表示をリセット"
    override val graphEmptyTitle = "まだアイデアがありません"
    override val graphEmptyBody =
        "セッションで身につけたアイデアが、根拠となるアイデアとつながってここに表示されます。"
    override val graphTabMap = "マップ"
    override val graphTabList = "リスト"
    override val graphLegendDesc = "凡例: 定着したアイデア、不安定なアイデア、完了ステップ、現在のステップ"
    override val graphLegendHeld = "定着"
    override val graphLegendShaky = "不安定"
    override val graphLegendDone = "完了"
    override val graphLegendActive = "進行中"
    override fun graphStats(nodes: Int, links: Int) = "${nodes}ノード • ${links}リンク"
    override val graphResetZoomCenterDesc = "ズームをリセットしてグラフを中央に配置"
    override fun graphInspectorEmpty(shownCount: Int) =
        "${shownCount}件のアイデア · ノードをタップして前提や根拠を確認、またはピンチで拡大縮小できます。"
    override val graphShakyNeedsPractice = "不安定 · 練習が必要"
    override val graphHeldProposition = "定着した命題"
    override val graphLinkedPremises = "関連する前提・基礎"
    override fun graphPriorsCount(count: Int) = "前提 ${count}件"
    override val graphInspectPremiseLabel = "前提を確認"
    override fun graphLeadsToConclusions(count: Int) = "導かれる結論 ${count}件"
    override val graphInspectConclusionLabel = "結論を確認"
    override val graphReasoningChain = "推論のつながり"
    override val graphInspectIdeaLabel = "アイデアを確認"
    override val graphWhyWeThinkYouHoldThis = "定着していると判断した理由"
    override val graphOpenRelatedSession = "関連セッションを開く"
    override val graphFoundationsOnly = "基礎のみ"
    override val graphAllSessions = "すべてのセッション"
    override val graphFoundation = "基礎"
    override fun graphFollowsFromIdeas(count: Int) = when (count) {
        0 -> "基礎"
        else -> "${count}件のアイデアから導出"
    }

    override val trailTitle = "先生の見立て"
    override val trailEmpty =
        "先生があなたの理解をどう見ているか、計画の変更、回答の履歴がここに表示されます。"
    override val trailTeachersNote = "先生のメモ"
    override val trailPlanSet = "計画を設定"
    override val trailStepDone = "ステップ完了"
    override fun trailStepStatus(status: StepStatus) = when (status) {
        StepStatus.DONE -> "ステップ完了"
        StepStatus.ACTIVE -> "現在のステップ"
        StepStatus.PENDING -> "未着手ステップ"
    }
    override val trailWaitingForAnswer = "回答待ち"
    override fun trailYouAnswer(answer: String, confidenceLabel: String) =
        "あなた: $answer ($confidenceLabel)"

    override fun trailPurposeLabel(purpose: QuestionPurpose) = when (purpose) {
        QuestionPurpose.PROBE -> "出発点"
        QuestionPurpose.PREDICT -> "予測"
        QuestionPurpose.CHECK -> "確認"
        QuestionPurpose.PRACTICE -> "練習"
        QuestionPurpose.PREFERENCE -> "好み"
    }

    override fun a11yRoadmapStart(title: String) = "開始: $title"
    override val a11yRoadmapGoal = "目標"
    override fun a11yRoadmapGoalWithTitle(title: String) = "目標: $title"
    override fun a11yRoadmapStepWithNumber(step: Int, total: Int, title: String) =
        "ステップ $step / $total: $title"
    override fun a11yRoadmapStep(title: String) = "ステップ: $title"

    override fun roadmapNodeStateLabel(state: RoadmapNodeState) = when (state) {
        RoadmapNodeState.DONE -> "完了"
        RoadmapNodeState.CURRENT -> "現在"
        RoadmapNodeState.OPEN -> "挑戦可能"
        RoadmapNodeState.LOCKED -> "ロック中"
    }

    override fun a11yRoadmapNodeStateWithMastery(stateLabel: String, percent: Int) =
        "$stateLabel、習得度 $percent%"

    override fun a11yRoadmapProgress(done: Int, total: Int) =
        "${total}ステップ中${done}ステップ完了"

    override fun a11yStreakCorrect(correct: Int, graded: Int) =
        "${graded}問中${correct}問正解"

    override fun a11yStreakAnswered(answered: Int) = "${answered}問回答済み"
    override fun a11yStreakZeroOfTotal(total: Int) = "${total}問中0問回答"
    override val a11yStreakNoChecks = "まだ確認問題はありません"
    override fun a11yMasteryPercentAndKnowledge(percent: Int, knowledgeLabel: String) =
        "習得度: $percent%、$knowledgeLabel"
    override fun a11yMasteryPercent(percent: Int) = "習得度: $percent%"
    override fun a11yMasteryKnowledge(knowledgeLabel: String) = "習得度: $knowledgeLabel"
    override val a11yMasteryStepComplete = "ステップ完了"
    override val a11yMasteryUnavailable = "習得度は利用できません"
    override val a11yFocusNoCards = "カードなし"
    override fun a11yFocusCardOfTotal(position: Int, total: Int) = "カード $position / $total"
    override fun a11yGraphStats(nodes: Int, links: Int) = "${nodes}ノード、${links}リンク"
    override fun a11yGraphCanvas(propositionCount: Int, planStepCount: Int): String {
        val planPart = if (planStepCount > 0) "と${planStepCount}個の計画ステップ" else ""
        return "${propositionCount}個のアイデア${planPart}を含む知識グラフマップ。リスト表示に切り替えるとすべてのアイデアを閲覧できます。"
    }
}
