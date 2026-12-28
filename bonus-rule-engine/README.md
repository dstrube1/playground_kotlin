Initialized from [start.spring.io](https://start.spring.io/)

![start.spring.io initialization configuration](misc/start.spring.io_init.png)

```
bonus-rule-engine/
├── .github/
│   └── workflows/
│       └── ci.yml
├── docker-compose.yml
├── build.gradle.kts
├── settings.gradle.kts
└── src/
    ├── main/
    │   ├── kotlin/nl/bonusruleengine/
    │   │   ├── BonusRuleEngineApplication.kt
    │   │   ├── domain/                  # Pure Kotlin: zero Spring/JPA/Kafka imports
    │   │   │   ├── model/               # Basket, Money, SkuId, Promotion (sealed interface)
    │   │   │   ├── engine/              # RuleEvaluator, StackingPolicy, EvaluationTrace
    │   │   │   └── port/                # PromotionRepository, ReservationStore, OutboxPort
    │   │   ├── application/             # Use cases & transactional orchestration
    │   │   │   ├── QuoteUseCase.kt
    │   │   │   ├── ReserveUseCase.kt      # Idempotency key + optimistic/pessimistic locking
    │   │   │   └── OutboxRelayJob.kt    # Polls outbox -> publishes to Kafka
    │   │   ├── api/
    │   │   │   ├── rest/                # QuoteController, ReservationController, ErrorAdvice
    │   │   │   └── graphql/             # PromotionQueryController (optional differentiator)
    │   │   └── infrastructure/
    │   │       ├── persistence/         # JPA entities, Spring Data repos, Flyway mappings
    │   │       ├── messaging/           # Kafka producer, consumer + deduplication table
    │   │       └── config/              # Clock, Jackson, cache/properties binding
    │   └── resources/
    │       ├── application.yml
    │       ├── db/migration/            # V1__init_promotions_outbox_idempotency.sql
    │       └── graphql/
    │           └── schema.graphqls
    └── test/
        └── kotlin/nl/bonusruleengine/
            ├── domain/                  # Fast pure-unit & property-style rule tests
            └── integration/           # Full slice/context tests + Kafka/DB wiring
```