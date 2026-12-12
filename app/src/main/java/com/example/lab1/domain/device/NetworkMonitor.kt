package com.example.lab1.domain.device

import kotlinx.coroutines.flow.StateFlow

/** Internet availability, updated by events. */
interface NetworkMonitor {
    val isOnline: StateFlow<Boolean>
}
