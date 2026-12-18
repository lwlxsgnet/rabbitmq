package cn.lwl.mq.consumer;

import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * route key 区分大小写
 */
@Component
public class RouteConsumer {

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue,
            exchange = @Exchange(value = "routeExchange", type = "direct"),
            key = {"info", "error"}
    ))
    public void consumer1(Object message){
        System.out.println("consumer1 Received Message: " + message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue,
            exchange = @Exchange(value = "routeExchange", type = "direct"),
            key = {"Info"}
    ))
    public void consumer2(Object message){
        System.out.println("consumer2 Received Message: " + message);
    }

}
