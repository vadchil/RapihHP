package com.rapihhp.app.feature.settings

import com.rapihhp.app.core.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test
    fun `fromStorageValue returns correct mode`() {
        assertEquals(ThemeMode.System, ThemeMode.fromStorageValue("system"))
        assertEquals(ThemeMode.Light, ThemeMode.fromStorageValue("light"))
        assertEquals(ThemeMode.Dark, ThemeMode.fromStorageValue("dark"))
    }

    @Test
    fun `fromStorageValue defaults to System for unknown`() {
        assertEquals(ThemeMode.System, ThemeMode.fromStorageValue("invalid"))
        assertEquals(ThemeMode.System, ThemeMode.fromStorageValue(null))
        assertEquals(ThemeMode.System, ThemeMode.fromStorageValue(""))
    }

    @Test
    fun `storageValue round-trips`() {
        ThemeMode.entries.forEach { mode ->
            assertEquals(mode, ThemeMode.fromStorageValue(mode.storageValue))
        }
    }

    @Test
    fun `exactly three theme modes exist`() {
        assertEquals(3, ThemeMode.entries.size)
    }
}
