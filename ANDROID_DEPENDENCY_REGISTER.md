# SetuSfera — Android Dependency and Toolchain Register

**Review date:** 2026-12-06  
**Status:** Declared dependency register; resolved transitive graph and license audit remain pending.

## 1. Approved candidates for the initial Android foundation

| Component | Candidate version | License / terms | Intended use | Compatibility / caveats | Decision |
|---|---|---|---|---|---|
| Android Gradle Plugin | 9.5.3 stable | Google Android build tooling terms | Android build | Requires Gradle 9.6.0 and JDK 17; verified against official AGP guidance | Pinned in foundation scaffold |
| Jetpack Compose BOM | 2026.11.01 stable | AndroidX library terms | Compose UI dependency alignment | BOM pins compatible Compose versions; stable channel only | Pinned in foundation scaffold |
| Compose UI/Foundation/Runtime | Stable 1.13.1 line | AndroidX library terms | Native adaptive UI | Resolved by stable BOM, not independently pinned | Pinned via BOM |
| Material 3 | Stable 1.5.0 line | AndroidX library terms | UI components and theming | Resolved by stable BOM | Pinned via BOM |
| Room | 2.8.5 stable | AndroidX library terms | Local structured storage | KSP 2.3.4 selected; build verified | Pinned in foundation scaffold |
| WorkManager | 2.12.0 stable | AndroidX library terms | Durable background work | Minimum SDK API 24; provisional app minSdk is 24 | Pinned in foundation scaffold |
| jsoup | 1.24.1 | MIT | HTML5 parsing and CSS/XPath selection | Self-contained; core-library desugaring 2.0.3 enabled | Pinned in foundation scaffold |

Official version/license references:
- Android Gradle Plugin: https://developer.android.com/reference/tools/gradle-api
- Compose BOM: https://developer.android.com/develop/ui/compose/bom
- Compose stable releases: https://developer.android.com/jetpack/androidx/versions/stable-channel
- Room: https://developer.android.com/jetpack/androidx/releases/room
- WorkManager: https://developer.android.com/jetpack/androidx/releases/work
- jsoup downloads/Android support: https://jsoup.org/download
- jsoup license: https://jsoup.org/license

| Activity Compose | 1.13.0 stable | AndroidX library terms | Compose host Activity | Stable release verified | Pinned in foundation scaffold |
| KSP | 2.3.4 | Google tooling terms | Room code generation | KSP 2.3.x supports KGP 2.2.10+ and Gradle 9.x | Pinned in foundation scaffold |
| Core library desugaring | 2.0.3 | Android tooling terms | jsoup NIO API compatibility | Enabled in app compileOptions | Pinned in foundation scaffold |

## 2. Deliberately not added yet

| Candidate | Reason held back |
|---|---|
| OkHttp | Potential HTTP implementation, but the initial adapter can use platform networking. Add only after direct version/license/Android compatibility verification and a demonstrated need. |
| XPath-specific secondary parser | Avoid duplicate DOM implementations. First test jsoup's XPath/selector capability against the existing extraction requirements. |
| Dependency injection framework | Manual constructor injection is adequate for the initial single-app foundation. Add Hilt only if module/work scheduling complexity justifies it. |
| Remote browser / Playwright / Selenium | Desktop browser automation does not port directly to Android. |
| MCP server packages | No mandatory local or hosted server in the initial APK. Reassess only for a later user-approved local integration. |
| Proxy/stealth/fingerprint/CAPTCHA packages | Excluded from the initial product scope and not required for legitimate, bounded extraction. |
| Analytics, crash reporting, ads, paid APIs | Not required; avoid telemetry and recurring services by default. |

## 3. Build toolchain lock (foundation baseline)

- AGP 9.5.3
- Gradle 9.6.0 (minimum required by AGP 9.5)
- JDK 17
- AGP built-in Kotlin / KGP 2.2.10
- Kotlin Compose compiler plugin 2.2.10
- KSP 2.3.4
- compileSdk API 37 (SDK platform 37.2) / targetSdk 36 / minSdk 24
- Application ID `com.setusfera.app` is approved by the owner.

References: https://developer.android.com/build/releases/about-agp and https://developer.android.com/build/migrate-to-built-in-kotlin

## 4. Native platform APIs preferred over third-party dependencies

- Android WebView for JavaScript page rendering.
- Android Storage Access Framework for user-selected export destinations.
- Android Keystore only when sensitive local values need encryption/key protection.
- Platform TLS and certificate validation; no trust-all certificates or custom CA bypass.
- Kotlin coroutines/flows and Android lifecycle components where required by the selected AndroidX stack.

## 5. License handling

- SetuSfera's original code, UI and documentation may be marked All Rights Reserved.
- Third-party libraries keep their original licenses.
- Include required license/copyright notices and attribution in the APK's About / Open Source Notices screen and a bundled notices document.
- Generate a dependency/SBOM report from the actual resolved Gradle graph before release.
- No dependency is considered approved for shipping until its exact artifact version, transitive dependencies, license and release status are recorded.

## 6. CI resolution and verification

GitHub Actions run [47622607040](https://github.com/ErTapanJatakia/SetuSfera/actions/runs/47622607040) exposed a Kotlin Compose plugin marker resolution issue. The Gradle Plugin Portal is now explicitly ordered first in `pluginManagement`.

GitHub Actions run [47622890900](https://github.com/ErTapanJatakia/SetuSfera/actions/runs/47622890900) subsequently passed all steps, including Gradle setup, Android SDK setup, debug APK assembly, JVM unit tests and artifact upload. The downloaded artifact archive and APK passed SHA-256 and ZIP integrity checks.

## 7. Version-lock gate

For reproducible builds and release:
1. Verify AGP 9.5.3's required Gradle version and JDK.
2. Verify built-in Kotlin / Kotlin Gradle plugin compatibility with the selected AGP.
3. Verify KSP compatibility with Kotlin and Room 2.8.5.
4. Verify Compose compiler plugin setup and BOM resolution.
5. Verify compileSdk API 37 and targetSdk 36 against current RuStore requirements.
6. Build a minimal clean-checkout APK and run unit/instrumentation tests.
7. Record exact versions and checksums in the version catalog and release manifest.

The version catalog is present; this register is not a complete resolved dependency lockfile.
