package com.marcobackman.sports.application.service

import com.marcobackman.sports.application.model.PipelineReport
import com.marcobackman.sports.application.model.TriggerSource
import com.marcobackman.sports.application.port.CollectAndNotifyUseCase
import org.slf4j.LoggerFactory

/**
 * The application's single use case: collect new events, then — only if there
 * are any — format and dispatch one notification.
 *
 * This is pure orchestration; all real work is delegated to collaborators behind
 * ports, which is what makes the whole flow testable with plain fakes.
 */
class SportsNotificationPipeline(
    private val collectionService: EventCollectionService,
    private val messageFactory: NotificationMessageFactory,
    private val dispatchService: NotificationDispatchService,
) : CollectAndNotifyUseCase {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(trigger: TriggerSource): PipelineReport {
        log.info("Pipeline run started (trigger={})", trigger)

        val collection = collectionService.collectNewEvents()
        if (collection.newEvents.isEmpty()) {
            log.info("No new events; skipping notification")
            return PipelineReport(trigger, collection.scrapedCount, emptyList(), emptyList())
        }

        val message = messageFactory.forNewEvents(collection.newEvents)
        val notifications = dispatchService.dispatch(message)

        return PipelineReport(
            trigger = trigger,
            scrapedCount = collection.scrapedCount,
            newEvents = collection.newEvents,
            notifications = notifications,
        )
    }
}
