# 快速上手

## 环境要求

| 依赖 | 版本 | 说明 |
|------|------|------|
| JDK | 1.8+ | 推荐 1.8 |
| Maven | 3.6+ | 多模块构建 |
| Docker | 20+ | 本地中间件 |
| docker compose | v2 | 一键起环境 |

## 一、起中间件

```bash
cd docs/dev-ops
sh start.sh
# 等价: docker-compose -f docker-compose-environment.yml up -d
```

首次启动会拉取镜像（mysql / redis / rabbitmq / nacos / prometheus / grafana 等），耐心等待。

### 中间件访问信息

| 服务 | 地址 | 账号 |
|------|------|------|
| MySQL | 127.0.0.1:13306 | root / 123456 |
| Redis | 127.0.0.1:16379 | 无密码 |
| RabbitMQ 管理台 | http://127.0.0.1:15672 | admin / admin |
| Nacos 控制台 | http://127.0.0.1:8848/nacos | nacos / nacos |
| phpMyAdmin | http://127.0.0.1:8899 | 自动登录 root |
| Redis Commander | http://127.0.0.1:8081 | admin / admin |
| Prometheus | http://127.0.0.1:9090 | — |
| Grafana | http://127.0.0.1:3000 | admin / admin |

> 端口刻意避让宿主机本地常用服务：MySQL 用 13306、Redis 用 16379。各 `application.yml` 已对齐。

### 验证中间件

```bash
# MySQL
mysql -h127.0.0.1 -P13306 -uroot -p123456 -e "show databases;"
# 应看到 mid_platform_seckill / mid_platform_groupbuy / mid_platform_lottery

# Redis
redis-cli -h 127.0.0.1 -p 16379 ping

# Nacos
curl http://127.0.0.1:8848/nacos/v1/console/health/readiness
```

## 二、编译与启动应用

```bash
cd /path/to/big-market-mid-platform
mvn -DskipTests clean install
```

在 IDE（推荐 IDEA）中分别运行三个启动类，或用 Maven：

```bash
mvn spring-boot:run -pl seckill-market/seckill-market-app        # :18091
mvn spring-boot:run -pl group-buy-market/group-buy-market-app    # :18092
mvn spring-boot:run -pl lottery-market/lottery-market-app        # :18093
```

启动成功标志：日志出现 `Started SeckillApplication` 且 Nacos 控制台服务列表出现 `seckill-market`。

## 三、冒烟（当前阶段）

> 当前为骨架阶段，应用可启动并连通中间件，业务接口随领域实现补齐。

```bash
# 应用存活（actuator 健康检查，需引入 spring-boot-starter-actuator）
curl http://127.0.0.1:18091/actuator/health
curl http://127.0.0.1:18092/actuator/health
curl http://127.0.0.1:18093/actuator/health

# Nacos 服务注册确认
curl "http://127.0.0.1:8848/nacos/v1/ns/instance/list?serviceName=seckill-market"
```

业务接口（秒杀下单、拼团锁单等）随阶段三/四实现补齐，届时此处补充 curl 示例。

## 四、停止

```bash
cd docs/dev-ops
sh stop.sh   # 或 docker-compose -f docker-compose-environment.yml down
```

## 五、常见问题

| 现象 | 原因 / 处理 |
|------|------|
| 端口被占 | 修改 `docker-compose-environment.yml` 端口映射，同步改对应 `application.yml` |
| Nacos 启动慢/失败 | derby 内嵌存储首启需初始化，等 30s+；查 `docker logs mid-platform-nacos` |
| MySQL 连接失败 | 确认 13306 未被占用；初始化脚本失败查 `docker logs mid-platform-mysql` |
| Dubbo 注册不上 | 确认 Nacos 已起来（8848）且 `application.yml` 的 `dubbo.registry.address` 指向 nacos://127.0.0.1:8848 |
| Prometheus 采不到 app | app 需引入 `micrometer-registry-prometheus` 并暴露 `/actuator/prometheus` |
