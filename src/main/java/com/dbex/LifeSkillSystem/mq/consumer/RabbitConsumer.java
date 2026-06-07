package com.dbex.LifeSkillSystem.mq.consumer;

import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RabbitConsumer {

    @RabbitListener(queues = "test.queue")
    public void receiveTestMessage(java.util.Map<String, Object> message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        System.out.println("[Consumer] 收到消息: " + message);
        try {
            // 手动确认消息
            channel.basicAck(deliveryTag, false);
            System.out.println("[Consumer] 消息确认成功 (ACK), Tag: " + deliveryTag);
        } catch (IOException e) {
            System.err.println("[Consumer] 消息确认失败 (ACK), Tag: " + deliveryTag + ", 异常: " + e.getMessage());
            try {
                // 拒绝消息，并让其重回队列 (requeue = true)
                channel.basicNack(deliveryTag, false, true);
            } catch (IOException ex) {
                System.err.println("[Consumer] 消息拒绝失败 (NACK), Tag: " + deliveryTag + ", 异常: " + ex.getMessage());
            }
        }
    }
}
