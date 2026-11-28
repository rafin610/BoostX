package com.boostx.app.data.source

import com.boostx.app.domain.model.MemorySnapshot

interface MemoryDataSource {
    fun readFastSnapshot(): MemorySnapshot
    suspend fun readDetailedSnapshot(): MemorySnapshot
    suspend fun readOwnFootprintMb(): Long?
}
