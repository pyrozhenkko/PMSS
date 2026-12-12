package com.example.lab1.presentation.scenarios

import com.example.lab1.domain.config.ScenarioConfig
import com.example.lab1.domain.guard.SafeGuard
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.domain.repository.BleConnector
import com.example.lab1.domain.repository.ScenarioRepository
import com.example.lab1.domain.usecase.scenario.AddScenarioRuleUseCase
import com.example.lab1.domain.validation.InputResult
import com.example.lab1.domain.validation.NumberInput
import com.example.lab1.presentation.mvi.MviViewModel
import com.example.lab1.presentation.mvi.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import javax.inject.Inject

/**
 * The "Scenarios" screen - the user composes "IF ... THEN ..." rules.
 * The ViewModel only edits the data in the repository; SafeGuard receives the same Flow and executes it.
 */
@HiltViewModel
class ScenariosViewModel @Inject constructor(
    private val repository: ScenarioRepository,
    private val addScenarioRule: AddScenarioRuleUseCase,
    guard: SafeGuard,
    bleConnector: BleConnector
) : MviViewModel<ScenariosState, ScenariosAction>(ScenariosState()) {

    init {
        launchSafely {
            repository.rules
                .catch { reportError(it, "Rules stream failed") }
                .collect { rules -> setState { copy(rules = rules) } }
        }
        // Which rules are firing now - the screen highlights them
        launchSafely {
            guard.state.collect { guardState ->
                setState { copy(activeRuleIds = guardState.activeScenarios.map(ScenarioRule::id).toSet()) }
            }
        }
        // Without a connected hub a BLE_ALARM rule fires, but its command goes nowhere - the card says so
        launchSafely {
            bleConnector.state.collect { connection -> setState { copy(hubConnected = connection.isLinked) } }
        }
    }

    override fun onAction(action: ScenariosAction) {
        when (action) {
            is ScenariosAction.SetCondition -> updateDraft { copy(condition = action.condition) }
            // The text is filtered here as well as in the field: the State never holds anything but a number
            is ScenariosAction.SetThreshold -> updateDraft { copy(thresholdText = NumberInput.filterDecimal(action.text)) }
            is ScenariosAction.SetAiClass -> updateDraft { copy(aiClass = action.aiClass) }
            is ScenariosAction.SetAction -> updateDraft { copy(action = action.action) }
            ScenariosAction.AddRule -> addRule()
            is ScenariosAction.SetEnabled -> launchSafely { repository.setEnabled(action.id, action.enabled) }
            is ScenariosAction.DeleteRule -> launchSafely { repository.delete(action.id) }
        }
    }

    private fun updateDraft(change: ScenarioDraft.() -> ScenarioDraft) = setState { copy(draft = draft.change()) }

    private fun addRule() {
        val draft = currentState.draft
        if (!draft.isValid) return
        val threshold = (draft.threshold as? InputResult.Valid)?.value ?: ScenarioConfig.THRESHOLD_MIN_LUX
        val rule = ScenarioRule(
            condition = draft.condition,
            threshold = threshold,
            aiClass = draft.aiClass,
            action = draft.action
        )
        launchSafely {
            // The repository refuses the same rule, even after two quick taps
            val text = when (addScenarioRule(rule)) {
                is AddScenarioRuleUseCase.Result.Added -> "Rule added: ${rule.describe()}"
                is AddScenarioRuleUseCase.Result.Duplicate -> "This rule already exists: ${rule.describe()}"
                AddScenarioRuleUseCase.Result.LimitReached ->
                    "At most ${ScenarioConfig.MAX_RULES} rules: delete one before adding another"
            }
            showMessage(UiText.Plain(text))
        }
    }
}
