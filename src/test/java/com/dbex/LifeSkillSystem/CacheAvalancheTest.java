package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.controller.HomeController;
import com.dbex.LifeSkillSystem.entity.Users;
import com.dbex.LifeSkillSystem.service.UsersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class CacheAvalancheTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private UsersService usersService;

    @Autowired
    private HomeController homeController;

    @Test
    public void testUserCacheTtlRandomization() {
        Long testUserId = 1L;
        String userKey = "user:info:id:" + testUserId;
        String usernameKey;

        // 获取用户名用于清理
        Users testUser = usersService.getUserById(testUserId);
        assertThat(testUser).isNotNull();
        String username = testUser.getUsername();
        usernameKey = "user:info:username:" + username;

        // ========== 1. 测试用户详情缓存 TTL 随机化 ==========
        Set<Long> ttls = new HashSet<>();

        for (int i = 0; i < 5; i++) {
            // 清理缓存
            redisTemplate.delete(userKey);
            redisTemplate.delete(usernameKey);

            // 触发重建
            usersService.getUserById(testUserId);

            // 获取剩余 TTL（单位：秒）
            Long ttl = redisTemplate.getExpire(userKey);
            assertThat(ttl).isNotNull();
            // 正常过期时间为 3600 秒 + 随机 0-600 秒，允许有轻微的网络和处理时差扣减，范围定在 [3590, 4205]
            assertThat(ttl).isBetween(3590L, 4205L);
            ttls.add(ttl);
        }

        // 验证由于随机偏差存在，获取的 TTL 并不完全相同（多次生成应产生至少两种不同的 TTL，降低同生同死概率）
        assertThat(ttls.size()).isGreaterThanOrEqualTo(2);
    }

    @Test
    public void testHomepageCategoryTtlRandomization() {
        String category = "美食烹饪";
        String hotContentsKey = "home:hot_contents:" + category;
        String statsKey = "home:category_stats:" + category;

        // ========== 2. 测试首页分类热门内容缓存 TTL 随机化 ==========
        Set<Long> ttls = new HashSet<>();

        for (int i = 0; i < 5; i++) {
            // 清理缓存
            redisTemplate.delete(hotContentsKey);
            redisTemplate.delete(statsKey);

            // 调用首页控制器触发重建
            Model model = new ConcurrentModel();
            homeController.indexPage(model);

            // 获取剩余 TTL
            Long ttl = redisTemplate.getExpire(hotContentsKey);
            assertThat(ttl).isNotNull();
            // 正常过期时间为 600 秒 + 随机 0-180 秒，范围定在 [590, 785]
            assertThat(ttl).isBetween(590L, 785L);
            ttls.add(ttl);
        }

        // 验证有随机偏差
        assertThat(ttls.size()).isGreaterThanOrEqualTo(2);
    }
}
