package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.common.Result;
import com.dbex.LifeSkillSystem.config.RabbitMQConfig;
import com.dbex.LifeSkillSystem.mq.producer.RabbitProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class RabbitTestController {

    @Autowired
    private RabbitProducer rabbitProducer;

    @GetMapping("/api/mq/test")
    public Result<?> testSendMessage(@RequestParam(defaultValue = "Hello RabbitMQ!") String msg) {
        Map<String, Object> messageBody = new HashMap<>();
        messageBody.put("content", msg);
        messageBody.put("timestamp", System.currentTimeMillis());

        rabbitProducer.send(RabbitMQConfig.TEST_EXCHANGE, RabbitMQConfig.TEST_ROUTING_KEY, messageBody);

        return Result.success("消息发送成功", messageBody);
    }
}
