package com.rapihhp.app.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopLevelDestinationTest {
    @Test
    fun `all destinations have unique routes`() {
        val routes = TopLevelDestination.entries.map { it.route }
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun `exactly four destinations exist`() {
        assertEquals(4, TopLevelDestination.entries.size)
    }

    @Test
    fun `routes are non-blank`() {
        TopLevelDestination.entries.forEach { dest ->
            assertTrue("Route of ${dest.name} must not be blank", dest.route.isNotBlank())
        }
    }

    @Test
    fun `home is first destination`() {
        assertEquals(TopLevelDestination.HOME, TopLevelDestination.entries.first())
    }
}
