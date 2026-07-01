package com.marcobackman.sports.adapter.persistence

import com.marcobackman.sports.domain.model.EventId
import com.marcobackman.sports.domain.model.SportEvent
import com.marcobackman.sports.domain.port.EventRepository
import org.springframework.data.domain.Limit
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

/**
 * JPA-backed implementation of the domain's [EventRepository] port.
 *
 * This is the only class in the module the application (indirectly) depends on;
 * everything else — the entity, the Spring Data interface, the mapper — is an
 * internal implementation detail.
 */
@Repository
class JpaEventRepository(
    private val jpa: EventJpaRepository,
    private val clock: Clock,
) : EventRepository {

    override fun exists(id: EventId): Boolean = jpa.existsById(id.value)

    @Transactional
    override fun saveNew(events: Collection<SportEvent>): List<SportEvent> {
        if (events.isEmpty()) return emptyList()

        val requestedIds = events.map { it.id.value }
        val existingIds = jpa.findAllById(requestedIds).mapTo(HashSet()) { it.id }
        val newEvents = events.filter { it.id.value !in existingIds }
        if (newEvents.isEmpty()) return emptyList()

        val now = clock.instant()
        jpa.saveAll(newEvents.map { EventEntityMapper.toEntity(it, now) })
        return newEvents
    }

    override fun findRecent(limit: Int): List<SportEvent> =
        jpa.findAllByOrderByCreatedAtDesc(Limit.of(limit)).map(EventEntityMapper::toDomain)
}
