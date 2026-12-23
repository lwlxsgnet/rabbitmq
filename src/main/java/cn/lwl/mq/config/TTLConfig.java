package cn.lwl.mq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;

/**
 * {@code @Author:}: Jagten.
 * {@code @Date:}: 2026/12/22 - 12 - 22 - 0:40.
 * {@code @Description:}:
 */

@Configuration
public class TTLConfig {

    @Bean
    public DirectExchange ttlDirectExchange() {
        return new DirectExchange(MqCommonConfig.TTL_DIRECT_EXCHANGE);
    }


    @Bean
    Queue ttlDirectQueue() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("x-message-ttl", 10000); // 队列与消息过期时间，谁小谁优先
        return new Queue(MqCommonConfig.TTL_DIRECT_QUEUE, false, false, false, map);
    }

    @Bean
    Binding ttlDirectBinding() {
        // 绑定哪个队列到哪个交换机使用哪个路由键
        return BindingBuilder.bind(ttlDirectQueue()).to(ttlDirectExchange()).with(MqCommonConfig.TTL_DIRECT_ROUTINGKEY);
    }
}
