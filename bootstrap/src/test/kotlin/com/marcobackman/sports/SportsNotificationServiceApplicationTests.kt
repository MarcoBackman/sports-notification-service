package com.marcobackman.sports

import com.marcobackman.sports.application.model.TriggerSource
import com.marcobackman.sports.application.port.CollectAndNotifyUseCase
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import kotlin.test.assertTrue

/**
 * Boots the entire application context, which proves the whole hexagonal wiring
 * (domain ← application ← adapters, assembled by bootstrap) is consistent.
 * Scheduling is disabled so the cron job doesn't fire during the test.
 */
@SpringBootTest
@TestPropertySource(properties = ["sports.scheduling.enabled=false"])
class SportsNotificationServiceApplicationTests {

    @Autowired
    lateinit var useCase: CollectAndNotifyUseCase

    @Test
    fun `context loads and the demo pipeline runs end to end`() {
        val report = assertDoesNotThrow { useCase.run(TriggerSource.MANUAL) }

        // The demo scraper contributes events, all notifiers are disabled by default.
        assertTrue(report.scrapedCount > 0, "demo scraper should contribute events")
        assertTrue(report.newCount > 0, "first run should discover new events")
    }
}
