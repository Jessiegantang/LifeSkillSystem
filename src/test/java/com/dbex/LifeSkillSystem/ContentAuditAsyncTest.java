package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.SensitiveWord;
import com.dbex.LifeSkillSystem.service.ContentService;
import com.dbex.LifeSkillSystem.service.SensitiveWordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class ContentAuditAsyncTest {

    @Autowired
    private ContentService contentService;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Test
    public void testContentAuditAsync() throws InterruptedException {
        // 1. 创建普通文章（无敏感词）
        Content normalContent = new Content();
        normalContent.setUserId(1L);
        normalContent.setTitle("户外生存技能");
        normalContent.setBody("今天分享一些野外宿营的搭建技巧。");
        normalContent.setCategory("交通出行");
        normalContent.setStatus("待审核");

        System.out.println("[Test] 正在创建普通文章...");
        Content savedNormal = contentService.addContent(normalContent);
        assertThat(savedNormal).isNotNull();
        assertThat(savedNormal.getContentId()).isNotNull();

        // 等待异步审核完成
        System.out.println("[Test] 等待 3 秒让 RabbitMQ 异步消费者处理...");
        Thread.sleep(3000);

        // 重新加载文章
        Content auditedNormal = contentService.getContentById(savedNormal.getContentId());
        System.out.println("[Test] 审核后的普通文章状态: " + auditedNormal.getStatus());
        assertThat(auditedNormal.getStatus()).isEqualTo("已发布");

        // 2. 创建包含敏感词的文章
        // 确保系统中存在对应的敏感词
        String forbiddenWord = "违法禁止测试敏感词";
        SensitiveWord word = new SensitiveWord();
        word.setWord(forbiddenWord);
        word.setWordType("政治");
        word.setStatus("启用");
        sensitiveWordService.addSensitiveWord(word);

        Content sensitiveContent = new Content();
        sensitiveContent.setUserId(1L);
        sensitiveContent.setTitle("如何掌握特殊技能");
        sensitiveContent.setBody("这段文字里面包含 " + forbiddenWord + " 的内容。");
        sensitiveContent.setCategory("家居生活");
        sensitiveContent.setStatus("待审核");

        System.out.println("[Test] 正在创建包含敏感词的文章...");
        Content savedSensitive = contentService.addContent(sensitiveContent);
        assertThat(savedSensitive).isNotNull();

        // 等待异步审核完成
        System.out.println("[Test] 等待 3 秒让 RabbitMQ 异步消费者处理...");
        Thread.sleep(3000);

        // 重新加载文章
        Content auditedSensitive = contentService.getContentById(savedSensitive.getContentId());
        System.out.println("[Test] 审核后的敏感文章状态: " + auditedSensitive.getStatus());
        assertThat(auditedSensitive.getStatus()).isEqualTo("违规");
    }
}
