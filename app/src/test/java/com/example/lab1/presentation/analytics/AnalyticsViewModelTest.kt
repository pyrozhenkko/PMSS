package com.example.lab1.presentation.analytics

import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.domain.usecase.sensor.ObserveAnalyticsUseCase
import com.example.lab1.testutil.FakeSensorRepository
import com.example.lab1.testutil.MviTestBase
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Test

class AnalyticsViewModelTest : MviTestBase() {

    @Test
    fun stateFollowsTheDatabaseAndTheThreshold() = vmTest {
        val repository = FakeSensorRepository()
        settings.save(GuardSettings(openThreshold = 80f, closeThreshold = 40f))
        val viewModel = AnalyticsViewModel(ObserveAnalyticsUseCase(repository, settings)).track()
        runCurrent()
        assertEquals(0, viewModel.state.value.totalRecords)
        assertEquals(80f, viewModel.state.value.openThreshold, 0f)

        val record = SensorRecord(1, 1000L, 33f, actionTriggered = true, state = SafeState.OPEN)
        repository.chart.value = listOf(record)
        repository.alarms.value = listOf(record)
        repository.count.value = 9
        runCurrent()

        assertEquals(listOf(record), viewModel.state.value.chartRecords)
        assertEquals(listOf(record), viewModel.state.value.alarmRecords)
        assertEquals(9, viewModel.state.value.totalRecords)
    }
}
