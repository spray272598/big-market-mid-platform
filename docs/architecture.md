# 整体架构

## 一、架构总览

```
                          ┌─────────────────────────────────────┐
                          │           Nacos 注册中心             │
                          └────────▲──────────────────▲─────────┘
                                   │ 注册/发现        │
        ┌──────────────────────────┼──────────────────┼──────────────────────────┐
        │                          │                  │                          │
   ┌────▼─────┐              ┌─────┴────┐        ┌─────┴────┐             ┌─────▼────┐
   │ seckill  │  Dubbo RPC   │ group-buy│  RPC   │ lottery  │             │  外部    │
   │ -market  │◀────────────▶│ -market  │◀──────▶│ -market  │◀───────────▶│  调用方  │
   │ :18091   │              │ :18092   │        │ :18093   │  HTTP/RPC   │          │
   └────┬─────┘              └────┬─────┘        └────┬─────┘             └──────────┘
        │                         │                   │
        │  trigger→domain←infra   │  同左              │  同左
        │                         │                   │
   ┌────▼──────────────────────────▼───────────────────▼────┐
   │   MySQL(13306)   Redis(16379)   RabbitMQ(5672)          │
   │   seckill库      库存扣减       异步落单/通知            │
   │   groupbuy库     组队库存       成团/退款消息            │
   │   lottery库      装配缓存       中奖记录                │
   └──────────────────────────────────────────────────────────┘
        │                              │
   ┌────▼──────────┐             ┌─────▼─────┐
   │ Prometheus    │  scrape     │  Grafana  │
   │ :9090        │◀────────────│ :3000     │
   └──────────────┘             └───────────┘
```

## 二、限界上下文与库映射

| 限界上下文 | 微服务 | HTTP 端口 | Dubbo 端口 | 数据库 | 核心表 |
|------|------|------|------|------|------|
| 秒杀 | seckill-market | 18091 | 20891 | mid_platform_seckill | seckill_activity / seckill_order |
| 拼团 | group-buy-market | 18092 | 20892 | mid_platform_groupbuy | （随实现补齐） |
| 抽奖 | lottery-market | 18093 | 20893 | mid_platform_lottery | （随实现补齐） |

每个上下文：**独立库 + 独立微服务 + 独立 Dubbo 端口**，水平拆分互不耦合。

## 三、内部分层（任一上下文）

```
外部请求
   │
   ▼
trigger (HTTP Controller / RPC Provider / Job / Listener)
   │  DTO → 领域对象（入站防腐）
   ▼
domain (聚合根 / 领域服务 / 出站 I*Repository 端口)
   ▲
   │  调用端口
infrastructure (*Repository 实现 / MyBatis dao / Redis / MQ)
   │
   ▼
MySQL / Redis / RabbitMQ
```

## 四、典型数据流

### 秒杀下单（高并发链路）

```
HTTP /seckill/trade
  → trigger: 参数校验 + DTO→领域对象
  → domain: SeckillTradeService
      ├─ Redis Lua 原子扣库存（预热的 activity 库存）
      ├─ 限购校验（Redis Set/Hash 记录用户购买数）
      └─ 发 RabbitMQ 异步落单消息（立即返回排队号）
  ← trigger: 返回排队结果

MQ Consumer (异步)
  → infrastructure: 写 seckill_order + 恢复/确认库存
```

热点：库存校验与扣减在 Redis 内存完成，DB 写入异步化，挡住高并发。

### 拼团锁单（最终一致链路）

```
HTTP /group-buy/trade/lock
  → domain: 责任链过滤（活动校验→库存→限购）
  → Redis occupy 组队库存
  → MySQL 事务写 group_buy_order + 明细
  ← 返回锁单结果

结算成团
  → complete_count 达标 → 写 notify_task（本地消息表）
  → MQ → 回调下游（HTTP/MQ，状态机约束流转）
```

热点：本地消息表 + 定时补偿保证最终一致；状态机约束 notify_task 初始/成功/重试/失败流转。

## 五、中间件职责

| 中间件 | 职责 |
|------|------|
| MySQL | 活动配置、订单、任务表持久化 |
| Redis | 秒杀库存扣减、拼团组队库存、缓存、限购计数 |
| RabbitMQ | 秒杀异步落单、拼团成团/退款消息、回调通知 |
| Nacos | Dubbo 服务注册与发现、配置中心 |
| Prometheus + Grafana | 全链路指标采集与可视化 |
