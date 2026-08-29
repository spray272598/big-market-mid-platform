# big-market-mid-platform

> A marketing middle-platform engineered with DDD bounded contexts — flash sale, group buy, and lottery are decomposed into independently deployable microservices, each with its own database, build, and deployment pipeline.

## Overview

`big-market-mid-platform` is a marketing capability layer that consolidates three high-traffic promotional scenarios — **flash sale (秒杀)**, **group buy (拼团)**, and **lottery (抽奖)** — behind a unified, extensible architecture.

Instead of a monolithic promotional service, the system applies **Domain-Driven Design** to carve three bounded contexts, each owning its domain model, data store, and service lifecycle. Contexts collaborate through **Dubbo RPC** (registered/discoverable via **Nacos**) and **RabbitMQ** for asynchronous events, while a **Spring Cloud Gateway** fronts external traffic with Sentinel rate limiting and circuit breaking.

The project emphasizes production-grade engineering practices: atomic high-concurrency inventory deduction, saga-style eventual consistency for group-buy settlement and refunds, pluggable business rule engines (chain of responsibility / strategy tree / rule tree), and full-stack observability (Prometheus, Grafana, SkyWalking).

### Engineering highlights

- **DDD six-module layering** per bounded context (`api / app / domain / infrastructure / trigger / types`) with dependency inversion — `domain` defines repository ports, `infrastructure` implements them; the domain core is framework-agnostic and unit-testable without a database.
- **High-concurrency flash sale**: Redis Lua atomic stock deduction + purchase-limit counting, RabbitMQ async order persistence, and a timeout job for order auto-close and stock release.
- **Eventual consistency**: local outbox table + MQ retry + scheduled compensation; order/notify state machines constrain legal transitions.
- **Pluggable rule engines**: chain of responsibility for activity validation, strategy tree for group-buy discount calculation (MJ / NC / ZJ / ZK), rule tree for lottery strategy assembly and account quota.
- **Observability by default**: Micrometer + Prometheus metrics, Grafana dashboards, SkyWalking distributed tracing, Spring Boot Actuator endpoints, and Sentinel flow control.
- **One-command local environment**: docker-compose brings up MySQL / Redis / RabbitMQ / Nacos / Prometheus / Grafana with port isolation.

## Architecture

```
                         ┌─────────────────────────────────────┐
                         │           Nacos (registry + config)  │
                         └────────▲──────────────────▲─────────┘
                                  │  register/discover│
       ┌──────────────────────────┼──────────────────┼──────────────────────────┐
       │                          │                  │                          │
  ┌────▼─────┐   Dubbo RPC   ┌─────┴────┐        ┌─────┴────┐             ┌─────▼────┐
  │ seckill  │◀────────────▶│ group-buy│  RPC   │ lottery  │   HTTP/RPC  │ external  │
  │ -market  │              │ -market  │◀──────▶│ -market  │◀───────────▶│ callers   │
  │ :18091   │              │ :18092   │        │ :18093   │             │           │
  └────┬─────┘              └────┬─────┘        └────┬─────┘             └──────────┘
       │  trigger→domain←infra  │  same             │  same
       ▼                        ▼                    ▼
  ┌──────────────────────────────────────────────────────────────┐
  │  MySQL(13306)   Redis(16379)   RabbitMQ(5672)                  │
  │  seckill db     stock deduct    async order / notify          │
  │  groupbuy db    team stock      team / refund events          │
  │  lottery db     assembly cache  award records                 │
  └──────────────────────────────────────────────────────────────┘
       │                                  │
  ┌────▼──────────┐                  ┌─────▼─────┐
  │ Prometheus    │  scrape           │  Grafana  │
  │ :9090         │◀─────────────────│ :3000     │
  └───────────────┘                  └───────────┘
        (SkyWalking :11800 for tracing)
```

All external traffic enters through **Spring Cloud Gateway** (Nacos discovery + Sentinel), which routes to the three contexts. Inter-context collaboration uses Dubbo RPC.

