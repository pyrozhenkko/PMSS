package com.example.lab1.data.repository

import com.example.lab1.data.local.db.entity.ScenarioRuleEntity
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.testutil.FakeScenarioRuleDao
import com.example.lab1.testutil.TestDispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScenarioRepositoryImplTest {

    private val dao = FakeScenarioRuleDao()

    private fun kotlinx.coroutines.test.TestScope.repository() =
        ScenarioRepositoryImpl(dao, TestDispatchers(StandardTestDispatcher(testScheduler)))

    private val rule = ScenarioRule(condition = ScenarioCondition.LUX_ABOVE, threshold = 10f, action = ScenarioAction.VIBRATION)

    @Test
    fun add_storesTheRuleAndReturnsItsId() = runTest {
        val repository = repository()
        val id = repository.add(rule)
        assertNotNull(id)
        assertEquals(1, repository.count())
        assertEquals(id, repository.rules.first().single().id)
    }

    @Test
    fun add_sameRuleTwice_isIgnored() = runTest {
        val repository = repository()
        repository.add(rule)
        assertNull(repository.add(rule.copy(enabled = false)))
        assertEquals(1, repository.count())
    }

    @Test
    fun setEnabled_andDelete() = runTest {
        val repository = repository()
        val id = repository.add(rule)!!
        repository.setEnabled(id, false)
        assertEquals(false, repository.rules.first().single().enabled)
        repository.delete(id)
        assertTrue(repository.rules.first().isEmpty())
    }

    @Test
    fun rowWithAnUnknownCondition_isNotShownAndDoesNotBreakAdding() = runTest {
        dao.insert(ScenarioRuleEntity(0, "FROM_THE_FUTURE", 1f, "TAMPERING", "VIBRATION", true))
        val repository = repository()
        assertTrue(repository.rules.first().isEmpty())
        assertNotNull(repository.add(rule))
    }
}
