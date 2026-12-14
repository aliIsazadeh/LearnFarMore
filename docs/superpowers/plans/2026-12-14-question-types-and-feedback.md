# Question Types & Answer Feedback Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Support five explicit question kinds (`choice`, `multi_choice`, `pick`, `multi_pick`, `written`) globally across probing, lessons, and practice, with tap-first defaults, ungraded preference picks, locally graded multi-select, and teacher-graded written feedback.

**Architecture:** Extend `TeacherTools.ask_question` and `LearnerAnswer` to carry explicit `QuestionKind`, `QuestionPurpose.PREFERENCE`, `correct_options`, and multi-select fields, while adding a `grade_answer` tool for written answers across `proberSpecs`, `specs`, and `practiceSpecs`. Enforce `allowWrittenQuestions` (default `false`) and per-kind validation in `TeachingAgent`, project grades from persisted tool calls into `Transcript` / `LessonState` / `AnswerFeedback`, and render all five kinds cleanly across `SessionViewModel`, `FocusDeck`, `QuestionStepCard`, `AnswerDock`, and `TrailScreen`.

**Tech Stack:** Kotlin Multiplatform, Jetpack Compose Material 3, kotlinx.serialization, kotlinx.coroutines, Android host tests (`./gradlew :shared:testAndroidHostTest`).

**Spec:** `docs/superpowers/specs/2026-12-14-question-types-and-feedback-design.md`

## Global Constraints

- Five question kinds: `choice`, `multi_choice`, `pick`, `multi_pick`, `written`.
- Single-choice (`choice`) and multi-choice (`multi_choice`) graded questions keep only two verdicts: **Correct / Not quite**. Three verdicts (**Correct / Partially right / Not quite**) exist only for `written` answers.
- `ProviderSettings.allowWrittenQuestions: Boolean = false` (off by default); old serialized settings and sessions must decode without breaking.
- `pick` and `multi_pick` are ungraded, have no `"I don't know"`, no confidence row, and are excluded from mastery, streak dots, and calibration. They work globally (probing, teaching, practice) via `preference` / `probe` / `predict`, never `check`.
- Zero extra API calls per answer: `grade_answer` runs inside the teacher/prober/practice turn immediately after a written answer.
- Written questions are never batched; only `choice` and `multi_choice` `check` questions may be batched (up to 3).
- Clean-room prompt wording: never copy verbatim prose from `amosblomqvist/learnharness`.

## Review Focus

1. **Legacy session & settings JSON deserialization:** Old `LearnerAnswer` JSON has non-null `confidence` and no `selections`/`other`/`letTutorPick`; old `ProviderSettings` JSON has no `allowWrittenQuestions`; old `ask_question` tool calls have no `kind` or `correct_options`. Must decode cleanly and infer `choice` / `pick` / `written` identically to before (`QuestionKindsTest`, `ProviderSettingsTest`).
2. **Prober calling `grade_answer` + `probe_done` together:** When the final probe question is `written` and `probe_done` runs next, `TeachingAgent.apply` must accept `grade_answer` alongside `probe_done` while still rejecting any other tool or question paired with `probe_done` (`TeachingAgentTest`).
3. **Focus Mode written answer lifecycle:** Submitting a `written` answer must immediately pin `pendingReviewCardKey` so `"Checking your answer…"` stays visible without `FocusStreamingCard` replacing it, and once graded, holds for *every* verdict including `CORRECT` until the learner taps Next (`FocusDeckTest`).
4. **Ungraded picks & forgotten grades excluded from mastery/dots:** `pick`, `multi_pick`, and ungraded `written` answers must never produce red/green streak dots or reduce `stepStats` mastery, whereas `PARTIAL` written grades contribute `0.5f` and never count as `confidentWrong` (`LessonStateTest`).
5. **`multi_choice` exact-set grading & `"I don't know"` clearing:** Partial checkbox overlap on `multi_choice` must return `correct = false` (**Not quite**), selecting `"I don't know"` must clear checked options and skip confidence, and `grade_answer` on `"I don't know"` for `written` must weigh `0.1f` (`QuestionKindsTest`, `SessionViewModelActionTest`, `LessonStateTest`).

---

