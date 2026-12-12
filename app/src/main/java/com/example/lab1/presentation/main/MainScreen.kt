package com.example.lab1.presentation.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.lab1.presentation.analytics.AnalyticsRoute
import com.example.lab1.presentation.analytics.AnalyticsViewModel
import com.example.lab1.presentation.ble.BleRoute
import com.example.lab1.presentation.ble.BleViewModel
import com.example.lab1.presentation.common.CollectUiEvents
import com.example.lab1.presentation.common.SafeBoxSnackbarHost
import com.example.lab1.presentation.control.ControlRoute
import com.example.lab1.presentation.control.ControlViewModel
import com.example.lab1.presentation.monitor.MonitorAction
import com.example.lab1.presentation.monitor.MonitorRoute
import com.example.lab1.presentation.monitor.MonitorViewModel
import com.example.lab1.presentation.scenarios.ScenariosRoute
import com.example.lab1.presentation.scenarios.ScenariosViewModel
import com.example.lab1.presentation.settings.SettingsRoute
import com.example.lab1.presentation.settings.SettingsViewModel

/**
 * The root of the UI: switches between the screens; every screen takes its State from its own ViewModel.
 * The ViewModels belong to the Activity, so they survive both a rotation and a tab switch.
 * The pop-up messages of all of them are collected here, so a message is never lost on a hidden tab.
 */
@Composable
fun MainScreen() {
    val monitorVm: MonitorViewModel = hiltViewModel()
    val bleVm: BleViewModel = hiltViewModel()
    val controlVm: ControlViewModel = hiltViewModel()
    val analyticsVm: AnalyticsViewModel = hiltViewModel()
    val scenariosVm: ScenariosViewModel = hiltViewModel()
    val settingsVm: SettingsViewModel = hiltViewModel()

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.DASHBOARD) }
    val snackbarHostState = remember { SnackbarHostState() }

    // The screen is visible -> listen to the sensor; hidden -> unregister, save the battery
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { monitorVm.onAction(MonitorAction.Start) }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { monitorVm.onAction(MonitorAction.Stop) }

    CollectUiEvents(monitorVm.events, snackbarHostState)
    CollectUiEvents(bleVm.events, snackbarHostState)
    CollectUiEvents(controlVm.events, snackbarHostState)
    CollectUiEvents(analyticsVm.events, snackbarHostState)
    CollectUiEvents(scenariosVm.events, snackbarHostState)
    CollectUiEvents(settingsVm.events, snackbarHostState)

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SafeBoxSnackbarHost(snackbarHostState) },
            topBar = { MainTopBar(selectedTab = selectedTab, onTabSelected = { selectedTab = it }) }
        ) { innerPadding ->
            val contentModifier = Modifier.padding(innerPadding)
            when (selectedTab) {
                MainTab.DASHBOARD -> MonitorRoute(monitorVm, contentModifier)
                MainTab.BLE -> BleRoute(bleVm, contentModifier)
                MainTab.CONTROL -> ControlRoute(controlVm, contentModifier)
                MainTab.ANALYTICS -> AnalyticsRoute(analyticsVm, contentModifier)
                MainTab.SCENARIOS -> ScenariosRoute(scenariosVm, contentModifier)
                MainTab.SETTINGS -> SettingsRoute(settingsVm, contentModifier)
            }
        }
    }
}
