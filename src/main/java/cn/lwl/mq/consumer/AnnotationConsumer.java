package cn.lwl.mq.consumer;

import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;


/**
 * 简化版消费者，不需要手动创建队列
 */
@Component
public class AnnotationConsumer {

    @RabbitListener(queuesToDeclare = @Queue("AnnotationQueue"))
    public void consumer(String msg, Channel channel, Message message) throws IOException {
        System.out.println(AnnotationConsumer.class.getSimpleName() + " Received message: " + msg);
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }
}
