package cn.lwl.mq.consumer;

import com.rabbitmq.client.Channel;
import jakarta.annotation.Resource;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;


/**
 * 简化版消费者，不需要手动创建队列
 */
@Component
public class AnnotationConsumer {

    @Resource
    StringRedisTemplate stringRedisTemplate;

    @RabbitListener(queuesToDeclare = @Queue("AnnotationQueue"))
    public void consumer(String msg, Channel channel, Message message) throws IOException {

        // get message id
        long messageId = message.getMessageProperties().getDeliveryTag();

        // set messageId to redis is 0
        if (stringRedisTemplate.opsForValue().setIfAbsent(messageId + "", "0", 20, TimeUnit.SECONDS)) {
            System.out.println(AnnotationConsumer.class.getSimpleName() + " Received message: " + msg);

            // set messageId to redis is 1
            stringRedisTemplate.opsForValue().set(messageId + "", "1", 20, TimeUnit.SECONDS);

            // manual ack
            channel.basicAck(messageId, false);
        } else if ("1".equals(stringRedisTemplate.opsForValue().get(messageId + ""))) {
            channel.basicAck(messageId, false);
        }
    }
}
