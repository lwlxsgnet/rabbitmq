package cn.lwl.mq.consumer;

import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 简化版消费者，不需要手动创建队列
 */
@Component
public class AnnotationConsumer {

    @RabbitListener(queuesToDeclare = @Queue("AnnotationQueue"))
    public void consumer(String message) {
        System.out.println(AnnotationConsumer.class.getSimpleName() + " Received message: " + message);
    }
}
