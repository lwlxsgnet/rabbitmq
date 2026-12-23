# MQ 
> 消息队列是基础数据结构中`先进先出(FIFO)`的一种数据结构， 一般用来解决应用解耦，异步消息，流量削峰等问题，实现高性能、高可用、可伸缩和最终一致性架构。

常见消息队列有 RabbitMQ（多门语言）、Kafka（多门语言）、ActiveMQ（仅Java）、RocketMQ（仅Java）等。

|       | RabbitMQ | Kafka            | ActiveMQ | RocketMQ |
|-------|----------|------------------|----------|----------|
| 支持语言  | 多门语言     | 多门语言             | Java     | Java     |
| 速度    | 微妙       | 毫秒               | 毫秒       | 毫秒       |
| 成熟度   | 成熟       | 日志领域成熟           | 成熟       | 比较成熟     |
| 单机吞吐量 | 万级       | 10万级，实时数据计算、日志采集 | 万级       | 10万级     |

> broker 中间件

## RabbitMQ docker install
```yaml
services:
  rabbitmq:
    image: rabbitmq:3.12-management
    container_name: rabbitmq
    restart: always
    ports:
      - "5672:5672" # 服务端口，用于客户端连接
      - "15672:15672" # 管理端口，用于管理界面
    volumes:
      - ./data:/var/lib/rabbitmq
```
> 启动    docker-compose up -d
> 
> 图形化界面 http://localhost:15672 guest, guest

## RabbitMQ 架构

- 生产者（Producer）：负责将消息发送到 RabbitMQ Exchange。
- 消费者（Consumer）：负责监听Exchange队列中的消息并进行处理。
- 交换机（Exchange）：根据消息的路由键将消息路由到指定的消息队列。
- 消息队列（Message Queue）：用于存储和转发消息。
- 路由键（Routing Key）：用于指定消息路由到哪个交换机的路由键。
![img.png](img.png)

## RabbitMQ 通讯方式
- 点对点（Point-to-Point）：生产者直接将消息发送到指定的消费者，消息队列只用于存储和转发消息。
- 工作队列（Work Queue）：生产者将消息发送到工作队列，消费者（多个Consumer）从工作队列中获取消息。
- 发布订阅（Publish-Subscribe，Pub/Sub）：生产者将消息发送到交换机，交换机根据路由键将消息路由到多个消息队列，消费者从消息队列中获取消息。
- 路由模式（Routing Patterns）：根据路由键将消息路由到指定的消息队列，支持不同的路由模式，如直接路由、扇出路由、主题路由等。

## Springboot 整合 RabbitMQ

1. 依赖
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-amqp</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.amqp</groupId>
        <artifactId>spring-rabbit-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

2. 配置文件
```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
    virtual-host: /
```

## RabbitMQ的其他操作

消息丢失:

- 发送丢失
  - `publish->exchange` confirm机制：普通confirm，批量confirm，异步confirm（最快）
  - `exchange->queue` return机制：

- 消费者丢失：Queue 确认到 Consumer（手动ack）

## Springboot 保证消息可靠性
1. 配置文件
```yaml
rabbitmq:
# host: localhost
# port: 5672
# username: test
# password: test
# virtual-host: /test
  listener:
    simple:
      acknowledge-mode: manual # 手动ack
  publisher-confirm-type: simple # confirm机制
  publisher-returns: true # return机制
```
2. 配置类
```java
@Configuration
public class MqConfirmAndReturnConfig implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {

    // 修改容器默认的 rabbitTemplate , 给这个模板对象添加两个监听
    @Resource
    RabbitTemplate rabbitTemplate;

    // 当前类构造完成后执行后置处理
    @PostConstruct
    public void init() {
        rabbitTemplate.setConfirmCallback(this);
        rabbitTemplate.setReturnsCallback(this);
    }

    @Override
    public void confirm(@Nullable CorrelationData correlationData, boolean ack, @Nullable String cause) {
        System.out.println("message sign:" + correlationData.getId());
        if (ack) System.out.println("delivery succeed.");
        else System.out.println("failed, cause:" + cause);
    }

    @Override
    public void returnedMessage(ReturnedMessage returned) {
        // 只有消息没有到队列时，回调此方法
        byte[] body = returned.getMessage().getBody();
        String msg = new String(body, StandardCharsets.UTF_8);
        System.out.println("the msg of unarrival queue is:" + msg);
    }
}
```

## Springboot 避免消息重复消费

1. 依赖
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
```

2. 配置
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
```

通过 redis 设置 0：代表在消费消息，1：代表已经消费过消息

## 消息的过期时间和队列的过期时间

消息进入死信队列的时机（DLX, dead letter exchange）
 - 拒收且 requeue=false、
 - TTL 过期、
 - 队列超长


## 延迟队列
> 希望在指定时间被处理的元素的队列

依据 TTL + 死信队列 -> 延迟队列  




