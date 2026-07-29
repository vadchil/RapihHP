package com.rapihhp.app.core.root

import java.io.File

object RootPathValidator {

    private val BLOCKLIST_EXACT = setOf(
        "/",
        "/system",
        "/vendor",
        "/product",
        "/boot",
        "/recovery",
        "/efs",
        "/persist",
        "/metadata",
        "/data",
        "/data/system",
        "/data/misc",
        "/data/adb",
        "/data/property",
        "/data/keystore",
        "/data/user_de",
        "/data/media",
        "/sdcard",
        "/storage",
    )

    private val BLOCKLIST_PREFIXES = listOf(
        "/system/",
        "/vendor/",
        "/product/",
        "/boot/",
        "/recovery/",
        "/efs/",
        "/persist/",
        "/metadata/",
        "/data/system/",
        "/data/misc/",
        "/data/adb/",
        "/data/property/",
        "/data/keystore/",
        "/data/user_de/",
        "/data/media/",
    )

    private val ALLOWLIST_PATTERNS = listOf(
        Regex("^/data/data/[a-zA-Z0-9_.]+(/cache|/code_cache)$"),
        Regex("^/data/user/[0-9]+/[a-zA-Z0-9_.]+(/cache|/code_cache)$"),
        Regex("^/sdcard/Android/data/[a-zA-Z0-9_.]+(/cache|/code_cache)$"),
        Regex("^/storage/emulated/[0-9]+/Android/data/[a-zA-Z0-9_.]+(/cache|/code_cache)$"),
    )

    fun isValidCachePath(rawPath: String): Boolean {
        if (rawPath.isBlank()) return false
        if (rawPath.contains("..")) return false
        if (rawPath.contains("'") || rawPath.contains("\"") || rawPath.contains(";")) return false

        val normalizedInput = rawPath.replace('\\', '/').trim()
        if (normalizedInput.contains("..")) return false

        // Normalize unix path
        val normalized = if (normalizedInput.contains(":") && File.separatorChar == '\\') {
            // Strips Windows drive letter prefix during JVM test execution on Windows host
            normalizedInput.substringAfter(":")
        } else {
            normalizedInput
        }

        if (BLOCKLIST_EXACT.contains(normalized)) return false

        for (prefix in BLOCKLIST_PREFIXES) {
            if (normalized.startsWith(prefix)) return false
        }

        return ALLOWLIST_PATTERNS.any { pattern -> pattern.matches(normalized) }
    }
}
