package com.marcobackman.sports.domain.model

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class SportEventTest {

    private val source = SourceId("test")
    private val start = Instant.parse("2026-07-01T10:00:00Z")

    @Test
    fun `same natural key yields the same id (dedup identity)`() {
        val a = SportEvent.create(Sport.SOCCER, "A vs B", source, startsAt = start)
        val b = SportEvent.create(Sport.SOCCER, "a vs b", source, startsAt = start) // different casing

        assertEquals(a.id, b.id, "casing must not change identity")
    }

    @Test
    fun `different start time yields a different id`() {
        val a = SportEvent.create(Sport.SOCCER, "A vs B", source, startsAt = start)
        val b = SportEvent.create(Sport.SOCCER, "A vs B", source, startsAt = start.plusSeconds(3600))

        assertNotEquals(a.id, b.id)
    }

    @Test
    fun `blank optional fields are normalized to null`() {
        val event = SportEvent.create(
            sport = Sport.TENNIS,
            title = "  Final  ",
            source = source,
            competition = "   ",
            location = "",
        )

        assertEquals("Final", event.title)
        assertNull(event.competition)
        assertNull(event.location)
    }
}
