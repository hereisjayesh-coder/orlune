# Reusable focus routines

The Focus screen can save a named setup: duration, selected apps to pause, notification policy and selected notification exceptions. Loading it only prepopulates the existing setup. The user must review it and explicitly tap Start Focus; permission checks and enforcement remain unchanged.

SQL Study (25 minutes), Work (50 minutes), and Sleep (480 minutes) are clearly labeled editable templates, not saved achievements or active sessions. Templates start with no apps and ALLOW_ALL notifications. Sleep is not an alarm, bedtime scheduler or safety guarantee. Empty-app setups can be saved but cannot start until apps and required permissions are chosen.

Routines are versioned records stored in one dedicated existing Room `user_preferences` key, `focus_routines_v1`. No schema migration, new database, dependency, permission or network access. Existing full local export includes this table; reset clears it. Repository writes are serialized; malformed records fail independently, unknown notification policies fall back to ALLOW_ALL, and up to 20 routines can be saved. Editing updates the selected ID; Save setup as a new routine explicitly creates a separate copy. Unavailable saved apps are omitted with a visible review message.

This slice deliberately excludes recurring schedules, automatic sessions, invented wellbeing scores and goal progress. User-initiated routine removal and a dedicated list/editor can follow if needed; currently any existing routine can be renamed/reconfigured and updated.

Thirteen new unit tests cover serialization, Unicode, corruption handling, validation, package normalization, fail-safe policy decoding, restart persistence, update semantics, capacity, preference isolation and reset behavior. On 2026-12-13 the offline one-worker `testDebugUnitTest assembleDebug` run passed all 252 tests with zero failures/errors and built the debug APK. No phone data accessed; visual/device QA remains separate.

Verified APK: `app/build/outputs/apk/debug/app-debug.apk` (65,593,418 bytes), package `com.orlune.app.debug`, label `Orlune Interactive Test`. SHA-256: `CD221E906D776298F236E31E67E66FF200BD7A83A36BBC063296ACFA483AF72B`. Android Debug signature verified; release configuration remains unchanged. Build used 1024 MB heap, 512 MB metaspace and Kotlin in-process; lowest sampled free RAM was about 1.41 GiB.

QA: select SQL Study template, enter a different name/duration, save, navigate away/back and reload; update and verify no duplicate; use Save as new and verify two entries. With no private permissions granted, confirm starting stays disabled and loading never triggers a service. For app-specific checks use only owner-approved selections or a clearly isolated synthetic debug test; never inspect actual usage history without permission.
