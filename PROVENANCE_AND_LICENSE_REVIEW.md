# SetuSfera — Provenance and License Review

**Review date:** 2026-12-06  
**Reviewed baseline:** `2803a02614f95064355080dc54b6e499fcb93af3`  
**Status:** Material provenance concern identified; clean-room implementation path selected provisionally.

## 1. Executive finding

The restored SetuSfera repository contains extensive documentation that closely matches the Python web-scraping project **Scrapling** (upstream repository: https://github.com/D4Vinci/Scrapling). This is supported by exact technical identifiers and phrasing such as `StealthyFetcher`, `ProxyRotator`, `CrawlSpider`, `ContentSpider`, the MCP server documentation, and corresponding changelog material. A web search also surfaced the matching upstream `StealthyFetcher` documentation under the Scrapling repository.

This is a content/provenance finding, not an allegation about how the material came to be in this repository. The current SetuSfera baseline does not contain an Android application implementation, and no native Android source was found in the inspected tree.

## 2. Upstream license evidence

The upstream `D4Vinci/Scrapling` repository's root `LICENSE` file identifies the project as **BSD 3-Clause License**, with copyright attributed to Karim Shoair (2024). The license requires retention of the copyright notice, conditions and disclaimer in source redistributions, and reproduction of those notices in binary redistributions' documentation/materials. It also restricts use of the copyright holder/contributors' names for endorsement without prior written permission.

Source checked:
- https://github.com/D4Vinci/Scrapling/blob/main/LICENSE
- https://github.com/D4Vinci/Scrapling/blob/main/docs/fetching/stealthy.md
- https://github.com/D4Vinci/Scrapling/blob/main/docs/changelog.md

The SetuSfera repository baseline does not include a corresponding upstream license notice in its root README or an obvious attribution record in the reviewed documentation. This must be resolved before redistributing any upstream-derived expressive content, source code, screenshots, or assets.

## 3. All Rights Reserved compatibility

The requested **All Rights Reserved** policy can apply to original SetuSfera-authored code, UI, branding, documentation and other original material. It must not be used to erase or override third-party license terms applicable to any upstream material that is copied, adapted or redistributed.

For clarity:
- Original SetuSfera implementation and original assets can be marked All Rights Reserved.
- Third-party components retain their own licenses and required notices.
- Any retained BSD-licensed material must carry the required BSD 3-Clause notices and disclaimer.
- Do not imply endorsement by Scrapling, its author, or other upstream contributors.
- Do not ship upstream documentation, sponsor copy, screenshots, branding or source examples in the APK unless provenance and license obligations have been reviewed and met.

## 4. Product migration decision

To respect the All Rights Reserved requirement while preserving the useful product capabilities, the working path is a **clean-room Android implementation**:

1. Keep the existing 442-file repository material intact as historical/reference material during migration.
2. Use high-level functional ideas (HTTP fetching, DOM parsing, CSS/XPath selection, crawl queues, retries, throttling, checkpoints, exports and local profiles) as requirements, not as a source-code or prose template.
3. Write new Kotlin implementation, UI copy, help content, tests and architecture documentation independently.
4. Do not copy Python code, long passages, upstream examples, sponsor text, logos, screenshots or branded identifiers into the Android app.
5. Exclude the old documentation-site hierarchy from the APK build; it can remain in the repository for traceability until a separate archival decision is made.
6. Maintain a third-party notices file for every library actually shipped in the APK.

This path does not require the user to provide a permission letter for a clean-room implementation. If the product later needs to redistribute or adapt upstream code or documentation, that decision must be revisited with the relevant license obligations or written permission.

## 5. Content findings from reviewed files

- `index.md` contains Python code examples, Scrapling-like feature descriptions, sponsor include directives and claims about stealth/Cloudflare bypass, proxy rotation, browser automation and MCP.
- `README_RU.md` includes third-party sponsor descriptions and claims about paid proxy/API products, anti-bot tokens and CAPTCHA bypass.
- `fetching/stealthy.md` documents Playwright/Chromium automation, stealth patches, Cloudflare challenge solving and remote browser sessions.
- `spiders/proxy-blocking.md` documents proxy rotation and blocked-request handling.
- `changelog.md` describes upstream Python framework release changes, including MCP and anti-bot capabilities.
- `donate.md` is sponsor/advertising copy and is not SetuSfera app content.
- `requirements.txt` is for documentation-site tooling, not Android runtime dependencies.
- The reviewed root README itself is a starter file and does not document an implemented app.

These files are retained. They are not approved for direct inclusion in SetuSfera's app-facing help or marketing material.

## 6. Open legal/provenance actions

- [ ] Complete repository-wide comparison and attribution scan across all 442 tracked files.
- [ ] Review every image/icon/font and any embedded external asset for origin and license.
- [ ] Establish whether any non-documentation files were sourced from upstream repositories.
- [ ] Prepare a third-party notices bundle for actual Android dependencies.
- [ ] Keep the product's own license notice separate from third-party notices.
- [ ] Obtain specialist legal review before any redistribution of adapted upstream material if the license position is uncertain.

## 7. Decision status

**Selected:** clean-room native Android implementation using functional requirements only.

**Not selected:** copying/adapting Scrapling Python source, upstream documentation prose, sponsor material, or branding into the Android APK.

**No original repository files were deleted or overwritten as part of this review.**
