package com.dbex.LifeSkillSystem.mq.consumer;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.service.ContentService;
import com.dbex.LifeSkillSystem.service.SensitiveWordService;
import com.dbex.LifeSkillSystem.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ContentReviewConsumer {

    @Autowired
    private ContentService contentService;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @RabbitListener(queues = RabbitMQConfig.CONTENT_REVIEW_QUEUE)
    public void handleContentReview(Long contentId, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        System.out.println("[ContentReviewConsumer] 开始审核文章, ID: " + contentId);
        try {
            // 1. 获取文章详情
            Content content = contentService.getContentById(contentId);
            if (content == null) {
                System.out.println("[ContentReviewConsumer] 文章不存在, ID: " + contentId);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // 2. 检查是否确实处于“待审核”状态（防止重复消费或状态已变更）
            if (!"待审核".equals(content.getStatus())) {
                System.out.println("[ContentReviewConsumer] 文章状态不为“待审核”（当前状态: " + content.getStatus() + "）, 忽略审核。ID: " + contentId);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // 3. 执行敏感词检测
            String textToScan = (content.getTitle() != null ? content.getTitle() : "") + " " + (content.getBody() != null ? content.getBody() : "");
            boolean containsSensitive = sensitiveWordService.containsSensitiveWord(textToScan);

            String finalStatus;
            if (containsSensitive) {
                finalStatus = "违规"; // REJECTED
                System.out.println("[ContentReviewConsumer] 文章包含敏感词, 审核拒绝 (REJECTED), ID: " + contentId);
            } else {
                finalStatus = "已发布"; // APPROVED
                System.out.println("[ContentReviewConsumer] 文章未包含敏感词, 审核通过 (APPROVED), ID: " + contentId);
            }

            // 4. 更新数据库状态
            contentService.updateContentStatus(contentId, finalStatus);

            // 5. 手动确认消息
            channel.basicAck(deliveryTag, false);
            System.out.println("[ContentReviewConsumer] 审核完成并已确认消息, ID: " + contentId);

        } catch (Exception e) {
            System.err.println("[ContentReviewConsumer] 审核文章发生异常, ID: " + contentId + ", 异常: " + e.getMessage());
            try {
                // 发生异常拒绝消息，不重回队列，防止死循环
                channel.basicNack(deliveryTag, false, false);
            } catch (IOException ex) {
                System.err.println("[ContentReviewConsumer] 拒绝消息异常, ID: " + contentId + ", 异常: " + ex.getMessage());
            }
        }
    }
}
