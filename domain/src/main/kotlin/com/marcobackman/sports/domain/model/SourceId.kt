package com.marcobackman.sports.domain.model

/** Identifies the origin (a scraper/source) an event was collected from. */
@JvmInline
value class SourceId(val value: String) {
    init {
        require(value.isNotBlank()) { "SourceId must not be blank" }
    }

    override fun toString(): String = value
}
