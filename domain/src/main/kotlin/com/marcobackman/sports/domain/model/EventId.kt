package com.marcobackman.sports.domain.model

/**
 * Stable identity of an event, derived from its natural key
 * (see [SportEvent.create]). Two scrapes of the same real-world event produce
 * the same [EventId], which is exactly what lets the pipeline deduplicate.
 */
@JvmInline
value class EventId(val value: String) {
    init {
        require(value.isNotBlank()) { "EventId must not be blank" }
    }

    override fun toString(): String = value
}
