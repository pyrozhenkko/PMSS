package com.example.lab1.domain.usecase

import com.example.lab1.domain.config.ScenarioConfig
import com.example.lab1.domain.error.DomainException
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.domain.usecase.scenario.AddScenarioRuleUseCase
import com.example.lab1.testutil.FakeScenarioRepository
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AddScenarioRuleUseCaseTest {

    private val repository = FakeScenarioRepository()
    private val add = AddScenarioRuleUseCase(repository)

    private fun rule(threshold: Float = 10f, condition: ScenarioCondition = ScenarioCondition.LUX_ABOVE) =
        ScenarioRule(condition = condition, threshold = threshold, action = ScenarioAction.VIBRATION)

    @Test
    fun newRule_isAddedWithItsId() = runTest {
        val result = add(rule())
        assertTrue(result is AddScenarioRuleUseCase.Result.Added)
        assertEquals(1L, (result as AddScenarioRuleUseCase.Result.Added).rule.id)
        assertEquals(1, repository.count())
    }

    @Test
    fun sameRule_isReportedAsDuplicate() = runTest {
        add(rule())
        assertTrue(add(rule()) is AddScenarioRuleUseCase.Result.Duplicate)
        assertEquals(1, repository.count())
    }

    @Test
    fun fullList_isReportedAsLimitReached() = runTest {
        repeat(ScenarioConfig.MAX_RULES) { add(rule(threshold = 1f + it)) }
        assertTrue(add(rule(threshold = 500f)) is AddScenarioRuleUseCase.Result.LimitReached)
        assertEquals(ScenarioConfig.MAX_RULES, repository.count())
    }

    @Test
    fun thresholdOutsideTheRange_isRefused() {
        listOf(Float.NaN, Float.POSITIVE_INFINITY, -1f, 0f, 0.05f, 1000.5f, 1e9f).forEach { threshold ->
            assertThrows(DomainException::class.java) { runBlocking { add(rule(threshold)) } }
        }
        assertEquals(0, runBlocking { repository.count() })
    }

    @Test
    fun aiRule_ignoresTheThreshold() = runTest {
        val result = add(rule(threshold = Float.NaN, condition = ScenarioCondition.AI_CLASS))
        assertTrue(result is AddScenarioRuleUseCase.Result.Added)
    }
}
