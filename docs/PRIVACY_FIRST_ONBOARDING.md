# Privacy-first onboarding

Previously, Usage Access's Not now action still led through overlay, notification policy and a mandatory rendered app picker. The picker enumerated installed launchable apps before its own Skip button could be used.

Continue without app access now goes straight to Finish. No app picker, overlay request, DND request or limit setup is rendered on that path. Completion stores no limit plan and uses ALLOW_ALL notification preference. Home and Focus remain accessible; templates and named duration-only routines can be saved and reloaded without app enumeration. This is not a permission-free blocking timer: starting app blocking still requires explicit selections and the existing permission checks.

The navigation guard also redirects app setup screens to Finish if Usage Access is revoked while setup is open. Back navigation can return to Usage Access for optional setup. Later Settings, Limits and Focus entry points remain unchanged; opening their app picker explicitly lists apps.

Seven focused policy/navigation tests added. On 2026-12-13, the offline one-worker `testDebugUnitTest assembleDebug` build passed all 259 tests with zero failures/errors and completed in 1m32s. Heap 1024 MB, metaspace 512 MB; lowest sampled free RAM 1.34 GiB. No device operations or personal data reads were performed; visual QA remains separate.

Verified APK: `app/build/outputs/apk/debug/app-debug.apk`, 65,983,254 bytes. Package `com.orlune.app.debug`, label `Orlune Interactive Test`, version `1.0.0-interactive-test`. SHA-256 `2F3DE2D9DC936B8EBA98FE87B4C6CA8CFF1E495925F30AAE654F467D67EFF162`. Android Debug signature verified with certificate SHA-256 `2eea2d77f2d077ba15851bca21171c901997878bc726993476700bd90dada6e6`.
