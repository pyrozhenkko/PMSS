package com.example.lab1.testutil

import com.example.lab1.data.remote.api.CloudApi
import com.example.lab1.data.remote.dto.PushResponseDto
import com.example.lab1.data.remote.dto.SensorDataDto
import kotlinx.coroutines.awaitCancellation

class FakeCloudApi : CloudApi {
    val posted = mutableListOf<SensorDataDto>()
    val latest = mutableListOf<SensorDataDto>()
    var failWith: Throwable? = null
    var hang = false

    override suspend fun postReading(deviceId: String, data: SensorDataDto, namespace: String?): PushResponseDto {
        if (hang) awaitCancellation()
        failWith?.let { throw it }
        posted += data
        return PushResponseDto("-push${posted.size}")
    }

    override suspend fun putLatest(deviceId: String, data: SensorDataDto, namespace: String?): SensorDataDto {
        failWith?.let { throw it }
        latest += data
        return data
    }
}
