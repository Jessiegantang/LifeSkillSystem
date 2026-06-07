package com.dbex.LifeSkillSystem.mq.consumer;

import com.dbex.LifeSkillSystem.Dao.OperationLogDao;
import com.dbex.LifeSkillSystem.entity.OperationLog;
import com.dbex.LifeSkillSystem.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Date;
import java.util.Map;

@Component
public class OperationLogConsumer {

    @Autowired
    private OperationLogDao operationLogDao;

    @RabbitListener(queues = RabbitMQConfig.OPERATION_LOG_QUEUE)
    public void handleOperationLog(Map<String, Object> messageBody, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        System.out.println("[OperationLogConsumer] 收到管理员操作日志消息: " + messageBody);
        try {
            String operator = messageBody.get("operator") != null ? messageBody.get("operator").toString() : "unknown";
            Long timeMillis = messageBody.get("operationTime") != null ? Long.valueOf(messageBody.get("operationTime").toString()) : System.currentTimeMillis();
            String interfacePath = messageBody.get("interfacePath") != null ? messageBody.get("interfacePath").toString() : "";
            String operationType = messageBody.get("operationType") != null ? messageBody.get("operationType").toString() : "";
            String requestParams = messageBody.get("requestParams") != null ? messageBody.get("requestParams").toString() : "";
            String executionResult = messageBody.get("executionResult") != null ? messageBody.get("executionResult").toString() : "";

            OperationLog log = new OperationLog();
            log.setOperator(operator);
            log.setOperationTime(new Date(timeMillis));
            log.setInterfacePath(interfacePath);
            log.setOperationType(operationType);
            log.setRequestParams(requestParams);
            log.setExecutionResult(executionResult);

            // 写入日志表
            operationLogDao.insert(log);
            System.out.println("[OperationLogConsumer] 操作日志写入数据库成功, 操作: " + operationType);

            // 手动确认消息
            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {
            System.err.println("[OperationLogConsumer] 处理操作日志异常: " + e.getMessage());
            try {
                // 拒绝消息并不重回队列
                channel.basicNack(deliveryTag, false, false);
            } catch (IOException ex) {
                System.err.println("[OperationLogConsumer] 拒绝消息异常: " + ex.getMessage());
            }
        }
    }
}
