# LearnFarMore Multi-Store Release Checklist

This guide covers releasing signed Android builds of **LearnFarMore** (`com.esum.learnfarmore`, `AGPL-3.0-only`) across **GitHub Releases**, **IzzyOnDroid**, **F-Droid**, **Cafe Bazaar**, and **Myket**.

## 1. Pre-Tag Checks

- [ ] Bump `versionCode` and `versionName` in `androidApp/build.gradle.kts`.
- [ ] Add release notes at `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`.
- [ ] Verify `fastlane/metadata/android/en-US/title.txt` is ≤ 30 chars and `short_description.txt` is ≤ 80 chars.
- [ ] Confirm zero proprietary SDKs, analytics, or ad dependencies in `gradle/libs.versions.toml` and build files.
- [ ] If enabling GitHub Sync, set the public OAuth App Device Flow `CLIENT_ID` in `shared/src/commonMain/kotlin/com/esum/learnfarmore/sync/GitHubSync.kt`.
- [ ] Run full verification:
  ```bash
  ./gradlew :shared:testAndroidHostTest :androidApp:assembleRelease
  ```
- [ ] Ensure signing credentials (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) are set via environment variables or `local.properties` (never committed).
- [ ] Keep an up-to-date backup mirror (e.g., Codeberg or GitLab) alongside GitHub.
- [ ] Tag the release cleanly (e.g., `git tag -a v1.0.0 -m "LearnFarMore v1.0.0"` and `git push origin v1.0.0`).

## 2. GitHub Releases

- [ ] Create a GitHub Release for the tag (`v1.0.0`).
- [ ] Attach the signed release APK (`androidApp/build/outputs/apk/release/androidApp-release.apk`, renamed e.g. `LearnFarMore-v1.0.0.apk`) and its SHA-256 checksum.
- [ ] Include changelog highlights and a link to the Cloud waitlist / feedback Discussions.

## 3. IzzyOnDroid (Fast FOSS Path)

- [ ] Verify the signed release APK is attached to the GitHub Release and reproducible from the tagged commit.
- [ ] Open a submission request on IzzyOnDroid's repo/issue tracker pointing to:
  - Source repository URL
  - `AGPL-3.0-only` license
  - `fastlane/metadata/android/en-US/` metadata directory
  - GitHub Releases APK pattern
- [ ] Once listed, new GitHub Releases are picked up automatically.

## 4. F-Droid (`fdroid/fdroiddata`)

- [ ] Confirm the app builds cleanly from source with only FOSS dependencies and no prebuilt binaries.
- [ ] Fork `https://gitlab.com/fdroid/fdroiddata` and add `metadata/com.esum.learnfarmore.yml` referencing:
  - `License: AGPL-3.0-only`
  - `SourceCode` and `Repo` URLs
  - `AutoUpdateMode: Version` / `UpdateCheckMode: Tags`
  - Build recipe running `./gradlew :androidApp:assembleRelease`
- [ ] Verify F-Droid picks up `fastlane/metadata/android/en-US/` (`title.txt`, `short_description.txt`, `full_description.txt`, `changelogs/<versionCode>.txt`, and screenshots when added under `images/phoneScreenshots/`).
- [ ] Open a Merge Request to `fdroid/fdroiddata` and address any `fdroid lint` or reproducible-build feedback.

## 5. Cafe Bazaar & Myket

- [ ] Upload the exact same signed release APK (`com.esum.learnfarmore`) used for GitHub Releases so users can update seamlessly across channels.
- [ ] Prepare both **Persian** and **English** store descriptions, short summaries, and phone screenshots (highlighting local-first privacy, BYOK support for custom/local endpoints, and Focus Mode).
- [ ] Note clearly in the store description that the app requires the user's own API key (or local LLM server) and contains no ads or trackers.
