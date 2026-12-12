package com.example.lab1.presentation.scenarios

import com.example.lab1.domain.config.ScenarioConfig
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.domain.usecase.scenario.AddScenarioRuleUseCase
import com.example.lab1.presentation.mvi.UiEvent
import com.example.lab1.presentation.mvi.UiText
import com.example.lab1.testutil.FakeBleConnector
import com.example.lab1.testutil.MviTestBase
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScenariosViewModelTest : MviTestBase() {

    private val ble = FakeBleConnector()

    private fun createViewModel(): ScenariosViewModel =
        ScenariosViewModel(scenarios, AddScenarioRuleUseCase(scenarios), createGuard(), ble).track()

    private fun List<UiEvent>.texts() = map { ((it as UiEvent.Message).text as UiText.Plain).value }

    @Test
    fun addRule_withTheDefaultDraft_savesItAndTellsTheUser() = vmTest {
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.onAction(ScenariosAction.AddRule)
        runCurrent()
        assertEquals(1, viewModel.state.value.rules.size)
        assertTrue(events.texts().single().startsWith("Rule added"))
    }

    @Test
    fun sameRuleTwice_isReportedAsExisting() = vmTest {
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.onAction(ScenariosAction.AddRule)
        viewModel.onAction(ScenariosAction.AddRule)
        runCurrent()
        assertEquals(1, viewModel.state.value.rules.size)
        assertTrue(events.texts().last().startsWith("This rule already exists"))
    }

    @Test
    fun invalidThreshold_neverReachesTheRepository() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(ScenariosAction.SetThreshold("99999"))
        assertFalse(viewModel.state.value.draft.isValid)
        viewModel.onAction(ScenariosAction.AddRule)
        runCurrent()
        assertTrue(viewModel.state.value.rules.isEmpty())
    }

    @Test
    fun thresholdText_isFiltered() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(ScenariosAction.SetThreshold("1e5-,5"))
        assertEquals("15.5", viewModel.state.value.draft.thresholdText)
    }

    @Test
    fun draftChanges_areKept() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(ScenariosAction.SetCondition(ScenarioCondition.AI_CLASS))
        viewModel.onAction(ScenariosAction.SetAiClass(AccessClass.OPENED))
        viewModel.onAction(ScenariosAction.SetAction(ScenarioAction.BLE_ALARM))
        val draft = viewModel.state.value.draft
        assertEquals(ScenarioCondition.AI_CLASS, draft.condition)
        assertEquals(AccessClass.OPENED, draft.aiClass)
        assertEquals(ScenarioAction.BLE_ALARM, draft.action)
    }

    @Test
    fun ruleLimit_isReported() = vmTest {
        repeat(ScenarioConfig.MAX_RULES) {
            scenarios.add(ScenarioRule(condition = ScenarioCondition.LUX_ABOVE, threshold = 1f + it, action = ScenarioAction.VIBRATION))
        }
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.onAction(ScenariosAction.AddRule)
        runCurrent()
        assertTrue(events.texts().single().startsWith("At most"))
    }

    @Test
    fun enableAndDelete_changeTheList() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(ScenariosAction.AddRule)
        runCurrent()
        val id = viewModel.state.value.rules.single().id
        viewModel.onAction(ScenariosAction.SetEnabled(id, false))
        runCurrent()
        assertFalse(viewModel.state.value.rules.single().enabled)
        viewModel.onAction(ScenariosAction.DeleteRule(id))
        runCurrent()
        assertTrue(viewModel.state.value.rules.isEmpty())
    }

    @Test
    fun hubConnection_isShown() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        assertFalse(viewModel.state.value.hubConnected)
        ble.connection.value = ConnectionState.Connected
        runCurrent()
        assertTrue(viewModel.state.value.hubConnected)
    }
}
