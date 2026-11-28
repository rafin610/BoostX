package com.boostx.app.data.source

import android.content.Context
import com.boostx.app.domain.repository.UsageAccessChecker
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidUsageAccessChecker @Inject constructor(
    @ApplicationContext private val context: Context,
) : UsageAccessChecker {
    override fun hasUsageStatsAccess(): Boolean = PermissionUtils.hasUsageStatsAccess(context)
}
