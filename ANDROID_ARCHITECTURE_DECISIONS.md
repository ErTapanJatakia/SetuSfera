# SetuSfera — Android Architecture Decision Record

**Status:** Proposed architecture accepted for implementation planning; toolchain pinning remains open.  
**Date:** 2026-12-06  
**Product:** Native Android APK, RuStore target  
**Application ID:** Approved production package ID: `com.setusfera.app`.

## ADR-001 — Native Android implementation

**Decision:** Build a native Kotlin Android application. Use Jetpack Compose for new UI, with a single-activity, layered architecture and adaptive layouts.

**Rationale:** The product is intended to be an Android app only. Android's current architecture guidance recommends a clear UI/data layer, repositories, coroutines/flows and Compose for new applications. Compose supports adaptive layouts for phones and tablets.

**Implementation boundaries:**
- UI layer: Compose screens, navigation, responsive layouts, accessibility and localization.
- Domain layer: request policy, extraction rules, crawl scheduling, deduplication, throttling and export use cases.
- Data layer: repositories, Room database, local files, HTTP client and WebView adapter.
- Platform layer: WorkManager, Storage Access Framework, Android Keystore and WebView.

References:
- https://developer.android.com/topic/architecture/recommendations
- https://developer.android.com/develop/ui/compose/first

## ADR-002 — On-device-first, no mandatory backend

**Decision:** All core functionality operates on the device. Use Room/SQLite for structured records, job state, crawl queues, extraction profiles and history. Do not require Firebase, a cloud database, paid APIs, hosted browser services or a SetuSfera server.

**Rationale:** Aligns with zero-cost and offline/local persistence constraints. Room provides a SQLite abstraction, compile-time query verification and migration support.

Reference:
- https://developer.android.com/training/data-storage/room

## ADR-003 — Two fetching engines behind one interface

**Decision:** Define a common `PageFetcher` abstraction with:
1. A native HTTP engine for ordinary GET/POST requests and static HTML.
2. An Android WebView engine for JavaScript-rendered pages and user-authorized page interaction.

The extraction pipeline receives a normalized page result (URL, status, headers, content type, HTML/body, fetch timestamp, and diagnostic metadata) regardless of engine.

**Security constraints:**
- WebView is an isolated renderer, not a full Playwright/desktop Chromium replacement.
- JavaScript remains disabled by default for ordinary browsing; enable only for a user-selected dynamic-rendering job.
- Never expose a privileged `addJavascriptInterface` bridge to arbitrary remote pages. Android warns that untrusted page JavaScript can control the exposed native interface.
- Disable file/content access unless a specific reviewed workflow requires it.
- Keep mixed content blocked; retain TLS certificate validation; use Safe Browsing where supported.
- Keep WebView calls on the UI thread.
- Validate schemes and redirects. Block localhost, link-local and private-network destinations by default; provide a deliberate user override only for explicitly authorized local targets.
- Bound page size, redirects, request duration, cookies, queue depth and concurrent jobs.

Reference:
- https://developer.android.com/develop/ui/views/layout/webapps/webview

## ADR-004 — Parsing and selectors

**Decision:** Use jsoup as the first HTML5 parser and CSS selector engine. Evaluate XPath through jsoup's supported selector API; do not add a second parser unless tests identify a real gap.

**Rationale:** jsoup is self-contained, supports Android, Java/Kotlin and CSS selection, and is MIT-licensed. Android usage requires core-library desugaring for NIO support.

**Version candidate:** jsoup 1.24.1, subject to dependency resolution/build verification.

References:
- https://jsoup.org/
- https://jsoup.org/download
- https://jsoup.org/license

## ADR-005 — Durable background crawling

**Decision:** Persist each crawl job and its queue in Room. Use WorkManager for deferrable/resumable background work, with foreground user-visible execution and notification handling where Android platform rules require it. A job must recover from process death using persisted state rather than in-memory queues.

**Version candidate:** WorkManager 2.12.0. Its release notes state minimum SDK 24; therefore provisional app minSdk is API 24 (Android 7.0) unless a tested alternative is selected.

Reference:
- https://developer.android.com/jetpack/androidx/releases/work

## ADR-006 — Local exports

**Decision:** Export JSON, JSONL, CSV and XML through Android's Storage Access Framework. Do not write to arbitrary shared-storage paths or require broad storage permissions.

