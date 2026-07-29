package com.rapihhp.app.domain.repository

import com.rapihhp.app.core.model.AppUsageInfo

interface AppUsageRepository {
    fun hasUsageAccess(): Boolean
    suspend fun getAppsWithUsage(): List<AppUsageInfo>
}
