package cn.lwl.mq.consumer;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * route key 区分大小写
 */
@Component
public class TopicConsumer {

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue,
            exchange = @Exchange(value = "topicExchange", type = ExchangeTypes.TOPIC),
            key = {"black.#"}
    ))
    public void consumer1(Object message){
        System.out.println("consumer1 Received Message: " + message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue,
            exchange = @Exchange(value = "topicExchange", type = ExchangeTypes.TOPIC),
            key = {"black.*"}
    ))
    public void consumer2(Object message){
        System.out.println("consumer2 Received Message: " + message);
    }

}
