package com.marcobackman.sports.web

import com.marcobackman.sports.application.model.TriggerSource
import com.marcobackman.sports.application.port.CollectAndNotifyUseCase
import com.marcobackman.sports.domain.port.EventRepository
import com.marcobackman.sports.web.dto.EventResponse
import com.marcobackman.sports.web.dto.PipelineRunResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * Thin HTTP driver over the application core. Like the scheduler, it depends
 * only on ports ([CollectAndNotifyUseCase] and [EventRepository]).
 */
@RestController
@RequestMapping("/api")
class PipelineController(
    private val useCase: CollectAndNotifyUseCase,
    private val eventRepository: EventRepository,
) {

    /** Manually run one collect-and-notify cycle (handy for testing). */
    @PostMapping("/collect")
    fun collect(): PipelineRunResponse =
        PipelineRunResponse.from(useCase.run(TriggerSource.MANUAL))

    /** The most recently collected events. */
    @GetMapping("/events")
    fun recentEvents(@RequestParam(defaultValue = "20") limit: Int): List<EventResponse> =
        eventRepository.findRecent(limit.coerceIn(1, 100)).map(EventResponse::from)
}
