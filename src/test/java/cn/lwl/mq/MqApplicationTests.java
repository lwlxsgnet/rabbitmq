package cn.lwl.mq;

import cn.lwl.mq.util.RabbitMQUtil;
import com.rabbitmq.client.*;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.amqp.autoconfigure.RabbitProperties;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;


@SpringBootTest
class MqApplicationTests {

    @Test
    void contextLoads() {
    }

    private static final String QUEUE_NAME = "work";

    // The producer publishes messages to the queue
    @Test
    void publish() throws IOException, TimeoutException {

        // get connection
        Connection connection = RabbitMQUtil.getConnection();

        // create channel
        Channel channel = connection.createChannel();

        // publish message
        String message = "hello world";
        channel.basicPublish("", QUEUE_NAME, null, message.getBytes(StandardCharsets.UTF_8));
        System.out.println("send message: " + message + "，success");

        // close channel
        channel.close();
        // close connection
        connection.close();
    }

    // The consumer consumes messages from the queue
    @Test
    void consumer() throws IOException, TimeoutException {

        // get connection
        Connection connection = RabbitMQUtil.getConnection();

        // create channel
        Channel channel = connection.createChannel();

        // declare queue
        channel.queueDeclare(QUEUE_NAME, true, false, false, null);

        // set a callback, when receive message, call this callback
        channel.basicConsume(QUEUE_NAME, true, new DefaultConsumer(channel) {
            // consume method
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
                // body is message content
                System.out.println("receive message: " + new String(body, StandardCharsets.UTF_8));
            }
        });


        // 默认的消费者实现， handleDelivery 就是消费的方法
//        DefaultConsumer consumer = new DefaultConsumer(channel) {
//            // consume method
//            @Override
//            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) throws IOException {
//                // body is message content
//                System.out.println("receive message: " + new String(body, StandardCharsets.UTF_8));
//            }
//        };
//
        // 设置回调，当有消息到达队列时，调用 handleDelivery 方法，消费队列中的消息
//        channel.basicConsume(QUEUE_NAME, consumer);

        // block consumer, wait for message
        System.out.println("consumer is running, wait for message");
        System.in.read();
        channel.close();
        connection.close();
    }


    @Resource
    RabbitTemplate rabbitTemplate;

    // test hello world method
    @Test
    void helloPublish() {
        rabbitTemplate.convertAndSend("simpleQueue", "hello world");
    }

    // test annotation method
    @Test
    void annotationPublish() {
        rabbitTemplate.convertAndSend("AnnotationQueue", "annotation");
    }

    // work
    @Test
    void workPublish() {
        for (int i = 0; i < 20; i++) {
            rabbitTemplate.convertAndSend("workQueue", "work" + i);
        }
    }

    // test Pub/Sub method
    @Test
    void pubsubPublish() {
        rabbitTemplate.convertAndSend("pubsubExchange", "", "fanout");
    }

    // test route method
    @Test
    void routePublish() {
        rabbitTemplate.convertAndSend("routeExchange", "info", "route-info");
    }

    // test topic method
    @Test
    void topicPublish() {
        rabbitTemplate.convertAndSend("topicExchange", "black.white", "topic-#");
        rabbitTemplate.convertAndSend("topicExchange", "black.white.blue", "topic-*");
    }

}
