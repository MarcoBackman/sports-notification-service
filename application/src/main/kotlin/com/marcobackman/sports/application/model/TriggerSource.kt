package com.marcobackman.sports.application.model

/** Why the pipeline ran — for reporting and observability. */
enum class TriggerSource {
    SCHEDULED,
    MANUAL,
}
