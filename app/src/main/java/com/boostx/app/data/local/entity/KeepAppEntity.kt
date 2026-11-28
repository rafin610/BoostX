package com.boostx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.boostx.app.domain.model.KeepApp

@Entity(tableName = "keep_apps")
data class KeepAppEntity(
    @PrimaryKey
    val packageName: String,
) {
    fun toDomain(): KeepApp = KeepApp(packageName = packageName)

    companion object {
        fun fromDomain(app: KeepApp): KeepAppEntity = KeepAppEntity(packageName = app.packageName)
    }
}
