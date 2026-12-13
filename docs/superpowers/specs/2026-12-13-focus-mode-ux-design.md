# Focus Mode UX Overhaul — Design Spec

## Intent & Why
Focus Mode is the best way to study on mobile—one idea or question at a time—and should be the **default** experience across learning and practice sessions. Today, four UX issues hold it back:
1. It is not the default mode (`CARDS` is).
2. Missing a question doesn't explain *why* inline—the app only prints `"Not quite. The correct answer is: …"` and then spawns a separate teacher card/step.
3. Options reuse the chat `AnswerDock` (`FlowRow` of `FilterChip`s) at the bottom, so they blend in like chat pills instead of clear clickable choices.
4. Four stacked top bars (~185dp) eat too much vertical space before the Focus card even starts.

## Visual Direction (Stitch Mockups)
Generated in Stitch project `LearnHarness Dual-Mode Session Screen`:
- Active Question screen (`projects/2007817420961519349/screens/330229d6df4d4e9ca37e2ab30054f977`)
- Wrong Answer Inline Explanation screen (`projects/2007817420961519349/screens/da6b5fb813d5427197a1e18c6c197c64`)

## Approaches Considered
- **Approach A (Single Top Bar + Bottom Pager):** Minimal top chrome (~56dp), but crowds the bottom dock when confidence + Submit are visible.
- **Approach B (Picked — Slim 2-Row Header):** Collapses the 4 stacked bars into ~80dp: Row 1 (`✕ | Title | [Focus ▾] | ?`) + Row 2 (`streak dots + answered count | ‹ 3/5 ›`). Keeps Previous/Next always reachable without crowding the bottom dock.
- **Approach C (Stories-Style Segmented Bar + Overflow Menu):** Maximum space (~56dp), but hides mode switching and makes single-step back navigation less discoverable.

## Decided Design

### 1. Focus Mode as Default
- Default `ProviderSettings.defaultSessionMode`, `SessionViewModel.UiState.displayMode`, and `SettingsViewModel.UiState.defaultSessionMode` to `SessionDisplayMode.FOCUS`.
- Applies to learning sessions (`LessonScene`) as well as probing/planning/practice (`ClassicSessionScaffold`).

### 2. Slim 2-Row Top Chrome (~80dp total)
- **Row 1 (~48dp):** `[✕ / ←]` · single-line title · compact **`Focus ▾`** dropdown chip (switches between `Focus`, `Cards`, `Chat`) · `[?]` side-question button (or `Roadmap`/`Trail` in classic scaffold).
- **Row 2 (~32dp):** Left shows streak dots + answered count (or compact plan progress in classic scaffold); right shows compact **`‹  3 / 5  ›`** card pager (replacing the full-width `FocusDeckPagerBar`).
- **Swipe navigation:** Keep tap on `‹` / `›` and add horizontal swipe on the Focus card area as a natural complement.

### 3. Tactile Clickable Option Cards (Inside the Focus Card)
- In Focus Mode, **do not** use `AnswerDock`'s `FilterChip` `FlowRow` for MCQ options.
- Render full-width elevated/bordered option cards directly inside the Focus card with rounded `A / B / C / D` badges, generous vertical padding, and clear selected state (`primaryContainer` fill, `1.5dp` primary border, filled primary badge).
- Render **`"I don't know"`** as a quieter, subtly styled secondary clickable row below options A–D (no letter badge).
- Keep the optional `"Add a note (optional)"` toggle inside the card below the options.
- **Free-text questions** still render `OutlinedTextField` cleanly inside the card.

### 4. Confidence Selector Disabled for "I don't know"
- The pinned bottom dock holds only:
  - **"How sure are you?"** 3-segment selector (`Guess | Unsure | Confident`)
  - Full-width **"Submit Answer"** button
- When `"I don't know"` is selected:
  - The confidence selector is **disabled** (visually dimmed and non-interactive, with no selection required).
  - **"Submit Answer"** is immediately **enabled** (submits `Confidence.GUESS` under the hood to preserve existing `LearnerAnswer` schema compatibility).
- For any other option (or non-blank free text), confidence is enabled and required before Submit is enabled.

### 5. Inline "Why It's Wrong" — Not Another Step
- **Tool schema & prompt (`TeacherTools.kt`, `TeachingPrompt.kt`, `PracticePrompt.kt`):**
  - Add an optional `explanation` string parameter to `ask_question` (required whenever `options` is provided): a concise 1–2 sentence explanation of why the correct option is right and why the common misconception fails.
  - Parse `explanation` onto `Question(explanation: String? = null)` (fully backwards-compatible with existing stored sessions where `explanation` is null).
  - Instruct the teacher not to repeat the explanation as a separate message when `explanation` already covers it.
- **Deck & Stay-On-Card Behavior (`FocusDeck.kt`, `LessonScene.kt`):**
  - When the learner submits an **incorrect** (or `"I don't know"`) graded MCQ answer:
    - Stay on the **same card** (do **not** auto-advance to a new teacher card or to the next pending question in a batch).
    - Lock the options in review state: wrong pick highlighted in soft red with `✕`, correct pick in soft sage with `✓`, unselected options dimmed.
    - Reveal the inline **`WHY`** callout box directly inside the same card (tinted surface + left accent bar) showing `question.explanation` (falling back to `"The correct answer is: …"` for legacy questions without `explanation`).
    - Bottom dock shows a single full-width **`Continue`** / **`Next`** button (or `Thinking...` indicator only if the next card isn't ready yet, while keeping the user on the current card so they can finish reading).
  - When the learner submits a **correct** answer:
    - Show the positive verdict and smoothly advance (or let them tap Next if a follow-up is ready).

## Goals, Non-Goals & Constraints
- **Goals:** Focus Mode default; instant inline wrong-answer explanation on the same card; clear clickable option cards; disabled confidence for `"I don't know"`; ~100dp more vertical space for content.
- **Non-Goals:** Redesigning `Cards` or `Chat` modes beyond sharing the compact header mode dropdown; adding local retry/re-answer on graded checks (keeps learner model honest).
- **Constraints:** Kotlin Multiplatform / Compose Multiplatform (`shared/src/commonMain`), backwards-compatible with existing persisted sessions and `LearnerAnswer` JSON, must pass existing + new `commonTest` unit tests.
