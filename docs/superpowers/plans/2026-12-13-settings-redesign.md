# Settings UI/UX Redesign Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Design 5 Settings screens in Stitch matching the app's Earth Study / Roasted Pecan theme, and refactor `SettingsScreen.kt` into a multi-screen Settings Hub with unified multi-provider profile management.

**Architecture:** Use Stitch MCP (`projects/2007817420961519349`) to generate the 5 mobile UI screens first (Hub, AI Providers & Keys, Add/Edit Provider, Appearance & Language, Study & Sync). Then add in-place `updateToken(...)` support to `SettingsRepository` and `SettingsViewModel` using TDD, and split the 920-line `SettingsScreen.kt` into focused Compose sub-screens navigated via an internal `SettingsSection` state.

**Tech Stack:** Stitch MCP, Kotlin Multiplatform, Compose Multiplatform Material 3, `SettingsRepository`, `SettingsViewModel`, `kotlin.test`.

**Spec:** `docs/superpowers/specs/2026-12-13-settings-redesign-design.md`

## Global Constraints

- Stitch project: `2007817420961519349` (*LearnHarness Dual-Mode Session Screen*), Mobile device type, *Earth Study / Roasted Pecan* theme (`#8a5a3b` primary container, `#6e4326` primary, `#fff8f5` background, `Manrope` typography, `ROUND_EIGHT`).
- Preserve all existing `ProviderKind` values (`ANTHROPIC`, `OPENAI_COMPATIBLE`, `GROK`), `SecretStore` encryption, and `GitHubSync` OAuth device flow.
- Existing `SavedToken` entries must never be lost when adding, switching, or editing a provider profile.
- All code changes live in `D:/StudioProjects/LHM-wt/setting-ui-ux/shared/src/commonMain/kotlin/com/esum/learnfarmore/` and `commonTest/`.

## Review Focus

- **Editing an existing provider without re-entering the API key:** Leaving the API key field blank when editing an existing `SavedToken` must keep the existing stored secret in `SecretStore` and preserve `keyHint`.
- **Adding a local OpenAI-Compatible provider without an API key:** `ProviderKind.OPENAI_COMPATIBLE` with a non-blank `baseUrl` must be allowed to save without an API key (`requiresApiKey() == false`).
- **Deleting the currently active provider:** Removing the active `SavedToken` must cleanly fall back to the next remaining token (or clear `activeTokenId` if none remain) without crashing or leaving stale UI state.
- **Back navigation from sub-screens:** Pressing Back on any sub-screen returns to the Settings Hub; pressing Back on the Settings Hub invokes `onBack()` to exit Settings.
- **Empty `savedTokens` state:** When no tokens are saved, the Settings Hub subtitle and the AI Providers & Keys screen must show a clear empty-state prompt and `+ Add Provider` CTA.

---

### Task 1: Generate 5 Settings Screens in Stitch

**Files:**
- Artifact / Reference: Stitch project `2007817420961519349`

**Interfaces:**
- Consumes: Design spec `docs/superpowers/specs/2026-12-13-settings-redesign-design.md`
- Produces: 5 Stitch screen IDs and visual references for Tasks 3–4

- [ ] **Step 1: Read Stitch `generate_screen_from_text.json` schema**
- [ ] **Step 2: Generate Screen 1 — Settings Hub** in project `2007817420961519349` (`deviceType: "MOBILE"`, `modelId: "GEMINI_3_1_PRO"` or default) showing Back + "Settings", 4 grouped category cards with live summary subtitles (AI Providers & Keys, Appearance & Language, Study & Teacher, Sync & Usage), and local encryption footer.
- [ ] **Step 3: Generate Screen 2 — AI Providers & Keys** in project `2007817420961519349` showing Active Profile card, Saved Profiles list with one-tap switch, Edit/Delete icon buttons, and `+ Add Provider` CTA.
- [ ] **Step 4: Generate Screen 3 — Add / Edit Provider** in project `2007817420961519349` showing Provider chips (Anthropic / OpenAI-Compatible / Grok), Profile Name, masked API Key with Show toggle, Model, Fast Model, Custom Endpoint, and Save Provider button.
- [ ] **Step 5: Generate Screen 4 — Appearance & Language** in project `2007817420961519349` showing Theme Style 2-column preview cards, Normal accent swatches, Appearance Mode segmented control, Font Size segmented control, and Language chips.
- [ ] **Step 6: Generate Screen 5 — Study, Teacher & Sync** in project `2007817420961519349` showing Default Session View segmented control, Probe Question Limit, "View teacher's instructions" link, Usage Across Sessions summary card, and GitHub Sync card.
- [ ] **Step 7: Present the generated Stitch screen links/summaries to the user** so they can inspect the visual designs before/while implementing Compose.

---

### Task 2: Add In-Place `updateToken` & Immediate Study/Language Persistence

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/data/SettingsRepository.kt`
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/SettingsViewModel.kt`
- Test: `shared/src/commonTest/kotlin/com/esum/learnfarmore/data/ProviderSettingsTest.kt`
- Test: `shared/src/commonTest/kotlin/com/esum/learnfarmore/ui/settings/SettingsViewModelTest.kt`

