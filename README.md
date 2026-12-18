# MQ

基于 Spring Boot + Spring AMQP 的 RabbitMQ 学习项目，覆盖 RabbitMQ 官方教程中的核心消息模型：
简单队列、工作队列、发布订阅、路由、主题，并同时提供了**原生 Java 客户端 API** 与 **Spring AMQP 注解**两种实现方式。

详细的原理笔记见 [RabbitMQ.md](./RabbitMQ.md)。

---

## 技术栈

| 组件 | 版本 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 4.1.2 |
| spring-boot-starter-amqp | 由 Spring Boot 管理 |
| RabbitMQ | 3.12（Docker，`rabbitmq:3.12-management`） |
| 构建工具 | Maven |

> 选择 3.12 而不是 4.x 的原因：RabbitMQ 4.0+ 默认禁止 `transient_nonexcl_queues` 特性，
> 会导致 Spring AMQP 创建 RPC 回复队列时报
> `reply-code=541 INTERNAL_ERROR - Feature 'transient_nonexcl_queues' is deprecated`，连接直接失败。

---

## 消息模型一览

| 模型 | 交换机 | 类型 | 路由键 | 队列 | 实现代码 |
| --- | --- | --- | --- | --- | --- |
| 简单队列 Hello World | 默认 `""` | direct | 队列名 `simpleQueue` | `simpleQueue` | [RabbitConfig](./src/main/java/cn/lwl/mq/config/RabbitConfig.java)、[HelloConsumer](./src/main/java/cn/lwl/mq/consumer/HelloConsumer.java) |
| 工作队列 Work Queue | 默认 `""` | direct | 队列名 `workQueue` | `workQueue` | [WorkConsumer](./src/main/java/cn/lwl/mq/consumer/WorkConsumer.java)（两个消费者竞争消费） |
| 发布订阅 Publish/Subscribe | `pubsubExchange` | fanout | 空 | 两个匿名队列 | [PubsubConsumer](./src/main/java/cn/lwl/mq/consumer/PubsubConsumer.java) |
| 路由 Routing | `routeExchange` | direct | `info`、`error`、`Info` | 两个匿名队列 | [RouteConsumer](./src/main/java/cn/lwl/mq/consumer/RouteConsumer.java) |
| 主题 Topics | `topicExchange` | topic | `black.#`、`black.*` | 两个匿名队列 | [TopicConsumer](./src/main/java/cn/lwl/mq/consumer/TopicConsumer.java) |
| 原生 API 版本 | 手动声明 | 全部 | 手动指定 | 手动声明 | [RabbitMQUtil](./src/main/java/cn/lwl/mq/util/RabbitMQUtil.java)、[WorkQueueTest](./src/test/java/cn/lwl/mq/WorkQueueTest.java)、[PubSubTest](./src/test/java/cn/lwl/mq/PubSubTest.java) |

### 交换机类型速记

| 类型 | 路由规则 |
| --- | --- |
| `direct` | routingKey 与 bindingKey **完全相等**（区分大小写，`info` ≠ `Info`） |
| `fanout` | 忽略 routingKey，**广播**到所有绑定队列 |
| `topic` | routingKey 按 `.` 分词后**模式匹配**：`*` 匹配一个词，`#` 匹配零个或多个词 |
| `headers` | 按消息头键值匹配（本项目未使用） |

---

## 目录结构

```
MQ/
├── docker-compose.yml                 # RabbitMQ 容器定义
├── pom.xml
├── RabbitMQ.md                        # 学习笔记
├── src/main/java/cn/lwl/mq/
│   ├── MqApplication.java             # 启动类
│   ├── config/RabbitConfig.java       # 声明 Queue Bean（simpleQueue）
│   ├── consumer/
│   │   ├── HelloConsumer.java         # 简单队列
│   │   ├── WorkConsumer.java          # 工作队列（两个监听器）
│   │   ├── PubsubConsumer.java        # 发布订阅（fanout）
│   │   ├── RouteConsumer.java         # 路由（direct）
│   │   └── TopicConsumer.java         # 主题（topic）
│   └── util/RabbitMQUtil.java         # 原生 API 连接工具
├── src/main/resources/application.yaml
└── src/test/java/cn/lwl/mq/
    ├── MqApplicationTests.java        # Spring AMQP 各模型的生产测试
    ├── WorkQueueTest.java             # 原生 API：工作队列 + 手动 ACK + prefetch
    └── PubSubTest.java                # 原生 API：fanout 交换机
```

---

## 快速开始

### 1. 启动 RabbitMQ

```bash
docker compose up -d
```

容器映射了两个端口：

- `5672` —— AMQP 协议端口，客户端连接用
- `15672` —— 管理界面端口

验证是否启动成功：

```bash
docker ps
# 日志中出现 "node 'rabbit@xxx' started" 即成功
docker compose logs -f
```

管理界面：<http://localhost:15672>

### 2. 配置连接信息

`src/main/resources/application.yaml`：

```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
    virtual-host: /
```

**说明**：上表就是 Spring Boot 的**默认值**，因此不写这段配置也能连上当前容器。
只有当你把 RabbitMQ 的用户或虚拟主机改成非默认值（例如 `test` / `/test`）时，这段配置才成为必需项。

