package com.orlune.app.core.domain.focus

import java.util.Base64

data class FocusRoutine(
    val id: String,
    val name: String,
    val minutes: Int,
    val packages: List<String>,
    val notificationPolicy: FocusNotificationPolicy = FocusNotificationPolicy.ALLOW_ALL,
    val allowedNotificationPackages: List<String> = emptyList()
)

object FocusRoutineCodec {
    const val MAX_ROUTINES = 20
    fun valid(routine: FocusRoutine): Boolean = routine.id.isNotBlank() &&
        routine.name.trim().length in 1..40 && routine.minutes in 1..1440 &&
        routine.packages.size <= 200 && routine.allowedNotificationPackages.size <= 200

    private fun encodeText(value: String) = Base64.getUrlEncoder().withoutPadding()
        .encodeToString(value.toByteArray(Charsets.UTF_8))
    private fun decodeText(value: String) = String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)

    fun encode(routines: List<FocusRoutine>): String = routines.take(MAX_ROUTINES).joinToString("\n") { r ->
        require(valid(r))
        listOf("1", encodeText(r.id), encodeText(r.name.trim()), r.minutes.toString(),
            encodeText(r.packages.distinct().joinToString("\n")), r.notificationPolicy.name,
            encodeText(r.allowedNotificationPackages.distinct().joinToString("\n"))).joinToString("|")
    }

    /** Versioned records fail independently; malformed preferences never start a session. */
    fun decode(value: String?): List<FocusRoutine> = value.orEmpty().lineSequence().mapNotNull { line ->
        runCatching {
            val p = line.split('|')
            require(p.size == 7 && p[0] == "1")
            FocusRoutine(decodeText(p[1]), decodeText(p[2]), p[3].toInt(),
                decodeText(p[4]).lines().filter(String::isNotBlank).distinct(),
                FocusNotificationPolicy.fromStored(p[5]),
                decodeText(p[6]).lines().filter(String::isNotBlank).distinct())
                .takeIf(::valid)
        }.getOrNull()
    }.distinctBy { it.id }.take(MAX_ROUTINES).toList()
}
