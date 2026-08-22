# DDD 分层与依赖方向

## 一、为什么是六模块

每个限界上下文（seckill / group-buy / lottery）内部统一采用六模块分层，职责单一、依赖单向：

| 模块 | 职责 | 关键内容 |
|----|------|------|
| **api** | 对外合同 | RPC 接口（Dubbo）、入参/出参 DTO、统一 Response |
| **app** | 启动与配置 | `*Application` 启动类、Spring/中间件 Bean 配置、`application.yml` |
| **domain** | 业务核心 | 聚合根、领域服务、值对象、**出站仓储端口** `I*Repository` |
| **infrastructure** | 仓储实现 | 仓储实现 `*Repository`、MyBatis dao/po、Redis/MQ 适配 |
| **trigger** | 协议适配 | HTTP Controller、定时 Job、MQ Listener、RPC Provider |
| **types** | 上下文内类型 | 值对象、枚举、上下文内异常码 |

> 跨上下文公共类型（`Response` / `Constants` / `BaseEvent` / `AppException` / `ResponseCode`）抽到 `mid-platform-common`，避免三处重复。

## 二、依赖方向（核心原则）

```
        trigger ─────▶ domain ◀──── infrastructure
           │             ▲               │
           │             │  实现 port    │
           └──── app ────┘               ▼
                                  MySQL / Redis / RabbitMQ
```

- **domain 是核心，依赖倒置的支点**：`domain` 只定义出站端口 `I*Repository`，不依赖 `infrastructure`；`infrastructure` 依赖 `domain` 并实现端口。领域可独立测试，不被基础设施污染。
- **trigger 只做协议适配**：HTTP 参数校验、DTO ↔ 领域对象转换，不写业务规则；业务规则全部下沉 `domain`。
- **app 只做组装**：Spring Bean 装配、配置注入，不承载业务。
- **api 是契约**：Dubbo 暴露的 RPC 接口与 DTO，供其他上下文或外部消费。

## 三、与传统 MVC 的对比

| 维度 | 传统 MVC（service/dao/web） | 本项目六模块 |
|------|------|------|
| 分层依据 | 技术维度（web/service/dao） | 领域维度（domain/infrastructure/trigger） |
| 业务归属 | service 贫血、dao 胖 | domain 富血、infrastructure 只搬运 |
| 依赖方向 | web→service→dao（单向技术栈） | domain 居中、infrastructure 倒置实现 port |
| 可测试性 | 领域耦合在 service+dao | domain 可脱离 DB/Redis 独立测试 |
| 边界 | 单体无边界 | 每上下文独立微服务 + 独立库 |

## 四、防腐层思想

本项目虽未单列 `acl` 模块，但防腐思想贯穿：

- **入站防腐（trigger）**：HTTP/RPC 入参 DTO 经 trigger 转为领域对象后才进入 domain，领域不感知协议细节。
- **出站防腐（infrastructure）**：domain 定义 `I*Repository` 端口，infrastructure 负责领域对象 ↔ PO 转换、Redis/MQ 适配；若接入第三方 HTTP 网关，同样在 infrastructure 内收敛。
- **上下文边界防腐（api）**：跨上下文通信只走 api 模块的 RPC 接口 + DTO，不暴露领域内部模型。

## 五、限界上下文与微服务边界

| 限界上下文 | 微服务 | 库 | 对外 RPC |
|------|------|------|------|
| 秒杀 | seckill-market-app (18091) | mid_platform_seckill | ISeckillTradeRpcService |
| 拼团 | group-buy-market-app (18092) | mid_platform_groupbuy | （待定） |
| 抽奖 | lottery-market-app (18093) | mid_platform_lottery | （待定） |

三大上下文各自独立库、独立部署，通过 Nacos 注册 + Dubbo RPC 互通，互不直连对方库——这是中台「水平拆分」的核心。
