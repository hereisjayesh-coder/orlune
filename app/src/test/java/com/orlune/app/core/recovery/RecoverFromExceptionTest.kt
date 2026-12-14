package com.orlune.app.core.recovery

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.fail
import org.junit.Test

class RecoverFromExceptionTest {
    @Test
    fun operationalFailureInvokesRecovery() = runTest {
        var restrictionsReleased = false
        val failure = IllegalStateException("simulated evaluation failure")
        recoverFromException(onFailure = {
            assertSame(failure, it)
            restrictionsReleased = true
        }) { throw failure }
        assertEquals(true, restrictionsReleased)
    }

    @Test
    fun successfulResultIsPreserved() {
        assertEquals("allow", recoverFromException(onFailure = { "fallback" }) { "allow" })
    }

    @Test
    fun cancellationIsRethrownWithoutRecovery() = runTest {
        val cancelled = CancellationException("monitor stopped")
        try {
            recoverFromException(onFailure = { fail("Cancellation must not trigger recovery") }) {
                throw cancelled
            }
            fail("Cancellation must propagate")
        } catch (actual: CancellationException) {
            assertSame(cancelled, actual)
        }
    }

    @Test
    fun fatalErrorsAreNotSwallowed() {
        val fatal = AssertionError("simulated fatal error")
        try {
            recoverFromException(onFailure = { fail("Fatal errors must not trigger recovery") }) { throw fatal }
            fail("Fatal error must propagate")
        } catch (actual: AssertionError) {
            assertSame(fatal, actual)
        }
    }
}
