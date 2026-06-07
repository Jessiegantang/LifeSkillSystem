package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.controller.HomeController;
import com.dbex.LifeSkillSystem.entity.Announcement;
import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.service.AnnouncementService;
import com.dbex.LifeSkillSystem.service.ContentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class HomepageCacheTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private HomeController homeController;

    @Autowired
    private ContentService contentService;

    @Autowired
    private AnnouncementService announcementService;

    @Test
    public void testHomepageAndAnnouncementCaching() {
        // ========== 1. 清理已有测试相关 Key ==========
        redisTemplate.delete("home:categories");
        redisTemplate.delete("home:hot_contents:美食烹饪");
        redisTemplate.delete("home:category_stats:美食烹饪");
        redisTemplate.delete("announcement:active");

        // ========== 2. 测试首页缓存与回填 ==========
        Model model = new ConcurrentModel();
        String viewName = homeController.indexPage(model);
        assertThat(viewName).isEqualTo("index");

        // 验证缓存回填是否存在
        Boolean hasCategories = redisTemplate.hasKey("home:categories");
        assertThat(hasCategories).isTrue();

        Boolean hasHotContents = redisTemplate.hasKey("home:hot_contents:美食烹饪");
        assertThat(hasHotContents).isTrue();

        Boolean hasStats = redisTemplate.hasKey("home:category_stats:美食烹饪");
        assertThat(hasStats).isTrue();

        // ========== 3. 测试内容更新时清除分类缓存 ==========
        List<Content> contents = contentService.getPublishedContentsByCategory("美食烹饪");
        if (!contents.isEmpty()) {
            Content target = contents.get(0);
            
            // 验证在修改前缓存存在
            assertThat(redisTemplate.hasKey("home:hot_contents:美食烹饪")).isTrue();

            // 修改该内容浏览量 (触发缓存清除)
            contentService.incrementViews(target.getContentId());

            // 验证对应的分类缓存已被删除
            assertThat(redisTemplate.hasKey("home:hot_contents:美食烹饪")).isFalse();
            assertThat(redisTemplate.hasKey("home:category_stats:美食烹饪")).isFalse();
        }

        // ========== 4. 测试活跃公告列表 Cache Aside ==========
        // 第一次查询：触发数据库加载并缓存
        List<Announcement> activeAnnouncements1 = announcementService.getActiveAnnouncements();
        assertThat(redisTemplate.hasKey("announcement:active")).isTrue();

        // 创建新公告（触发缓存清除）
        Announcement newAnnouncement = new Announcement();
        newAnnouncement.setTitle("测试公告-缓存测试");
        newAnnouncement.setBody("内容...");
        newAnnouncement.setType("系统公告");
        newAnnouncement.setStatus("发布中");
        Announcement created = announcementService.createAnnouncement(newAnnouncement);

        try {
            // 验证缓存已清除
            assertThat(redisTemplate.hasKey("announcement:active")).isFalse();

            // 再次查询：会回填缓存
            List<Announcement> activeAnnouncements2 = announcementService.getActiveAnnouncements();
            assertThat(redisTemplate.hasKey("announcement:active")).isTrue();

            // 验证列表中包含了新创建的公告
            boolean containsNew = activeAnnouncements2.stream()
                    .anyMatch(a -> a.getAnnouncementId().equals(created.getAnnouncementId()));
            assertThat(containsNew).isTrue();
        } finally {
            // 清理测试用的公告数据
            if (created != null && created.getAnnouncementId() != null) {
                announcementService.deleteAnnouncement(created.getAnnouncementId());
                // 再次清缓存以防污染
                redisTemplate.delete("announcement:active");
            }
        }
    }
}
