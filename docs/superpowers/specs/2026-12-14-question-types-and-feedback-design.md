# Question Types & Answer Feedback — Design

**Date:** 2026-12-14
**Size:** Project (agent tool schema, agent validation, answer model, Focus/Cards/Chat UI, prompts, settings)

## Intent & Why
While testing, two things felt wrong to the learner:
1. Written (free-text) questions get no verdict at all — no "was that right?", no explanation. `answerFeedback()` returns null whenever `correctOption == null`.
2. When probing a broad goal ("side effects in Jetpack Compose"), or when asking a preference/scope question mid-lesson or in practice, the tutor forces a graded single-choice question with "I don't know" and a confidence row. Preference questions have no right answer; learners should be able to pick one or tick several options with no confidence step. And when a graded question genuinely has multiple right answers ("select all that apply"), the app should support that too.

Also: the app is used on a phone, so the learner should tap, not type. Written questions appear only when the learner asks for them.

## Goals
- Five explicit question kinds across the whole app (probing, lessons, and practice), each with the right selection, grading, and feedback (table below).
- Written answers get a teaching verdict: verdict + what you got right + what was missing + a short model answer (when not fully right).
- Preference / area-selection questions (`pick`, `multi_pick`) are ungraded, have no confidence and no "I don't know", and work globally (probing, lessons, and practice).
- Graded "select all that apply" (`multi_choice`) works globally for checks, predictions, probes, and practice — locally graded as **Correct** (exact match) or **Not quite** (anything else), with a per-option breakdown and inline WHY.
- Tap-first by default; written questions only when the learner turns them on.
- Broad goals: the prober asks the area question first, and the roadmap visibly covers only the chosen areas.
- Zero extra model calls per answer.

## Non-goals
- A separate fast-model grader, hints for written answers, voice input.
- Per-session (rather than global) written-question setting.

## Anti-goals (failure even if it "works")
- Ungraded picks shown as wrong / red dots / lowering mastery.
- Extra API round trips per answer, or wasted round trips from rejecting fixable questions.
- Old saved sessions failing to load or rendering differently.

## Question kinds