## ADR-007 — Crawl ethics and safety defaults

**Decision:** Default to robots.txt compliance, domain scoping, per-host concurrency limits, polite delays, bounded depth/page counts, transparent user-agent identification, request cancellation and clear authorization prompts.

**Excluded from initial scope:** CAPTCHA solving, fingerprint spoofing, stealth automation, Cloudflare bypass, proxy rotation for evasion, residential proxy services and remote browser/CDP control. These are not necessary to deliver a capable local extraction/crawling tool and would introduce material legal, safety, privacy and cost risks.

## ADR-008 — Independent product identity and original implementation

**Decision:** SetuSfera is an independent Android product. It has no upstream application, framework, service, branding, or implementation dependency and makes no affiliation claim. All app code, product copy, UI, help content, tests and original assets are developed specifically for SetuSfera. Existing repository material is migration input only and must be reviewed and rewritten before becoming app-facing content. Apply All Rights Reserved to original SetuSfera work; include required notices for every third-party library actually shipped.

## ADR-009 — Localization and adaptive UI

**Decision:** Ship en-IN and ru-RU resources. Use adaptive navigation/layouts, resizable panes and table/list alternatives for tablets; preserve usable single-column workflows on phones. Locale selection and user preferences must persist locally.

## ADR-010 — Toolchain and release reproducibility

**Decision:** Use Gradle Kotlin DSL, version catalog and Gradle wrapper. Pin only mutually compatible stable versions after checking Android Gradle Plugin, Gradle, JDK, Kotlin, Compose compiler plugin and Android SDK compatibility. Do not adopt preview/alpha libraries for the release baseline.

**Toolchain candidates verified from official Android release pages on 2026-12-06:**
- Android Gradle Plugin stable: 9.5.3.
- Compose stable BOM: 2026.11.01.
- Room stable: 2.8.5.
- WorkManager stable: 2.12.0.
- Compose UI/Foundation/Runtime stable line: 1.13.1; Material 3 stable line: 1.5.0.

Pinned for the initial foundation build: Gradle 9.6.0, JDK 17, AGP built-in Kotlin/KGP 2.2.10, Compose compiler plugin 2.2.10, KSP 2.3.4, compileSdk API 37 (SDK platform 37.2), targetSdk 36 and minSdk 24. AGP 9.5 requires Gradle 9.6.0 and JDK 17. Recheck RuStore compatibility at submission time. Application ID `com.setusfera.app` is approved.

References:
- https://developer.android.com/reference/tools/gradle-api
- https://developer.android.com/develop/ui/compose/bom
- https://developer.android.com/jetpack/androidx/releases/room
- https://developer.android.com/jetpack/androidx/releases/work
- https://developer.android.com/jetpack/androidx/versions/stable-channel

## Initial project scaffold

The first scaffold is implemented as a single `:app` module with packages kept simple until domain boundaries and test needs justify splitting into `core/*` Gradle modules. The build uses AGP 9.5.3, Gradle 9.6.0, JDK 17, built-in Kotlin/KGP 2.2.10, Compose compiler plugin 2.2.10 and KSP 2.3.4. The approved application ID is `com.setusfera.app`.

## Planned module layout

```text
SetuSfera/
├── app/                         # Android application module
│   └── src/
│       ├── main/
│       │   ├── java/.../        # Kotlin application source
│       │   ├── res/             # en-IN and ru-RU resources, icons, themes
│       │   └── AndroidManifest.xml
│       ├── test/                # JVM unit tests
│       └── androidTest/         # device/instrumentation tests
├── core/
│   ├── domain/                  # Use cases and models
│   ├── network/                 # HTTP abstraction and implementation
│   ├── browser/                 # WebView adapter
│   ├── parsing/                 # DOM and selectors
│   ├── crawler/                 # Queue, scheduler and policies
│   ├── storage/                 # Room repositories and exports
│   └── common/                  # Shared utilities
├── gradle/
│   └── libs.versions.toml       # Central dependency versions
├── docs/                        # Original SetuSfera product/engineering docs
├── existing documentation tree # Preserved historical reference during migration
└── settings.gradle.kts
```

Start with a single `:app` module plus packages if multi-module build complexity is not justified; split `core` modules only when boundaries and test needs are real. Avoid premature fragmentation.
