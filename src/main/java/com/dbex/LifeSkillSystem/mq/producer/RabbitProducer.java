package com.dbex.LifeSkillSystem.mq.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RabbitProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void send(String exchange, String routingKey, Object message) {
        System.out.println("[Producer] 发送消息至 Exchange: " + exchange + ", RoutingKey: " + routingKey + ", 消息内容: " + message);
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
    }
}
