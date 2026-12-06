# SetuSfera — Android Application Feasibility Report

**Assessment date:** 6 December 2026  
**Target:** Standalone Android APK for RuStore  
**Operating constraint:** INR 0 development infrastructure budget; no owned server, paid cloud, paid API, or hosted website.

## 1. Executive finding

**The product is technically feasible within the stated infrastructure and monetary constraints, but the current repository is not sufficient to build an APK.**

The inspected repository contained 572 Git tree entries (442 files): predominantly Markdown documentation and translations, website theme/templates, images, and documentation dependencies. It did not contain an Android application module, Android manifest, Gradle Android build, Kotlin/Java application source, or an APK build pipeline.

The previous materials can serve as background reading only after their provenance and reuse rights have been established. They are not an Android codebase and cannot be converted into a working APK simply by renaming documentation.

## 2. Feasibility by capability

| Capability | On-device feasibility | Notes |
|---|---|---|
| HTTP page retrieval | High | Native Android networking; user-triggered requests |
| JavaScript page rendering | High | Android WebView |
| HTML parsing and extraction | High | Native parser implementation or a compatible open-source library |
| CSS-style element selection | High | Practical for structured extraction |
| XPath extraction | Medium–high | Requires a compatible parser and testing |
| Link, image and metadata discovery | High | Extract from fetched/rendered page content |
| Tables and structured data export | High | Generate files locally |
| Multi-page crawling | High | Must include concurrency, depth, domain and rate limits |
| Local projects and history | High | Room/SQLite or local files |
| Proxy configuration | Medium | Depends on supported proxy types and Android networking behaviour |
| Adaptive selector recovery | Medium | Requires original implementation and a test corpus |
| Browser session persistence | Medium–high | WebView cookies/storage; careful lifecycle management |
| CAPTCHA / anti-bot challenge solving | Low as a guaranteed feature | No promise of universal access or bypass |
| Cloud-scale crawling | Out of scope | Conflicts with the no-server requirement |

## 3. Recommended zero-infrastructure architecture

- **Application:** Native Android, Kotlin.
- **Interface:** Android UI toolkit with phone and tablet adaptive layouts.
- **Page rendering:** Android WebView for JavaScript-enabled sites.
- **HTTP retrieval:** Android networking APIs with timeouts, redirects, cancellation and bounded response sizes.
- **Extraction:** Local HTML parsing, selector engine, text/regex extraction and structured-data readers.
- **Crawling:** On-device bounded queue with per-domain concurrency, depth limits, deduplication, pause/resume and user-visible progress.
- **Persistence:** Room/SQLite and app-private files.
- **Export:** Local JSON, JSONL, CSV and HTML/text outputs as appropriate.
- **Security:** Android Network Security Configuration, safe URL handling, private local storage, redaction of sensitive headers and no embedded service credentials.
- **Build:** Gradle and Android SDK; local APK generation, with optional GitHub Actions automation within available free quotas.

The application should not require a SetuSfera-operated server or website. Website traffic will go directly from the user's device to the target website. A target website may still require internet access, authentication, or its own service availability.

## 4. Monetary feasibility

| Cost area | Required paid spend |
|---|---:|
| Android source development | INR 0 if developed with free tools |
| Local Android builds | INR 0 with existing compatible computer and free SDK/tooling |
| Backend/server | INR 0 — none planned |
| Cloud database | INR 0 — local database |
| API subscriptions | INR 0 — none planned |
| Website/domain/hosting | INR 0 — none planned |
| App analytics/telemetry | INR 0 — not required |
| Local APK testing | INR 0 using an existing Android device |
| Git hosting | INR 0 using an existing free repository account, subject to platform limits |

**Important qualifications:** This is a zero-paid-infrastructure design, not a guarantee that every possible distribution or business-administration step is free. RuStore publisher eligibility, account verification, signing and submission requirements must be checked when preparing publication. Existing hardware, internet access and an Android device are assumed. GitHub Actions usage is subject to free-tier quotas; local builds avoid depending on those quotas.

## 5. What must be created from scratch

1. Android Gradle project and application module.
2. Manifest, permissions and application lifecycle.
3. Navigation, onboarding, settings and adaptive UI.
4. URL validation and safe networking layer.
5. HTTP fetcher and WebView rendering engine.
6. HTML parsing and extraction engine.
7. Selector editor and extraction preview.
8. Bounded crawler, scheduler and pause/resume.
9. Local database, project management and history.
10. Export manager and file-sharing integration.
11. Privacy, security and responsible-crawling controls.
12. Unit, integration, UI, regression and device tests.
13. App icon, splash screen, store assets and release metadata.
14. Reproducible release build and signing documentation.

## 6. Key engineering risks

- Websites vary widely; one extraction strategy will not work reliably everywhere.
- WebView rendering and direct HTTP retrieval can produce different page states.
- Some sites prohibit automated access or require authentication.
- Android background execution limits long-running crawls; foreground work and explicit user controls may be necessary.
- Large pages, media and deep crawls can exhaust device memory, storage, battery or data.
- Browser automation and anti-bot evasion cannot be promised as universal features.
- Any third-party code or asset must be independently checked for licence compatibility with a proprietary, All Rights Reserved application.

## 7. Recommended implementation sequence

**Gate 0 — Clean product baseline:** Remove legacy project materials from the active repository tree; establish product scope, ownership and proprietary notice.

**Gate 1 — Android foundation:** Create a buildable Android project, app identity, navigation, permissions, theme and phone/tablet layouts.

**Gate 2 — Single-page extraction:** URL input, HTTP fetch, WebView render, content inspection, selectors and extraction preview.

**Gate 3 — Local intelligence workspace:** Save projects, extraction rules, history and export files.

**Gate 4 — Bounded crawling:** Multi-page queue, deduplication, domain controls, throttling, pause/resume and resource limits.

**Gate 5 — Hardening:** Security review, privacy checks, accessibility, localisation, regression tests and device validation.

**Gate 6 — RuStore readiness:** Release signing, APK verification, store assets, privacy disclosures and submission checks.

## 8. Final verdict

| Question | Finding |
|---|---|
| Can SetuSfera be built as an Android-only APK? | **Yes** |
| Can it operate without a SetuSfera server? | **Yes** |
| Can it avoid paid cloud infrastructure and hosting? | **Yes** |
| Can it avoid paid APIs? | **Yes** |
| Are current repository files enough to build the APK? | **No** |
| Can selected old documentation help as reference? | **Potentially, after provenance/licence review** |
| Is a useful first release feasible? | **Yes, with a deliberately bounded feature scope** |

**Recommendation:** Build SetuSfera as a native, local-first Android application. Do not attempt to port the previous documentation website or assume its described Python APIs are available as mobile application code. Start with reliable single-page retrieval and extraction, then add JavaScript rendering and bounded crawling. This is the lowest-cost and lowest-operational-risk route to a credible RuStore release.
