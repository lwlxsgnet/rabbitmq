package cn.lwl.mq.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.jspecify.annotations.Nullable;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;

/**
 * {@code @Author:} Jagten.
 * {@code @Date:} 2026/12/20 - 12 - 20 - 18:48.
 * {@code @Description:}
 */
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
        // System.out.println("message sign:" + correlationData.getId());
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
