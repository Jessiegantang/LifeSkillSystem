package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.Notification;
import com.dbex.LifeSkillSystem.entity.SensitiveWord;
import com.dbex.LifeSkillSystem.service.ContentService;
import com.dbex.LifeSkillSystem.service.NotificationService;
import com.dbex.LifeSkillSystem.service.SensitiveWordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class NotificationSystemTest {

    @Autowired
    private ContentService contentService;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Autowired
    private NotificationService notificationService;

    @Test
    public void testNotificationFlowAndStatusManagement() throws InterruptedException {
        Long testUserId = 1L;

        // 获取测试开始前未读通知总数
        int initialUnreadCount = notificationService.getUnreadCount(testUserId);
        System.out.println("[Test] 初始未读通知数量: " + initialUnreadCount);

        // ========== 1. 测试正常文章审核通过触发通知 ==========
        Content cleanContent = new Content();
        cleanContent.setUserId(testUserId);
        cleanContent.setTitle("西红柿炒鸡蛋秘籍");
        cleanContent.setBody("西红柿炒鸡蛋，一定要先炒蛋，盛出来再炒西红柿...");
        cleanContent.setCategory("美食烹饪");
        cleanContent.setStatus("待审核");

        System.out.println("[Test] 正在创建正常文章以触发通知...");
        Content savedClean = contentService.addContent(cleanContent);
        assertThat(savedClean).isNotNull();

        // 等待异步审核以及异步通知消费者处理完毕 (审核 + 通知发送/消费)
        System.out.println("[Test] 等待 5 秒让 RabbitMQ 双重异步处理 (审核 + 通知)...");
        Thread.sleep(5000);

        // 验证文章已发布
        Content auditedClean = contentService.getContentById(savedClean.getContentId());
        assertThat(auditedClean.getStatus()).isEqualTo("已发布");

        // 验证新通知已落库
        List<Notification> notifications = notificationService.getNotificationsByUserId(testUserId);
        assertThat(notifications).isNotEmpty();

        // 找到我们刚才那篇文章关联的通知
        Notification cleanAuditNotification = notifications.stream()
                .filter(n -> savedClean.getContentId().equals(n.getContentId()))
                .findFirst()
                .orElse(null);

        assertThat(cleanAuditNotification).isNotNull();
        assertThat(cleanAuditNotification.getTitle()).isEqualTo("您的文章已通过审核");
        assertThat(cleanAuditNotification.getIsRead()).isEqualTo(0); // 默认为未读
        System.out.println("[Test] 审核通过通知已找到: " + cleanAuditNotification.getMessage());

        // ========== 2. 测试违规文章审核拦截触发通知 ==========
        String bannedWord = "测试政治性敏感非法词";
        SensitiveWord sensitiveWord = new SensitiveWord();
        sensitiveWord.setWord(bannedWord);
        sensitiveWord.setWordType("政治");
        sensitiveWord.setStatus("启用");
        sensitiveWordService.addSensitiveWord(sensitiveWord);

        Content flaggedContent = new Content();
        flaggedContent.setUserId(testUserId);
        flaggedContent.setTitle("危险技巧分享");
        flaggedContent.setBody("这里面包含一个违规的内容：" + bannedWord);
        flaggedContent.setCategory("家居生活");
        flaggedContent.setStatus("待审核");

        System.out.println("[Test] 正在创建敏感违规文章以触发通知...");
        Content savedFlagged = contentService.addContent(flaggedContent);
        assertThat(savedFlagged).isNotNull();

        System.out.println("[Test] 等待 5 秒让 RabbitMQ 异步处理...");
        Thread.sleep(5000);

        // 验证文章已违规
        Content auditedFlagged = contentService.getContentById(savedFlagged.getContentId());
        assertThat(auditedFlagged.getStatus()).isEqualTo("违规");

        // 验证违规通知已落库
        notifications = notificationService.getNotificationsByUserId(testUserId);
        System.out.println("[Test] 数据库中的通知列表: " + notifications);
        Notification flaggedAuditNotification = notifications.stream()
                .filter(n -> savedFlagged.getContentId().equals(n.getContentId()))
                .findFirst()
                .orElse(null);

        assertThat(flaggedAuditNotification).isNotNull();
        assertThat(flaggedAuditNotification.getTitle()).isEqualTo("您的文章未通过审核");
        assertThat(flaggedAuditNotification.getIsRead()).isEqualTo(0);
        System.out.println("[Test] 审核拒绝通知已找到: " + flaggedAuditNotification.getMessage());

        // ========== 3. 测试未读状态管理与已读接口 ==========
        int unreadCountAfterTwoAudits = notificationService.getUnreadCount(testUserId);
        assertThat(unreadCountAfterTwoAudits).isEqualTo(initialUnreadCount + 2);
        System.out.println("[Test] 新增两封通知后未读数量: " + unreadCountAfterTwoAudits);

        // 3.1 标记其中一封为已读
        boolean markSuccess = notificationService.markAsRead(cleanAuditNotification.getNotificationId(), testUserId);
        assertThat(markSuccess).isTrue();

        int unreadCountAfterOneRead = notificationService.getUnreadCount(testUserId);
        assertThat(unreadCountAfterOneRead).isEqualTo(unreadCountAfterTwoAudits - 1);
        System.out.println("[Test] 标记一封已读后未读数量: " + unreadCountAfterOneRead);

        // 3.2 一键全部已读
        boolean markAllSuccess = notificationService.markAllAsRead(testUserId);
        assertThat(markAllSuccess).isTrue();

        int finalUnreadCount = notificationService.getUnreadCount(testUserId);
        assertThat(finalUnreadCount).isEqualTo(0);
        System.out.println("[Test] 一键全部已读后未读数量成功归零！");
    }
}
