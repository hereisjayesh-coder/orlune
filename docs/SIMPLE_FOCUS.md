# Simpler everyday Focus

## Latest live QA

The installed debug build was checked on Pixel 7a: Study/Work/Rest choices displayed correctly, an existing saved test routine was preserved, and Check for updates displayed `1.0.0-interactive-test`, the official release URL, Close and Open GitHub. The browser was not opened. No personal usage was accessed or permissions changed. The README includes only the visually reviewed, cropped update dialog; no saved-user-data screenshot was added. This supersedes the earlier latest-layout/dialog-QA-pending notes below. Accessibility audits, browser dispatch on-device, and all-device compatibility are not claimed.

Study (25 minutes), Work (50 minutes), and Rest (15 minutes) are generic quick choices. They do not migrate, delete or rename saved user setups. The optional timer has a short explanation and one primary Start timer action. Save/edit options and app-blocking controls stay collapsed until requested. Existing cancellation, persistence, duration choices and explicit permissions remain intact.

Home prioritizes measured screen time and shows Not measured without Usage Access. It does not invent a saved-time score or equate timer duration with reduced app usage. This pass does not implement a new daily-goal algorithm.

Settings reads the installed package version, including the test suffix. Check for updates opens the explicit official GitHub releases URL in an external browser on tap; it cannot automatically compare versions, download or install. No INTERNET permission or remote collection is added. Privacy/terms and compliance implementation notes reflect this boundary without claiming legal review.

Update dialog polish: Check for updates now first opens a Material dialog with the actual installed version, selectable release URL, Open GitHub and Close. Only Open GitHub launches the browser. Back/outside dismissal makes no network request; if no browser exists, the dialog keeps the copyable link and explains the fallback. Latest dialog device QA remains pending.

Dialog build verification: all 274 JVM tests passed, zero failures/errors; offline debug build completed in 49s. Updated APK SHA-256 `694B0E9A359C03A540583040A8D1E16F16F78E38CEC201FDF6EA8D438B98CE8C`, 65,329,722 bytes; Android Debug signature verified. This supersedes the earlier artifact hash below. No new UI automation is claimed; root will verify the dialog on-device.

Four added JVM tests cover generic templates, valid durations, preservation of a saved custom name, version fallback/suffix and the exact release URL. Offline tests and debug packaging passed: 274 tests, zero failures/errors, on 2026-12-13. The first attempt was safely cancelled for low developer-laptop memory; the resumed incremental build completed in 1m5s with one worker and 1024 MB heap. Latest-layout physical-device QA is pending. Earlier timer device QA remains valid for that earlier build only. No phone access in this pass.

APK: `app/build/outputs/apk/debug/app-debug.apk`, 65,329,722 bytes. SHA-256 `55301AC3C37542CDF0F21421140801A5772F81CD4B0718B2769B746A6DD195E7`. Verified package `com.orlune.app.debug`, label `Orlune Interactive Test`, version `1.0.0-interactive-test`, valid Android Debug signature. No release published.