若改用自定义用户，需要先在服务端创建用户、虚拟主机与权限：

```bash
docker exec rabbitmq rabbitmqctl add_user test test
docker exec rabbitmq rabbitmqctl add_vhost /test
docker exec rabbitmq rabbitmqctl set_user_tags test administrator
docker exec rabbitmq rabbitmqctl set_permissions -p /test test ".*" ".*" ".*"
```

### 3. 运行

启动应用后，所有 `@RabbitListener` 会自动完成「声明队列 → 绑定交换机 → 开始监听」，
控制台会打印接收到的消息。

```bash
# 编译
mvn clean package

# 运行应用（消费者常驻监听）
mvn spring-boot:run
```

### 4. 生产消息

在 `src/test/java/cn/lwl/mq/MqApplicationTests.java` 中逐个运行测试方法即可。

| 测试方法 | 说明 |
| --- | --- |
| `contextLoads` | 仅验证 Spring 上下文与 RabbitMQ 连接是否正常 |
| `helloPublish` | 向 `simpleQueue` 发一条消息（简单队列） |
| `annotationPublish` | 向 `AnnotationQueue` 发消息 |
| `workPublish` | 向 `workQueue` 连发 20 条，两个消费者轮询消费 |
| `pubsubPublish` | 向 `pubsubExchange` 广播，两个队列都收到 |
| `routePublish` | routingKey = `info`，只有绑定 `info` 的消费者收到 |
| `topicPublish` | 分别用 `black.white`、`black.white.blue` 验证 `#` 与 `*` 的差异 |
| `publish` / `consumer` | 原生 API 版的简单队列（走 `RabbitMQUtil`） |

`WorkQueueTest` 演示了原生 API 下的**手动 ACK** 与 **prefetch（`basicQos(1)`）**：
`consumer1` 每次处理耗时 1 秒、`consumer2` 耗时 2 秒，用于观察「能者多劳」的公平分发效果。

---

## 关键机制说明

### 队列由谁创建？

- `@Bean Queue`（如 [RabbitConfig](./src/main/java/cn/lwl/mq/config/RabbitConfig.java)）：由 `RabbitAdmin` 在启动时声明
- `@RabbitListener(queuesToDeclare = @Queue(...))`：**队列不存在时自动声明**
- `@RabbitListener(bindings = @QueueBinding(...))`：自动声明交换机 + 队列 + 绑定关系
- `@Queue` 不写 `name` 时，Spring 会生成 `spring.gen-xxx` 形式的**匿名队列**（自动删除）

### 消息发到不存在的队列会怎样？

不会报错，消息被**静默丢弃**。排查时建议开启发布确认：

```yaml
spring:
  rabbitmq:
    publisher-confirm-type: correlated
    publisher-returns: true
```

### `durable` 管的是什么？

- `Queue.durable`：队列**元数据**是否持久化（重启后队列还在）
- `MessageProperties.deliveryMode`：**消息**是否持久化（`2` = PERSISTENT）

两者独立。`convertAndSend(String, Object)` 默认发送非持久化消息，重启后消息会丢失。

---

## 常见问题

| 现象 | 原因 | 解决 |
| --- | --- | --- |
| `inequivalent arg 'durable' for queue 'xxx'` | 队列已存在且属性不同，RabbitMQ 不允许修改已创建队列的 `durable`/`exclusive`/`arguments` | 先删除再重建：`docker exec rabbitmq rabbitmqctl delete_queue xxx` |
| `reply-code=541 ... transient_nonexcl_queues is deprecated` | RabbitMQ 4.x 默认禁用了「临时非独占队列」特性 | 降级镜像到 `rabbitmq:3.12-management` |
| 改了 `docker-compose.yml` 的 `environment` 但用户没变 | `./data` 目录已持久化了旧用户，环境变量仅在首次初始化时生效 | `docker compose down` 后删除 `./data` 再 `up -d` |
| `ACCESS_REFUSED` / `vhost not found` | 客户端配置的用户或 vhost 在服务端不存在 | 先创建用户、vhost 和权限，再启动应用 |
| 消息发送成功但队列里没有 | 目标队列不存在，消息被丢弃 | 确认队列已声明，或开启 publisher-confirm |
| 原生 API 测试抛 `NullPointerException` | [RabbitMQUtil](./src/main/java/cn/lwl/mq/util/RabbitMQUtil.java) 内部捕获异常后返回 `null` | 检查其硬编码的 `test/test//test` 是否与服务端一致 |

> `RabbitMQUtil` 目前硬编码了 `localhost:5672` / `test` / `test` / `/test`，
> 与 `docker-compose.yml` 默认启动的 `guest/guest` + `/` 不一致。
> 使用原生 API 的测试前，需二者统一（改工具类，或在服务端创建 `test` 用户与 `/test` vhost）。

---

## 参考

- [RabbitMQ 官方教程](https://www.rabbitmq.com/tutorials)
- [Spring AMQP 文档](https://docs.spring.io/spring-amqp/reference/)
- 本仓库笔记：[RabbitMQ.md](./RabbitMQ.md)