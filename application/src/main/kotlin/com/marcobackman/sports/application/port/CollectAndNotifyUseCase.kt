package com.marcobackman.sports.application.port

import com.marcobackman.sports.application.model.PipelineReport
import com.marcobackman.sports.application.model.TriggerSource

/**
 * Inbound port: the one entry point into the application core.
 *
 * Drivers — the scheduler, a REST endpoint, a test — depend only on this
 * interface, never on the concrete pipeline implementation.
 */
interface CollectAndNotifyUseCase {

    /** Collects new events and, if any, notifies the configured channels. */
    fun run(trigger: TriggerSource): PipelineReport
}
