package com.marcobackman.sports.adapter.notifier.discord

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Binds `sports.notifiers.discord.*`.
 *
 * `webhookUrl` is a channel webhook created under Server Settings → Integrations.
 */
@ConfigurationProperties(prefix = "sports.notifiers.discord")
data class DiscordProperties(
    val enabled: Boolean = false,
    val webhookUrl: String = "",
)
