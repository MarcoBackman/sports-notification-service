package com.marcobackman.sports.domain.model

/**
 * The categories of sport this service can track.
 *
 * Adding a new sport is intentionally a one-line change here. The scraping and
 * notification pipelines are sport-agnostic — they discover work through the
 * [com.marcobackman.sports.domain.port.EventScraper] port, not through this enum —
 * so growing coverage is about adding scrapers, not editing the core.
 */
enum class Sport(val displayName: String) {
    SOCCER("축구"),
    BASEBALL("야구"),
    BASKETBALL("농구"),
    VOLLEYBALL("배구"),
    ESPORTS("e스포츠"),
    TENNIS("테니스"),
    GOLF("골프"),
    OTHER("기타"),
}
