package com.marcobackman.sports

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

/**
 * Composition root. Because every module shares the `com.marcobackman.sports`
 * base package, one component scan wires up all adapters, and
 * `@ConfigurationPropertiesScan` discovers each module's `@ConfigurationProperties`.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
class SportsNotificationServiceApplication

fun main(args: Array<String>) {
    runApplication<SportsNotificationServiceApplication>(*args)
}
