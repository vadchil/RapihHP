package com.rapihhp.app.core.root

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RootPathValidatorTest {

    @Test
    fun testValidCachePaths() {
        assertTrue(RootPathValidator.isValidCachePath("/data/data/com.example.app/cache"))
        assertTrue(RootPathValidator.isValidCachePath("/data/data/com.example.app/code_cache"))
        assertTrue(RootPathValidator.isValidCachePath("/data/user/0/com.example.app/cache"))
        assertTrue(RootPathValidator.isValidCachePath("/sdcard/Android/data/com.example.app/cache"))
    }

    @Test
    fun testBlockedPaths() {
        assertFalse(RootPathValidator.isValidCachePath("/"))
        assertFalse(RootPathValidator.isValidCachePath("/system"))
        assertFalse(RootPathValidator.isValidCachePath("/system/bin"))
        assertFalse(RootPathValidator.isValidCachePath("/vendor"))
        assertFalse(RootPathValidator.isValidCachePath("/data"))
        assertFalse(RootPathValidator.isValidCachePath("/data/system"))
        assertFalse(RootPathValidator.isValidCachePath("/data/misc"))
        assertFalse(RootPathValidator.isValidCachePath("/data/adb"))
        assertFalse(RootPathValidator.isValidCachePath("/data/keystore"))
        assertFalse(RootPathValidator.isValidCachePath("/data/media"))
    }

    @Test
    fun testPathTraversalRejection() {
        assertFalse(RootPathValidator.isValidCachePath("/data/data/com.example.app/cache/../../system"))
        assertFalse(RootPathValidator.isValidCachePath("../system"))
        assertFalse(RootPathValidator.isValidCachePath("/data/data/../system"))
    }

    @Test
    fun testCommandInjectionRejection() {
        assertFalse(RootPathValidator.isValidCachePath("/data/data/com.example.app/cache; rm -rf /"))
        assertFalse(RootPathValidator.isValidCachePath("/data/data/com.example.app/cache' && id"))
    }

    @Test
    fun testNonCacheAppFoldersRejected() {
        assertFalse(RootPathValidator.isValidCachePath("/data/data/com.example.app/databases"))
        assertFalse(RootPathValidator.isValidCachePath("/data/data/com.example.app/shared_prefs"))
        assertFalse(RootPathValidator.isValidCachePath("/data/data/com.example.app/files"))
    }

    @Test
    fun testBlankAndEmptyPaths() {
        assertFalse(RootPathValidator.isValidCachePath(""))
        assertFalse(RootPathValidator.isValidCachePath("   "))
    }
}
