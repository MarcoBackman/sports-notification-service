package com.marcobackman.sports.web.dto

import com.marcobackman.sports.domain.model.SportEvent
import java.time.Instant

/** API view of a [SportEvent]. Keeps domain types out of the HTTP contract. */
data class EventResponse(
    val id: String,
    val sport: String,
    val title: String,
    val competition: String?,
    val startsAt: Instant?,
    val location: String?,
    val url: String?,
    val source: String,
) {
    companion object {
        fun from(event: SportEvent) = EventResponse(
            id = event.id.value,
            sport = event.sport.displayName,
            title = event.title,
            competition = event.competition,
            startsAt = event.startsAt,
            location = event.location,
            url = event.url,
            source = event.source.value,
        )
    }
}
