# SetuSfera Android Migration Plan

**Status:** Active native Android implementation  
**Product:** Independent Android application for RuStore  
**Application ID:** `com.setusfera.app` (owner-approved)  
**Languages:** English (India) and Russian  
**License policy:** All Rights Reserved for original SetuSfera work  
**Development branch:** `android-migration-planning`

## 1. Product identity and delivery constraints

SetuSfera is an independently developed Android application. It has no affiliation, product relationship, dependency, or shared branding with any other scraping product. All application source, interface text, help content, tests, and original assets are developed specifically for SetuSfera.

- Deliver an Android APK only; no website or desktop release target.
- Prefer free, locally executable/on-device capabilities. No paid APIs, paid hosting, or mandatory external backend.
- Preserve useful existing feature ideas and repository material while replacing incompatible implementations with Android-native equivalents.
- Do not delete or overwrite original material as a shortcut. Replacements must be additive or separately versioned until reviewed.
- Support phones and tablets; localize the app for en-IN and ru-RU.
- Use compliant crawling defaults: respect robots.txt where applicable, provide domain scope and rate limits, identify request behaviour, and make user authorization clear.
- CAPTCHA solving, anti-bot bypass, stealth/fingerprint spoofing, and evasion-oriented proxy rotation are not product promises or baseline features.

## 2. Repository baseline

The restored baseline contains 442 tracked files across 130 directories (572 tree entries including directories), approximately 6.66 MB. It is predominantly documentation: 410 Markdown files, 19 Jinja templates, five PNGs, two SVGs, and a small number of HTML, JS, CSS, ICO, and TXT files.

No Android manifest, Gradle build, Kotlin/Java application source, or APK build pipeline existed in the inspected baseline. The root requirements file contains documentation tooling, not Android runtime dependencies. The repository is being migrated into a native Android application while retaining source materials for review.

## 3. Feature preservation and Android feasibility

| Existing capability concept | Android implementation candidate | Feasibility / qualification |
|---|---|---|
| HTTP GET/POST and headers | Android HTTP client with explicit timeouts, redirects, TLS validation and cancellation | High; no TLS impersonation promise |
| Dynamic page rendering | Android WebView with explicit user opt-in, same-origin top-level navigation, public-resource checks and no JS bridge | Implemented baseline; not full desktop browser automation |
| CSS selectors | HTML parser plus CSS selector engine | High; implemented |
| XPath | Optional XPath-capable parser, subject to compatibility and license review | Medium-high |
| Text, regex and attribute extraction | Native extraction engine over parsed DOM | High; implemented |
| Structured extraction templates | Named field mapping over CSS selectors; text and attribute modes | Implemented in engine, UI and saved profiles |
| Adaptive element tracking | Similarity scoring over labels, attributes, hierarchy and nearby text | Medium; confidence and user review required |
| Link discovery and bounded crawling | Domain-scoped queue, canonical URL deduplication, depth/page limits | Implemented in bounded WorkManager batches; same-host redirects enforced |
| Concurrency and throttling | Bounded coroutine workers, per-host limits, delays and backoff | High; execution pending |
| Pause/resume/checkpointing | Room/SQLite persisted crawl queue and job state | WorkManager orchestration and user controls implemented; conditional lifecycle transitions prevent stale workers overriding pause/cancel |
| Cookies and sessions | Per-profile cookie jar / WebView profile controls | Medium; isolation and user-visible controls required |
| robots.txt | Parser/cache and policy enforcement before scheduling requests | Rule evaluator and network retrieval integrated; retrieval failure now preserves the queue and marks the job failed for explicit resume |
| Sitemap/XML/CSV feeds | Native XML/CSV readers and feed discovery | High |
| JSON/JSONL/CSV/XML export | Local file export via Android Storage Access Framework | Current and full history exports implemented; crawl JSON/CSV exports implemented |
| Response cache and replay | Bounded local cache with clear retention controls | High |
| Crawl statistics and progress | Local job events and progress dashboard | Job counters and live Room-backed job list integrated; terminal page result/counter updates are transactional; worker/user status changes use conditional compare-and-set updates |
| RAG-ready Markdown | Sanitized local HTML-to-Markdown conversion and file export | Medium-high |
| MCP server / remote agent control | Not in initial APK; optional later local-only integration assessment | Deferred; no server dependency |
| Browser screenshots/network history | WebView-supported capture and limited request metadata where platform APIs allow | Partial |
| CAPTCHA bypass / stealth | Excluded from baseline product scope | Not promised |

## 4. Android architecture