### Task 1: Domain & Tool Schema (`QuestionKind`, `PREFERENCE`, `LearnerAnswer`, `grade_answer`)

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/domain/Session.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/agent/TeacherTools.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/agent/SessionState.kt`
- Create: `shared/src/commonTest/kotlin/com/esum/learnfarmore/agent/QuestionKindsTest.kt`

**Interfaces:**
- Produces: `QuestionKind`, `AnswerVerdict`, `WrittenGrade`, `QuestionPurpose.PREFERENCE`, `Question(callId, prompt, purpose, options, correctOption, explanation, kind, correctOptions)`, `ToolCall.toWrittenGrade()`, `Question.isCorrect(LearnerAnswer)`, `Session.writtenGrades()`, `LearnerAnswer(answer, thinking, confidence: Confidence? = null, correct, selections, other, letTutorPick)`.

- [ ] **Step 1: Write the failing test** (`QuestionKindsTest.kt` testing legacy `LearnerAnswer` JSON decode with null/missing fields, `toQuestion()` kind parsing and inference for all 5 kinds, `multi_choice` exact-set grading + `"I don't know"`, `displayOptions()` preserving model order without `"I don't know"` for `pick`/`multi_pick`, and `toWrittenGrade()` / `Session.writtenGrades()`).
- [ ] **Step 2: Run test to verify it fails** (`.\gradlew.bat :shared:testAndroidHostTest --tests "*QuestionKindsTest"`).
- [ ] **Step 3: Implement domain, `TeacherTools`, and `SessionState` changes.**
- [ ] **Step 4: Run test and full suite to verify pass** (`.\gradlew.bat :shared:testAndroidHostTest`).
- [ ] **Step 5: Commit** (`feat: add question kinds, preference purpose, and grade_answer schema`).

---

### Task 2: `ProviderSettings.allowWrittenQuestions` & Prompts

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/data/SettingsRepository.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/agent/TeachingPrompt.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/agent/PracticePrompt.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/agent/TeacherRunner.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/data/ProviderSettingsTest.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/agent/PromptPartsAndGraphLookupTest.kt`

**Interfaces:**
- Consumes: `QuestionKind`, `QuestionPurpose.PREFERENCE`, `TeacherTools.GRADE_ANSWER`.
- Produces: `ProviderSettings.allowWrittenQuestions: Boolean = false`, `TeachingPrompt.parts(session, graph, allowWrittenQuestions)`, `PracticePrompt.parts(session, graph, allowWrittenQuestions)`.

- [ ] **Step 1: Write failing tests** for `ProviderSettings` decoding default `allowWrittenQuestions = false`, dynamic prompt answer-format section toggling on/off, and prompt coverage of `multi_pick`, `multi_choice`, `preference`, and `grade_answer`.
- [ ] **Step 2: Run tests to verify failure.**
- [ ] **Step 3: Implement `ProviderSettings`, `TeachingPrompt`, `PracticePrompt`, and `TeacherRunner` wiring.**
- [ ] **Step 4: Run `:shared:testAndroidHostTest` to verify pass.**
- [ ] **Step 5: Commit** (`feat: add allowWrittenQuestions setting and tap-first prompt updates`).

---

### Task 3: `TeachingAgent` Validation for All 5 Kinds, `PREFERENCE`, and `grade_answer`

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/agent/TeachingAgent.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/agent/TeachingAgentTest.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/agent/PracticeAgentTest.kt`

**Interfaces:**
- Consumes: `QuestionKind`, `QuestionPurpose.PREFERENCE`, `WrittenGrade`, `TeachingPrompt.parts(..., allowWrittenQuestions)`.
- Produces: `TeachingAgent(..., allowWrittenQuestions: Boolean = false)` validating all 5 question kinds, batching rules (`CHOICE`/`MULTI_CHOICE` checks only; `WRITTEN` never batched), `PREFERENCE` across all phases, `GRADE_ANSWER` validation, and `GRADE_ANSWER` + `PROBE_DONE` co-execution.

- [ ] **Step 1: Write failing tests** covering: `written` rejected when `allowWrittenQuestions = false`, `written` rejected in batch, `multi_choice` requires `>= 2` valid `correct_options`, `pick`/`multi_pick` allowed for `preference`/`probe`/`predict` across phases and rejected for `check`, `grade_answer` validation (must match answered `WRITTEN`, once only), and `grade_answer` + `probe_done` allowed together.
- [ ] **Step 2: Run tests to verify failure.**
- [ ] **Step 3: Implement `TeachingAgent` validation and pass `allowWrittenQuestions` from `TeacherRunner`.**
- [ ] **Step 4: Run `:shared:testAndroidHostTest` (update existing free-text `TeachingAgentTest`/`PracticeAgentTest` fixtures to pass `allowWrittenQuestions = true`).**
- [ ] **Step 5: Commit** (`feat: validate question kinds, preference purpose, and grade_answer in TeachingAgent`).

---

### Task 4: Mastery Scoring, `AnswerFeedback`, `Transcript`, and `Trail`

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/agent/LessonState.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/session/AnswerFeedback.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/session/Transcript.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/trail/Trail.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/trail/TrailScreen.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/agent/LessonStateTest.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/agent/AnswerFeedbackTest.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/ui/TrailTest.kt`

**Interfaces:**
- Consumes: `QuestionKind`, `AnswerVerdict`, `WrittenGrade`, `Session.writtenGrades()`.
- Produces: `TranscriptItem.Asked(..., writtenGrade: WrittenGrade? = null)`, `AnswerFeedback(verdict, text, explanation, gotRight, missing, modelAnswer)`, `answerFeedback(question, answer, writtenGrade)`, `masteryWeight(answer, verdict)`, `TrailItem.Exchange(..., writtenGrade)`.

