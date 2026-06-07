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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class CacheBreakdownTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private HomeController homeController;

    @Autowired
    private UsersService usersService;

    @Test
    public void testHomepageCategoryLockOnCacheBreakdown() throws InterruptedException {
        String category = "美食烹饪";
        String hotContentsKey = "home:hot_contents:" + category;
        String statsKey = "home:category_stats:" + category;
        String lockKey = "lock:home:category:" + category;

        // 1. 清理缓存和互斥锁
        redisTemplate.delete(hotContentsKey);
        redisTemplate.delete(statsKey);
        redisTemplate.delete(lockKey);

        // 2. 模拟高并发查询首页数据
        int threadCount = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(threadCount);
        
        List<Future<String>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            futures.add(executorService.submit(() -> {
                try {
                    startLatch.await(); // 等待所有线程准备就绪，一并出发
                    Model model = new ConcurrentModel();
                    return homeController.indexPage(model);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }

        startLatch.countDown(); // 唤醒所有并发线程
        endLatch.await(5, TimeUnit.SECONDS); // 等待最多 5 秒让其执行完毕

        // 验证执行结果
        for (Future<String> future : futures) {
            try {
                String viewName = future.get();
                assertThat(viewName).isEqualTo("index"); // 所有线程均正常返回 "index" 视图
            } catch (ExecutionException e) {
                e.printStackTrace();
                assertThat(e).isNull(); // 没有任何报错
            }
        }

        // 验证缓存已被重新回填
        assertThat(redisTemplate.hasKey(hotContentsKey)).isTrue();
        assertThat(redisTemplate.hasKey(statsKey)).isTrue();

        executorService.shutdown();
    }

    @Test
    public void testUserByIdLockOnCacheBreakdown() throws InterruptedException {
        Long testUserId = 1L;
        String userKey = "user:info:id:" + testUserId;
        String lockKey = "lock:user:id:" + testUserId;

        // 获取用户名用于清理
        Users testUser = usersService.getUserById(testUserId);
        assertThat(testUser).isNotNull();
        String username = testUser.getUsername();
        String usernameKey = "user:info:username:" + username;

        // 1. 清理缓存和互斥锁
        redisTemplate.delete(userKey);
        redisTemplate.delete(usernameKey);
        redisTemplate.delete(lockKey);

        // 2. 模拟高并发查询用户
        int threadCount = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        
        List<Future<Users>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            futures.add(executorService.submit(() -> {
                try {
                    startLatch.await(); // 同时并发
                    return usersService.getUserById(testUserId);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }

        startLatch.countDown(); // 触发

        // 验证所有线程均成功拿到正确用户对象
        for (Future<Users> future : futures) {
            try {
                Users user = future.get(5, TimeUnit.SECONDS);
                assertThat(user).isNotNull();
                assertThat(user.getUserId()).isEqualTo(testUserId);
            } catch (Exception e) {
                e.printStackTrace();
                assertThat(e).isNull();
            }
        }

        // 验证缓存已被成功回填
        assertThat(redisTemplate.hasKey(userKey)).isTrue();
        assertThat(redisTemplate.hasKey(usernameKey)).isTrue();

        executorService.shutdown();
    }
}
