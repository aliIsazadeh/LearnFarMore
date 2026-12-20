# Architecture

LearnFarMore is a Kotlin Multiplatform (KMP) + Compose Multiplatform app targeting Android and iOS. Shared business logic, persistence, AI tutoring orchestration, and UI live in `shared/src/commonMain/kotlin/com/esum/learnfarmore/`.

## Package Layout

| Package | Responsibility |
| --- | --- |
| `agent` | Tutoring engine (`TeachingAgent`, `TeacherRunner`), tool specs/schemas (`TeacherTools`, `TeacherToolSchemas`), validation (`QuestionValidator`), prompts, grading, debriefing, and LLM clients (`ModelClient`). |
| `data` | Local JSON persistence (`JsonFileStore`), platform secret storage (`SecretStore`), repositories (`SettingsRepository`, `SessionRepository`, `GraphRepository`), and settings models (`SettingsModels`). |
| `domain` | Pure serializable models: `Session`, `PlanStep`, `StepRun`, `KnowledgeGraph`, `Proposition`, `LearnerAnswer`, `LhMessage`, and spaced-repetition `ReviewScheduler`. |
| `sync` | Optional GitHub-backed sync for graph/session data. |
| `ui` | Compose Multiplatform screens (`home`, `session`, `lesson`, `roadmap`, `graph`, `settings`, `trail`), shared `components` (including `MarkdownParser` + `RichText`), `theme` (`ColorSchemes`, `Typography`, `Shapes`), `i18n`, and `accessibility`. |

Dependency injection is intentionally manual via `AppContainer`, avoiding heavy DI frameworks.

## Data Flow

```mermaid
flowchart LR
    UI["Compose UI (Screens & Scenes)"] --> VM["ViewModel (e.g. SessionViewModel)"]
    VM --> Runner["TeacherRunner"]
    Runner --> Agent["TeachingAgent"]
    Agent --> Validator["QuestionValidator & Tool Handlers"]
    Agent --> Client["ModelClient (Anthropic / OpenAI-compatible / Grok)"]
    Runner --> Repos["SessionRepository / GraphRepository"]
    Repos --> Store["JsonFileStore"]
    Settings["SettingsRepository"] --> Store
    Settings --> Secrets["SecretStore (Keystore / Keychain)"]
    Repos -. optional .-> Sync["sync (GitHub)"]
```

- **UI → ViewModel:** Screens observe `StateFlow<UiState>` from ViewModels and emit user intents (answers, mode switches, retries, tangent questions).
- **ViewModel → TeacherRunner:** Coordinates background execution per session, streaming text deltas, and persisting intermediate states.
- **TeacherRunner → TeachingAgent → ModelClient:** Runs up to `maxModelCalls` iterations per turn, applying validated tool calls (`ask_question`, `grade_answer`, `probe_done`, `set_plan`, `set_step_status`, `record_practice_result`, etc.) and returning updated `TeachingState`.

## `LessonStage` State Machine

```mermaid
stateDiagram-v2
    [*] --> Probing
    Probing --> Planning: probe_done
    Planning --> Roadmap: set_plan
    Roadmap --> InStep: startOrResumeStep
    InStep --> Debrief: step closed (done / question cap / replanned)
    Debrief --> Roadmap: acknowledgeDebrief
    Roadmap --> Complete: all steps done
    Complete --> Roadmap: retry / review
```

Practice sessions bypass the lesson plan/roadmap and run directly in the classic session scaffold against target propositions from the `KnowledgeGraph`.

## Persistence, Secrets & Sync

- **Local data:** `SessionRepository`, `GraphRepository`, and `SettingsRepository` serialize state to JSON files through `JsonFileStore` under a `Mutex` on `Dispatchers.IO`.
- **Secrets:** API keys are never written to JSON settings. They live in platform-backed `SecretStore` (Android Keystore / iOS Keychain), while `ProviderSettings` stores only masked hints (`maskApiKey`).
- **Optional GitHub sync:** The `sync` package mirrors knowledge/session data when explicitly configured by the user.
