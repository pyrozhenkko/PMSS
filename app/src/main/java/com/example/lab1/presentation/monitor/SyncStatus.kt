package com.example.lab1.presentation.monitor

import com.example.lab1.presentation.mvi.UiText

/** Cloud synchronization state for the on-screen indicator. */
sealed interface SyncStatus {
    data object Idle : SyncStatus
    data object Syncing : SyncStatus
    data class Synced(val at: Long) : SyncStatus
    data class Pending(val count: Int) : SyncStatus

    /** [reason] is already safe to show: technical failures arrive as "Something went wrong". */
    data class Error(val reason: UiText, val queued: Int) : SyncStatus
}
