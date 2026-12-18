package cn.lwl.mq;

import cn.lwl.mq.util.RabbitMQUtil;
import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

/**
 * 发布订阅/广播 测试
 * one producer, multiple consumer, new exchange, no routing key, multiple queue
 */
public class PubSubTest {

    public static final String EXCHANGE_NAME = "pubsub-exchange";


    @Test
    void publish() throws TimeoutException, IOException {

        String msg = "Hello PubSub!";

        Connection connection = RabbitMQUtil.getConnection();
        Channel channel = connection.createChannel();

        // declare exchange  FANOUT:
        channel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.FANOUT);

        // message publish
        channel.basicPublish(EXCHANGE_NAME, "", null, msg.getBytes());

        channel.close();
        connection.close();
    }

    @Test
    void consumer1() throws TimeoutException, IOException {}

    @Test
    void consumer2() throws TimeoutException, IOException {}

}
