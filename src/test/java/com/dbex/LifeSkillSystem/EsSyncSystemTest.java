package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.ContentDocument;
import com.dbex.LifeSkillSystem.repository.ContentRepository;
import com.dbex.LifeSkillSystem.service.ContentService;
import com.dbex.LifeSkillSystem.service.AdminService_new;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class EsSyncSystemTest {

    @Autowired
    private ContentService contentService;

    @Autowired
    private AdminService_new adminServiceNew;

    @Autowired
    private ContentRepository contentRepository;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    // Unicode escapes for Chinese characters to prevent platform compilation encoding issues
    private static final String STATUS_PENDING = "\u5f85\u5ba1\u6838"; // "待审核"
    private static final String STATUS_APPROVED = "\u5df2\u53d1\u5e03"; // "已发布"
    private static final String STATUS_REJECTED = "\u8fdd\u89c4"; // "违规"
    private static final String DECISION_REJECT = "\u62d2\u7edd"; // "拒绝"

    @BeforeEach
    public void setUp() {
        // 确保 ES 中的 life_skill_content 索引被初始化
        IndexOperations indexOps = elasticsearchOperations.indexOps(ContentDocument.class);
        if (!indexOps.exists()) {
            System.out.println("[Test] 初始化创建 Elasticsearch 索引: life_skill_content");
            indexOps.create();
            indexOps.putMapping(indexOps.createMapping(ContentDocument.class));
        }
    }

    @Test
    public void testDatabaseToElasticsearchSyncFlow() throws InterruptedException {
        // 1. 创建一篇文章（此时状态为待审核，由 ContentService.addContent 触发 SAVE 消息同步）
        Content content = new Content();
        content.setUserId(1L);
        content.setTitle("ES\u540c\u6b65\u6d4b\u8bd5\u6587\u7ae0\u6807\u9898"); // "ES同步测试文章标题"
        content.setBody("\u8fd9\u662f\u4e00\u7bc7\u7528\u4e8e\u6d4b\u8bd5 MySQL/OpenGauss \u4e0e Elasticsearch \u6570\u636e\u540c\u6b65\u673a\u5236\u7684\u6587\u7ae0\u6b63\u6587\u5185\u5bb9\u3002"); // "这是一篇用于测试 MySQL/OpenGauss 与 Elasticsearch 数据同步机制的文章正文内容。"
        content.setCategory("\u5bb6\u5c45\u751f\u6d3b"); // "家居生活"
        content.setStatus(STATUS_PENDING);

        System.out.println("[Test] 1. 正在创建文章以测试ES同步...");
        Content saved = contentService.addContent(content);
        assertThat(saved).isNotNull();
        assertThat(saved.getContentId()).isNotNull();
        Long contentId = saved.getContentId();

        // 等待异步消息发送与消费完成（默认5秒）
        System.out.println("[Test] 等待 5 秒让 RabbitMQ 异步消费并同步到 ES...");
        Thread.sleep(5000);

        // 验证 ES 索引中是否已经同步写入此文章
        Optional<ContentDocument> docOpt = contentRepository.findById(contentId);
        assertThat(docOpt.isPresent()).isTrue();
        ContentDocument doc = docOpt.get();
        System.out.println("[Test] 成功在 ES 中查找到同步过来的文档: " + doc);
        assertThat(doc.getTitle()).isEqualTo("ES\u540c\u6b65\u6d4b\u8bd5\u6587\u7ae0\u6807\u9898");
        assertThat(doc.getStatus()).isIn(STATUS_PENDING, STATUS_APPROVED);
        assertThat(doc.getCategory()).isEqualTo("\u5bb6\u5c45\u751f\u6d3b");

        // 2. 修改文章（比如更新标题与正文，使用 updateContent 触发 SAVE 消息同步）
        System.out.println("[Test] 2. 正在修改文章标题与正文...");
        Content contentUpdate = new Content();
        contentUpdate.setTitle("\u66f4\u65b0\u540e\u7684ES\u540c\u6b65\u6d4b\u8bd5\u6587\u7ae0\u6807\u9898"); // "更新后的ES同步测试文章标题"
        contentUpdate.setBody("\u66f4\u65b0\u540e\u7684\u6b63\u6587\u5185\u5bb9\u3002"); // "更新后的正文内容。"
        contentService.updateContent(contentId, contentUpdate);

        // 等待同步
        System.out.println("[Test] 等待 5 秒让修改同步到 ES...");
        Thread.sleep(5000);

        // 验证修改是否更新到 ES
        Optional<ContentDocument> updatedDocOpt = contentRepository.findById(contentId);
        assertThat(updatedDocOpt.isPresent()).isTrue();
        ContentDocument updatedDoc = updatedDocOpt.get();
        System.out.println("[Test] 成功在 ES 中查找到更新后的文档: " + updatedDoc);
        assertThat(updatedDoc.getTitle()).isEqualTo("\u66f4\u65b0\u540e\u7684ES\u540c\u6b65\u6d4b\u8bd5\u6587\u7ae0\u6807\u9898");

        // 3. 管理员执行审核：审核拒绝(违规)...
        System.out.println("[Test] 3. 管理员执行审核：审核拒绝(违规)...");
        adminServiceNew.reviewContent(contentId, DECISION_REJECT, 1L);

        // 等待同步
        System.out.println("[Test] 等待 5 秒让审核状态同步到 ES...");
        Thread.sleep(5000);

        // 验证审核状态同步
        Optional<ContentDocument> reviewedDocOpt = contentRepository.findById(contentId);
        assertThat(reviewedDocOpt.isPresent()).isTrue();
        ContentDocument reviewedDoc = reviewedDocOpt.get();
        System.out.println("[Test] 成功在 ES 中查找到审核通过后的文档: " + reviewedDoc);
        assertThat(reviewedDoc.getStatus()).isEqualTo(STATUS_REJECTED);

        // 4. 管理员物理删除文章（由 adminServiceNew.deleteContent 触发 DELETE 消息，从 ES 中物理删除）
        System.out.println("[Test] 4. 管理员物理删除文章，删除ID: " + contentId);
        adminServiceNew.deleteContent(contentId);

        // 等待同步
        System.out.println("[Test] 等待 5 秒让删除同步到 ES...");
        Thread.sleep(5000);

        // 验证 ES 中已删除该文档
        Optional<ContentDocument> deletedDocOpt = contentRepository.findById(contentId);
        System.out.println("[Test] 删除后查找 ES 文档是否存在: " + deletedDocOpt.isPresent());
        assertThat(deletedDocOpt.isPresent()).isFalse();
        System.out.println("[Test] ES 同步机制的“新增、修改、审核、删除”全链路测试成功！");
    }
}
