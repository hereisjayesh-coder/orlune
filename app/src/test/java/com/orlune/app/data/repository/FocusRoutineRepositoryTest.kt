package com.orlune.app.data.repository

import com.orlune.app.core.domain.focus.FocusRoutine
import com.orlune.app.data.local.dao.UserPreferenceDao
import com.orlune.app.data.local.entity.UserPreferenceEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class FocusRoutineRepositoryTest {
    private class Preferences : UserPreferenceDao {
        val values = MutableStateFlow<Map<String, UserPreferenceEntity>>(emptyMap())
        override suspend fun upsert(preference: UserPreferenceEntity) { values.value = values.value + (preference.key to preference) }
        override suspend fun delete(preference: UserPreferenceEntity) { values.value = values.value - preference.key }
        override fun observe(key: String) = values.map { it[key] }
    }
    private fun routine(id: String = "a") = FocusRoutine(id, "SQL Study", 25, listOf("example.video"))

    @Test fun savedRoutineSurvivesNewRepositoryInstance() = runTest {
        val dao = Preferences()
        FocusRoutineRepository(dao).save(routine())
        assertEquals(listOf(routine()), FocusRoutineRepository(dao).observeAll().first())
    }

    @Test fun updateKeepsOtherRoutinesAndOtherPreferences() = runTest {
        val dao = Preferences()
        dao.upsert(UserPreferenceEntity("usage_watermark", "123"))
        val repo = FocusRoutineRepository(dao)
        repo.save(routine())
        repo.save(routine("b"))
        repo.save(routine().copy(name = "SQL practice", minutes = 50))
        val saved = repo.observeAll().first()
        assertEquals(2, saved.size)
        assertEquals("SQL practice", saved.first().name)
        assertEquals(50, saved.first().minutes)
        assertEquals("123", dao.observe("usage_watermark").first()?.value)
    }

    @Test fun invalidRoutineDoesNotChangeSavedState() = runTest {
        val repo = FocusRoutineRepository(Preferences())
        repo.save(routine())
        try { repo.save(routine().copy(minutes = 0)); fail("Expected validation") }
        catch (_: IllegalArgumentException) { }
        assertEquals(listOf(routine()), repo.observeAll().first())
    }

    @Test fun resetClearsRoutinesWithTheExistingPreferencesTable() = runTest {
        val dao = Preferences()
        val repo = FocusRoutineRepository(dao)
        repo.save(routine())
        dao.values.value = emptyMap()
        assertTrue(repo.observeAll().first().isEmpty())
    }

    @Test fun fullCollectionAllowsUpdateButRejectsNewRoutine() = runTest {
        val repo = FocusRoutineRepository(Preferences())
        repeat(20) { repo.save(routine(it.toString())) }
        repo.save(routine("0").copy(minutes = 50))
        try { repo.save(routine("extra")); fail("Expected capacity limit") }
        catch (_: IllegalArgumentException) { }
        assertEquals(20, repo.observeAll().first().size)
        assertEquals(50, repo.observeAll().first().first().minutes)
    }
}
