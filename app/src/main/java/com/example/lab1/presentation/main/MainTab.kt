package com.example.lab1.presentation.main

import androidx.annotation.StringRes
import com.example.lab1.R

/** The tabs of the main screen, in the order they are shown. */
enum class MainTab(@StringRes val titleRes: Int) {
    DASHBOARD(R.string.tab_dashboard),
    BLE(R.string.tab_ble),
    CONTROL(R.string.tab_control),
    ANALYTICS(R.string.tab_analytics),
    SCENARIOS(R.string.tab_scenarios),
    SETTINGS(R.string.tab_settings)
}
