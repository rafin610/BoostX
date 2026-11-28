package com.boostx.app.service

import com.boostx.app.domain.model.ActiveSessionState
import com.boostx.app.domain.model.BatterySnapshot
import com.boostx.app.domain.model.LiveNetworkStats
import com.boostx.app.domain.model.MemorySnapshot
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SessionLiveTelemetry(
    val memory: MemorySnapshot = MemorySnapshot.Empty,
    val battery: BatterySnapshot = BatterySnapshot.Empty,
    val network: LiveNetworkStats = LiveNetworkStats.Empty,
)

@Singleton
class ActiveSessionHolder @Inject constructor() {
    private val _sessionState = MutableStateFlow(ActiveSessionState())
    val sessionState: StateFlow<ActiveSessionState> = _sessionState.asStateFlow()

    private val _liveTelemetry = MutableStateFlow(SessionLiveTelemetry())
    val liveTelemetry: StateFlow<SessionLiveTelemetry> = _liveTelemetry.asStateFlow()

    fun updateSession(transform: (ActiveSessionState) -> ActiveSessionState) {
        _sessionState.update(transform)
    }

    fun setSession(state: ActiveSessionState) {
        _sessionState.value = state
    }

    fun updateTelemetry(transform: (SessionLiveTelemetry) -> SessionLiveTelemetry) {
        _liveTelemetry.update(transform)
    }

    fun reset() {
        _sessionState.value = ActiveSessionState()
        _liveTelemetry.value = SessionLiveTelemetry()
    }
}
