# big-market-mid-platform · 营销中台（DDD · Java）

一个以 **DDD 六模块分层** 落地的营销中台，承载 **秒杀 / 拼团 / 抽奖** 三大营销限界上下文，每个上下文独立微服务、独立库、独立部署，通过 **Nacos + Dubbo** 互通。本地 **Docker 一键环境**（MySQL / Redis / RabbitMQ / Nacos + Prometheus / Grafana 监控）。

> 参考工程：`big-market`（DDD 范式与 dev-ops 模板）、`group-buy-market`（Java/Go 双版拼团，文档体系）、`project_go/group-buy-market`（README 与文档风格）。

---

## 为什么够秋招深度

| 维度 | 体现 |
|------|------|
| DDD | 三大限界上下文（seckill / group-buy / lottery）；每上下文 api/app/domain/infrastructure/trigger/types 六模块；仓储端口倒置；domain 不依赖 infrastructure |
| 高并发 | 秒杀：Redis Lua 原子扣库存 + RabbitMQ 异步落单 + 限流；拼团：组队库存 occupy/recovery |
| 最终一致 | 本地消息表 + MQ 重试 + 定时补偿；订单状态机约束状态流转 |
| 可运维 | Docker 一键环境 + Prometheus/Grafana 全链路监控 + ELK 检索 |
| 完整链路 | 秒杀：活动发布→预热→扣减→落单→支付；拼团：试算→锁单→结算成团→回调→退单逆向 |

---

## 工程结构

```
big-market-mid-platform/
├── docs/
│   ├── dev-ops/                          # ★ Docker 一键环境
│   │   ├── docker-compose-environment.yml
│   │   ├── mysql/{my.cnf, sql/init.sql}
│   │   ├── redis/redis.conf
│   │   ├── rabbitmq/enabled_plugins
│   │   ├── prometheus/prometheus.yml
│   │   └── grafana/provisioning/
│   ├── ddd.md                            # DDD 分层与依赖
│   ├── architecture.md                   # 限界上下文与整体架构
│   └── quickstart.md                     # 快速上手
├── mid-platform-common/                  # 跨上下文公共类型（Response/Constants/AppException/BaseEvent）
├── seckill-market/                       # 秒杀限界上下文
│   ├── seckill-market-api/               # 对外契约（ISeckillTradeRpcService）
│   ├── seckill-market-app/               # 启动 + 配置（端口 18091）
│   ├── seckill-market-domain/            # 领域模型 + 出站仓储端口
│   ├── seckill-market-infrastructure/    # 仓储实现 + dao + mybatis mapper
│   ├── seckill-market-trigger/           # 协议适配（HTTP/Job/Listener/RPC）
│   └── seckill-market-types/             # 上下文内值对象/枚举/异常
├── group-buy-market/                     # 拼团限界上下文（同结构，端口 18092）
├── lottery-market/                       # 抽奖限界上下文（同结构，端口 18093）
├── .gitignore
└── pom.xml                               # 父 POM
```

**六模块职责：**

| 模块 | 一句话 |
|----|--------|
| **api** | 对外合同：DTO + RPC 接口（Dubbo 暴露） |
| **app** | 启动入口 + Spring/中间件配置 |
| **domain** | 业务规则 + 出站仓储端口定义（不依赖任何实现） |
| **infrastructure** | 仓储实现 + dao + redis/mq 适配（实现 domain 的 port） |
| **trigger** | 协议适配：HTTP/Job/Listener/RPC（越瘦越好） |
| **types** | 上下文内值对象/枚举/异常 |

**依赖方向：**

```
trigger ──▶ domain ◀── infrastructure
   │           ▲
   │           │ (实现 port)
   └── app 组装
```

DDD 合规与分层说明见 [docs/ddd.md](docs/ddd.md)，整体架构见 [docs/architecture.md](docs/architecture.md)。

---

## 5 分钟启动

### 1）起中间件

```bash
cd docs/dev-ops
sh start.sh   # 或 docker-compose -f docker-compose-environment.yml up -d
```

| 服务 | 地址 | 账号 |
|------|------|------|
| MySQL | 127.0.0.1:13306 | root / 123456 |
| Redis | 127.0.0.1:16379 | 无密码 |
| RabbitMQ 管理台 | http://127.0.0.1:15672 | admin / admin |
| Nacos | http://127.0.0.1:8848/nacos | nacos / nacos |
| phpMyAdmin | http://127.0.0.1:8899 | root / 123456 |
| Redis Commander | http://127.0.0.1:8081 | admin / admin |
| Prometheus | http://127.0.0.1:9090 | — |
| Grafana | http://127.0.0.1:3000 | admin / admin |

> 端口刻意避让宿主机本地常用服务（mysql 13306 / redis 16379），各 `application.yml` 已对齐。

### 2）起应用

```bash
cd ../..   # 回到项目根
mvn -DskipTests clean install         # 编译六模块
# 在 IDE 中分别启动三个 *Application（或 mvn spring-boot:run -pl <app模块>）
#   seckill-market-app   → 18091
#   group-buy-market-app → 18092
#   lottery-market-app   → 18093
```

> 端口、Dubbo 协议端口（20891/20892/20893）、Nacos 地址均已在各 `application.yml` 配好。

### 3）观测

Grafana → http://127.0.0.1:3000（已预置 Prometheus 数据源）。应用接入 `micrometer-registry-prometheus` + `management.endpoints.web.exposure.include=prometheus` 后即可在 Prometheus targets 看到 18091/18092/18093。

完整启动步骤见 [docs/quickstart.md](docs/quickstart.md)。

---

## 限界上下文与落点

| 限界上下文 | 库 | Dubbo 端口 | 关键能力（路线图） |
|------|------|------|------|
| **seckill-market** | mid_platform_seckill | 20891 | 活动发布/库存预热/Redis 原子扣减/RabbitMQ 异步落单/超时关单 |
| **group-buy-market** | mid_platform_groupbuy | 20892 | 拼团活动/折扣试算(策略树)/锁单/结算成团/回调/退单逆向 |
| **lottery-market** | mid_platform_lottery | 20893 | 抽奖策略装配/规则树/活动账户额度/中奖记录 |

---

## 开发路线（进度）

- [x] **阶段一 · 基础设施**：DDD 六模块骨架 + Docker 一键环境（mysql/redis/rabbitmq/nacos + 监控）+ 三库 schema
- [x] **阶段二 · 文档**：README + docs（ddd/architecture/quickstart）
- [ ] **阶段三 · 秒杀领域**：参考 `big-market` DDD 范式，打通 api→trigger→domain→infrastructure 纵向
- [ ] **阶段四 · 拼团领域**：参考 `group-buy-market`，落地试算/锁单/结算/退单
- [ ] **阶段五 · 抽奖领域**：策略装配 + 规则树
- [ ] **阶段六 · 可运维**：app Dockerfile/build.sh + CI + 全链路监控看板

---

## 文档索引

- [docs/ddd.md](docs/ddd.md) — DDD 分层与依赖方向
- [docs/architecture.md](docs/architecture.md) — 限界上下文与整体架构
- [docs/quickstart.md](docs/quickstart.md) — 快速上手（含端口表与冒烟）

## 测试

```bash
mvn test
```

随领域实现逐步补齐：领域服务单测、设计模式单测、仓储集成测试。

## License

学习与秋招展示用途，DDD 范式与 dev-ops 模板参考小傅哥 `big-market` / `group-buy-market` 教学项目。
