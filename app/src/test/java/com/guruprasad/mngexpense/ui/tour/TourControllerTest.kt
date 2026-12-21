package com.guruprasad.mngexpense.ui.tour

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TourControllerTest {
    @Test fun `next walks through the steps and the last one ends the tour`() {
        val tour = TourController()
        tour.start(Guide.HOME)
        repeat(Guide.HOME.steps.size - 1) {
            assertFalse(tour.isLast)
            tour.next()
        }
        assertTrue(tour.isLast)
        assertEquals(Guide.HOME.steps.last(), tour.current)
        tour.next()
        assertNull(tour.guide)
        assertNull(tour.current)
    }

    @Test fun `skip ends it and a new guide starts at its first step`() {
        val tour = TourController()
        tour.start(Guide.HOME)
        tour.next()
        tour.stop()
        assertNull(tour.guide)
        tour.start(Guide.BACKUP)
        assertEquals(Spot.BACKUP_NOW, tour.current?.spot)
    }

    @Test fun `every guide has steps, each pointing at a different control`() {
        Guide.entries.forEach { g ->
            assertTrue(g.name, g.steps.isNotEmpty())
            assertEquals(g.name, g.steps.size, g.steps.map { it.spot }.toSet().size)
        }
    }
}