- **Language/build:** Kotlin, Android Gradle Plugin, Gradle Kotlin DSL.
- **UI:** Jetpack Compose, Material 3, responsive phone/tablet layouts.
- **Application layers:** UI/presentation → use cases → domain models → data/repository layer.
- **Networking:** Android-compatible HTTP client with strict timeouts, cancellation and standard TLS validation.
- **HTML parsing:** HTML5 parser with CSS selector support; XPath remains optional pending library review.
- **Dynamic content:** Android WebView isolated behind a dedicated Compose component; JavaScript is enabled only in explicit dynamic-rendering mode, with no JS bridge, no file/content access, no mixed content, TLS error cancellation, same-origin top-level navigation, public-address resource checks, disabled cookies, and browser storage cleanup on teardown. DNS preflight is not socket pinning and does not eliminate DNS rebinding.
- **Persistence:** Room/SQLite for profiles, extraction rules, jobs, queue state, history and preferences.
- **Background execution:** WorkManager for durable jobs, with explicit foreground execution for long-running user-visible crawls where Android requires it.
- **Concurrency:** Kotlin coroutines and bounded per-host dispatch.
- **Exports:** Storage Access Framework; JSON/JSONL/CSV/XML.
- **Localization:** Android resources for en-IN and ru-RU.
- **Security:** Android Keystore for sensitive local values where needed; no embedded secrets; clear cookie/data deletion controls; safe URL validation; private-network safeguards; export redaction controls.
- **Testing:** JVM unit tests, parser/crawler integration tests, Android instrumentation tests, static analysis, reproducible release build and APK signature verification.

## 5. Product modules

1. **Home / Workspace:** recent jobs, saved profiles, quick extraction.
2. **New Extraction:** URL entry, request settings, page preview, selectors and extraction preview.
3. **Rule Builder:** CSS/text/attribute/regex selectors, field mapping and sample validation.
4. **Crawler:** start URL, allowed domains, depth/page limits, rate limits, robots policy, queue and pause/resume.
5. **Jobs:** live progress, logs, retry/cancel, checkpoint recovery and statistics.
6. **Data:** records table, search/filter, deduplication and export.
7. **Profiles:** headers, cookie/session profiles and extraction templates, with safe storage.
8. **Settings:** language, theme, storage, privacy, retention, network safeguards and diagnostics.

## 6. Phase-wise execution register

| Phase | Workstream | Status | Exit evidence |
|---|---|---|---|
| 0 | Repository recovery and baseline protection | Complete | Restored main commit and preserved backup branches |
| 1 | Legacy documentation and asset audit | In progress | Complete file-level register, locale/template scan and asset review |
| 2 | Feature inventory and Android feasibility | Mapped | Traceable feature-to-implementation matrix |
| 3 | Architecture and dependency validation | In progress | ADR, SDK/min-SDK decision, resolved dependency and license review |
| 4 | Native Android foundation | Implemented; CI verified | App shell, navigation, localization and successful debug build |
| 5 | Static fetching and extraction | Implemented; CI verified | URL policy, bounded HTTP fetcher, CSS text/attribute/regex extraction and tests |
| 6 | Local persistence, profiles and exports | Implemented; further validation | Room history, selector profiles, structured profile persistence and JSON/JSONL/CSV/XML exports |
| 7 | Structured extraction | Implemented; CI verified | Multi-field CSS extraction engine, UI, profile persistence, history and export support |
| 8 | Dynamic rendering and crawler | In progress | WorkManager batch execution, robots retrieval/enforcement, same-host redirect controls, bounded queue, pause/resume/cancel UI, crawl result exports, conditional lifecycle transitions and opt-in isolated WebView DOM extraction implemented; device/instrumentation validation remains |
| 9 | Security hardening and RuStore release | Pending | SSRF/DNS hardening, dependency/license audit, privacy review, phone/tablet tests, signed APK and RuStore package |

## 7. Release gates

- [ ] Complete file-level preservation/migration register.
- [ ] Review all retained source material before any app-facing reuse.
- [ ] Complete resolved dependency/SBOM and license review.
- [x] Native Android debug build and JVM unit tests pass on the development branch (Run #52).
- [ ] en-IN and ru-RU UI complete.
- [ ] Phone and tablet responsive validation.
- [ ] Static HTTP, dynamic WebView, parsing, selector, crawler, checkpoint and export tests pass.
- [ ] robots.txt retrieval/enforcement, domain scope, rate limits, cancellation and privacy controls validated.
- [ ] No paid API or mandatory backend.
- [ ] Security review and APK static scan.
- [ ] Release signing and signature verification.
- [ ] RuStore listing materials and submission package prepared.
- [ ] Final physical-device acceptance by owner.

## 8. Next integrated implementation batch

1. Implement isolated WebView rendering with explicit user opt-in, strict URL/navigation controls and no privileged JavaScript bridge.
2. Add robust crawl lifecycle/recovery tests, including process interruption, robots failure, and failed-page accounting.
3. Harden network resolution against DNS rebinding using a client with controlled DNS and pinned resolved addresses.
4. Continue the legacy documentation audit, resolved dependency license review and privacy/export hardening.
5. Complete en-IN/ru-RU coverage and responsive phone/tablet checks.

## 9. User input and action

**None required for the current engineering batch.** The application ID is approved. Production signing credentials and final branding approval will be requested only when the release candidate is ready for those gates.
