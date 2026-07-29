package com.rapihhp.app.data.root

import com.rapihhp.app.core.root.RootAccessResult
import com.rapihhp.app.core.root.RootAvailability
import com.rapihhp.app.core.root.RootCacheTarget
import com.rapihhp.app.core.root.RootCleanupResult
import com.rapihhp.app.core.root.RootGateway
import com.rapihhp.app.core.root.RootPathValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class SuRootGateway : RootGateway {

    private val suPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/sd/xbin/su",
        "/vendor/bin/su",
    )

    override suspend fun checkAvailability(): RootAvailability = withContext(Dispatchers.IO) {
        val suExists = suPaths.any { File(it).exists() }
        if (!suExists) return@withContext RootAvailability.NotGranted

        return@withContext try {
            val result = executeSu("id")
            when {
                result.contains("uid=0") -> RootAvailability.Granted
                else -> RootAvailability.NotGranted
            }
        } catch (_: SecurityException) {
            RootAvailability.Denied
        } catch (_: Exception) {
            RootAvailability.Error
        }
    }

    override suspend fun requestAccess(): RootAccessResult = withContext(Dispatchers.IO) {
        return@withContext try {
            val result = executeSu("id")
            if (result.contains("uid=0")) RootAccessResult.Granted else RootAccessResult.Denied
        } catch (_: SecurityException) {
            RootAccessResult.Denied
        } catch (_: Exception) {
            RootAccessResult.Error
        }
    }

    override suspend fun analyzeCacheTargets(): List<RootCacheTarget> =
        withContext(Dispatchers.IO) {
            val targets = mutableListOf<RootCacheTarget>()

            val searchPaths = listOf(
                "/data/data/*/cache",
                "/data/data/*/code_cache",
            )

            for (pattern in searchPaths) {
                try {
                    val output = executeSu("du -sk $pattern 2>/dev/null || true")
                    for (line in output.lines()) {
                        val parts = line.trim().split('\t', limit = 2)
                        if (parts.size != 2) continue
                        val sizeKb = parts[0].toLongOrNull() ?: continue
                        val path = parts[1].trim()

                        if (sizeKb <= 0) continue
                        if (!RootPathValidator.isValidCachePath(path)) continue

                        val packageName = extractPackageName(path) ?: continue
                        targets.add(
                            RootCacheTarget(
                                packageName = packageName,
                                cachePath = path,
                                sizeBytes = sizeKb * 1024,
                            )
                        )
                    }
                } catch (_: Exception) {
                    // skip inaccessible paths
                }
            }

            targets.sortedByDescending { it.sizeBytes }
        }

    override suspend fun cleanSelectedCaches(
        targets: List<RootCacheTarget>
    ): RootCleanupResult = withContext(Dispatchers.IO) {
        var succeeded = 0
        var failed = 0
        var bytesFreed = 0L

        for (target in targets) {
            if (!RootPathValidator.isValidCachePath(target.cachePath)) {
                failed++
                continue
            }

            try {
                val escapedPath = target.cachePath.replace("'", "")
                executeSu("rm -rf '$escapedPath'/*")
                succeeded++
                bytesFreed += target.sizeBytes
            } catch (_: Exception) {
                failed++
            }
        }

        RootCleanupResult(succeeded = succeeded, failed = failed, bytesFreed = bytesFreed)
    }

    private fun executeSu(command: String): String {
        val process = ProcessBuilder("su", "-c", command)
            .redirectErrorStream(true)
            .start()

        val output = process.inputStream.bufferedReader().readText()
        val exitCode = process.waitFor()

        if (exitCode != 0 && !output.contains("uid=0")) {
            if (output.contains("Permission denied") || output.contains("not allowed")) {
                throw SecurityException("Root access denied")
            }
        }

        return output
    }

    private fun extractPackageName(path: String): String? {
        val dataDataMatch = Regex("^/data/data/([a-zA-Z0-9_.]+)/").find(path)
        if (dataDataMatch != null) return dataDataMatch.groupValues[1]

        val dataUserMatch = Regex("^/data/user/[0-9]+/([a-zA-Z0-9_.]+)/").find(path)
        if (dataUserMatch != null) return dataUserMatch.groupValues[1]

        return null
    }
}
