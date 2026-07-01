package com.marcobackman.sports.adapter.scraper.support

import com.marcobackman.sports.domain.model.SourceId
import com.marcobackman.sports.domain.model.SportEvent
import com.marcobackman.sports.domain.port.EventScraper
import com.marcobackman.sports.domain.port.ScrapeException
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.time.Duration

/**
 * Convenience base for [EventScraper]s that parse HTML with jsoup.
 *
 * Subclasses declare the [url] and implement [parse]; this class owns fetching,
 * timeouts and error translation — wrapping any transport failure in a
 * [ScrapeException] so the application sees one uniform failure type regardless
 * of which library a scraper happens to use.
 */
abstract class JsoupScraperSupport(
    override val sourceId: SourceId,
    private val timeout: Duration = Duration.ofSeconds(10),
    private val userAgent: String = DEFAULT_USER_AGENT,
) : EventScraper {

    /** The page to fetch and parse. */
    protected abstract val url: String

    /** Extract events from the fetched document. Called only on a successful fetch. */
    protected abstract fun parse(document: Document): List<SportEvent>

    final override fun scrape(): List<SportEvent> = parse(fetch())

    protected fun fetch(): Document =
        try {
            Jsoup.connect(url)
                .userAgent(userAgent)
                .timeout(timeout.toMillis().toInt())
                .get()
        } catch (ex: Exception) {
            throw ScrapeException(sourceId, "failed to fetch $url", ex)
        }

    companion object {
        const val DEFAULT_USER_AGENT =
            "Mozilla/5.0 (compatible; SportsNotificationBot/0.1; +https://github.com/MarcoBackman)"
    }
}
