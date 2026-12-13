package com.orlune.app.core.domain.focus

import org.junit.Assert.*
import org.junit.Test

class FocusRoutineTest {
    private val routine = FocusRoutine("id-1", "SQL Study", 25, listOf("example.video"))

    @Test fun roundTripsAllSetupFields() {
        val value = routine.copy(notificationPolicy = FocusNotificationPolicy.ALLOW_CALLS_AND_SELECTED,
            allowedNotificationPackages = listOf("example.messages"))
        assertEquals(listOf(value), FocusRoutineCodec.decode(FocusRoutineCodec.encode(listOf(value))))
    }

    @Test fun unicodeAndDelimitersInNamesArePreserved() {
        val value = routine.copy(name = "अभ्यास | SQL")
        assertEquals(value, FocusRoutineCodec.decode(FocusRoutineCodec.encode(listOf(value))).single())
    }

    @Test fun malformedRecordDoesNotHideValidRoutine() {
        val value = "bad record\n" + FocusRoutineCodec.encode(listOf(routine)) + "\n1|%%%%|bad"
        assertEquals(listOf(routine), FocusRoutineCodec.decode(value))
    }

    @Test fun emptyPreferencesAreEmpty() {
        assertTrue(FocusRoutineCodec.decode(null).isEmpty())
        assertTrue(FocusRoutineCodec.decode("").isEmpty())
    }

    @Test fun emptyAppSelectionIsValidSetupNotAnAutomaticSession() {
        val value = routine.copy(packages = emptyList())
        assertEquals(value, FocusRoutineCodec.decode(FocusRoutineCodec.encode(listOf(value))).single())
    }

    @Test fun invalidDurationsAndNamesAreRejected() {
        assertFalse(FocusRoutineCodec.valid(routine.copy(minutes = 0)))
        assertFalse(FocusRoutineCodec.valid(routine.copy(minutes = 1441)))
        assertFalse(FocusRoutineCodec.valid(routine.copy(name = " ")))
        assertFalse(FocusRoutineCodec.valid(routine.copy(name = "x".repeat(41))))
        assertTrue(FocusRoutineCodec.valid(routine.copy(minutes = 1440)))
    }

    @Test fun duplicatePackageSelectionsAreNormalized() {
        val value = routine.copy(packages = listOf("example.video", "example.video"))
        assertEquals(listOf("example.video"), FocusRoutineCodec.decode(FocusRoutineCodec.encode(listOf(value))).single().packages)
    }

    @Test fun unknownPolicyFailsSafeToAllowAll() {
        val encoded = FocusRoutineCodec.encode(listOf(routine)).replace("ALLOW_ALL", "FUTURE_POLICY")
        assertEquals(FocusNotificationPolicy.ALLOW_ALL, FocusRoutineCodec.decode(encoded).single().notificationPolicy)
    }
}
