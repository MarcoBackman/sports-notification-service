package com.marcobackman.sports.domain.model

import java.security.MessageDigest
import java.time.Instant

/**
 * A single sporting competition or match discovered from some source.
 *
 * The [id] is *derived*, not assigned: it is a deterministic fingerprint of the
 * fields that make an event unique. Keeping deduplication a pure domain concern
 * means no adapter has to reinvent "have I seen this before?".
 */
data class SportEvent(
    val id: EventId,
    val sport: Sport,
    val title: String,
    val competition: String?,
    val startsAt: Instant?,
    val location: String?,
    val url: String?,
    val source: SourceId,
) {
    companion object {
        /**
         * Builds an event, computing its [EventId] from the natural key. Adapters
         * should always create events through this factory so identity and dedup
         * stay consistent across every source.
         */
        fun create(
            sport: Sport,
            title: String,
            source: SourceId,
            competition: String? = null,
            startsAt: Instant? = null,
            location: String? = null,
            url: String? = null,
        ): SportEvent {
            val normalizedTitle = title.trim()
            require(normalizedTitle.isNotEmpty()) { "SportEvent title must not be blank" }
            return SportEvent(
                id = EventId(fingerprintOf(sport, normalizedTitle, startsAt, source)),
                sport = sport,
                title = normalizedTitle,
                competition = competition?.trim()?.ifBlank { null },
                startsAt = startsAt,
                location = location?.trim()?.ifBlank { null },
                url = url?.trim()?.ifBlank { null },
                source = source,
            )
        }

        /**
         * SHA-256 over the natural key `(source, sport, title, startsAt)`. Title is
         * lowercased so trivial casing differences don't create duplicate ids.
         */
        private fun fingerprintOf(
            sport: Sport,
            title: String,
            startsAt: Instant?,
            source: SourceId,
        ): String {
            val naturalKey = listOf(
                source.value,
                sport.name,
                title.lowercase(),
                startsAt?.toString().orEmpty(),
            ).joinToString(separator = "|")

            return MessageDigest.getInstance("SHA-256")
                .digest(naturalKey.toByteArray(Charsets.UTF_8))
                .joinToString(separator = "") { "%02x".format(it) }
        }
    }
}
