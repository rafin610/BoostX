package com.boostx.app.domain.repository

interface UsageAccessChecker {
    fun hasUsageStatsAccess(): Boolean
}
