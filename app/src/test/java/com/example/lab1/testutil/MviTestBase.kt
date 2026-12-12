package com.example.lab1.testutil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.domain.guard.SafeGuard
import com.example.lab1.presentation.mvi.MviViewModel
import com.example.lab1.presentation.mvi.UiEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule

/**
 * The common part of the ViewModel tests: Main is replaced by a test dispatcher, the fakes are ready,
 * and everything that runs a timer forever (the guard, the heartbeat of a ViewModel) is stopped at the end
 * of a test, otherwise runTest would wait for it.
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class MviTestBase {

    @get:Rule
    val mainRule = MainDispatcherRule()

    protected val actuator = FakeActuator()
    protected val cloud = FakeCloudControlRepository()
    protected val scenarios = FakeScenarioRepository()
    protected val settings = FakeSettingsRepository()
    protected val clock = FakeClock()

    private val cleanups = mutableListOf<() -> Unit>()

    protected fun createGuard(): SafeGuard {
        val guard = SafeGuard(actuator, cloud, scenarios, settings, clock, TestDispatchers(mainRule.dispatcher))
        cleanups += guard::close
        return guard
    }

    protected fun <T : ViewModel> T.track(): T {
        cleanups += { viewModelScope.cancel() }
        return this
    }

    protected fun vmTest(block: suspend TestScope.() -> Unit) = runTest {
        try {
            block()
        } finally {
            cleanups.forEach { it() }
        }
    }

    /** Collects the one-shot events of a ViewModel into a list. */
    protected fun TestScope.collectEvents(viewModel: MviViewModel<*, *>): List<UiEvent> {
        val events = mutableListOf<UiEvent>()
        backgroundScope.launch { viewModel.events.toList(events) }
        runCurrent()
        return events
    }
}
