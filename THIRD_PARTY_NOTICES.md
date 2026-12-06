# Third-Party Dependency Notices

SetuSfera is an independently developed Android application. It has no upstream application or framework dependency and does not claim affiliation with another product.

This file is reserved for notices required by third-party libraries that are actually resolved into and shipped with the Android application. It is not a blanket license for SetuSfera source code, design, UI, documentation or assets.

## Current dependency notice status

The Android build currently declares these candidate/runtime libraries:

| Component | Declared version | License status |
|---|---:|---|
| AndroidX / Jetpack Compose | Version catalog | AndroidX terms; exact resolved graph to be generated |
| Room | 2.8.5 | AndroidX terms; transitive graph pending |
| WorkManager | 2.12.0 | AndroidX terms; transitive graph pending |
| jsoup | 1.24.1 | MIT; full notice to be included in release bundle |
| Core library desugaring | 2.0.3 | Android tooling terms; transitive graph pending |

No third-party notice should be considered complete solely because a dependency appears in this table. Before release, generate the actual resolved Gradle dependency graph, identify every transitive component, verify each license, and include all required notices in the app's Open Source Notices screen and release materials.

No external project's source code, product branding, sponsor material or documentation is an approved app dependency.
