package com.marcobackman.sports.adapter.notifier.telegram

import com.marcobackman.sports.domain.model.NotificationChannel
import com.marcobackman.sports.domain.notification.NotificationMessage
import com.marcobackman.sports.domain.notification.NotificationResult
import com.marcobackman.sports.domain.port.Notifier
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

/**
 * Delivers messages to a Telegram chat via the Bot API `sendMessage` method.
 *
 * Note: Telegram has no notion of a KakaoTalk "open chat". This is the
 * recommended official alternative — create a bot, add it to a group, and point
 * `chatId` at that group.
 */
@Component
class TelegramNotifier(
    private val properties: TelegramProperties,
    restClientBuilder: RestClient.Builder,
) : Notifier {

    private val log = LoggerFactory.getLogger(javaClass)
    private val restClient = restClientBuilder.baseUrl(properties.apiBaseUrl).build()

    override val channel = NotificationChannel.TELEGRAM

    override fun isEnabled(): Boolean =
        properties.enabled && properties.botToken.isNotBlank() && properties.chatId.isNotBlank()

    override fun send(message: NotificationMessage): NotificationResult =
        try {
            restClient.post()
                .uri("/bot{token}/sendMessage", properties.botToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(
                    mapOf(
                        "chat_id" to properties.chatId,
                        "text" to message.asPlainText(),
                        "disable_web_page_preview" to true,
                    ),
                )
                .retrieve()
                .toBodilessEntity()
            NotificationResult.Delivered(channel)
        } catch (ex: Exception) {
            log.warn("Telegram send failed", ex)
            NotificationResult.Failed(channel, ex.message ?: "telegram error", ex)
        }
}
