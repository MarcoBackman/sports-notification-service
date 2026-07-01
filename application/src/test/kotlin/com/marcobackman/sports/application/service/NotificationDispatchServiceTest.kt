package com.marcobackman.sports.application.service

import com.marcobackman.sports.application.support.RecordingNotifier
import com.marcobackman.sports.domain.model.NotificationChannel
import com.marcobackman.sports.domain.notification.NotificationMessage
import com.marcobackman.sports.domain.notification.NotificationResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NotificationDispatchServiceTest {

    private val message = NotificationMessage("title", "body")

    @Test
    fun `disabled notifiers are skipped, not failed`() {
        val disabled = RecordingNotifier(NotificationChannel.DISCORD, enabled = false)
        val results = NotificationDispatchService(listOf(disabled)).dispatch(message)

        assertTrue(results.single() is NotificationResult.Skipped)
        assertTrue(disabled.sent.isEmpty())
    }

    @Test
    fun `one failing channel does not stop the others`() {
        val broken = RecordingNotifier(NotificationChannel.DISCORD, failWith = RuntimeException("down"))
        val healthy = RecordingNotifier(NotificationChannel.TELEGRAM)

        val results = NotificationDispatchService(listOf(broken, healthy)).dispatch(message)

        assertEquals(1, results.count { it is NotificationResult.Failed })
        assertEquals(1, results.count { it.isDelivered })
        assertEquals(1, healthy.sent.size)
    }
}
