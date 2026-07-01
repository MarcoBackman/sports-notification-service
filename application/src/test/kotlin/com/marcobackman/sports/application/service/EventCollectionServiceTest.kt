package com.marcobackman.sports.application.service

import com.marcobackman.sports.application.support.InMemoryEventRepository
import com.marcobackman.sports.application.support.StubScraper
import com.marcobackman.sports.application.support.sampleEvent
import com.marcobackman.sports.domain.model.SourceId
import com.marcobackman.sports.domain.model.Sport
import com.marcobackman.sports.domain.port.ScrapeException
import kotlin.test.Test
import kotlin.test.assertEquals

class EventCollectionServiceTest {

    private val repository = InMemoryEventRepository()

    @Test
    fun `returns only events not seen before`() {
        val e1 = sampleEvent("Match 1")
        val e2 = sampleEvent("Match 2")
        repository.saveNew(listOf(e1)) // e1 already known

        val service = EventCollectionService(
            scrapers = listOf(StubScraper(SourceId("s"), Sport.SOCCER, listOf(e1, e2))),
            eventRepository = repository,
        )

        val result = service.collectNewEvents()

        assertEquals(2, result.scrapedCount)
        assertEquals(listOf(e2), result.newEvents)
    }

    @Test
    fun `a failing scraper does not stop the others`() {
        val healthy = StubScraper(SourceId("ok"), Sport.SOCCER, listOf(sampleEvent("Good")))
        val broken = StubScraper(
            sourceId = SourceId("broken"),
            sport = Sport.ESPORTS,
            failure = ScrapeException(SourceId("broken"), "boom"),
        )

        val service = EventCollectionService(listOf(broken, healthy), repository)
        val result = service.collectNewEvents()

        assertEquals(1, result.newEvents.size)
        assertEquals("Good", result.newEvents.single().title)
    }

    @Test
    fun `duplicate events within one run are collapsed`() {
        val dup = sampleEvent("Same")
        val service = EventCollectionService(
            scrapers = listOf(
                StubScraper(SourceId("a"), Sport.SOCCER, listOf(dup)),
                StubScraper(SourceId("b"), Sport.SOCCER, listOf(dup)),
            ),
            eventRepository = repository,
        )

        val result = service.collectNewEvents()

        assertEquals(2, result.scrapedCount)
        assertEquals(1, result.newEvents.size)
    }
}
