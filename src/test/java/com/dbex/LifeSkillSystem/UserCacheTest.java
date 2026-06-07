package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.Users;
import com.dbex.LifeSkillSystem.service.ContentService;
import com.dbex.LifeSkillSystem.service.UsersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class UserCacheTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private UsersService usersService;

    @Autowired
    private ContentService contentService;

    @Test
    public void testUserInformationAndStatsCaching() {
        Long testUserId = 1L; // 采用系统内置测试用户ID，通常是管理员/第1个用户
        
        // ========== 1. 清理已有测试相关 Key ==========
        Users testUser = usersService.getUserById(testUserId);
        assertThat(testUser).isNotNull();
        String username = testUser.getUsername();

        redisTemplate.delete("user:info:id:" + testUserId);
        redisTemplate.delete("user:info:username:" + username);
        redisTemplate.delete("user:profile:" + testUserId);
        redisTemplate.delete("user:stats:" + testUserId);

        // ========== 2. 测试用户信息缓存与双向回填 ==========
        // 第一次根据ID查：触发数据库并缓存到 ID & Username
        Users userById = usersService.getUserById(testUserId);
        assertThat(userById).isNotNull();
        assertThat(redisTemplate.hasKey("user:info:id:" + testUserId)).isTrue();
        assertThat(redisTemplate.hasKey("user:info:username:" + username)).isTrue();

        // ========== 3. 测试用户主页信息缓存 ==========
        Map<String, Object> profile = usersService.getUserProfile(testUserId);
        assertThat(profile).isNotNull();
        assertThat(profile.get("username")).isEqualTo(username);
        assertThat(redisTemplate.hasKey("user:profile:" + testUserId)).isTrue();

        // ========== 4. 测试修改用户信息清除缓存 ==========
        // 执行修改：重新保存（不改变真实值，只触发update进而清理缓存）
        usersService.updateUserInfo(userById);

        // 验证缓存已被清除
        assertThat(redisTemplate.hasKey("user:info:id:" + testUserId)).isFalse();
        assertThat(redisTemplate.hasKey("user:info:username:" + username)).isFalse();
        assertThat(redisTemplate.hasKey("user:profile:" + testUserId)).isFalse();

        // ========== 5. 测试用户统计信息缓存与失效 ==========
        // 第一次查询：触发回填
        Map<String, Object> stats1 = contentService.getUserContentStats(testUserId);
        assertThat(stats1).isNotNull();
        assertThat(redisTemplate.hasKey("user:stats:" + testUserId)).isTrue();

        // 获取用户写过的一个帖子并增加浏览量 (触发缓存清空)
        List<Content> userContents = contentService.getContentsByUserId(testUserId);
        if (!userContents.isEmpty()) {
            Content post = userContents.get(0);
            
            // 确保该内容状态为"已发布"，否则 incrementViews 不会清除缓存
            if (!"已发布".equals(post.getStatus())) {
                contentService.updateContentStatus(post.getContentId(), "已发布");
            }
            
            // 触发浏览量自增
            contentService.incrementViews(post.getContentId());

            // 验证用户统计缓存已被清空
            assertThat(redisTemplate.hasKey("user:stats:" + testUserId)).isFalse();
        }
    }
}
