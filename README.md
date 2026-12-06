# SetuSfera

**Intelligent web extraction for Android.**

SetuSfera is an independently developed native Android application for phones and tablets, with English (India) and Russian interfaces. The product is designed around local-first data handling, user-controlled page extraction, bounded crawling, and portable exports.

## Product identity

- Android application ID: `com.setusfera.app`
- Distribution target: RuStore
- Product scope: Android APK only
- Independently developed; no affiliation, code dependency, or shared branding with another scraping product.

## Current engineering status

The native Android shell, single-page static HTML fetching, CSS text and attribute extraction, optional regex transformations, structured field extraction, Room-backed extraction history, reusable selector profiles, and JSON/JSONL/CSV/XML exports are implemented. GitHub Actions run [47622890900](https://github.com/ErTapanJatakia/SetuSfera/actions/runs/47622890900) passed the Android debug build and JVM unit tests on commit `7b472b465c8cb9a2ab4231a24d3e13affb336609`; its debug APK artifact was downloaded and integrity-checked.

The crawler now executes bounded same-host batches through WorkManager using the persisted Room queue. Each job retrieves robots.txt before page requests and fails closed if the policy file cannot be retrieved. The crawler UI supports job creation, progress, pause, resume and cancellation. Queue records retain page titles and discovered links. The database migration advances to version 4. An explicit JavaScript-rendering mode now displays a constrained WebView and extracts its rendered DOM through the existing selector engine; no JavaScript bridge is exposed, top-level navigation is same-origin only, non-public resource hosts are blocked, TLS errors are rejected, and browser cookies/storage are cleared on teardown. Device/instrumentation validation and DNS-rebinding hardening remain. The public-address policy has also been strengthened to reject special-purpose IPv4 and non-global IPv6 ranges; DNS rebinding remains a hardening item.

This is an engineering debug build, not a release-ready scraping product or a RuStore-signed APK.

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
- `gradle/` — centralized dependency versions and build configuration.
- `.github/workflows/` — minimal Android build verification.
- Existing documentation directories — retained during migration as source material to be reviewed, rewritten and mapped to SetuSfera's independent Android feature set. They are not app source and will not be bundled into the APK.

## Build requirements

- JDK 17
- Gradle 9.6.0
- Android SDK Platform API 37.2 (compile SDK)
- Android Build Tools 37.0.0

Build a debug APK:

```bash
gradle --no-daemon :app:assembleDebug
```

Run unit tests:

```bash
gradle --no-daemon :app:testDebugUnitTest
```

The GitHub Actions workflow performs the same build and test verification and publishes a short-retention debug APK artifact after a successful run.

## Engineering records

- [Android migration plan](ANDROID_MIGRATION_PLAN.md)
- [File preservation register](ANDROID_FILE_PRESERVATION_REGISTER.md)
- [Architecture decisions](ANDROID_ARCHITECTURE_DECISIONS.md)
- [Dependency register](ANDROID_DEPENDENCY_REGISTER.md)
- [Third-party dependency notices](THIRD_PARTY_NOTICES.md)

## License

Original SetuSfera-authored application code, UI, documentation and assets are **All Rights Reserved**. Third-party dependencies, if included, retain their own licenses and required notices. See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
