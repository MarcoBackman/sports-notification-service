package com.marcobackman.sports.domain.port

import com.marcobackman.sports.domain.model.SourceId
import com.marcobackman.sports.domain.model.Sport
import com.marcobackman.sports.domain.model.SportEvent

/**
 * Outbound port: fetches events from one external source.
 *
 * Every source — a league site, an API, an RSS feed — is one implementation.
 * The application discovers all of them uniformly, so adding a source never
 * touches the pipeline: you just contribute a new [EventScraper].
 */
interface EventScraper {

    /** Stable id of this source, also stamped onto every [SportEvent] it returns. */
    val sourceId: SourceId

    /** The sport this scraper primarily covers (for filtering and reporting). */
    val sport: Sport

    /**
     * Fetches the currently-known events.
     *
     * Implementations must return an empty list for "no results" rather than
     * throwing. Genuine infrastructure failures should be raised as
     * [ScrapeException] so the application can treat them uniformly.
     */
    fun scrape(): List<SportEvent>
}
