package cn.lwl.mq.consumer;

import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * work method
 */
@Component
public class WorkConsumer {

    @RabbitListener(queuesToDeclare = @Queue(name = "workQueue", durable = "true"))
    public void consumer1(String message) {
        System.out.println("consumer1 Received Message: " + message);
    }

    @RabbitListener(queuesToDeclare = @Queue(name = "workQueue", durable = "true"))
    public void consumer2(String message) {
        System.out.println("consumer2 Received Message: " + message);
    }
}
