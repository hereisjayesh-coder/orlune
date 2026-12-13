package com.orlune.app.core.domain.focus

/** Templates only; changing these must never rename persisted user routines. */
object FocusDefaults {
    val templates = listOf("Study" to 25, "Work" to 50, "Rest" to 15)
    const val RELEASES_URL = "https://github.com/hereisjayesh-coder/orlune/releases"
    fun installedVersion(name: String?): String = name?.takeIf { it.isNotBlank() } ?: "Unknown"
}
