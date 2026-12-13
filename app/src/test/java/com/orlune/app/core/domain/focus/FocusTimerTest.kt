package com.orlune.app.core.domain.focus

import org.junit.Assert.*
import org.junit.Test

class FocusTimerTest {
    @Test fun countdownRoundsUp() { assertEquals(60L, FocusTimer.start(1, 1000).remainingSeconds(1001)) }
    @Test fun completeAtDeadline() { assertEquals(0L, FocusTimer.start(1, 1000).remainingSeconds(61000)) }
    @Test fun lateReturnStaysComplete() { assertEquals(0L, FocusTimer.start(1, 1000).remainingSeconds(900000)) }
    @Test fun clockBackwardsIsCapped() { assertEquals(60L, FocusTimer.start(1, 1000).remainingSeconds(0)) }
    @Test fun recreationRestoresDeadline() {
        val timer = FocusTimer.start(25, 1000)
        assertEquals(timer, FocusTimer.decode(timer.encode()))
        assertEquals(1440L, FocusTimer.decode(timer.encode())!!.remainingSeconds(61000))
    }
    @Test fun corruptAndUnboundedRecordsAreRejected() {
        listOf(null, "", "x|y", "-1|60000", "100|99", "0|999999999", "0|60000|extra").forEach {
            assertNull(FocusTimer.decode(it))
        }
    }
    @Test fun invalidDurationsAreRejected() {
        listOf(0, -1, 1441).forEach { minutes ->
            try { FocusTimer.start(minutes, 0); fail("Invalid duration") } catch (_: IllegalArgumentException) { }
        }
    }
}
