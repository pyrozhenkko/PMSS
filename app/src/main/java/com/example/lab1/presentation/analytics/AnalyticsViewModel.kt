package com.example.lab1.presentation.analytics

import com.example.lab1.domain.usecase.sensor.ObserveAnalyticsUseCase
import com.example.lab1.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import javax.inject.Inject

/** The "Analytics" screen: the Room data (Flow) becomes the screen State. There are no user actions. */
@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    observeAnalytics: ObserveAnalyticsUseCase
) : MviViewModel<AnalyticsState, Nothing>(AnalyticsState()) {

    init {
        // Room emits a new list after every INSERT, so the chart updates live
        launchSafely {
            observeAnalytics()
                .catch { reportError(it, "Analytics stream failed") }
                .collect { data ->
                    setState {
                        AnalyticsState(data.chartRecords, data.alarmRecords, data.totalRecords, data.openThreshold)
                    }
                }
        }
    }
}
