package cn.lwl.mq.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * hello world method
 */
@Component
public class HelloConsumer {

    @RabbitListener(queues = "simpleQueue")
    public void consumer(String message) {
        System.out.println(HelloConsumer.class.getSimpleName() + " Received message: " + message);
    }
}