- [ ] **Step 1: Write failing tests** for `answerFeedback` (`MULTI_CHOICE`, `WRITTEN` all 3 verdicts, `PICK`/`MULTI_PICK` null), `LessonState` mastery (`PARTIAL = 0.5f`, `WRITTEN` `"I don't know"` = `0.1f`, `PICK`/`MULTI_PICK`/ungraded `WRITTEN` excluded), `Transcript` attaching `WrittenGrade` from later turns, and `Trail` handling `PREFERENCE` + nullable confidence.
- [ ] **Step 2: Run tests to verify failure.**
- [ ] **Step 3: Implement `AnswerFeedback`, `Transcript`, `LessonState`, `Trail`, and `TrailScreen`.**
- [ ] **Step 4: Run `:shared:testAndroidHostTest` to verify pass.**
- [ ] **Step 5: Commit** (`feat: support multi-choice, written grades, and ungraded picks in feedback, mastery, and trail`).

---

### Task 5: `SessionViewModel` Multi-Select Drafts + Settings & Mode Dropdown Toggles

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/session/SessionViewModel.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/SettingsViewModel.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/StudyAndSyncSettingsScreen.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/session/components/SessionModeSwitch.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/ui/session/SessionViewModelActionTest.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/ui/settings/SettingsViewModelTest.kt`

**Interfaces:**
- Produces: `SessionViewModel.UiState(..., allowWrittenQuestions, draftSelections, draftOtherText, draftLetTutorPick)`, `toggleDraftSelection`, `toggleSelectAllDraftOptions`, `setDraftOtherText`, `setDraftLetTutorPick`, `setAllowWrittenQuestions`, `SettingsViewModel.setAllowWrittenQuestions`.

- [ ] **Step 1: Write failing tests** in `SessionViewModelActionTest` and `SettingsViewModelTest` for `multi_choice` submission + `"I don't know"` clearing, `multi_pick` selections + `other` + `letTutorPick` with null confidence, `pick` submission without confidence, `written` `"I don't know"`, and `allowWrittenQuestions` persistence.
- [ ] **Step 2: Run tests to verify failure.**
- [ ] **Step 3: Implement `SessionViewModel`, `SettingsViewModel`, `StudyAndSyncSettingsScreen`, and `SessionModeDropdown` toggle.**
- [ ] **Step 4: Run `:shared:testAndroidHostTest` to verify pass.**
- [ ] **Step 5: Commit** (`feat: add multi-select draft state and allowWrittenQuestions toggles`).

---

### Task 6: `FocusDeck` State Machine for Written Pending Review & `MULTI_CHOICE`

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/lesson/FocusDeck.kt`
- Modify: `shared/src/commonTest/kotlin/com/esum/learnfarmore/ui/lesson/FocusDeckTest.kt`

**Interfaces:**
- Consumes: `QuestionKind`, `TranscriptItem.Asked.writtenGrade`, `answerFeedback(question, answer, writtenGrade)`.
- Produces: `FocusDeckState.isAwaitingWrittenGrade()`, `FocusBottomBarMode.AnsweredFeedback(..., checkingWrittenAnswer: Boolean = false)`.

- [ ] **Step 1: Write failing tests** in `FocusDeckTest` for: written submit pinning `pendingReviewCardKey` immediately during `"Checking your answer…"` and holding on `CORRECT`/`PARTIAL`/`INCORRECT` until `goNext()`, `multi_choice` holding on wrong and advancing on right, and `pick`/`multi_pick` advancing cleanly.
- [ ] **Step 2: Run `FocusDeckTest` to verify failure.**
- [ ] **Step 3: Implement `FocusDeck.kt` updates.**
- [ ] **Step 4: Run `:shared:testAndroidHostTest` to verify pass.**
- [ ] **Step 5: Commit** (`feat: hold FocusDeck on written answers until graded and reviewed`).

---

### Task 7: UI Rendering Across Focus, Cards, and Chat + Final Verification

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/session/components/QuestionStepCard.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/session/components/SessionCardList.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/lesson/LessonScene.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/session/SessionScreen.kt`

- [ ] **Step 1: Update `QuestionStepCard.kt`** to render active & answered states for all 5 kinds (`choice`, `multi_choice`, `pick`, `multi_pick` with Select all / Not sure — you pick for me / Something else…, `written` with `"I don't know"` button, `"Checking your answer…"`, and structured 3-part written grade callout).
- [ ] **Step 2: Update `SessionCardList.kt`, `LessonScene.kt`, and `SessionScreen.kt`** to thread new draft state/callbacks into Focus Mode, Cards Mode, and Chat `AnswerDock`, suppress `FocusStreamingCard` while `focusDeck.isAwaitingWrittenGrade() || focusDeck.pendingReviewCardKey != null`, update streak dots (skip ungraded picks/written, amber for `PARTIAL`), and wire `allowWrittenQuestions` in `SessionModeDropdown`.
- [ ] **Step 3: Run full unit test suite and Android debug build:**
  `.\gradlew.bat :shared:testAndroidHostTest :androidApp:assembleDebug`
- [ ] **Step 4: Commit** (`feat: render all five question kinds and written feedback across Focus, Cards, and Chat`).
