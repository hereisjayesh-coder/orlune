package com.orlune.app.core.recovery

import kotlinx.coroutines.CancellationException

/** An operational fallback must not turn a cancelled coroutine into a successful result. */
internal inline fun <T> recoverFromException(onFailure: (Exception) -> T, action: () -> T): T =
    try {
        action()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        onFailure(error)
    }
