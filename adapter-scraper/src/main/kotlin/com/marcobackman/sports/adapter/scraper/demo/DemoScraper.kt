package com.marcobackman.sports.adapter.scraper.demo

import com.marcobackman.sports.domain.model.SourceId
import com.marcobackman.sports.domain.model.Sport
import com.marcobackman.sports.domain.model.SportEvent
import com.marcobackman.sports.domain.port.EventScraper
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.temporal.ChronoUnit

/**
 * A self-contained scraper that fabricates a couple of upcoming events.
 *
 * Its only purpose is to let the whole pipeline run end-to-end with zero
 * external setup. It is the reference implementation of [EventScraper]; real
 * scrapers should extend
 * [com.marcobackman.sports.adapter.scraper.support.JsoupScraperSupport] instead.
 *
 * Disable it in production with `sports.scrapers.demo.enabled=false`.
 */
@Component
class DemoScraper(
    private val clock: Clock,
    @Value("\${sports.scrapers.demo.enabled:true}") private val enabled: Boolean,
) : EventScraper {

    private val log = LoggerFactory.getLogger(javaClass)

    override val sourceId = SourceId("demo")
    override val sport = Sport.SOCCER

    override fun scrape(): List<SportEvent> {
        if (!enabled) return emptyList()
        log.debug("DemoScraper producing sample events")

        val now = clock.instant()
        return listOf(
            SportEvent.create(
                sport = Sport.SOCCER,
                title = "FC Seoul vs Jeonbuk Hyundai",
                source = sourceId,
                competition = "K League 1",
                startsAt = now.plus(1, ChronoUnit.DAYS),
                location = "Seoul World Cup Stadium",
                url = "https://example.com/kleague/fc-seoul-vs-jeonbuk",
            ),
            SportEvent.create(
                sport = Sport.ESPORTS,
                title = "T1 vs Gen.G",
                source = sourceId,
                competition = "LCK Summer",
                startsAt = now.plus(2, ChronoUnit.DAYS),
                location = "LoL Park",
                url = "https://example.com/lck/t1-vs-geng",
            ),
        )
    }
}
