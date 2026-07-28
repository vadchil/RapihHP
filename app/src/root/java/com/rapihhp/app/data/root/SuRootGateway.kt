package com.rapihhp.app.data.root

import com.rapihhp.app.core.root.RootAccessResult
import com.rapihhp.app.core.root.RootAvailability
import com.rapihhp.app.core.root.RootCacheTarget
import com.rapihhp.app.core.root.RootCleanupResult
import com.rapihhp.app.core.root.RootGateway

class SuRootGateway : RootGateway {
    override suspend fun checkAvailability(): RootAvailability = RootAvailability.NotGranted
    override suspend fun requestAccess(): RootAccessResult = RootAccessResult.Denied
    override suspend fun analyzeCacheTargets(): List<RootCacheTarget> = emptyList()
    override suspend fun cleanSelectedCaches(targets: List<RootCacheTarget>): RootCleanupResult =
        RootCleanupResult(succeeded = 0, failed = 0, bytesFreed = 0)
}
