package cn.lwl.mq.consumer;

import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PubsubConsumer {

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue, exchange = @Exchange(value = "pubsubExchange", type = "fanout"))
    })
    public void consumer1(Object message) {
        System.out.println("consumer1 receive message: " + message);
    }

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue, exchange = @Exchange(value = "pubsubExchange", type = "fanout"))
    })
    public void consumer2(Object message) {
        System.out.println("consumer2 receive message: " + message);
    }
}
