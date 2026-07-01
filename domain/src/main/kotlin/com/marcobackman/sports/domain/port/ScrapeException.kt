package com.marcobackman.sports.domain.port

import com.marcobackman.sports.domain.model.SourceId

/** Raised when a scraper cannot complete due to an infrastructure problem. */
class ScrapeException(
    val sourceId: SourceId,
    message: String,
    cause: Throwable? = null,
) : RuntimeException("[$sourceId] $message", cause)
