package com.example.lab1.domain.usecase.scenario

import com.example.lab1.domain.config.ScenarioConfig
import com.example.lab1.domain.error.DomainException
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.domain.repository.ScenarioRepository
import javax.inject.Inject

/** Adds a user rule after checking it; a duplicate or a full list is a normal outcome, not an error. */
class AddScenarioRuleUseCase @Inject constructor(private val repository: ScenarioRepository) {

    sealed interface Result {
        data class Added(val rule: ScenarioRule) : Result
        data class Duplicate(val rule: ScenarioRule) : Result
        data object LimitReached : Result
    }

    suspend operator fun invoke(rule: ScenarioRule): Result {
        val usesThreshold = rule.condition != ScenarioCondition.AI_CLASS
        if (usesThreshold && !(rule.threshold in ScenarioConfig.THRESHOLD_MIN_LUX..ScenarioConfig.THRESHOLD_MAX_LUX)) {
            // also false for NaN: a comparison with NaN is never true
            throw DomainException("The threshold must be between ${ScenarioConfig.THRESHOLD_MIN_LUX} and ${ScenarioConfig.THRESHOLD_MAX_LUX.toInt()} lux")
        }
        if (repository.count() >= ScenarioConfig.MAX_RULES) return Result.LimitReached
        val id = repository.add(rule) ?: return Result.Duplicate(rule)
        return Result.Added(rule.copy(id = id))
    }
}