| Kind (`kind` wire value) | Options | Selection | "I don't know" | Confidence | Grading & feedback |
| --- | --- | --- | --- | --- | --- |
| Graded choice (`choice`) | 4, shuffled (stable per question) | 1 | yes, app-added | required (skipped for I don't know) | instant local: **Correct / Not quite** only, + inline WHY (existing behaviour) |
| Graded multi-choice (`multi_choice`) | 4–6, shuffled (stable per question) | ≥1 checkboxes (select all that apply) | yes, app-added (clears checkboxes) | required (skipped for I don't know) | instant local: exact match = **Correct**, anything else = **Not quite**, + per-option breakdown (right picks, missed right answers, wrong picks) + inline WHY |
| Pick one (`pick`) | 2–6, model order | 1 | no | none | ungraded; neutral "Your pick" badge; usable anywhere (probing, lessons, practice) |
| Pick many (`multi_pick`) | 2–8, model order | ≥1, plus **Select all**, **Not sure — you pick for me**, **Something else…** (short text field) | no | none | ungraded; neutral "Your picks" badge; usable anywhere (probing, lessons, practice) |
| Written (`written`) | none | text box | quick "I don't know" button | required (skipped for I don't know) | graded by the teacher in its next turn: **Correct / Partially right / Not quite** + got right + missing + model answer |

All choice-based graded questions (`choice` and `multi_choice`) keep only two verdicts (**Correct / Not quite**). Three verdicts exist only for written answers.

## Decisions (the how)

### Tool schema (`TeacherTools.ask_question`)
- Add `kind` enum: `choice | multi_choice | pick | multi_pick | written`.
- Add `correct_options` array parameter: required for `multi_choice` (≥2 exact strings copied from `options`).
- `correct_option` required only for `choice`; `explanation` required for both `choice` and `multi_choice`.
- Add `QuestionPurpose.PREFERENCE` (`"preference"`, label `"Preference"`) allowed in all phases (probing, teaching, and practice), so preference questions never inflate `CHECK` counts or pollute graph extraction.
- Kind + purpose rules:
  - `pick` / `multi_pick` are allowed globally across probing, teaching, and practice (with purpose `preference`, `probe`, or `predict`); never with purpose `check` (a step check must be gradable).
  - `choice` / `multi_choice` are allowed for `probe`, `predict`, `check`, and `practice`.
  - `written` is allowed only when `allowWrittenQuestions` is on.
- Kind inference when `kind` is missing (legacy sessions and lenient model output):
  - options + ≥2 valid `correct_options` → `multi_choice`
  - options + valid `correct_option` → `choice`
  - options, no `correct_option`/`correct_options`, purpose `probe` or `preference` → `pick` (shown immediately instead of rejecting — saves a round trip)
  - options, no `correct_option`/`correct_options`, other purposes → rejected as today
  - no options → `written`

### Written-questions setting
- New `ProviderSettings.allowWrittenQuestions: Boolean = false` (serialized with default so old settings load).
- Toggle in Settings › Study, plus a quick toggle in the lesson's mode dropdown so the learner can flip it mid-lesson.
- The current value is written into the dynamic prompt section. When off, `TeachingAgent` rejects `written` questions with: "Not shown. The learner answers by tapping; ask this as multiple choice." (hard rule, deterministic).
- Prompts (`TeachingPrompt` STYLE, `PracticePrompt` STYLE) change from "use a short free answer only when no set of choices can test the idea" to tap-first wording that respects the setting, and document all five question kinds.

### Grading written answers (`grade_answer` tool)
- New tool `grade_answer(call_id, verdict: correct|partial|incorrect, got_right, missing, model_answer)`; `missing`/`model_answer` may be empty when verdict is correct. Available to the prober, the teacher and the practice coach (added to `proberSpecs`, `specs` and `practiceSpecs`). *(Builder's call)*
- The prober may call `grade_answer` in the same turn as `probe_done`. `grade_answer` is the only tool allowed alongside `probe_done`, so the last probe answer is graded before planning starts. *(Builder's call)*
- Teacher must call it in the turn right after a written answer arrives, alongside its normal reply (no extra model call).
- Validation: `call_id` must be an answered, not-yet-graded `written` question; one grade per question; otherwise error result.
- The grade is read from the persisted `grade_answer` tool call (no new storage). If the teacher forgets, the answer stays neutral (ungraded, no penalty).
- Mastery: `choice` and `multi_choice` use the existing confidence weights (`correct == true/false`, `"I don't know"` = 0.1). Written `correct` uses the existing confidence weights; `partial` = 0.5 flat; `incorrect` uses the existing wrong weights. Ungraded answers (`pick`, `multi_pick`, ungraded `written`) are excluded from mastery, streak dots and calibration.
- "I don't know" on a written question: the answer is sent as `I don't know` with confidence `GUESS`. The teacher still calls `grade_answer` with verdict `incorrect` and a `model_answer`, so the learner sees the strong answer. When graded, it weighs 0.1, the same as "I don't know" on a choice question. If the teacher forgets to grade it, it stays neutral. *(Builder's call)*
- Written questions are never batched: only locally graded `check` questions (`choice` and `multi_choice`) may be batched (up to 3) in one turn. A `written` question must be the only question in its turn, otherwise it is rejected with "Not shown. Ask a written question on its own." *(Builder's call)*

### Answer model (`LearnerAnswer`)
- `confidence` becomes nullable with default `null` (old JSON still decodes).
- Add `selections: List<String> = emptyList()`, `other: String = ""`, `letTutorPick: Boolean = false`. Used by both `multi_pick` and `multi_choice`. For picks and multi-choice, `answer` holds a readable joined string (or `"I don't know"`) so the teacher and older screens still read it.

### Prober and teacher behaviour
- Prober: for a broad goal, the first question is a `multi_pick` of areas. `probe_done` summary must list the chosen areas (or "learner asked tutor to pick").
- Teacher: `set_plan` covers only the chosen areas (or sensible defaults when the tutor picks). During teaching or practice, the tutor may also use `pick`/`multi_pick` with `purpose = "preference"` whenever asking the learner which direction, example, or focus area they prefer.

### UI (Focus, Cards and Chat modes, plus Trail)
- Active cards:
  - `choice`: existing radio list + `"I don't know"` + confidence + Submit.
  - `multi_choice`: checkbox list (shuffled) + `"I don't know"` (mutually exclusive with checkboxes) + confidence (skipped for `"I don't know"`) + Submit (shows count when ≥1 checked).
  - `pick`: radio list (model order), no `"I don't know"`, no confidence, Continue button.
  - `multi_pick`: checkbox list (model order) with **Select all**, **Not sure — you pick for me**, **Something else…** (short text field); no `"I don't know"`, no confidence; Continue button shows count (`"Continue (2)"`).
  - `written`: text box, quick `"I don't know"` button; remove `"Select an option to continue"` for text answers.
- Answered cards:
  - `multi_choice`: green **Correct** or red **Not quite** badge; each option clearly marked as right pick (green check), missed right answer (green outline/check), or wrong pick (red X), plus inline `WHY` when **Not quite**. Focus Mode holds on **Not quite** just like `choice`.
  - `written`: after submit, shows `"Checking your answer…"` in place; verdict fills the same card when the teacher's reply lands (green Correct / amber Partially right / red Not quite, ✓ got right, ✗ missing, `"Strong answer: …"`).
  - Focus Mode, written questions: on submit, set `pendingReviewCardKey` to the written card right away. While its grade hasn't arrived, the card stays on screen showing `"Checking your answer…"`, and the teacher's streaming text does not replace it. The streaming card is suppressed for this case. Once the grade lands, the card holds for every verdict, including Correct, until the learner taps Next. Wrong `choice` and `multi_choice` answers keep the hold-on-wrong behaviour. *(Builder's call)*
  - Ungraded answered cards (`pick`, `multi_pick`): neutral `"Your pick"` / `"Your picks"` badge with the chosen chips; never red/green.
- `AnswerDock` (Chat mode) and `TrailScreen` render all five kinds.

## Approaches considered
1. **Teacher grades written answers in its next turn via `grade_answer`, while `choice` and `multi_choice` grade locally — selected.** Zero extra calls, written verdicts always agree with what the teacher says next, and choice/multi-choice feedback is instant.
2. Separate fast-model grader on submit. Slightly faster written verdict, but an extra API call per written answer and risk of grader/teacher disagreement.

## Left to the builder
- Exact composable structure and file split for the new cards.
- Exact prompt wording (must keep the clean-room rule: no text copied from amosblomqvist/learnharness).
- Test layout, following existing tests in `shared/src/androidHostTest` (run with `./gradlew :shared:testAndroidHostTest`).
