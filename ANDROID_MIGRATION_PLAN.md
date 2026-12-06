# SetuSfera Android Migration Plan

**Status:** Planning baseline — in progress  
**Product target:** Native Android application (APK) for RuStore  
**Languages:** English (India) and Russian  
**License policy:** All Rights Reserved  
**Repository baseline:** `main` at `2803a02614f95064355080dc54b6e499fcb93af3`  
**Planning branch:** `android-migration-planning`

> This document records the migration strategy. It does not claim that the documented Python framework features are already implemented in an Android app. Existing repository content is preserved as source material until an explicit, evidence-backed migration decision is made.

## 1. Non-negotiable delivery constraints

- Deliver an Android APK only; no website or desktop release target.
- Prefer free, locally executable/on-device capabilities. No paid APIs, paid hosting, or mandatory external backend.
- Preserve existing documentation, assets, history, and useful feature specifications.
- Do not delete or overwrite original material as a shortcut. Replacements must be additive or separately versioned until reviewed.
- Support phones and tablets; localize the app for en-IN and ru-RU.
- Use compliant crawling defaults: respect robots.txt where applicable, provide domain scope and rate limits, identify request behaviour, and make user authorization clear.
- Treat anti-bot circumvention, CAPTCHA solving, stealth/fingerprint spoofing, and proxy rotation as out of scope for a safe general-purpose mobile product unless a later lawful, narrowly scoped requirement is approved. Do not promise bypass functionality.

## 2. Repository baseline and evidence

The restored baseline contains 442 tracked files across 130 directories (572 tree entries including directories), approximately 6.66 MB. It is predominantly documentation: 410 Markdown files, 19 Jinja templates, five PNGs, two SVGs, and a small number of HTML, JS, CSS, ICO, and TXT files.

No Android manifest, Gradle build, Kotlin/Java application source, Python package source, or existing APK build pipeline was present in the inspected baseline. The root `requirements.txt` contains documentation-site tooling (Zensical/MkDocs-related packages and Black), not an Android runtime dependency set. Therefore the repository currently represents a substantial feature/documentation specification, not a working mobile application.

The inspected history and baseline do not establish an earlier Android implementation. Historical review remains open until the repository-wide history audit is complete.

### Known repository groups

| Existing path/group | Current role | Migration treatment |
|---|---|---|
| Root README variants and overview | Project/site introduction and navigation | Rewrite the primary README for the Android product after architecture is approved; preserve translations as historical references and adapt relevant text |
| `fetching/` | HTTP and browser fetching documentation | Retain as functional specification; map to Android HTTP and WebView capabilities |
| `parsing/` | CSS/XPath/text/regex selection and adaptive extraction | Retain as specification; implement a practical Android-compatible selector/parser layer |
| `spiders/` | Crawler architecture, sessions, scheduling, retries, exports | Retain as specification; map to bounded, user-controlled crawl jobs and durable local work |
| `ai/` | MCP, agent skills, RAG workflows | Preserve as reference; evaluate optional local export/integration later; no server dependency |
| `api-reference/` | Python API documentation | Preserve as historical reference; replace app-facing docs with Android domain/API documentation |
| `cli/` | CLI and interactive shell | Preserve as reference; map suitable workflows to mobile UI; CLI itself is not an APK feature |
| `locales/` | Nine documentation locales, 40 files each | Preserve; app target remains en-IN and ru-RU; extract/adapt relevant strings only |
| `overrides/`, `stylesheets/` | Website templates and styles | Keep as historical reference; not Android UI source |
| `assets/` | Existing images, icons, artwork and JS | Preserve originals; audit attribution, branding suitability, dimensions and empty SVGs before reuse |
| `changelog.md` | Upstream framework release history | Retain as provenance/reference; do not represent upstream changes as SetuSfera app releases |
| `migrating-to-v0.5.md`, benchmarks and tutorials | Python-framework migration/performance reference | Retain for technical context; do not use Python benchmark figures as Android performance claims |
| `requirements.txt` | Documentation build dependencies | Retain for provenance; do not install as app dependencies |
| `donate.md` | Sponsor/advertisement copy | Review and exclude from app-facing material unless rewritten and explicitly required |
| Empty SVG assets | Zero-byte `cover_dark.svg` and `cover_light.svg` observed | Investigate; preserve until replacement decision |

