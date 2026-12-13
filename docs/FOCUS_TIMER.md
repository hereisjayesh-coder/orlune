# Focus timer preview

Focus means reserving time for one activity, not a generic task list. The default entry is now a permission-free countdown. Pick a duration, tap Start timer, and return later to the same saved deadline. Cancel does not claim a completed session; Done acknowledges that elapsed time has passed, not that the user actually studied. No fake productivity metrics.

The timer is a separate versioned local preference record, not a blocking session. No Room migration, dependency, service, wake lock, alarm, notification or permission change. One-second UI updates run only while the countdown composable is present. The existing export/reset includes this record. A second start cannot silently overwrite a pending timer. Invalid records fail safely.

Limitations: no audible/background completion alert, pause/resume, recurring schedule, or measured attention. Wall-clock edits change remaining time; backwards movement is capped to planned duration. The saved deadline survives process recreation but physical-device/process-kill QA remains pending. App blocking remains optional and uses its existing explicit selection/permission flow.

Validation: 11 new JVM tests cover bounds, rounding, deadline completion, late return, backwards clock, serialization/process-recreation state, malformed records, restart persistence, cancellation isolation and overwrite rejection. Offline `testDebugUnitTest assembleDebug` passed all 270 tests with zero failures/errors on 2026-12-13 (1m15s, one worker, 1024 MB heap/512 MB metaspace). Lowest sampled free developer-laptop RAM was 1.20 GiB; this is not a measurement of Android runtime memory. Physical-device UI, accessibility and runtime-memory checks remain pending. No phone data accessed; public screenshots for new features must use demo data only.

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`, 65,325,946 bytes, SHA-256 `BEFE80CC7F7D4F818E2E5A8AE02C7A897CFD6FE5FED00C50EB9DE3EB67C5ED82`. Package `com.orlune.app.debug`, label `Orlune Interactive Test`, Android Debug signature verified. No production release created.
