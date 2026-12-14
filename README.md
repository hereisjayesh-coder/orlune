# ORLUNE

**Orlune — Make time for what matters.**

An Android digital wellbeing app designed to help you use your time intentionally.

## Orlune 1.1.1

[Download the signed Android APK](../../releases/download/v1.1.1/Orlune-v1.1.1.apk) · [Release notes and install help](../../releases/tag/v1.1.1)

Orlune keeps screen-time measurements and focus settings on your phone, with no account, ads or internet permission. Start with a private timer, or add app limits when you want them.

- **Focus timer:** pick a duration and start a countdown without Usage Access, overlay, notifications or Do Not Disturb access. Reopen Orlune to resume. The timer does not sound an alarm or measure time saved.
- **Reusable setups:** choose Study, Work or Rest, or save a setup with your own name and duration.
- **Optional app blocking:** choose which apps to pause and grant the relevant permissions only if you want this feature.
- **Private onboarding:** choose **Continue without app access** to skip the app picker and start using the timer.
- **App usage details:** when Usage Access is on, tap a Home row to see recent recorded usage and your remaining allowance.
- **Manual updates:** Settings → **Check for updates** shows your installed version and a button to open GitHub Releases. No automatic check or download.

### Orlune 1.1.1 on Pixel 7a

| Permission-free Focus and presets | Installed version and update link |
|---|---|
| <img src="assets/screenshots/focus-v1.1.0.png" width="280" alt="Orlune Focus timer and Study, Work and Rest choices"> | <img src="assets/screenshots/update-v1.1.0.png" width="280" alt="Orlune 1.1.0 update dialog linking to GitHub"> |

These screenshots show the signed release with Usage Access off. No personal usage, notifications or status-bar details are shown.

## Overview

Orlune is a local-first Android app for reducing distracting app usage, building
focus habits, and understanding your own screen time. Everything happens on your
device: usage is read from Android's own Usage Access API, every rule is evaluated
by a deterministic engine, and every byte of data stays in a local database that
never leaves the phone.

- **Android-only** — no iOS, no web, no desktop
- **Local-first** — all processing happens on-device
- **Privacy-focused** — no account, no cloud, no ads, no AI, no behavioral analytics
- **Deterministic** — every rule/engine produces the same output for the same
  input, always; nothing is a statistical or machine-learned guess

Orlune is not a medical device and makes no medical or clinical claims. It is a
screen-time and focus tool, nothing more.

## Key Features

- App usage tracking
- Daily app limits
- Custom limits
- Scheduled restrictions
- Focus sessions
- Quiet Mode (per-session notification policy)
- App blocking / interruption
- Weekly insights
- Four-week insights
- Local data export / delete
- Privacy & Legal Center
- Light / Dark / System theme modes
- First-launch onboarding

## Screenshots

Captured on a physical Pixel 7a running the 1.0.0 build.

| Home | Insights | Focus |
|---|---|---|
| ![Home](assets/screenshots/home.png) | ![Insights](assets/screenshots/insights.png) | ![Focus](assets/screenshots/focus.png) |

| Block screen | App picker | Settings |
|---|---|---|
| ![Block screen](assets/screenshots/block.png) | ![App picker](assets/screenshots/apppicker.png) | ![Settings](assets/screenshots/settings.png) |

| Privacy & Legal | Onboarding |
|---|---|
| ![Privacy & Legal](assets/screenshots/privacy.png) | ![Onboarding](assets/screenshots/onboarding.png) |

## Download

**Orlune v1.1.1** · Android 10 or newer · about 3.2 MB.

[Download the signed APK](../../releases/download/v1.1.1/Orlune-v1.1.1.apk) · [Install instructions and SHA-256](../../releases/tag/v1.1.1)

If you installed the older **debug-signed v1.0.0 beta**, Android cannot replace it in place with this signed release. Export anything you need for reference first. A clean install removes the beta's existing local data; Orlune does not import its export automatically.

| Version | Date | Status |
|---|---|---|
| [1.1.1](../../releases/tag/v1.1.1) | 2026-12-14 | Reliability patch |
| [1.1.0](../../releases/tag/v1.1.0) | 2026-12-14 | Signed GitHub release |
| [1.0.0](../../releases/tag/v1.0.0) | 2026-08-19 | Historical debug-signed beta |

## Privacy

- Usage data is read, processed, and stored entirely on your device
- No backend — Orlune does not request Android's `INTERNET` permission
- No analytics, ads, or tracking SDKs of any kind
- No account or sign-in of any kind
- Data can be exported or deleted locally at any time from Settings

Full privacy documentation is reachable offline in-app (Settings → Privacy &
Legal Center) and tracked in this repository:

- [`docs/legal-compliance-matrix.md`](docs/legal-compliance-matrix.md)
- [`docs/google-play-privacy-compliance.md`](docs/google-play-privacy-compliance.md)

These in-app documents are development drafts pending legal review — see those
files for exactly what's still open.

## Technology

- Kotlin
- Jetpack Compose
- Room
- `UsageStatsManager`
- Coroutines / Flow
- WorkManager

See [`ARCHITECTURE.md`](ARCHITECTURE.md) for the full as-built package layout and
toolchain versions.

## Project Status

Current status: **1.1.1 signed GitHub release.**

This is not a Google Play production release. Play Store publishing is currently
paused; this repository and its GitHub Releases are the primary distribution
channel for now. See [`docs/PROJECT_STATE.md`](docs/PROJECT_STATE.md) for the
full, dated build/test status.

## Roadmap

**Completed**
- Local usage monitoring, deterministic rule engine, app blocking
- Focus sessions with per-session Quiet Mode
- Weekly and four-week Insights
- First-launch onboarding (11 screens)
- Privacy & Legal Center (15 documents, in-app, offline)
- Local export / delete-all-data controls
- Light / Dark / System theming

**In progress**
- Security and performance hardening pass
- Broader automated test coverage

**Future**
- Legal review of Privacy Policy / Terms of Service
- Recurring focus-session scheduling
- Google Play submission (paused for now)

Feature scope is deliberately conservative — see
[`AGENTS.MD`](AGENTS.MD)'s "Forbidden" section for constraints this project holds
permanently (no accounts, no AI, no ads, no analytics, no network access).

## License

See [`LICENSE`](LICENSE). This repository is public for portfolio purposes; no
open-source license is currently granted.

## Developer

Built independently as the Orlune project.
