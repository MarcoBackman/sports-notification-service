package com.marcobackman.sports.config

import com.marcobackman.sports.application.port.CollectAndNotifyUseCase
import com.marcobackman.sports.application.service.EventCollectionService
import com.marcobackman.sports.application.service.NotificationDispatchService
import com.marcobackman.sports.application.service.NotificationMessageFactory
import com.marcobackman.sports.application.service.SportsNotificationPipeline
import com.marcobackman.sports.domain.port.EventRepository
import com.marcobackman.sports.domain.port.EventScraper
import com.marcobackman.sports.domain.port.Notifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.ZoneId

/**
 * Wires the framework-free application/domain core into Spring beans.
 *
 * The magic is the `List<EventScraper>` / `List<Notifier>` parameters: Spring
 * injects *every* bean of those port types, so registering a new scraper or
 * notifier adapter requires no change here — the composition root stays closed
 * for modification but open for extension.
 */
@Configuration
class CoreBeanConfiguration {

    @Bean
    fun clock(): Clock = Clock.systemUTC()

    @Bean
    fun notificationMessageFactory(displayZone: ZoneId): NotificationMessageFactory =
        NotificationMessageFactory(displayZone)

    @Bean
    fun displayZone(): ZoneId = ZoneId.of("Asia/Seoul")

    @Bean
    fun eventCollectionService(
        scrapers: List<EventScraper>,
        eventRepository: EventRepository,
    ): EventCollectionService = EventCollectionService(scrapers, eventRepository)

    @Bean
    fun notificationDispatchService(notifiers: List<Notifier>): NotificationDispatchService =
        NotificationDispatchService(notifiers)

    @Bean
    fun collectAndNotifyUseCase(
        eventCollectionService: EventCollectionService,
        notificationMessageFactory: NotificationMessageFactory,
        notificationDispatchService: NotificationDispatchService,
    ): CollectAndNotifyUseCase = SportsNotificationPipeline(
        collectionService = eventCollectionService,
        messageFactory = notificationMessageFactory,
        dispatchService = notificationDispatchService,
    )
}