**Interfaces:**
- Produces:
  - `SettingsRepository.updateToken(tokenId: String, provider: ProviderKind, label: String, model: String, baseUrl: String, fastModel: String, apiKey: String? = null): SavedToken?`
  - `SettingsViewModel.saveProviderForm(editingTokenId: String?, provider: ProviderKind, label: String, model: String, baseUrl: String, fastModel: String, apiKey: String)`
  - Immediate persistence in `SettingsViewModel.setDefaultSessionMode(mode)`, `SettingsViewModel.setLanguage(language)`, `SettingsViewModel.setProbeLimit(value)` (or explicit `saveStudyPreferences`).

- [ ] **Step 1: Write failing tests in `ProviderSettingsTest.kt` and `SettingsViewModelTest.kt`**
  - `updateTokenUpdatesMetadataAndKeepsExistingSecretWhenApiKeyBlank`
  - `updateTokenReplacesSecretAndUpdatesKeyHintWhenApiKeyProvided`
  - `saveProviderFormCreatesNewTokenWhenEditingIdIsNullAndUpdatesWhenPresent`
- [ ] **Step 2: Run tests to verify failure**
  - Run: `.\gradlew.bat :shared:testDebugUnitTest --tests "com.esum.learnfarmore.data.ProviderSettingsTest" --tests "com.esum.learnfarmore.ui.settings.SettingsViewModelTest"`
  - Expected: FAIL with unresolved reference `updateToken` / `saveProviderForm`.
- [ ] **Step 3: Implement `updateToken` in `SettingsRepository.kt` and `saveProviderForm` in `SettingsViewModel.kt`**
  - Update the matching `SavedToken` in `savedTokens`, update `secrets` & `keyHint` only if `apiKey` is non-blank, and if `tokenId == current.activeTokenId`, also sync top-level `provider`, `model`, `baseUrl`, `fastModel`.
  - Allow `OPENAI_COMPATIBLE` with non-blank `baseUrl` to save without an API key (storing empty secret / empty `keyHint` if none provided).
- [ ] **Step 4: Run tests to verify pass**
  - Run: `.\gradlew.bat :shared:testDebugUnitTest --tests "com.esum.learnfarmore.data.ProviderSettingsTest" --tests "com.esum.learnfarmore.ui.settings.SettingsViewModelTest"`
  - Expected: PASS
- [ ] **Step 5: Commit**
  - `git add shared/src/commonMain/kotlin/com/esum/learnfarmore/data/SettingsRepository.kt shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/SettingsViewModel.kt shared/src/commonTest/kotlin/com/esum/learnfarmore/data/ProviderSettingsTest.kt shared/src/commonTest/kotlin/com/esum/learnfarmore/ui/settings/SettingsViewModelTest.kt`
  - `git commit -m "feat(settings): add in-place SavedToken editing and provider form save"`

---

### Task 3: Split `SettingsScreen.kt` into Hub + Sub-Screens

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/SettingsScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/SettingsHubScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/ProvidersSettingsScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/ProviderEditorSheet.kt`
- Create: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/AppearanceSettingsScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/StudyAndSyncSettingsScreen.kt`

**Interfaces:**
- Consumes: `SettingsViewModel`, `SettingsViewModel.UiState`, `SettingsViewModel.SyncUiState`, `SettingsViewModel.UsageOverview`
- Produces: `SettingsScreen(container: AppContainer, onBack: () -> Unit)` managing `SettingsDestination` (`HUB`, `PROVIDERS`, `APPEARANCE`, `STUDY_AND_SYNC`) and modal `ProviderEditorSheet`.

- [ ] **Step 1: Create `SettingsHubScreen.kt`** with the 4 summary cards (`AI Providers & Keys`, `Appearance & Language`, `Study & Teacher`, `Sync & Usage`) and local encryption footer.
- [ ] **Step 2: Create `ProvidersSettingsScreen.kt` and `ProviderEditorSheet.kt`** with Active Profile card, Saved Profiles list (tap to switch immediately, Edit icon opens `ProviderEditorSheet` prefilled, Delete icon opens confirmation dialog), empty state, and `+ Add Provider` button.
- [ ] **Step 3: Create `AppearanceSettingsScreen.kt`** with Theme style grid, Normal theme accent swatches, Appearance mode, Font size, and Language chips.
- [ ] **Step 4: Create `StudyAndSyncSettingsScreen.kt`** with Default session view, Probe question limit, Teacher instructions dialog, Usage across sessions card, and GitHub sync card.
- [ ] **Step 5: Wire `SettingsScreen.kt`** to host the `Scaffold`, `TopAppBar` (dynamic title + back navigation between sub-screens and hub), `SnackbarHost`, and destination switching.
- [ ] **Step 6: Verify build & tests**
  - Run: `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`
  - Expected: `BUILD SUCCESSFUL`
- [ ] **Step 7: Commit**
  - `git add shared/src/commonMain/kotlin/com/esum/learnfarmore/ui/settings/`
  - `git commit -m "feat(settings): redesign settings into hub and focused sub-screens"`
