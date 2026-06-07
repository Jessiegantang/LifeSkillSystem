package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.Dao.ContentDao;
import com.dbex.LifeSkillSystem.controller.LeaderboardController;
import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.service.AdminService_new;
import com.dbex.LifeSkillSystem.service.ContentService;
import com.dbex.LifeSkillSystem.service.LeaderboardService;
import com.dbex.LifeSkillSystem.common.Result;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class LeaderboardTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private LeaderboardService leaderboardService;

    @Autowired
    private LeaderboardController leaderboardController;

    @Autowired
    private ContentService contentService;

    @Autowired
    private AdminService_new adminService;

    @Autowired
    private ContentDao contentDao;

    @Test
    public void testLeaderboardFunctionality() {
        String contentKey = "content:leaderboard";
        String authorKey = "author:leaderboard";

        // ========== 1. 清理缓存，触发惰性加载 ==========
        redisTemplate.delete(contentKey);
        redisTemplate.delete(authorKey);

        // 验证未初始化时，缓存不存在
        assertThat(redisTemplate.hasKey(contentKey)).isFalse();

        // 触发查询，此时应自动初始化
        List<Map<String, Object>> topContents = leaderboardService.getHotContentsTop10();
        assertThat(topContents).isNotNull();
        assertThat(redisTemplate.hasKey(contentKey)).isTrue();
        assertThat(redisTemplate.hasKey(authorKey)).isTrue();

        // ========== 2. 测试浏览量增量更新同步 ==========
        Long targetContentId = 1L; // 假设 ID 为 1 的文章存在且状态是已发布
        Content initialContent = contentService.getContentById(targetContentId);
        assertThat(initialContent).isNotNull();
        Long authorId = initialContent.getUserId();

        Double scoreBefore = redisTemplate.opsForZSet().score(contentKey, String.valueOf(targetContentId));
        Double authorScoreBefore = redisTemplate.opsForZSet().score(authorKey, String.valueOf(authorId));

        // 模拟详情页增加浏览量
        contentService.incrementViews(targetContentId);

        Double scoreAfter = redisTemplate.opsForZSet().score(contentKey, String.valueOf(targetContentId));
        Double authorScoreAfter = redisTemplate.opsForZSet().score(authorKey, String.valueOf(authorId));

        assertThat(scoreAfter).isEqualTo(scoreBefore + 1.0);
        assertThat(authorScoreAfter).isEqualTo(authorScoreBefore + 1.0);

        // ========== 3. 测试文章状态变更同步 ==========
        // 创建一个临时草稿文章
        Content tempContent = new Content();
        tempContent.setUserId(authorId);
        tempContent.setTitle("临时测试排行榜文章");
        tempContent.setBody("内容正文");
        tempContent.setCategory("美食烹饪");
        tempContent.setViews(200);
        tempContent.setStatus("草稿");
        tempContent.setReviewTime(new Date());

        contentDao.insert(tempContent);
        Long tempContentId = tempContent.getContentId();
        assertThat(tempContentId).isNotNull();

        // 状态为草稿时，不应在文章排行榜中
        assertThat(redisTemplate.opsForZSet().score(contentKey, String.valueOf(tempContentId))).isNull();

        // 更新状态为已发布（相当于审核通过）
        contentService.updateContentStatus(tempContentId, "已发布");

        // 验证文章已进入排行榜，且分数为其 views (200)
        Double tempScore = redisTemplate.opsForZSet().score(contentKey, String.valueOf(tempContentId));
        assertThat(tempScore).isEqualTo(200.0);

        // 再次修改为“违规”状态（测试下架）
        adminService.reviewContent(tempContentId, "违规", 1L); // adminId 设为 1L

        // 验证违规下架后，已从文章排行榜移除
        assertThat(redisTemplate.opsForZSet().score(contentKey, String.valueOf(tempContentId))).isNull();

        // ========== 4. 测试文章删除同步 ==========
        // 先设回“已发布”以方便测试删除时的分数值移除
        contentService.updateContentStatus(tempContentId, "已发布");
        assertThat(redisTemplate.opsForZSet().score(contentKey, String.valueOf(tempContentId))).isNotNull();

        Double authorScoreWithTemp = redisTemplate.opsForZSet().score(authorKey, String.valueOf(authorId));

        // 调用后台删除内容
        boolean deleteSuccess = adminService.deleteContent(tempContentId);
        assertThat(deleteSuccess).isTrue();

        // 验证删除后文章移出排行榜，且作者被扣减 200 浏览量分
        assertThat(redisTemplate.opsForZSet().score(contentKey, String.valueOf(tempContentId))).isNull();
        Double authorScoreAfterDelete = redisTemplate.opsForZSet().score(authorKey, String.valueOf(authorId));
        assertThat(authorScoreAfterDelete).isEqualTo(authorScoreWithTemp - 200.0);

        // ========== 5. 测试控制器层 API 获取 TOP 10 结果 ==========
        Result<?> contentsResult = leaderboardController.getHotContents();
        assertThat(contentsResult.getCode()).isEqualTo(200);
        List<Map<String, Object>> contentsData = (List<Map<String, Object>>) contentsResult.getData();
        assertThat(contentsData.size()).isLessThanOrEqualTo(10);

        Result<?> authorsResult = leaderboardController.getHotAuthors();
        assertThat(authorsResult.getCode()).isEqualTo(200);
        List<Map<String, Object>> authorsData = (List<Map<String, Object>>) authorsResult.getData();
        assertThat(authorsData.size()).isLessThanOrEqualTo(10);
    }
}
