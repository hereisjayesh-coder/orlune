# ORLUNE

**Orlune — Make time for what matters.**

An Android digital wellbeing app designed to help you use your time intentionally.

## Interactive development preview

This feature branch adds a simpler, privacy-first Focus experience. It is not a new published release. The latest UI uses general Study, Work and Rest quick choices; existing saved names are never renamed. Saved-setup editing and app blocking stay collapsed until requested. The timer is optional, not proof of reduced screen time. Home shows measured screen time, or Not measured when access is off, and never invents time saved.

Settings shows the actual installed version. **Check for updates** opens a popup with that version and the [GitHub releases](https://github.com/hereisjayesh-coder/orlune/releases) link. Only **Open GitHub** launches the external browser; **Close** dismisses it. No automatic network checks, downloads or new INTERNET permission.

- **Timer first:** choose a duration and start a local countdown without Usage Access, overlay, DND, account, or network access. Cancel explicitly or acknowledge elapsed time. The saved deadline is restored on reopening; it is not a background alarm and produces no sound. Device-clock changes affect it.
- **Reusable routines:** Study, Work and Rest quick choices; save your own name and duration locally, load or update it later. Existing custom names stay unchanged. Optional app/notification preferences are separate from running the timer. These choices are not alarms or automatic schedules.
- **Optional blocking:** expand the clearly labeled setup only when you want it. App selection and special permissions remain explicit. The timer never starts the blocking service or changes notification policy.
- **Private onboarding:** Continue without app access bypasses the installed-app picker and permission detours. Home/Focus remain available without invented usage metrics.
- **Actionable Home:** tap a recorded app-usage row for its recent recorded usage and remaining allowance, then open Limits or Focus setup.

Debug builds install separately as **Orlune Interactive Test** (`com.orlune.app.debug`). Release package/signing are unchanged. See [timer release notes](docs/FOCUS_TIMER.md) for validation and current limitations.

### Focus preview: real-device QA

Latest Pixel 7a QA confirmed the general Study/Work/Rest choices and preservation of an existing saved test routine. The update popup showed the actual installed version, official releases URL, Close and Open GitHub. The browser was not opened during this check; no personal usage was accessed.

![Current update popup showing installed version and the manual GitHub release link](assets/screenshots/update-dialog-preview.png)

The reviewed crop above shows only app settings and the update dialog, without personal data, status-bar details or notifications.

These historical cropped Pixel 7a captures show the earlier demo timer and SQL Study template, before the simpler Study/Work/Rest labels. Status bars, notifications, personal usage and other apps are not shown. They are not screenshots of the latest layout.

| Permission-free timer setup | Restored after debug-process force-stop | Saved SQL Study routine |
|---|---|---|
| ![Focus timer setup with a 25-minute duration](assets/screenshots/focus-timer-preview.png) | ![Timer restored at 14 minutes 28 seconds remaining](assets/screenshots/focus-timer-restored.png) | ![SQL Study routine saved with 25 minutes and zero selected apps](assets/screenshots/focus-routine-preview.png) |

Live QA: a 15-minute timer counted down to 14:58, then restored at 14:28 after force-stopping and reopening only the debug app. Cancellation reported no completion recorded. SQL Study was saved at 25 minutes with zero selected apps. No special permissions were changed. This verifies these interactions, not background alerts, measured attention or all-device compatibility.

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

### Latest Release

**Orlune v1.0.0**
Status: Portfolio / Beta

[Download the latest release on GitHub](../../releases/latest)

## Releases

| Version | Date | Status | Download |
|---|---|---|---|
| 1.0.0 | 2026-08-19 | Portfolio/Beta | [GitHub Release](../../releases/tag/v1.0.0) |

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

Current status: **1.0.0 portfolio/beta build.**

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
