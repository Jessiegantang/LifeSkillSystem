package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.entity.ContentDocument;
import com.dbex.LifeSkillSystem.repository.ContentRepository;
import com.dbex.LifeSkillSystem.service.SearchService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class EsSearchSystemTest {

    @Autowired
    private SearchService searchService;

    @Autowired
    private ContentRepository contentRepository;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    // Test IDs to prevent colliding with existing records
    private static final Long TEST_ID_1 = 9001L;
    private static final Long TEST_ID_2 = 9002L;
    private static final Long TEST_ID_3 = 9003L;
    private static final Long TEST_ID_4 = 9004L;

    private static final String STATUS_APPROVED = "\u5df2\u53d1\u5e03"; // "已发布"
    private static final String STATUS_PENDING = "\u5f85\u5ba1\u6838"; // "待审核"

    @BeforeEach
    public void setUp() throws InterruptedException {
        // 1. Ensure Index exists
        IndexOperations indexOps = elasticsearchOperations.indexOps(ContentDocument.class);
        if (!indexOps.exists()) {
            indexOps.create();
            indexOps.putMapping(indexOps.createMapping(ContentDocument.class));
        }

        long now = System.currentTimeMillis();

        // 2. Insert test documents
        ContentDocument doc1 = new ContentDocument(
                TEST_ID_1,
                101L,
                "author1",
                "\u5982\u4f55\u57285\u5206\u949f\u5185\u716e\u51fa\u5b8c\u7f8e\u7684\u6e29\u6cc9\u86cb", // "如何在5分钟内煮出完美的温泉蛋"
                "\u716e\u6e29\u6cc9\u86cb\u662f\u4e00\u95e8\u827a\u672f\u3002\u901a\u8fc7\u63a7\u5236\u6c34\u6e29\u548c\u65f6\u95f4\uff0c\u4f60\u53ef\u4ee5\u716e\u51fa\u5b8c\u7f8e\u7684\u6d41\u5fc5\u86cb\u9ec4\u3002", // "煮温泉蛋是一门艺术。通过控制水温 and 时间，你可以煮出完美的流心蛋黄。"
                "\u7f8e\u98df\u70f9\u996a", // "美食烹饪"
                100,
                200,
                new Date(now - 3600_000), // 1 hour ago
                STATUS_APPROVED
        );

        ContentDocument doc2 = new ContentDocument(
                TEST_ID_2,
                102L,
                "author2",
                "\u5982\u4f55\u5feb\u901f\u6e05\u6d17\u7a7a\u8c03\u6ee4\u7f51", // "如何快速清洗空调滤网"
                "\u590f\u5929\u5230\u4e86\uff0c\u7a7a\u8c03\u543d\u51fa\u6765\u7684\u98ce\u6709\u5f02\u5473\uff1f\u8fd9\u6785\u6709\u53ef\u80fd\u662f\u7a7a\u8c03\u6ee4\u7f51\u79ef\u5c18\u8fc7\u591a\u5bfc\u81f4\u7684\u3002", // "夏天到了，空调吹出来的风有异味？这极有可能是空调滤网积尘过多导致的。"
                "\u5bb6\u5c45\u751f\u6d3b", // "家居生活"
                500,
                150,
                new Date(now - 7200_000), // 2 hours ago
                STATUS_APPROVED
        );

        ContentDocument doc3 = new ContentDocument(
                TEST_ID_3,
                103L,
                "author3",
                "5\u5206\u949f\u5b66\u4f1a\u529e\u516c\u5ba4\u62c9\u4f38\u64cd", // "5分钟学会办公室拉伸操"
                "\u957f\u65f6\u95f4\u9762\u5bf9\u7535\u8111\uff0c\u8116\u5b50\u548c\u80a9\u8180\u9178\u75db\uff1f\u8fd9\u5957\u62c9\u4f38\u64cd\u53ea\u9700\u89815\u5206\u949f\u624d\u80fd\u5e2e\u4f60\u653e\u677e\u8eab\u4f53\u3002", // "长时间面对电脑，脖子和肩膀酸痛？这套拉伸操只需要5分钟就能帮你放松身体。"
                "\u5065\u5eb7\u517b\u751f", // "健康养生"
                300,
                250,
                new Date(now), // Just now
                STATUS_APPROVED
        );

        ContentDocument doc4 = new ContentDocument(
                TEST_ID_4,
                104L,
                "author4",
                "\u672a\u901a\u8fc7\u5ba1\u6838\u7684\u6587\u7ae0", // "未通过审核的文章"
                "\u8fd9\u662f\u4e00\u7bc7\u5f85\u5ba1\u6838\u7684\u6587\u7ae0\u3002", // "这是一篇待审核的文章。"
                "\u6570\u7801\u79d1\u6280", // "数码科技"
                10,
                80,
                null,
                STATUS_PENDING
        );

        contentRepository.saveAll(List.of(doc1, doc2, doc3, doc4));

        // Refresh the index or wait to make documents immediately searchable
        try {
            indexOps.refresh();
            System.out.println("[Test Setup] 成功向 ES 中写入测试文档并刷新索引");
        } catch (Exception e) {
            System.out.println("[Test Setup] 刷新索引失败，等待2秒作为补偿: " + e.getMessage());
            Thread.sleep(2000);
        }
    }

    @AfterEach
    public void tearDown() {
        contentRepository.deleteAllById(List.of(TEST_ID_1, TEST_ID_2, TEST_ID_3, TEST_ID_4));
        System.out.println("[Test Teardown] 成功从 ES 中清理测试文档");
    }

    @Test
    public void testFullTextSearchLogic() {
        // Print all docs in ES to debug
        System.out.println("[Test Debug] Print all docs in ES using findAll():");
        contentRepository.findAll().forEach(d -> System.out.println("  " + d));

        System.out.println("[Test Debug] Print docs using findByStatus(STATUS_APPROVED):");
        List<ContentDocument> approvedList = contentRepository.findByStatus(STATUS_APPROVED);
        approvedList.forEach(d -> System.out.println("  Approved: " + d));

        // 1. 全文检索关键字 "5分钟"，应能召回 doc1 和 doc3
        Page<ContentDocument> page = searchService.searchContent("5\u5206\u949f", "", "relevance", 1, 10);
        assertThat(page.getContent()).hasSize(2);
        List<Long> ids = page.getContent().stream().map(ContentDocument::getContentId).toList();
        assertThat(ids).contains(TEST_ID_1, TEST_ID_3);

        // Verify highlight tags are present
        for (ContentDocument doc : page.getContent()) {
            System.out.println("[Test Debug] Highlighted Title: " + doc.getTitle());
            System.out.println("[Test Debug] Highlighted Preview: " + doc.getPreview());
            assertThat(doc.getTitle()).contains("<em>").contains("</em>");
        }
        System.out.println("[Test] 关键词全文检索及高亮标签校验成功！");

        // 2. 结合分类过滤检索："5分钟" 并在分类为 "美食烹饪" 下
        Page<ContentDocument> pageFilter = searchService.searchContent("5\u5206\u949f", "\u7f8e\u98df\u70f9\u996a", "relevance", 1, 10);
        assertThat(pageFilter.getContent()).hasSize(1);
        assertThat(pageFilter.getContent().get(0).getContentId()).isEqualTo(TEST_ID_1);
        System.out.println("[Test] 分类过滤检索校验成功！");

        // 3. 隔离未审核文章：检索 "文章"（对应 doc4 的标题）或 "待审核"，应搜不到记录（doc4 status为"待审核"）
        Page<ContentDocument> pagePending = searchService.searchContent("\u5f85\u5ba1\u6838", "", "relevance", 1, 10);
        List<Long> pendingIds = pagePending.getContent().stream().map(ContentDocument::getContentId).toList();
        assertThat(pendingIds).doesNotContain(TEST_ID_4);
        System.out.println("[Test] 待审核/违规文章隔离检索校验成功！");

        // 4. 排序：最新发布 (newest) 应排在前面的是最新写入 of (doc3 > doc1 > doc2)
        Page<ContentDocument> pageNewest = searchService.searchContent("", "", "newest", 1, 100);
        List<Long> newestIds = pageNewest.getContent().stream().map(ContentDocument::getContentId).toList();
        // 检查测试ID of the relative order
        int index3 = newestIds.indexOf(TEST_ID_3);
        int index1 = newestIds.indexOf(TEST_ID_1);
        int index2 = newestIds.indexOf(TEST_ID_2);
        assertThat(index3).isGreaterThan(-1);
        assertThat(index1).isGreaterThan(-1);
        assertThat(index2).isGreaterThan(-1);
        assertThat(index3).isLessThan(index1);
        assertThat(index1).isLessThan(index2);
        System.out.println("[Test] 最新发布时间降序排序校验成功！");

        // 5. 排序：最多浏览 (popular) 应排在前面的是浏览量最高的 (doc2 [500] > doc3 [300] > doc1 [100])
        Page<ContentDocument> pagePopular = searchService.searchContent("", "", "popular", 1, 100);
        List<Long> popularIds = pagePopular.getContent().stream().map(ContentDocument::getContentId).toList();
        int popIndex2 = popularIds.indexOf(TEST_ID_2);
        int popIndex3 = popularIds.indexOf(TEST_ID_3);
        int popIndex1 = popularIds.indexOf(TEST_ID_1);
        assertThat(popIndex2).isGreaterThan(-1);
        assertThat(popIndex3).isGreaterThan(-1);
        assertThat(popIndex1).isGreaterThan(-1);
        assertThat(popIndex2).isLessThan(popIndex3);
        assertThat(popIndex3).isLessThan(popIndex1);
        System.out.println("[Test] 最多浏览量降序排序校验成功！");

        // 6. 分页：每页2条，第一页
        Page<ContentDocument> page1 = searchService.searchContent("", "", "popular", 1, 2);
        assertThat(page1.getContent()).hasSize(2);
        assertThat(page1.getTotalElements()).isGreaterThanOrEqualTo(3L); // 至少有我们的3篇测试文章
        System.out.println("[Test] 分页检索校验成功！");
    }

    @Test
    public void testSearchSuggestions() {
        // 1. 匹配前缀 "5分钟"，期望包含 "5分钟学会办公室拉伸操"
        List<String> suggestions1 = searchService.getSuggestions("5\u5206\u949f"); // "5分钟"
        assertThat(suggestions1).isNotEmpty();
        assertThat(suggestions1.get(0)).contains("5\u5206\u949f");
        
        // 2. 匹配前缀 "如何"，期望包含 "如何在5分钟内煮出完美的温泉蛋" 和 "如何快速清洗空调滤网"
        List<String> suggestions2 = searchService.getSuggestions("\u5982\u4f55"); // "如何"
        assertThat(suggestions2).hasSizeGreaterThanOrEqualTo(2);
        assertThat(suggestions2).contains(
                "\u5982\u4f55\u57285\u5206\u949f\u5185\u716e\u51fa\u5b8c\u7f8e\u7684\u6e29\u6cc9\u86cb",
                "\u5982\u4f55\u5feb\u901f\u6e05\u6d17\u7a7a\u8c03\u6ee4\u7f51"
        );

        // 3. 待审核的文章标题 ("未通过审核的文章") 不应该出现在建议列表中，因为其状态是 "待审核"
        List<String> suggestionsPending = searchService.getSuggestions("\u672a\u901a\u8fc7"); // "未通过"
        assertThat(suggestionsPending).isEmpty();
        
        // 4. 输入空值情况
        List<String> emptySuggestions = searchService.getSuggestions("   ");
        assertThat(emptySuggestions).isEmpty();
        
        System.out.println("[Test] 搜索建议（Autocomplete）功能单元测试校验成功！");
    }
}
