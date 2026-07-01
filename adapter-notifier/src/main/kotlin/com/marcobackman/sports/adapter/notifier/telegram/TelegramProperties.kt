package com.marcobackman.sports.adapter.notifier.telegram

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Binds `sports.notifiers.telegram.*`.
 *
 * The bot must already be a member/admin of the target chat. `chatId` is the
 * numeric id of the group/channel (or `@channelusername` for public channels).
 */
@ConfigurationProperties(prefix = "sports.notifiers.telegram")
data class TelegramProperties(
    val enabled: Boolean = false,
    val botToken: String = "",
    val chatId: String = "",
    val apiBaseUrl: String = "https://api.telegram.org",
)
