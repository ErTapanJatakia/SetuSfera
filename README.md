# SetuSfera

**Intelligent web extraction for Android.**

SetuSfera is being rebuilt as a native Android application for phones and tablets, with English (India) and Russian interfaces. The product is designed around local-first data handling, user-controlled page extraction, bounded crawling, and portable exports.

## Current engineering status

The repository has entered the native Android foundation phase. The current branch contains an initial Kotlin/Jetpack Compose application shell and a minimal Android build pipeline.

The foundation build is not yet a functional scraping release. Live HTTP fetching, JavaScript page rendering, selector-based extraction, crawl orchestration, local job persistence and exports are being implemented in subsequent phases.

## Planned capabilities

- Static HTML fetching and JavaScript-rendered page inspection.
- CSS/XPath/text/attribute/regex-based extraction.
- Reusable extraction profiles and structured field mapping.
- Domain-scoped crawls with depth/page limits, robots.txt policy, per-host throttling and cancellation.
- Durable pause/resume and recovery after process death.
- Local records, deduplication, statistics and JSON/JSONL/CSV/XML export.
- English (India) and Russian localization.
- Responsive phone and tablet layouts.
- No mandatory hosted backend or paid API.

The initial release will not promise CAPTCHA solving, anti-bot bypass, stealth/fingerprint spoofing, or proxy rotation for evasion.

## Repository structure

- `app/` — native Android application.
- `gradle/` — centralized dependency versions.
- `.github/workflows/` — minimal Android build verification.
- Existing documentation directories — preserved historical feature/reference material during migration. They are not app source and will not be bundled into the APK.

## Build requirements

- JDK 17
- Gradle 9.6.0
- Android SDK Platform 36
- Android Build Tools 36.0.0

Build a debug APK:

```bash
gradle --no-daemon :app:assembleDebug
```

Run unit tests:

```bash
gradle --no-daemon :app:testDebugUnitTest
```

The GitHub Actions workflow performs the same foundation build and publishes a short-retention debug APK artifact.

## Engineering records

- [Android migration plan](ANDROID_MIGRATION_PLAN.md)
- [File preservation register](ANDROID_FILE_PRESERVATION_REGISTER.md)
- [Architecture decisions](ANDROID_ARCHITECTURE_DECISIONS.md)
- [Dependency register](ANDROID_DEPENDENCY_REGISTER.md)
- [Provenance and license review](PROVENANCE_AND_LICENSE_REVIEW.md)
- [Third-party notices](THIRD_PARTY_NOTICES.md)

## License

Original SetuSfera-authored application code, UI, documentation and assets are **All Rights Reserved**. This does not relicense third-party material or remove third-party license obligations. See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
