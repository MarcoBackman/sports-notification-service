package com.marcobackman.sports.application.service

import com.marcobackman.sports.domain.model.SportEvent
import com.marcobackman.sports.domain.port.EventRepository
import com.marcobackman.sports.domain.port.EventScraper
import com.marcobackman.sports.domain.port.ScrapeException
import org.slf4j.LoggerFactory

/**
 * Collects events from every registered [EventScraper] and returns only the ones
 * not seen before.
 *
 * Resilience is a first-class concern: one scraper failing must never abort the
 * others, so each scrape is isolated and failures are logged, not propagated.
 */
class EventCollectionService(
    private val scrapers: List<EventScraper>,
    private val eventRepository: EventRepository,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    data class CollectionResult(
        val scrapedCount: Int,
        val newEvents: List<SportEvent>,
    )

    fun collectNewEvents(): CollectionResult {
        if (scrapers.isEmpty()) {
            log.warn("No scrapers registered; nothing to collect")
            return CollectionResult(scrapedCount = 0, newEvents = emptyList())
        }

        val scraped = scrapers.flatMap(::scrapeSafely)

        // De-duplicate within this run before touching the repository, then let the
        // repository tell us which ones are genuinely new (cross-run dedup).
        val distinct = scraped.distinctBy { it.id }
        val newEvents = eventRepository.saveNew(distinct)

        log.info(
            "Collection complete: scraped={}, uniqueThisRun={}, new={}",
            scraped.size, distinct.size, newEvents.size,
        )
        return CollectionResult(scrapedCount = scraped.size, newEvents = newEvents)
    }

    private fun scrapeSafely(scraper: EventScraper): List<SportEvent> =
        runCatching { scraper.scrape() }.getOrElse { error ->
            when (error) {
                is ScrapeException -> log.warn("Scraper '{}' failed: {}", scraper.sourceId, error.message)
                else -> log.warn("Scraper '{}' threw unexpectedly", scraper.sourceId, error)
            }
            emptyList()
        }
}
