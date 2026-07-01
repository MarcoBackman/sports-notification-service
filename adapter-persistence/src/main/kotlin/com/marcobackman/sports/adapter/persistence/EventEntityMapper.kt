package com.marcobackman.sports.adapter.persistence

import com.marcobackman.sports.domain.model.EventId
import com.marcobackman.sports.domain.model.SourceId
import com.marcobackman.sports.domain.model.SportEvent
import java.time.Instant

/** Pure mapping between the domain [SportEvent] and the JPA [EventEntity]. */
internal object EventEntityMapper {

    fun toEntity(event: SportEvent, createdAt: Instant): EventEntity =
        EventEntity(
            id = event.id.value,
            sport = event.sport,
            title = event.title,
            competition = event.competition,
            startsAt = event.startsAt,
            location = event.location,
            url = event.url,
            source = event.source.value,
            createdAt = createdAt,
        )

    fun toDomain(entity: EventEntity): SportEvent =
        SportEvent(
            id = EventId(entity.id),
            sport = entity.sport,
            title = entity.title,
            competition = entity.competition,
            startsAt = entity.startsAt,
            location = entity.location,
            url = entity.url,
            source = SourceId(entity.source),
        )
}
