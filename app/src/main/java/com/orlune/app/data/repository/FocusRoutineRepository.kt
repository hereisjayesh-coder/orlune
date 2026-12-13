package com.orlune.app.data.repository

import com.orlune.app.core.domain.focus.FocusRoutine
import com.orlune.app.core.domain.focus.FocusRoutineCodec
import com.orlune.app.data.local.dao.UserPreferenceDao
import com.orlune.app.data.local.entity.UserPreferenceEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Reuses the existing local settings table; export/reset already includes it. */
class FocusRoutineRepository(private val preferences: UserPreferenceDao) {
    private val mutex = Mutex()
    fun observeAll() = preferences.observe(KEY).map { FocusRoutineCodec.decode(it?.value) }

    suspend fun save(routine: FocusRoutine) = mutex.withLock {
        require(FocusRoutineCodec.valid(routine)) { "Use a name up to 40 characters and a duration from 1 to 1440 minutes." }
        val current = observeAll().first()
        val exists = current.any { it.id == routine.id }
        require(exists || current.size < FocusRoutineCodec.MAX_ROUTINES) { "You can save up to 20 routines. Update an existing routine instead." }
        val updated = if (exists) current.map { if (it.id == routine.id) routine else it } else current + routine
        preferences.upsert(UserPreferenceEntity(KEY, FocusRoutineCodec.encode(updated)))
    }

    companion object { const val KEY = "focus_routines_v1" }
}