This is a group-level register, not yet the final 442-file line-by-line register. File-level classification and content/provenance review remain an active audit task.

## 3. Feature preservation and Android feasibility

| Documented capability | Android implementation candidate | Feasibility / qualification |
|---|---|---|
| HTTP GET/POST and headers | Android HTTP client with explicit timeouts, redirects, TLS validation and cancellation | High; no stealth/TLS impersonation promise |
| Dynamic page rendering | Android WebView with JavaScript enabled per user/site policy | High; WebView is not full desktop Chromium/Playwright |
| CSS selectors | HTML parser plus CSS selector engine | High |
| XPath | Optional XPath-capable parser, subject to library size and license review | Medium-high |
| Text, regex and attribute extraction | Native extraction engine over parsed DOM | High |
| Structured extraction templates | Local visual rule/template editor and reusable extraction profiles | High |
| Adaptive element tracking | Similarity scoring over labels, attributes, hierarchy and nearby text | Medium; must show confidence and require review when uncertain |
| Link discovery and bounded crawling | Domain-scoped queue, canonical URL deduplication, depth/page limits | High |
| Concurrency and throttling | Bounded coroutine workers, per-host limits, delays and backoff | High |
| Pause/resume/checkpointing | Room/SQLite persisted crawl queue and job state | High |
| Cookies and sessions | Per-profile cookie jar / WebView profile controls | Medium; careful isolation and user-visible controls required |
| Proxy rotation | Not in initial release; later review only for lawful enterprise use | Deferred; avoid evasion positioning |
| robots.txt | Parser/cache and policy enforcement before scheduling requests | High |
| Sitemap/XML/CSV feeds | Native XML/CSV readers and feed discovery | High |
| JSON/JSONL/CSV/XML export | Local file export via Android Storage Access Framework | High |
| Response cache and replay | Bounded local cache with clear retention controls | High |
| Crawl statistics and streaming progress | Local job events and UI dashboards | High |
| Shopify-specific template | Generic public JSON/feed extraction templates instead of hard-coded platform assumptions | Medium; avoid fragile proprietary assumptions |
| RAG-ready Markdown | Sanitized local HTML-to-Markdown conversion and file export | Medium-high |
| MCP server / remote agent control | Not in initial APK; optional later local-only integration assessment | Deferred; no mandatory server |
| Browser screenshots/network history | WebView-supported capture and limited request metadata where platform APIs allow | Partial; Android WebView does not expose all Playwright capabilities |
| CAPTCHA solving / Cloudflare bypass / stealth | Excluded from baseline product scope | Not promised; legal, security and platform risk |

## 4. Proposed Android architecture (subject to dependency and license validation)

- **Language/build:** Kotlin, Android Gradle Plugin, Gradle Kotlin DSL.
- **UI:** Jetpack Compose, Material 3, responsive phone/tablet layouts.
- **Application layers:** UI/presentation → use cases → domain models → data/repository layer.
- **Networking:** Android-compatible HTTP client with strict timeouts, cancellation and standard TLS validation.
- **HTML parsing:** HTML5 parser with CSS selector support; XPath is an optional module only after compatibility and license review.
- **Dynamic content:** Android WebView isolated behind a browser-rendering interface.
- **Persistence:** Room/SQLite for profiles, extraction rules, jobs, queue state, history and preferences.
- **Background execution:** WorkManager for deferrable/resumable jobs, with explicit foreground execution for long-running user-visible crawls where Android requires it.
- **Concurrency:** Kotlin coroutines and bounded per-host dispatch.
- **Exports:** Storage Access Framework; JSON/JSONL/CSV/XML.
- **Localization:** Android resources for en-IN and ru-RU; locale selection and state persistence.
- **Security:** Android Keystore for sensitive local values where needed; no embedded secrets; clear cookie/data deletion controls; safe URL validation; private-network/localhost access safeguards; export redaction controls.
- **Testing:** JVM unit tests, parser/crawler integration tests, Android instrumentation tests, static analysis, reproducible release build and APK signature verification.

No third-party dependency is approved by this plan. Library selection must verify Android compatibility, maintenance, license, minimum SDK, APK footprint, and zero-cost operation before inclusion.

