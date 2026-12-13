package com.orlune.app.data.repository

import com.orlune.app.core.domain.focus.FocusTimer
import com.orlune.app.data.local.dao.UserPreferenceDao
import com.orlune.app.data.local.entity.UserPreferenceEntity
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FocusTimerRepository(private val preferences: UserPreferenceDao) {
    private val mutex = Mutex()
    fun observe() = preferences.observe(KEY).map { FocusTimer.decode(it?.value) }
    suspend fun start(minutes: Int, now: Long = System.currentTimeMillis()) = mutex.withLock {
        require(observe().first() == null) { "Clear the existing timer before starting another." }
        preferences.upsert(UserPreferenceEntity(KEY, FocusTimer.start(minutes, now).encode()))
    }
    suspend fun clear() = mutex.withLock { preferences.upsert(UserPreferenceEntity(KEY, "")) }
    companion object { const val KEY = "focus_timer_v1" }
}
