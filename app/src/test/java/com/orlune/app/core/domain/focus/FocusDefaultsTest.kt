package com.orlune.app.core.domain.focus

import org.junit.Assert.*
import org.junit.Test

class FocusDefaultsTest {
    @Test fun genericTemplatesHaveSafeDurations() {
        assertEquals(listOf("Study", "Work", "Rest"), FocusDefaults.templates.map { it.first })
        assertTrue(FocusDefaults.templates.all { it.second in 1..1440 })
    }
    @Test fun savedCustomNamesArePreserved() {
        val saved = FocusRoutine("existing", "SQL Study", 25, emptyList())
        assertEquals(saved, FocusRoutineCodec.decode(FocusRoutineCodec.encode(listOf(saved))).single())
    }
    @Test fun installedVersionIncludesDebugSuffix() {
        assertEquals("1.0.0-interactive-test", FocusDefaults.installedVersion("1.0.0-interactive-test"))
        assertEquals("Unknown", FocusDefaults.installedVersion(null))
        assertEquals("Unknown", FocusDefaults.installedVersion(""))
    }
    @Test fun updateLinkIsExplicitOfficialReleasePage() {
        assertEquals("https://github.com/hereisjayesh-coder/orlune/releases", FocusDefaults.RELEASES_URL)
    }
}
