package com.marcobackman.sports.domain.port

import com.marcobackman.sports.domain.model.EventId
import com.marcobackman.sports.domain.model.SportEvent

/**
 * Outbound port: persistence + deduplication of events.
 *
 * The dedup contract lives here so the application can ask "which of these have
 * I never seen?" without knowing anything about the storage technology.
 */
interface EventRepository {

    /** Whether an event with this id has already been stored. */
    fun exists(id: EventId): Boolean

    /**
     * Persists only the events whose ids are not yet stored and returns exactly
     * those newly-persisted events (already-known events are ignored). This is
     * the primitive the collection use case builds "new events" on top of.
     */
    fun saveNew(events: Collection<SportEvent>): List<SportEvent>

    /** Most recently stored events first, capped at [limit]. */
    fun findRecent(limit: Int): List<SportEvent>
}