## 5. Proposed product modules

1. **Home / Workspace:** recent jobs, saved profiles, quick extraction.
2. **New Extraction:** URL entry, request settings, page preview, selectors and extraction preview.
3. **Rule Builder:** CSS/text/attribute/regex selectors, field mapping, sample validation.
4. **Crawler:** start URL, allowed domains, depth/page limits, rate limits, robots policy, queue and pause/resume.
5. **Jobs:** live progress, logs, retry/cancel, checkpoint recovery and statistics.
6. **Data:** records table, search/filter, deduplication and export.
7. **Profiles:** headers, cookie/session profiles and extraction templates, with safe storage.
8. **Settings:** language, theme, storage, privacy, retention, network safeguards and diagnostics.

## 6. Phase-wise execution register

| Phase | Workstream | Status | Exit evidence |
|---|---|---|---|
| 0 | Recovery and baseline protection | Complete | Restored main commit and preserved backup branches |
| 1 | Repository/content/provenance audit | In progress | Complete file-level register, locale/template scan, asset and license review |
| 2 | Feature inventory and Android feasibility | In progress | Traceable feature-to-implementation matrix with limitations |
| 3 | Architecture and dependency approval | Pending | ADR, SDK/min-SDK decision, vetted dependencies and module design |
| 4 | Native Android foundation | Pending | Gradle project, app shell, navigation, localization, persistence and CI |
| 5 | Core scraping and extraction | Pending | HTTP, WebView, parsing, selector editor, extraction profiles and tests |
| 6 | Crawler, persistence and export | Pending | Bounded jobs, robots policy, pause/resume, local data and export tests |
| 7 | Hardening and release readiness | Pending | Security/privacy review, phone/tablet tests, signed APK and RuStore assets |

## 7. Release gates

- [ ] Complete file-level preservation/migration register.
- [ ] Confirm source/documentation provenance and All Rights Reserved notice placement.
- [ ] Approve Android architecture and dependency/license register.
- [ ] Native app builds from a clean checkout.
- [ ] en-IN and ru-RU UI complete.
- [ ] Phone and tablet responsive validation.
- [ ] HTTP, WebView, parsing, selector, crawl, checkpoint and export tests pass.
- [ ] robots.txt, domain scope, rate limits, cancellation and privacy controls validated.
- [ ] No paid API or mandatory backend.
- [ ] Security review and APK static scan.
- [ ] Release signing and signature verification.
- [ ] RuStore listing materials and submission package prepared.
- [ ] Final physical-device acceptance by owner.

## 8. Immediate next execution batch

1. Finish a repository-wide scan for external project names, upstream identity, sponsor/advertisement references, embedded links, code examples and license notices.
2. Complete locale/template and asset audit without modifying originals.
3. Generate the file-level register from the baseline tree and classify every tracked file.
4. Validate candidate Android libraries and platform APIs, recording licenses and limitations.
5. Produce an architecture decision record and then begin additive Android project scaffolding in a dedicated branch.

## 9. User input / action

**None required at this stage.** The user will be contacted only when a decision cannot safely be made from the repository evidence (for example, signing credentials, final branding approval, or a RuStore account action). Physical acceptance is deferred until the integrated release candidate is ready.


## 10. Latest audit and architecture update — 2026-12-06

### Provenance finding

The existing documentation has a strong technical/content match with the upstream Scrapling project (D4Vinci/Scrapling), including `StealthyFetcher`, `ProxyRotator`, `CrawlSpider`, MCP documentation and changelog structure. The upstream repository's root license is BSD 3-Clause. This is a material provenance concern for the requested All Rights Reserved policy.

**Migration decision:** use a clean-room Android implementation from high-level feature requirements. Preserve existing source material in Git for traceability, but do not ship or copy upstream-derived prose, code examples, sponsor copy, branding or assets into the Android APK. All Rights Reserved applies only to original SetuSfera work; any third-party material retained must satisfy its own license and attribution obligations. See `PROVENANCE_AND_LICENSE_REVIEW.md`.

### Architecture decisions

