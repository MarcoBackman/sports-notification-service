package com.marcobackman.sports.web.dto

import com.marcobackman.sports.application.model.PipelineReport

/** API view of a [PipelineReport] returned by a manual trigger. */
data class PipelineRunResponse(
    val trigger: String,
    val scrapedCount: Int,
    val newCount: Int,
    val deliveredCount: Int,
    val newEvents: List<EventResponse>,
) {
    companion object {
        fun from(report: PipelineReport) = PipelineRunResponse(
            trigger = report.trigger.name,
            scrapedCount = report.scrapedCount,
            newCount = report.newCount,
            deliveredCount = report.deliveredCount,
            newEvents = report.newEvents.map(EventResponse::from),
        )
    }
}
