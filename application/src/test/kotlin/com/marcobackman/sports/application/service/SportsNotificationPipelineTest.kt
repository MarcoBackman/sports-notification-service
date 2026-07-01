package com.marcobackman.sports.application.service

import com.marcobackman.sports.application.model.TriggerSource
import com.marcobackman.sports.application.support.InMemoryEventRepository
import com.marcobackman.sports.application.support.RecordingNotifier
import com.marcobackman.sports.application.support.StubScraper
import com.marcobackman.sports.application.support.sampleEvent
import com.marcobackman.sports.domain.model.NotificationChannel
import com.marcobackman.sports.domain.model.SourceId
import com.marcobackman.sports.domain.model.Sport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SportsNotificationPipelineTest {

    private val repository = InMemoryEventRepository()
    private val notifier = RecordingNotifier(NotificationChannel.TELEGRAM)

    private fun pipeline(vararg titles: String) = SportsNotificationPipeline(
        collectionService = EventCollectionService(
            scrapers = listOf(StubScraper(SourceId("s"), Sport.SOCCER, titles.map { sampleEvent(it) })),
            eventRepository = repository,
        ),
        messageFactory = NotificationMessageFactory(),
        dispatchService = NotificationDispatchService(listOf(notifier)),
    )

    @Test
    fun `notifies once when there are new events`() {
        val report = pipeline("New match").run(TriggerSource.MANUAL)

        assertEquals(1, report.newCount)
        assertEquals(1, report.deliveredCount)
        assertEquals(1, notifier.sent.size)
        assertTrue(notifier.sent.single().body.contains("New match"))
    }

    @Test
    fun `does not notify when there are no new events`() {
        pipeline("Match").run(TriggerSource.SCHEDULED)   // first run consumes it
        notifier.sent.clear()

        val second = pipeline("Match").run(TriggerSource.SCHEDULED)

        assertEquals(0, second.newCount)
        assertTrue(notifier.sent.isEmpty(), "no message should be sent for zero new events")
    }
}
