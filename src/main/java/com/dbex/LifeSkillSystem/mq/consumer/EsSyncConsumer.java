package com.dbex.LifeSkillSystem.mq.consumer;

import com.dbex.LifeSkillSystem.Dao.ContentDao;
import com.dbex.LifeSkillSystem.entity.ContentDocument;
import com.dbex.LifeSkillSystem.entity.ContentUser_view;
import com.dbex.LifeSkillSystem.mq.message.EsSyncMessage;
import com.dbex.LifeSkillSystem.repository.ContentRepository;
import com.dbex.LifeSkillSystem.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.ZoneId;
import java.util.Date;

@Component
public class EsSyncConsumer {

    @Autowired
    private ContentRepository contentRepository;

    @Autowired
    private ContentDao contentDao;

    @RabbitListener(queues = RabbitMQConfig.ES_SYNC_CONTENT_QUEUE)
    public void handleEsSync(EsSyncMessage message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        System.out.println("[EsSyncConsumer] 收到同步消息: " + message);
        try {
            if (message == null || message.getAction() == null || message.getContentId() == null) {
                System.err.println("[EsSyncConsumer] 消息参数不完整: " + message);
                channel.basicAck(deliveryTag, false);
                return;
            }

            Long contentId = message.getContentId();
            String action = message.getAction();

            if ("SAVE".equalsIgnoreCase(action)) {
                // 查询最新内容
                ContentUser_view view = contentDao.findByConID_con_user_view(contentId);
                if (view == null) {
                    System.out.println("[EsSyncConsumer] 未在数据库中找到文章ID: " + contentId + "，将尝试从ES中删除该文档");
                    if (contentRepository.existsById(contentId)) {
                        contentRepository.deleteById(contentId);
                        System.out.println("[EsSyncConsumer] 已从ES中删除不存在的文章, ID: " + contentId);
                    }
                    channel.basicAck(deliveryTag, false);
                    return;
                }

                // 只有已发布状态的内容才保存到 ES 索引中，非已发布状态的则确保从 ES 中删除
                if (!"已发布".equals(view.getStatus())) {
                    System.out.println("[EsSyncConsumer] 文章ID: " + contentId + " 当前状态为: " + view.getStatus() + "，非'已发布'。不进入ES索引，尝试从ES中删除（如果存在）");
                    if (contentRepository.existsById(contentId)) {
                        contentRepository.deleteById(contentId);
                        System.out.println("[EsSyncConsumer] 已从ES中删除非'已发布'的文章, ID: " + contentId);
                    }
                    channel.basicAck(deliveryTag, false);
                    return;
                }

                // 转换为ContentDocument
                ContentDocument doc = new ContentDocument();
                doc.setContentId(view.getContentId());
                doc.setUserId(view.getUserId());
                doc.setUsername(view.getUsername());
                doc.setTitle(view.getTitle());
                doc.setCategory(view.getCategory());
                doc.setViews(view.getViews());
                doc.setStatus(view.getStatus());

                // preview: 获取正文前200字符
                String body = view.getBody();
                if (body != null) {
                    doc.setPreview(body.length() > 200 ? body.substring(0, 200) : body);
                    doc.setContentLength(body.length());
                } else {
                    doc.setPreview("");
                    doc.setContentLength(0);
                }

                // reviewTime: LocalDateTime -> Date
                if (view.getReview_time() != null) {
                    doc.setReviewTime(Date.from(view.getReview_time().atZone(ZoneId.systemDefault()).toInstant()));
                } else {
                    doc.setReviewTime(null);
                }

                // 保存到ES
                contentRepository.save(doc);
                System.out.println("[EsSyncConsumer] 同步文章到ES成功, ID: " + contentId);

            } else if ("DELETE".equalsIgnoreCase(action)) {
                // 从ES中删除
                if (contentRepository.existsById(contentId)) {
                    contentRepository.deleteById(contentId);
                    System.out.println("[EsSyncConsumer] 从ES中删除文章成功, ID: " + contentId);
                } else {
                    System.out.println("[EsSyncConsumer] ES中不存在文章ID: " + contentId + "，无需删除");
                }
            } else {
                System.err.println("[EsSyncConsumer] 未知的同步动作: " + action);
            }

            // 手动确认
            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {
            System.err.println("[EsSyncConsumer] 处理ES同步消息发生异常: " + e.getMessage());
            e.printStackTrace();
            try {
                // 拒绝消息并不重回队列，防止死循环
                channel.basicNack(deliveryTag, false, false);
            } catch (IOException ex) {
                System.err.println("[EsSyncConsumer] 拒绝消息失败: " + ex.getMessage());
            }
        }
    }
}