### Bounded contexts

| Bounded context | Service (HTTP) | Dubbo port | Database | Outbound RPC |
|---|---|---|---|---|
| Flash sale | seckill-market-app :18091 | 20891 | mid_platform_seckill | ISeckillTradeRpcService |
| Group buy | group-buy-market-app :18092 | 20892 | mid_platform_groupbuy | internal RPC |
| Lottery | lottery-market-app :18093 | 20893 | mid_platform_lottery | internal RPC |

Each context owns an independent database and deployment; no context reads another's database directly — this is the core of the middle-platform "horizontal split".

### Middleware responsibilities

| Middleware | Responsibility |
|---|---|
| MySQL 8.0 | Activity config, orders, notify tasks, award/account persistence |
| Redis (Redisson) | Flash-sale stock deduction, group-buy team stock, caches, purchase-limit counters |
| RabbitMQ | Async order persistence, group-buy team/refund events, notify callbacks |
| Nacos | Dubbo service registry/discovery + centralized configuration |
| Sentinel | Gateway/per-service rate limiting and circuit breaking |
| Prometheus + Grafana | Full-chain metrics collection and visualization |
| SkyWalking | Distributed tracing across contexts |

## DDD layering

Every bounded context applies the same six-module structure:

| Module | Responsibility |
|---|---|
| **api** | Contracts: Dubbo RPC interfaces, request/response DTOs, unified `Response` |
| **app** | Bootstrap + Spring/middleware bean configuration, `application.yml` |
| **domain** | Business core: aggregates, domain services, value objects, **outbound repository ports** `I*Repository` |
| **infrastructure** | Repository implementations, MyBatis DAO/PO, Redis/MQ adapters (implements domain ports) |
| **trigger** | Protocol adapters: HTTP controllers, Jobs, MQ listeners, RPC providers (kept thin) |
| **types** | Context-local value objects, enums, exception codes |

Cross-context common types (`Response`, `Constants`, `BaseEvent`, `AppException`, `ResponseCode`) live in `mid-platform-common`.

**Dependency direction** (dependency inversion):

```
trigger ─────▶ domain ◀──── infrastructure
   │             ▲               │
   │             │ implements port │
   └──── app ────┘               ▼
                          MySQL / Redis / RabbitMQ
```

- `domain` is the core and the pivot of inversion: it defines `I*Repository` ports and depends on nothing in `infrastructure`; `infrastructure` depends on `domain` and implements the ports, so the domain is testable without DB/Redis.
- `trigger` only adapts protocols (validation, DTO ↔ domain-object mapping); no business rules.
- `app` only assembles beans and injects configuration.

See [docs/ddd.md](docs/ddd.md) for the full DDD rationale and a comparison with traditional MVC.

## Bounded contexts

### Flash sale — `seckill-market`

Core domain: `SeckillActivity` / `SeckillOrder` aggregates, `ISeckillActivityRepository` / `ISeckillOrderRepository` / `ISeckillStockRepository` ports, `SeckillTradeServiceImpl`.

Implemented capabilities:

- Activity publishing and stock warm-up to Redis.
- **Atomic stock deduction** via Redis Lua (check stock + purchase-limit + decrement in one script) — eliminates oversell under concurrency.
- **Async order persistence**: a successful deduction publishes a RabbitMQ message and returns a queue number immediately; a consumer writes `seckill_order` and reconciles stock.
- **Timeout auto-close**: `SeckillTimeoutJob` releases stock for unpaid orders.
- Purchase-limit enforcement (per-user counters in Redis).

### Group buy — `group-buy-market`

Core domain: `activity` subdomain (discount trial, `TrialBalanceEntity`) and `trade` subdomain (`GroupBuyOrderAggregate` / `GroupBuyRefundAggregate` / `GroupBuyTeamSettlementAggregate`, `ITradePort` / `ITradeRepository`).

Implemented capabilities:

