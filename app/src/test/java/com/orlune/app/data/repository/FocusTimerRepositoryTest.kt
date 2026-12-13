package com.orlune.app.data.repository

import com.orlune.app.data.local.dao.UserPreferenceDao
import com.orlune.app.data.local.entity.UserPreferenceEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class FocusTimerRepositoryTest {
    private class Preferences : UserPreferenceDao {
        val values = MutableStateFlow<Map<String, UserPreferenceEntity>>(emptyMap())
        override fun observe(key: String) = values.map { it[key] }
        override suspend fun upsert(preference: UserPreferenceEntity) { values.value = values.value + (preference.key to preference) }
        override suspend fun delete(preference: UserPreferenceEntity) { values.value = values.value - preference.key }
    }
    @Test fun restartRestoresTimerWithoutServices() = runTest {
        val dao = Preferences(); FocusTimerRepository(dao).start(25, 1000)
        assertEquals(1500L, FocusTimerRepository(dao).observe().first()!!.remainingSeconds(1000))
    }
    @Test fun cancellationClearsOnlyTimer() = runTest {
        val dao = Preferences(); dao.upsert(UserPreferenceEntity("other", "keep"))
        val repo = FocusTimerRepository(dao); repo.start(1, 0); repo.clear()
        assertNull(repo.observe().first()); assertEquals("keep", dao.observe("other").first()!!.value)
    }
    @Test fun cannotSilentlyReplaceExistingTimer() = runTest {
        val repo = FocusTimerRepository(Preferences()); repo.start(1, 0)
        try { repo.start(25, 1); fail("Should not replace") } catch (_: IllegalArgumentException) { }
        assertEquals(60000L, repo.observe().first()!!.endsAt)
    }
    @Test fun invalidStartDoesNotWrite() = runTest {
        val repo = FocusTimerRepository(Preferences())
        try { repo.start(0, 0); fail("Should reject") } catch (_: IllegalArgumentException) { }
        assertNull(repo.observe().first())
    }
}
