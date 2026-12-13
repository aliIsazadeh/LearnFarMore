# Settings UI/UX Redesign — Design Spec

**Date:** 2026-12-13  
**Branch:** `setting-ui-ux`  
**Worktree:** `D:/StudioProjects/LHM-wt/setting-ui-ux`  
**Stitch Project:** `2007817420961519349` (*LearnHarness Dual-Mode Session Screen*)

---

## 1. Intent & Why

The current `SettingsScreen.kt` (920 lines) packs nine distinct sections into a single long vertical scroll:
1. Local storage banner
2. Saved tokens
3. Model provider configuration (Provider chips, Model, Fast model, Endpoint, Probe limit)
4. Add API token
5. Appearance (Theme style, Normal accent colors, Appearance mode, Font size, Language)
6. Study preferences
7. Global Save button + Teacher instructions
8. Usage across sessions
9. GitHub sync

Because **Saved tokens**, **Model provider**, and **Add API token** are split across three separate cards, managing multiple providers feels disconnected and error-prone, and the overall screen is visually overwhelming on mobile.

This redesign replaces the single-scroll wall with a clean **Settings Hub + focused sub-screens**, and turns **AI Providers & Keys** into a first-class multi-provider profile list.

---

## 2. Goals, Non-Goals & Anti-Goals

### Goals
- **Settings Hub + Sub-screens (Option A):** Reduce cognitive load with a scannable hub showing live summary subtitles for each category.
- **Unified Multi-Provider Management:** Treat each `SavedToken` as a complete provider profile (provider, label, model, fast model, endpoint, masked key). Tapping a profile switches to it immediately; dedicated Edit and Delete actions manage it cleanly.
- **Stitch Design First:** Generate all 5 mobile screens in Stitch project `2007817420961519349` using the app's existing *Earth Study / Roasted Pecan* design system (`#8a5a3b` primary container, `#6e4326` primary, `#fff8f5` warm paper background, `Manrope` typography, `ROUND_EIGHT`).
- **Immediate Persistence:** Eliminate the confusing bottom-of-page global Save button where settings already persist immediately (Appearance, Study, Provider switch, Provider form Save).

### Non-Goals
- Changing `ProviderKind` (`ANTHROPIC`, `OPENAI_COMPATIBLE`, `GROK`) or adding new AI providers.
- Rewriting `SecretStore` encryption or `GitHubSync` OAuth device flow.
- Redesigning non-Settings screens.

### Anti-Goals
- Never silently overwrite or lose existing saved tokens when adding, switching, or editing a provider profile.
- Never require extra confirmation to switch active providers (only Delete requires a confirmation dialog).

---

## 3. Constraints

- **Platform:** Kotlin Multiplatform (Compose Multiplatform in `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/`).
- **Data Layer:** `SettingsRepository.kt` and `SettingsViewModel.kt` already store `SavedToken(id, provider, label, model, baseUrl, keyHint, fastModel)`. Editing an existing token in-place will require an `updateToken` method on `SettingsRepository` and `SettingsViewModel` (and optionally keeping existing secret key if the API key field is left blank during edit).
- **Design System:** Must match Stitch project `2007817420961519349` (*Earth Study / Roasted Pecan* light palette & *Warm Ink Study* dark palette).

---

## 4. Approaches Considered

| Approach | Summary | Trade-offs | Decision |
|---|---|---|---|
| **Option A: Settings Hub + Sub-screens** | Main hub with 4 category rows + live summaries, drilling into dedicated sub-screens, plus a sheet/form for Add/Edit Provider. | Adds 1 tap to reach a category, but eliminates scroll clutter and gives multi-provider lists full breathing room. | **Chosen** |
| **Option B: Single Screen with Tabs / Accordions** | Keep one screen, split into top tabs or collapsible cards. | Zero navigation boilerplate, but cramped on mobile width and harder to scale as settings grow. | Rejected |

---

## 5. Screen Architecture (5 Screens)

### Screen 1: Settings Hub
- **Top Bar:** Back arrow + `"Settings"`.
- **Category List:** Clean cards/rows with icon, title, live summary subtitle, and chevron:
  1. **AI Providers & Keys** — Subtitle: active provider, model, and label (e.g., `Anthropic · claude-sonnet-4-5 · Work`), plus saved count badge if > 1.
  2. **Appearance & Language** — Subtitle: theme style, mode, language (e.g., `Normal (Pecan) · System · English`).
  3. **Study & Teacher** — Subtitle: default session mode + probe limit if set (e.g., `Cards view · Default probing`).
  4. **Sync & Usage** — Subtitle: GitHub sync status + total token summary (e.g., `GitHub Sync Off · 12.4k tokens`).
- **Footer:** Subtle local encryption note (`Encrypted & stored locally on this device`).

### Screen 2: AI Providers & Keys
- **Top Bar:** Back arrow + `"AI Providers & Keys"` + `+ Add` action button.
- **Active Profile Section:** Highlighted card for the currently active `SavedToken` (provider badge, label, model, fast model if set, endpoint if custom, masked key `••••xxxx`, Edit icon, Delete icon).
- **Saved Profiles Section:** List of inactive `SavedToken` cards. Tapping a card switches to it immediately with visual feedback. Each card has Edit and Delete icon actions.
- **Empty State:** Friendly prompt with primary `"Add Provider"` CTA when `savedTokens` is empty.
- **Primary Bottom CTA / FAB:** `"+ Add Provider"`.

### Screen 3: Add / Edit Provider (Modal Sheet or Sub-screen)
- **Header:** `"Add Provider"` or `"Edit Provider"` + Close/Back.
- **Fields:**
  - Provider selector chips (`Anthropic`, `OpenAI-Compatible`, `Grok`)
  - Profile Name / Label (optional, e.g., `"Work Anthropic"`)
  - API Key (masked with Show/Hide toggle; when editing, placeholder `"Leave blank to keep existing key"`)
  - Model (defaults to `provider.defaultModel`)
  - Fast Model (optional, for debriefs/extraction/compaction)
  - Custom Endpoint URL (optional, with provider-specific hint)
- **Action:** Full-width `"Save Provider"` button.

### Screen 4: Appearance & Language
- **Top Bar:** Back arrow + `"Appearance & Language"`.
- **Sections (auto-saved on tap):**
  - Theme Style (2-column preview cards: Normal, Digital Art, Sci-Fi, High Contrast, Focus)
  - Normal Theme Colors (animated visibility when Normal is selected; 8 accent swatches)
  - Appearance Mode (Segmented: System / Light / Dark)
  - Font Size (Segmented: Small / Default / Large)
  - Language (Filter chips: English, فارسی, Español, Français)

### Screen 5: Study, Teacher & Sync
- **Top Bar:** Back arrow + `"Study & Sync"` (or split cleanly into two cards on one sub-screen, or Study & Teacher + Sync & Usage):
  - **Study Preferences:** Default session view (Focus / Cards / Chat — auto-saved) + Probe question limit (testing) + `"View teacher's instructions"` button opening the prompt dialog.
  - **Usage Across Sessions:** Total tokens, cache savings, request count, and active session count.
  - **GitHub Sync:** Connect/Disconnect GitHub OAuth device flow, repository input, auto-sync toggle, and `"Sync now"` status.

---

## 6. Next Steps (After Approval)
1. Create implementation plan via `superpowers:writing-plans`.
2. Generate all 5 screens in Stitch (`projects/2007817420961519349`) and review screenshots with the user.
3. Implement the multi-screen Settings UI and `updateToken` support in `shared/` and verify with tests.
