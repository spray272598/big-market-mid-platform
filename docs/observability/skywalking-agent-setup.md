# SkyWalking Agent 配置说明

## 1. 下载 SkyWalking Java Agent

### 方式一：官方下载

访问 [SkyWalking 官方下载页](https://skywalking.apache.org/downloads/) 下载 v8.16.0 版本的 Java Agent。

```bash
# Linux / macOS
wget https://dlcdn.apache.org/skywalking/java-agent/8.16.0/apache-skywalking-apm-8.16.0.tar.gz

# Windows PowerShell
Invoke-WebRequest -Uri "https://dlcdn.apache.org/skywalking/java-agent/8.16.0/apache-skywalking-apm-8.16.0.tar.gz" -OutFile "skywalking-agent.tar.gz"
```

### 方式二：使用包管理器

```bash
# 使用 Homebrew (macOS)
brew install skywalking

# 使用 SDKMAN
sdk install skywalking-agent 8.16.0
```

## 2. 解压 Agent

```bash
tar -xzf apache-skywalking-apm-8.16.0.tar.gz
# 解压后得到 apache-skywalking-apm-8.16.0 目录
```

## 3. 配置 JVM 启动参数

在各服务的启动脚本或 IDE 运行配置中添加以下 JVM 参数：

### Seckill Market (端口 8091)

```bash
java -javaagent:/path/to/skywalking-agent/skywalking-agent.jar \
     -Dskywalking.agent.service_name=seckill-market \
     -Dskywalking.collector.backend_service=localhost:11800 \
     -jar seckill-market-app.jar
```

### Group Buy Market (端口 8092)

```bash
java -javaagent:/path/to/skywalking-agent/skywalking-agent.jar \
     -Dskywalking.agent.service_name=group-buy-market \
     -Dskywalking.collector.backend_service=localhost:11800 \
     -jar group-buy-market-app.jar
```

### Lottery Market (端口 8093)

```bash
java -javaagent:/path/to/skywalking-agent/skywalking-agent.jar \
     -Dskywalking.agent.service_name=lottery-market \
     -Dskywalking.collector.backend_service=localhost:11800 \
     -jar lottery-market-app.jar
```

### Gateway (端口 8080)

```bash
java -javaagent:/path/to/skywalking-agent/skywalking-agent.jar \
     -Dskywalking.agent.service_name=gateway \
     -Dskywalking.collector.backend_service=localhost:11800 \
     -jar gateway.jar
```

## 4. IDE 配置（IntelliJ IDEA）

1. **Run → Edit Configurations**
2. 选择对应的 Spring Boot 启动配置
3. 在 **VM options** 中添加：
   ```
   -javaagent:D:/path/to/skywalking-agent/skywalking-agent.jar
   -Dskywalking.agent.service_name=<服务名>
   -Dskywalking.collector.backend_service=localhost:11800
   ```

## 5. 自定义配置

### 通过系统属性配置

| 属性 | 说明 | 默认值 |
|------|------|--------|
| `skywalking.agent.service_name` | 服务名称（在 UI 中显示） | 应用名 |
| `skywalking.collector.backend_service` | OAP 服务地址 | `localhost:11800` |
| `skywalking.collector.backend_service.consul` | 使用 Consul 发现 OAP | - |
| `skywalking.agent.logging.level` | Agent 日志级别 | `INFO` |
| `skywalking.agent.config_file` | 自定义配置文件路径 | - |

### 通过 `agent.config` 配置文件

在 `skywalking-agent/config/` 目录下创建或编辑 `agent.config`：

```properties
# 服务名称
agent.service_name=${SW_AGENT_NAME:your-service-name}

# OAP Collector 地址
collector.backend_service=${SW_AGENT_COLLECTOR_BACKEND_SERVICES:127.0.0.1:11800}

# 日志级别
agent.logging.level=${SW_AGENT_LOGGING_LEVEL:INFO}

# 忽略的操作（可选）
agent.ignore_suffix=.jpg,.jpeg,.png,.gif,.ico,.css,.js,.map,.html
```

## 6. Docker 部署中的 Agent 配置

在 Dockerfile 中配置 Agent：

```dockerfile
FROM eclipse-temurin:17-jre

# 复制 SkyWalking Agent
COPY skywalking-agent/ /skywalking/agent/

# 设置 JVM 参数
ENV JAVA_OPTS="-javaagent:/skywalking/agent/skywalking-agent.jar \
               -Dskywalking.agent.service_name=my-service \
               -Dskywalking.collector.backend_service=skywalking-oap:11800"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

## 7. 验证安装

1. 启动 SkyWalking OAP Server 和 UI
2. 启动配置了 Agent 的微服务
3. 访问 SkyWalking UI（默认 http://localhost:8088 ）
4. 在服务列表中确认各服务已注册
5. 发起请求验证链路追踪是否正常显示

## 8. 常见问题

### Q: Agent 启动后没有数据上报？
A: 检查 OAP Server 是否正常运行，确认 `collector.backend_service` 地址和端口正确。

### Q: 服务名在 UI 中显示为 Unknown？
A: 确保设置了 `skywalking.agent.service_name` 参数。

### Q: 性能影响？
A: SkyWalking Agent 对应用性能影响极小（通常 < 5% CPU），生产环境建议进行基准测试。

### Q: 如何与 Prometheus 共存？
A: SkyWalking 负责分布式追踪（Tracing），Prometheus + Grafana 负责指标监控（Metrics），两者互补不冲突。