package com.marcobackman.sports.adapter.persistence

import org.springframework.data.domain.Limit
import org.springframework.data.jpa.repository.JpaRepository

/** Spring Data repository over [EventEntity]. Internal to the persistence adapter. */
interface EventJpaRepository : JpaRepository<EventEntity, String> {

    fun findAllByOrderByCreatedAtDesc(limit: Limit): List<EventEntity>
}