- **Discount trial** with a strategy tree: `AbstractDiscountCalculateService` + `MJCalculateService` (满减) / `NCalculateService` (内购) / `ZJCalculateService` (直减) / `ZKCalculateService` (折扣).
- **Validation chain of responsibility**: `BusinessLinkedList` + `AbstractLogicHandler` + `ILogicHandler` (activity → stock → purchase-limit).
- **Lock order → settle team → refund reverse**: team settlement writes a local outbox `notify_task`; MQ drives downstream callbacks; `TimeoutRefundJob` handles refund reverse and stock recovery.
- Notify callbacks via `GroupBuyNotifyController` / `GroupBuyNotifyJob`; team events via `GroupBuyTeamConsumer`.

### Lottery — `lottery-market`

Core domain: `activity` (raffle partake, rule tree, account quota), `award` (award issue, records), `credit` (credit account trade).

Implemented capabilities:

- **Raffle strategy assembly** with a rule tree (`RaffleActivityPartakeService`): strategy weighting, stock checks, and hit resolution.
- **Account quota**: daily/monthly activity accounts (`ActivityAccountDayEntity` / `ActivityAccountMonthEntity`) constrain participation frequency.
- **Credit quota**: `TradeAggregate` / `CreditAccountEntity` model credit deduction and recharge.
- **Award issue**: `AwardService` writes `UserAwardRecordEntity` and syncs stock via `UpdateAwardStockJob`.
- Winning records and audit trail.

## Engineering deep dives

### High-concurrency flash sale

Stock validation and deduction happen entirely in Redis (single-threaded Lua execution = atomic, no race window). Database writes are pushed to MQ consumers, so the hot path never blocks on MySQL. Hotspots (inventory, purchase-limit) are kept in memory; the DB only persists the final order asynchronously.

### Eventual consistency

Group-buy settlement spans inventory, team state, and notify dispatch. The project uses a **local outbox** pattern: the business transaction and the outbox row commit together; an async sender delivers the message to RabbitMQ and marks it sent. Consumers are idempotent (deduplicated by message/business key). A scheduled job scans unconfirmed/outbox rows for compensation. `notify_task` follows a state machine (init → success → retrying → failed) so illegal transitions are rejected.

### Business rule engines

- **Chain of responsibility** — activity validation pipeline, handlers pluggable and order-independent.
- **Strategy tree** — group-buy discount selection by type.
- **Rule tree** — lottery strategy assembly and quota decisions.

These patterns keep `domain` open for extension (new rules = new handlers/strategies) and closed for modification.

### Observability

- **Metrics**: `micrometer-registry-prometheus` + Actuator `/actuator/prometheus`; Prometheus scrapes 18091/18092/18093; Grafana dashboards pre-provisioned.
- **Tracing**: SkyWalking agent (`docs/observability/skywalking-agent-setup.md`) correlates cross-context calls via trace id.
- **Flow control**: Sentinel at the gateway and per service.
- **Logging**: structured logs to stdout for centralized collection.

See [docs/observability](docs/observability) for compose, dashboard JSON, and SkyWalking setup.

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 2.7.12, Spring Cloud 2021.0.4 / Alibaba 2021.0.5.0 |
| RPC | Apache Dubbo 3.0.9 |
| Registry / Config | Nacos 2.1.0 |
| Gateway | Spring Cloud Gateway + Sentinel 1.8.6 |
| MQ | RabbitMQ |
| Cache | Redis 7 + Redisson 3.26.0 |
| ORM | MyBatis 2.3.1 |
| Database | MySQL 8.0.33 |
| Observability | Micrometer, Prometheus, Grafana, SkyWalking 8.16.0, Actuator |
| Build | Maven (multi-module) |
| Container | Docker, docker-compose |

## Getting started

### 1) Start middleware

```bash
cd docs/dev-ops
sh start.sh   # or: docker-compose -f docker-compose-environment.yml up -d
```