The proposed architecture is now recorded in `ANDROID_ARCHITECTURE_DECISIONS.md`: Kotlin, Compose, on-device Room storage, native HTTP plus WebView engines, jsoup parsing, WorkManager-backed durable jobs, and Storage Access Framework exports. WebView is treated as an untrusted-content boundary; no privileged JavaScript bridge will be exposed to arbitrary remote pages.

### Dependency validation

A candidate register is recorded in `ANDROID_DEPENDENCY_REGISTER.md`. Current stable candidates include AGP 9.5.3, Compose BOM 2026.11.01, Room 2.8.5, WorkManager 2.12.0 and jsoup 1.24.1. These are not yet a locked dependency graph; Gradle/JDK/Kotlin/KSP compatibility must be checked before scaffold pinning.

### Updated phase status

- Phase 0 — recovery and baseline protection: complete.
- Phase 1 — repository/content/provenance audit: in progress; upstream origin and BSD license concern identified; full 442-file content and asset audit remains.
- Phase 2 — feature/Android feasibility: substantially mapped; remaining feature-specific validation and acceptance criteria.
- Phase 3 — architecture/dependency validation: in progress; ADR and candidate register drafted; toolchain lock pending.
- Phase 4 — native Android foundation: pending.
- Phase 5 — scraping and extraction engine: pending.
- Phase 6 — crawler, persistence and export: pending.
- Phase 7 — hardening and RuStore release: pending.

### Next implementation batch

1. Complete provenance scan of all documentation, locale pages, templates and assets.
2. Verify AGP/Gradle/JDK/Kotlin/KSP and RuStore target SDK compatibility.
3. Create the initial Android Gradle foundation additively on this branch.
4. Implement the app shell, en-IN/ru-RU resources, navigation, domain models and local persistence.
5. Add a clean-room HTTP/parser slice with tests before starting crawler orchestration.

**User action required:** none for this batch. A final application ID/package namespace and signing credentials will be needed before release signing; a provisional namespace can be used during development and changed before the first signed production release.


## 11. Native Android foundation batch — 2026-12-06

### Implemented in the repository

- Added the initial Kotlin/Jetpack Compose Android application module under `app/`.
- Added English and Russian resource strings.
- Added a responsive, adaptive-width home workspace and five navigation destinations.
- Added an Android manifest with Internet permission, cleartext traffic disabled, and backup disabled by default.
- Added a provisional launcher vector asset.
- Added Gradle Kotlin DSL settings and a centralized version catalog.
- Added a minimal Android build workflow with a single debug build/test job.
- Updated the root README for the Android product.
- Added an All Rights Reserved notice for original SetuSfera material and a separate third-party notice for identified BSD-licensed reference material.

### Verified design/build decisions

- AGP 9.5.3; Gradle 9.6.0; JDK 17.
- AGP built-in Kotlin (KGP 2.2.10) with Compose compiler plugin 2.2.10.
- KSP 2.3.4; Compose BOM 2026.11.01; Activity Compose 1.13.0.
- Room 2.8.5; WorkManager 2.12.0; jsoup 1.24.1; core-library desugaring 2.0.3.
- compileSdk/targetSdk 36; minSdk 24 (WorkManager 2.12.0 requirement).
- Application ID `com.setusfera.app` is a development placeholder only and must be confirmed before production signing.

### Updated phase status

- Phase 0 — recovery and baseline protection: complete.
- Phase 1 — repository/content/provenance audit: in progress; provenance finding recorded; complete file-by-file content and asset audit remains.
- Phase 2 — feature/Android feasibility: substantially mapped; feature-specific validation continues.
- Phase 3 — architecture/dependency validation: decisions and stable toolchain candidates recorded; build compatibility validation pending.
- Phase 4 — native Android foundation: initial scaffold implemented; build verification pending.
- Phase 5 — scraping and extraction engine: pending.
- Phase 6 — crawler, persistence and export: pending.
- Phase 7 — hardening and RuStore release: pending.

### Immediate next batch

1. Run and repair the first clean Android build.
2. Add unit tests for URL policy, HTTP response normalization and selector extraction.
3. Implement the first functional static-page extraction flow.
4. Add durable Room entities and WorkManager crawl-job foundations after the initial build is green.

**User action required:** none now. The package ID is provisional; final package name and signing credentials are required only before production signing.
