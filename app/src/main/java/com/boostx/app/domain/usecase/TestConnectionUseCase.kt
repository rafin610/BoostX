package com.boostx.app.domain.usecase

import com.boostx.app.domain.model.ConnectionTestResult
import com.boostx.app.domain.repository.DeviceTelemetryRepository
import javax.inject.Inject

class TestConnectionUseCase @Inject constructor(
    private val telemetryRepository: DeviceTelemetryRepository,
) {
    suspend operator fun invoke(host: String, samples: Int = 5): ConnectionTestResult =
        telemetryRepository.runConnectionTest(host = host, samples = samples)
}