| Service | Address | Credentials |
|---|---|---|
| MySQL | 127.0.0.1:13306 | root / 123456 |
| Redis | 127.0.0.1:16379 | none |
| RabbitMQ management | http://127.0.0.1:15672 | admin / admin |
| Nacos | http://127.0.0.1:8848/nacos | nacos / nacos |
| Prometheus | http://127.0.0.1:9090 | — |
| Grafana | http://127.0.0.1:3000 | admin / admin |

Ports are shifted (13306 / 16379) to avoid colliding with locally running services; every `application.yml` is aligned.

### 2) Start applications

```bash
cd ../..                # project root
mvn -DskipTests clean install
# start each *Application in your IDE, or:
mvn spring-boot:run -pl seckill-market/seckill-market-app
mvn spring-boot:run -pl group-buy-market/group-buy-market-app
mvn spring-boot:run -pl lottery-market/lottery-market-app
# gateway:
mvn spring-boot:run -pl gateway
```

| Service | HTTP port | Dubbo port |
|---|---|---|
| seckill-market-app | 18091 | 20891 |
| group-buy-market-app | 18092 | 20892 |
| lottery-market-app | 18093 | 20893 |
| gateway | (configurable) | — |

### 3) Observe

Open Grafana at http://127.0.0.1:3000 (Prometheus datasource pre-provisioned). After apps expose `/actuator/prometheus`, the three service ports appear as Prometheus targets.

Full steps in [docs/quickstart.md](docs/quickstart.md).

## Project structure

```
big-market-mid-platform/
├── docs/
│   ├── dev-ops/                     # Docker one-command environment
│   ├── observability/               # Prometheus / Grafana / SkyWalking
│   ├── ddd.md                       # DDD layering & dependencies
│   ├── architecture.md              # Bounded contexts & overall architecture
│   └── quickstart.md                # Quick start
├── mid-platform-common/             # Cross-context common types
├── gateway/                         # Spring Cloud Gateway + Sentinel
├── seckill-market/                  # Flash sale bounded context
│   ├── seckill-market-{api,app,domain,infrastructure,trigger,types}
├── group-buy-market/                # Group buy bounded context
│   ├── group-buy-market-{api,app,domain,infrastructure,trigger,types}
├── lottery-market/                  # Lottery bounded context
│   ├── lottery-market-{api,app,domain,infrastructure,trigger,types}
├── pom.xml                          # Parent POM
└── README.md
```

## Testing

```bash
mvn test
```

Unit tests cover domain services (e.g. `SeckillTradeServiceImplTest`), aggregates, and design-pattern logic; repository integration tests exercise DAO/Redis/MQ adapters.

## Roadmap

- [x] DDD six-module skeleton + Docker environment + three schemas
- [x] Flash-sale vertical slice (warm-up → deduct → async order → timeout close)
- [x] Group-buy closed loop (trial → lock → settle → refund reverse)
- [x] Lottery closed loop (strategy assembly → quota → award → stock sync)
- [x] Cross-context RPC (Dubbo) + Spring Cloud Gateway + Sentinel
- [x] Real RabbitMQ event pipeline + local outbox compensation
- [x] Observability (Prometheus / Grafana / SkyWalking)
- [x] Unit & integration tests
- [ ] CI/CD pipeline (build → image → deploy)
- [ ] Performance baseline & load-test report (flash-sale QPS/RT)
- [ ] Extended playbooks (coupon, fission, points mall)
- [ ] Production hardening (sharding / READ-replica, cluster deployment)

## Documentation

- [docs/ddd.md](docs/ddd.md) — DDD layering and dependency direction
- [docs/architecture.md](docs/architecture.md) — bounded contexts and overall architecture
- [docs/quickstart.md](docs/quickstart.md) — quick start (ports & smoke test)
- [docs/observability](docs/observability) — Prometheus / Grafana / SkyWalking setup

## License

Released under the MIT License. The project adapts and extends the DDD paradigm and dev-ops templates from 小傅哥's `big-market` / `group-buy-market` open-source teaching projects, restructured into a microservices middle-platform.
