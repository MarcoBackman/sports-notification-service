rootProject.name = "sports-notification-service"

// ── Hexagonal (ports & adapters) module layout ──────────────────────────────
// Dependencies always point inward, toward `domain`:
//
//   bootstrap ─▶ application ─▶ domain ◀─ adapter-*
//        └────────────────────────────────┘  (bootstrap wires every adapter)
//
include(
    "domain",              // pure Kotlin: models + ports (no framework)
    "application",         // use cases orchestrating the ports (no framework)
    "adapter-scraper",     // outbound: fetch events from external sources
    "adapter-notifier",    // outbound: push messages to chat channels
    "adapter-persistence", // outbound: store/dedup events (JPA)
    "bootstrap",           // Spring Boot app = composition root
)
