package com.marcobackman.sports.scheduler

import com.marcobackman.sports.application.model.TriggerSource
import com.marcobackman.sports.application.port.CollectAndNotifyUseCase
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

/**
 * Periodically triggers the collect-and-notify use case.
 *
 * It depends only on the inbound [CollectAndNotifyUseCase] port, so it knows
 * nothing about scrapers, notifiers or storage. Disable the whole job with
 * `sports.scheduling.enabled=false`.
 */
@Component
@ConditionalOnProperty(
    prefix = "sports.scheduling",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true,
)
class EventCollectionScheduler(
    private val useCase: CollectAndNotifyUseCase,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "\${sports.scheduling.cron}", zone = "\${sports.scheduling.zone}")
    fun collectAndNotify() {
        val report = useCase.run(TriggerSource.SCHEDULED)
        log.info(
            "Scheduled run finished: scraped={}, new={}, delivered={}",
            report.scrapedCount, report.newCount, report.deliveredCount,
        )
    }
}
