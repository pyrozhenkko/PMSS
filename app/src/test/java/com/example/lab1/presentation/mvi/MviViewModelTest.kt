package com.example.lab1.presentation.mvi

import com.example.lab1.domain.error.DomainException
import com.example.lab1.testutil.MviTestBase
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MviViewModelTest : MviTestBase() {

    private data class State(val value: Int = 0)

    private class TestViewModel : MviViewModel<State, Int>(State()) {
        override fun onAction(action: Int) = setState { copy(value = action) }
        fun message(text: String) = showMessage(UiText.Plain(text))
        fun fail(error: Throwable) = reportError(error, "test failure")
        fun failInsideCoroutine(error: Exception) = launchSafely { throw error }
    }

    @Test
    fun action_changesTheState() = vmTest {
        val viewModel = TestViewModel().track()
        viewModel.onAction(5)
        assertEquals(5, viewModel.state.value.value)
    }

    @Test
    fun message_isDeliveredOnce() = vmTest {
        val viewModel = TestViewModel().track()
        viewModel.message("hello")
        val events = collectEvents(viewModel)
        assertEquals(listOf<UiEvent>(UiEvent.Message(UiText.Plain("hello"))), events)
    }

    @Test
    fun technicalError_showsOnlyTheGenericText() = vmTest {
        val viewModel = TestViewModel().track()
        viewModel.fail(IOException("java.io.IOException: secret stack trace"))
        val event = collectEvents(viewModel).single() as UiEvent.Error
        assertEquals(UiText.Res(com.example.lab1.R.string.error_generic), event.text)
    }

    @Test
    fun businessError_isShownAsItIs() = vmTest {
        val viewModel = TestViewModel().track()
        viewModel.fail(DomainException("No Internet"))
        assertEquals(UiText.Plain("No Internet"), (collectEvents(viewModel).single() as UiEvent.Error).text)
    }

    @Test
    fun exceptionInsideLaunchSafely_doesNotCrashAndBecomesAnError() = vmTest {
        val viewModel = TestViewModel().track()
        viewModel.failInsideCoroutine(IllegalStateException("bug"))
        runCurrent()
        assertTrue(collectEvents(viewModel).single() is UiEvent.Error)
    }

    @Test
    fun uiText_plainReturnsItsValue() {
        assertEquals("abc", UiText.Plain("abc").value)
        assertEquals(listOf<Any>(1, "x"), UiText.of(7, 1, "x").let { (it as UiText.Res).args })
    }
}
