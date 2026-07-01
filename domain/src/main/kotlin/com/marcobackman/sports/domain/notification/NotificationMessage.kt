package com.marcobackman.sports.domain.notification

/**
 * A channel-agnostic message ready to be delivered. Turning domain events into a
 * message is the application's job; adapters only render this value object into
 * their channel's wire format, never the other way around.
 */
data class NotificationMessage(
    val title: String,
    val body: String,
) {
    init {
        require(body.isNotBlank()) { "NotificationMessage body must not be blank" }
    }

    /** Full text for channels that don't distinguish a title from a body. */
    fun asPlainText(): String = if (title.isBlank()) body else "$title\n\n$body"
}
