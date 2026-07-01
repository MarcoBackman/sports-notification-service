package com.marcobackman.sports.adapter.persistence

import com.marcobackman.sports.domain.model.Sport
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import java.time.Instant

/**
 * JPA row for a stored event. This is an infrastructure concern and is kept
 * strictly separate from the domain's [com.marcobackman.sports.domain.model.SportEvent];
 * mapping between the two lives in [EventEntityMapper].
 *
 * The primary key is the domain's derived fingerprint, so re-inserting a known
 * event is a no-op at the database level too.
 */
@Entity
@Table(
    name = "sport_event",
    indexes = [Index(name = "idx_sport_event_created_at", columnList = "created_at")],
)
class EventEntity(
    @Id
    @Column(name = "id", length = 64)
    val id: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "sport", nullable = false, length = 32)
    val sport: Sport,

    @Column(name = "title", nullable = false, length = 512)
    val title: String,

    @Column(name = "competition", length = 512)
    val competition: String?,

    @Column(name = "starts_at")
    val startsAt: Instant?,

    @Column(name = "location", length = 512)
    val location: String?,

    @Column(name = "url", length = 1024)
    val url: String?,

    @Column(name = "source", nullable = false, length = 64)
    val source: String,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,
)
