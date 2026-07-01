package com.marcobackman.sports.application.support

import com.marcobackman.sports.domain.model.EventId
import com.marcobackman.sports.domain.model.NotificationChannel
import com.marcobackman.sports.domain.model.SourceId
import com.marcobackman.sports.domain.model.Sport
import com.marcobackman.sports.domain.model.SportEvent
import com.marcobackman.sports.domain.notification.NotificationMessage
import com.marcobackman.sports.domain.notification.NotificationResult
import com.marcobackman.sports.domain.port.EventRepository
import com.marcobackman.sports.domain.port.EventScraper
import com.marcobackman.sports.domain.port.Notifier
import com.marcobackman.sports.domain.port.ScrapeException

/**
 * Hand-written test doubles for the domain ports. Their existence is the proof
 * that the core is genuinely decoupled — the whole application layer is tested
 * without Spring, a database, or the network.
 */

/** An in-memory [EventRepository] with real dedup semantics. */
class InMemoryEventRepository : EventRepository {
    private val store = LinkedHashMap<String, SportEvent>()

    override fun exists(id: EventId): Boolean = store.containsKey(id.value)

    override fun saveNew(events: Collection<SportEvent>): List<SportEvent> {
        val new = events.filter { it.id.value !in store }
        new.forEach { store[it.id.value] = it }
        return new
    }

    override fun findRecent(limit: Int): List<SportEvent> =
        store.values.reversed().take(limit)
}

/** A scraper that returns a fixed list, or throws to simulate a failure. */
class StubScraper(
    override val sourceId: SourceId,
    override val sport: Sport,
    private val events: List<SportEvent> = emptyList(),
    private val failure: ScrapeException? = null,
) : EventScraper {
    override fun scrape(): List<SportEvent> = failure?.let { throw it } ?: events
}

/** A notifier that records what it was asked to send. */
class RecordingNotifier(
    override val channel: NotificationChannel,
    private val enabled: Boolean = true,
    private val failWith: RuntimeException? = null,
) : Notifier {
    val sent = mutableListOf<NotificationMessage>()

    override fun isEnabled(): Boolean = enabled

    override fun send(message: NotificationMessage): NotificationResult {
        failWith?.let { throw it }
        sent += message
        return NotificationResult.Delivered(channel)
    }
}

/** Convenience factory for arbitrary events in tests. */
fun sampleEvent(title: String, source: String = "src"): SportEvent =
    SportEvent.create(sport = Sport.SOCCER, title = title, source = SourceId(source))
