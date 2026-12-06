# SetuSfera — Android Dependency and Toolchain Register

**Review date:** 2026-12-06  
**Status:** Candidate register; no dependencies have yet been added to the application build.

## 1. Approved candidates for the initial Android foundation

| Component | Candidate version | License / terms | Intended use | Compatibility / caveats | Decision |
|---|---|---|---|---|---|
| Android Gradle Plugin | 9.5.3 stable | Google Android build tooling terms | Android build | Must verify Gradle wrapper, JDK and Kotlin compatibility before pinning | Candidate |
| Jetpack Compose BOM | 2026.11.01 stable | AndroidX library terms | Compose UI dependency alignment | BOM pins compatible Compose versions; avoid alpha/beta BOM | Candidate |
| Compose UI/Foundation/Runtime | Stable 1.13.1 line | AndroidX library terms | Native adaptive UI | Use versions resolved by stable BOM, not independent pins | Candidate |
| Material 3 | Stable 1.5.0 line | AndroidX library terms | UI components and theming | Resolve through Compose BOM where supported | Candidate |
| Room | 2.8.5 stable | AndroidX library terms | Local structured storage | KSP compiler integration; verify Kotlin/AGP compatibility | Candidate |
| WorkManager | 2.12.0 stable | AndroidX library terms | Durable background work | Minimum SDK is API 24 in this release line | Candidate |
| jsoup | 1.24.1 | MIT | HTML5 parsing and CSS/XPath selection | Self-contained; Android needs core-library desugaring for NIO | Candidate |

Official version/license references:
- Android Gradle Plugin: https://developer.android.com/reference/tools/gradle-api
- Compose BOM: https://developer.android.com/develop/ui/compose/bom
- Compose stable releases: https://developer.android.com/jetpack/androidx/versions/stable-channel
- Room: https://developer.android.com/jetpack/androidx/releases/room
- WorkManager: https://developer.android.com/jetpack/androidx/releases/work
- jsoup downloads/Android support: https://jsoup.org/download
- jsoup license: https://jsoup.org/license

## 2. Deliberately not added yet

| Candidate | Reason held back |
|---|---|
| OkHttp | Potential HTTP implementation, but the initial adapter can use platform networking. Add only after direct version/license/Android compatibility verification and a demonstrated need. |
| XPath-specific secondary parser | Avoid duplicate DOM implementations. First test jsoup's XPath/selector capability against the existing extraction requirements. |
| Dependency injection framework | Manual constructor injection is adequate for the initial single-app foundation. Add Hilt only if module/work scheduling complexity justifies it. |
| Remote browser / Playwright / Selenium | Not a native Android runtime dependency; desktop browser automation does not port directly to Android. |
| MCP server packages | No mandatory local or hosted server in the initial APK. Reassess only for a later user-approved local integration. |
| Proxy/stealth/fingerprint/CAPTCHA packages | Excluded from the initial product scope and not required for legitimate, bounded extraction. |
| Analytics, crash reporting, ads, paid APIs | Not required; avoid telemetry and recurring services by default. |

## 3. Native platform APIs preferred over third-party dependencies

- Android WebView for JavaScript page rendering.
- Android Storage Access Framework for user-selected export destinations.
- Android Keystore only when sensitive local values need encryption/key protection.
- Platform TLS and certificate validation; no trust-all certificates or custom CA bypass.
- Kotlin coroutines/flows and Android lifecycle components where required by the selected AndroidX stack.

## 4. License handling

- SetuSfera's original code, UI and documentation may be marked All Rights Reserved.
- Third-party libraries keep their original licenses.
- Include required license/copyright notices and attribution in the APK's About / Open Source Notices screen and a bundled notices document.
- Generate a dependency/SBOM report from the actual resolved Gradle graph before release.
- No dependency is considered approved for shipping until its exact artifact version, transitive dependencies, license and release status are recorded.

## 5. Version-lock gate

Before creating a reproducible Gradle wrapper/build:
1. Verify AGP 9.5.3's required Gradle version and JDK.
2. Verify built-in Kotlin / Kotlin Gradle plugin compatibility with the selected AGP.
3. Verify KSP compatibility with Kotlin and Room 2.8.5.
4. Verify Compose compiler plugin setup and BOM resolution.
5. Verify compileSdk and targetSdk against current RuStore requirements.
6. Build a minimal clean-checkout APK and run unit/instrumentation tests.
7. Record exact versions and checksums in the version catalog and release manifest.

No version catalog has been created yet; this register is not a build lockfile.
