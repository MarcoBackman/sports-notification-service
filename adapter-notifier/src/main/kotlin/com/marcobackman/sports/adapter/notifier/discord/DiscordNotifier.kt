package com.marcobackman.sports.adapter.notifier.discord

import com.marcobackman.sports.domain.model.NotificationChannel
import com.marcobackman.sports.domain.notification.NotificationMessage
import com.marcobackman.sports.domain.notification.NotificationResult
import com.marcobackman.sports.domain.port.Notifier
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

/** Delivers messages to a Discord channel via an incoming webhook. */
@Component
class DiscordNotifier(
    private val properties: DiscordProperties,
    restClientBuilder: RestClient.Builder,
) : Notifier {

    private val log = LoggerFactory.getLogger(javaClass)
    private val restClient = restClientBuilder.build()

    override val channel = NotificationChannel.DISCORD

    override fun isEnabled(): Boolean = properties.enabled && properties.webhookUrl.isNotBlank()

    override fun send(message: NotificationMessage): NotificationResult =
        try {
            restClient.post()
                .uri(properties.webhookUrl)
                .contentType(MediaType.APPLICATION_JSON)
                // Discord caps `content` at 2000 chars.
                .body(mapOf("content" to message.asPlainText().take(DISCORD_CONTENT_LIMIT)))
                .retrieve()
                .toBodilessEntity()
            NotificationResult.Delivered(channel)
        } catch (ex: Exception) {
            log.warn("Discord send failed", ex)
            NotificationResult.Failed(channel, ex.message ?: "discord error", ex)
        }

    private companion object {
        const val DISCORD_CONTENT_LIMIT = 2000
    }
}
