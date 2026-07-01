package com.marcobackman.sports.config

import org.springframework.boot.context.properties.ConfigurationProperties

/** Binds `sports.scheduling.*` — controls the periodic collection job. */
@ConfigurationProperties(prefix = "sports.scheduling")
data class SchedulingProperties(
    /** Whether the periodic collection job is active at all. */
    val enabled: Boolean = true,
    /** Spring cron expression (6 fields). Default: every 30 minutes on the hour. */
    val cron: String = "0 0/30 * * * *",
    /** Timezone the cron expression is evaluated in. */
    val zone: String = "Asia/Seoul",
)
