package cn.lwl.mq;

import cn.lwl.mq.util.RabbitMQUtil;
import com.rabbitmq.client.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Queue;
import java.util.concurrent.TimeoutException;

/**
 * 工作队列测试
 * one producer, multiple consumer, default exchange, default routing key, one queue
 */
//@SpringBootTest
public class WorkQueueTest {
    private static final String QUEUE_NAME = "test-queue";

    @Test
    void publish() throws IOException, TimeoutException {

        // get connection
        Connection connection = RabbitMQUtil.getConnection();

        // create channel
        Channel channel = connection.createChannel();

        // publish message
        // batch publish messages
        for (int i = 0; i < 100; i++) {
            channel.basicPublish("", QUEUE_NAME, null, ("消息" + i).getBytes());
        }
        System.out.println("send messages success");

        // close channel
        channel.close();

        // close connection
        connection.close();
    }

    @Test
    void consumer1() throws IOException, TimeoutException {
        Connection connection = RabbitMQUtil.getConnection();
        Channel channel = connection.createChannel();
        channel.queueDeclare(QUEUE_NAME, true, false, false, null);

        // set prefetch count, 1 message at a time
        channel.basicQos(1);

        // consumer1 callback
        channel.basicConsume(QUEUE_NAME, false, new DefaultConsumer(channel) {
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                // consume message
                // fast consumer, sleep 1 second
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                System.out.println("consumer1 receive message: " + new String(body, StandardCharsets.UTF_8));

                // ack message by hand
                channel.basicAck(envelope.getDeliveryTag(), false);
            }
        });

        System.in.read();
        channel.close();
        connection.close();
    }

    @Test
    void consumer2() throws IOException, TimeoutException {
        Connection connection = RabbitMQUtil.getConnection();
        Channel channel = connection.createChannel();
        channel.queueDeclare(QUEUE_NAME, true, false, false, null);

        // set prefetch count, 1 message at a time
        channel.basicQos(1);

        // consumer2 callback
        channel.basicConsume(QUEUE_NAME, false, new DefaultConsumer(channel) {
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                // consume message
                // slow consumer, sleep 2 second
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

                // print message
                System.out.println("consumer2 receive message: " + new String(body, StandardCharsets.UTF_8));

                // ack message by hand, not batch ack
                channel.basicAck(envelope.getDeliveryTag(), false);
            }
        });

        System.in.read();
        channel.close();
        connection.close();
    }
}
