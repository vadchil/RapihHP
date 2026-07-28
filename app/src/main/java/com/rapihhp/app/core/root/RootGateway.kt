package com.rapihhp.app.core.root

data class RootCacheTarget(
    val packageName: String,
    val cachePath: String,
    val sizeBytes: Long
)

enum class RootAvailability {
    Unsupported,
    NotGranted,
    Granted,
    Denied,
    Error
}

enum class RootAccessResult {
    Granted,
    Denied,
    Error
}

data class RootCleanupResult(
    val succeeded: Int,
    val failed: Int,
    val bytesFreed: Long
)

interface RootGateway {
    suspend fun checkAvailability(): RootAvailability
    suspend fun requestAccess(): RootAccessResult
    suspend fun analyzeCacheTargets(): List<RootCacheTarget>
    suspend fun cleanSelectedCaches(targets: List<RootCacheTarget>): RootCleanupResult
}
