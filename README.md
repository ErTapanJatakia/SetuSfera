# SetuSfera

**Intelligent Web Scraping for Android**

SetuSfera is a standalone Android application intended to help users retrieve, render, inspect, extract, organise, and export information from websites.

## Product direction

- Android application only; APK distribution target: RuStore.
- On-device execution and local storage wherever practical.
- No proprietary backend, hosted service, or mandatory account.
- No paid APIs, subscriptions, cloud infrastructure, or online hosting.
- User-controlled scraping with configurable limits and responsible request behaviour.

## Current status

**Product reset / feasibility stage.** The previous repository contents have been retired from the active project tree. No Android application implementation is currently included. See [FEASIBILITY_REPORT.md](FEASIBILITY_REPORT.md).

## Intended capabilities

1. Enter a website URL and retrieve its page.
2. Render JavaScript-driven pages in an Android browser component.
3. Inspect page content and extract text, links, tables, metadata, and selected elements.
4. Support reusable extraction rules and multi-page crawling with safety limits.
5. Save projects and results locally.
6. Export supported results to common local file formats.
7. Provide clear progress, errors, request controls, and privacy settings.

Feature availability will be confirmed through implementation and testing. Access controls, authentication, paywalls, CAPTCHAs, and anti-bot protections must not be treated as guaranteed bypass targets.

## Engineering principles

- Kotlin-first native Android implementation.
- Offline-capable project and result management.
- Network access only when the user requests a website operation.
- No telemetry or analytics by default.
- No secrets embedded in the APK.
- Respect applicable law, website terms, robots policies, and rate limits.

## Build and release

Build instructions will be added when the Android Gradle project is introduced. Release APKs will be built and signed using owner-controlled signing material. Never commit keystores, passwords, signing keys, or generated private credentials.

## Ownership

SetuSfera is proprietary. All rights are reserved. No permission to copy, modify, redistribute, or create derivative works is granted except where the owner provides written permission.
