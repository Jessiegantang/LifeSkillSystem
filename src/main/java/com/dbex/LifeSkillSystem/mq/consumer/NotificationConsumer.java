package com.dbex.LifeSkillSystem.mq.consumer;

import com.dbex.LifeSkillSystem.entity.Notification;
import com.dbex.LifeSkillSystem.service.NotificationService;
import com.dbex.LifeSkillSystem.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
public class NotificationConsumer {

    @Autowired
    private NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleNotification(Map<String, Object> messageBody, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        System.out.println("[NotificationConsumer] 收到通知消息: " + messageBody);
        try {
            //从messageBody解析数据
            Long userId = Long.valueOf(messageBody.get("userId").toString());
            Long contentId = messageBody.get("contentId") != null ? Long.valueOf(messageBody.get("contentId").toString()) : null;
            String type = messageBody.get("type").toString();
            String title = messageBody.get("title").toString();
            String message = messageBody.get("message").toString();
            //构建Notification实体类对象
            Notification notification = new Notification();
            notification.setUserId(userId);
            notification.setContentId(contentId);
            notification.setType(type);
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setIsRead(0);

            // 写入通知表
            notificationService.createNotification(notification);
            System.out.println("[NotificationConsumer] 通知写入成功, 用户ID: " + userId + ", 标题: " + title);

            // 手动确认消息
            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {
            System.err.println("[NotificationConsumer] 处理通知消息发生异常: " + e.getMessage());
            try {
                // 拒绝消息并不重回队列
                channel.basicNack(deliveryTag, false, false);
            } catch (IOException ex) {
                System.err.println("[NotificationConsumer] 拒绝消息异常: " + ex.getMessage());
            }
        }
    }
}
