package com.orlune.app.core.domain.focus

/** Wall-clock deadline survives app/process recreation. This is not an alarm service. */
data class FocusTimer(val startedAt: Long, val endsAt: Long) {
    fun remainingSeconds(now: Long): Long = ((endsAt - now).coerceIn(0, endsAt - startedAt) + 999) / 1000
    fun encode(): String = "$startedAt|$endsAt"
    companion object {
        fun start(minutes: Int, now: Long): FocusTimer {
            require(minutes in 1..1440 && now >= 0 && now <= Long.MAX_VALUE - 86_400_000L)
            return FocusTimer(now, now + minutes * 60_000L)
        }
        fun decode(value: String?): FocusTimer? = runCatching {
            val parts = value.orEmpty().split('|')
            require(parts.size == 2)
            val start = parts[0].toLong(); val end = parts[1].toLong()
            require(start >= 0 && end > start && end - start in 60_000L..86_400_000L)
            FocusTimer(start, end)
        }.getOrNull()
    }
}
