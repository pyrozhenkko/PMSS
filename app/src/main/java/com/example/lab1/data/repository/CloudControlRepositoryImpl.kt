package com.example.lab1.data.repository

import com.example.lab1.data.remote.firebase.FirebaseControlSource
import com.example.lab1.domain.model.ControlCommand
import com.example.lab1.domain.model.DeviceStatus
import com.example.lab1.domain.repository.CloudControlRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudControlRepositoryImpl @Inject constructor(
    private val firebase: FirebaseControlSource
) : CloudControlRepository {

    override val isAvailable: Boolean get() = firebase.isAvailable

    override fun commands(): Flow<ControlCommand> = firebase.observe()

    override fun logEvent(type: String, lux: Float, source: String) = firebase.logEvent(type, lux, source)

    override fun reportStatus(status: DeviceStatus) = firebase.reportStatus(status)

    override fun setArmed(armed: Boolean) = firebase.setArmed(armed)
}
