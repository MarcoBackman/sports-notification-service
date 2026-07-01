# sports-notification-service

종목별 대회·이벤트를 자동으로 스크래핑하여 채팅 채널(오픈 카톡방 대체 채널 등)로 알림을 보내는 서버.

데이터를 정제하여 보관하고, 채팅 알림(Notification)을 총괄합니다.

---

## 아키텍처 — 헥사고날(포트 & 어댑터)

의존성은 **항상 안쪽(`domain`)을 향합니다.** 모듈 경계가 이 규칙을 컴파일 타임에 강제합니다.

```
        ┌──────────────────────────── bootstrap ────────────────────────────┐
        │  Spring Boot 앱 = 조립 루트 (DI 와이어링 · 스케줄러 · REST · 설정)   │
        └───────┬───────────────┬───────────────┬───────────────┬───────────┘
                │               │               │               │
      ┌─────────▼───┐  ┌────────▼────────┐  ┌───▼────────────┐  │
      │adapter-      │  │adapter-notifier │  │adapter-        │  │
      │scraper       │  │ (Telegram/      │  │persistence     │  │
      │ (jsoup/demo) │  │  Discord)       │  │ (JPA/H2)       │  │
      └─────────┬────┘  └────────┬────────┘  └───┬────────────┘  │
                │  구현 (implements)              │               │
                ▼               ▼               ▼               ▼
        ┌───────────────────────────────────────────────────────────┐
        │  application  — 유스케이스 / 오케스트레이션 (프레임워크 0)   │
        └───────────────────────────────┬───────────────────────────┘
                                         ▼
        ┌───────────────────────────────────────────────────────────┐
        │  domain  — 모델 + 포트(인터페이스). 순수 Kotlin, 의존성 0    │
        └───────────────────────────────────────────────────────────┘
```

### 모듈

| 모듈 | 책임 | 의존 |
|---|---|---|
| `domain` | 도메인 모델(`SportEvent`, `Sport`…) + **포트** 인터페이스(`EventScraper`, `Notifier`, `EventRepository`) | 없음 (순수 Kotlin) |
| `application` | 유스케이스 오케스트레이션(수집→중복제거→포맷→발송). 인바운드 포트 `CollectAndNotifyUseCase` | `domain` |
| `adapter-scraper` | `EventScraper` 구현. jsoup 베이스(`JsoupScraperSupport`) + `DemoScraper` | `domain` |
| `adapter-notifier` | `Notifier` 구현. `TelegramNotifier`, `DiscordNotifier` (webhook) | `domain` |
| `adapter-persistence` | `EventRepository` 구현. JPA 엔티티/매퍼/중복제거 | `domain` |
| `bootstrap` | Spring Boot 조립 루트. 빈 와이어링·스케줄러·REST·설정 | 전부 |

### 핵심 설계 포인트

- **확장은 포트 구현 추가로 끝.** 새 종목/소스는 `EventScraper` 구현체 하나 추가, 새 채널은 `Notifier` 구현체 하나 추가. 파이프라인/조립 코드는 건드리지 않습니다 (`List<EventScraper>` / `List<Notifier>` 자동 수집).
- **중복 제거는 도메인 규칙.** `SportEvent.id`는 자연키(소스·종목·제목·시작시각)의 SHA-256 지문. 어떤 어댑터도 "이미 본 이벤트인가?"를 재구현하지 않습니다.
- **프레임워크 격리.** `domain`/`application`은 Spring을 모릅니다. 그래서 애플리케이션 로직 테스트는 DB·네트워크 없이 순수 페이크로 검증됩니다.

---

## 실행

### 요구사항
- JDK 21

### 빌드 & 테스트
```bash
./gradlew build
```

### 로컬 실행
```bash
./gradlew :bootstrap:bootRun
```
기동하면 `DemoScraper`가 샘플 이벤트를 만들고, 스케줄러가 30분마다 수집→알림을 시도합니다(알림 채널은 기본 비활성).

### 수동 트리거 (REST)
```bash
curl -X POST http://localhost:8080/api/collect   # 한 번 수집+알림
curl http://localhost:8080/api/events?limit=20   # 최근 수집 이벤트
curl http://localhost:8080/actuator/health
```

---

## 설정 (`application.yml` / 환경변수)

| 키 | 설명 | 기본값 |
|---|---|---|
| `sports.scheduling.cron` | 수집 주기 (Spring cron) | `0 0/30 * * * *` (30분) |
| `sports.scheduling.enabled` | 스케줄러 on/off | `true` |
| `sports.scrapers.demo.enabled` | 데모 스크래퍼 | `true` (운영 전 `false`) |
| `sports.notifiers.telegram.enabled` | 텔레그램 발송 | `false` |
| `sports.notifiers.telegram.bot-token` | 봇 토큰 (`TELEGRAM_BOT_TOKEN`) | — |
| `sports.notifiers.telegram.chat-id` | 대상 채팅 id (`TELEGRAM_CHAT_ID`) | — |
| `sports.notifiers.discord.enabled` | 디스코드 발송 | `false` |
| `sports.notifiers.discord.webhook-url` | 웹훅 URL (`DISCORD_WEBHOOK_URL`) | — |

> **오픈 카톡방 관련:** 카카오는 오픈채팅에 대한 공식 봇/메시지 API를 제공하지 않습니다. 그래서 이 서버는 안정적인 공식 채널(Telegram/Discord webhook)로 전송합니다. 오픈 카톡방에 반드시 그대로 꽂아야 한다면 PC 카카오톡 UI 자동화 어댑터(`Notifier` 구현)를 별도로 추가하는 형태로 확장할 수 있습니다.

---

## 새 스크래퍼 추가 예시

```kotlin
@Component
class KLeagueScraper(
) : JsoupScraperSupport(sourceId = SourceId("kleague")) {
    override val sport = Sport.SOCCER
    override val url = "https://www.kleague.com/..."

    override fun parse(document: Document): List<SportEvent> =
        document.select(".match-row").map { row ->
            SportEvent.create(
                sport = Sport.SOCCER,
                title = row.selectFirst(".teams")!!.text(),
                source = sourceId,
                competition = "K League 1",
                startsAt = /* parse */ null,
            )
        }
}
```
빈으로 등록되기만 하면 파이프라인이 자동으로 포함합니다.
