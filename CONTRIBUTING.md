# Contributing

Thanks for helping improve **LearnFarMore**!

## Prerequisites

- **JDK 21**
- **Android SDK** (for building `:androidApp` and running Android host tests)
- **Xcode** on macOS (only required for iOS simulator builds/tests)

## Build & Test

Run all shared unit tests and assemble the Android debug APK:

```bash
./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug
```

Run a single test class or method:

```bash
./gradlew :shared:testAndroidHostTest --tests "com.esum.learnfarmore.agent.TeachingAgentTest"
```

## Code Style & Conventions

- Follow **`.editorconfig`** (4-space indent for Kotlin, 120-character max line length, LF line endings, trailing commas, no star imports).
- Keep files focused and single-responsibility:
  - Separate pure logic/parsers/models from Compose UI screens.
  - Keep tool JSON schemas (`TeacherToolSchemas.kt`) separate from domain types (`TeacherTools.kt`).
  - Keep `AppContainer` manual DI simple—do not introduce heavy DI frameworks without discussion.
- Preserve existing package names when decomposing large files so imports and tests stay stable.
- Use [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `refactor:`, `docs:`, `ci:`, `test:`).

## Proposing Changes

1. Branch off `develop`.
2. Make focused, reviewable commits (one logical change per commit).
3. Run `./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug` and ensure everything passes.
4. Open a pull request against `develop` describing the change, why it's needed, and how you verified it.

For an overview of the package structure and data flow, see [ARCHITECTURE.md](ARCHITECTURE.md).
