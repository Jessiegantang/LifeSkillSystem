package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.entity.Users;
import com.dbex.LifeSkillSystem.service.UsersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class CachePenetrationTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private UsersService usersService;

    @Test
    public void testCachePenetrationMitigation() {
        Long nonExistentUserId = 999999L;
        String nonExistentUsername = "nonexistent_user_9999";
        String idKey = "user:info:id:" + nonExistentUserId;
        String usernameKey = "user:info:username:" + nonExistentUsername;
        String profileKey = "user:profile:" + nonExistentUserId;

        // ========== 1. 清理环境，删除可能已有的 Key ==========
        redisTemplate.delete(idKey);
        redisTemplate.delete(usernameKey);
        redisTemplate.delete(profileKey);

        // ========== 2. 测试根据 ID 查询不存在的用户 ==========
        // 第一次查询：应该返回 null，且往 Redis 写入空值占位符
        Users userById1 = usersService.getUserById(nonExistentUserId);
        assertThat(userById1).isNull();
        assertThat(redisTemplate.hasKey(idKey)).isTrue();

        // 验证 Redis 缓存中为 dummy 用户（userId 为 -1）
        Users cachedDummyUserById = (Users) redisTemplate.opsForValue().get(idKey);
        assertThat(cachedDummyUserById).isNotNull();
        assertThat(cachedDummyUserById.getUserId()).isEqualTo(-1L);

        // 第二次查询：由于空值缓存拦截，直接返回 null，不应查库
        Users userById2 = usersService.getUserById(nonExistentUserId);
        assertThat(userById2).isNull();

        // ========== 3. 测试根据用户名查询不存在的用户 ==========
        // 第一次查询：应该返回 null，且写入 Redis 空值占位符
        Users userByName1 = usersService.getUserInfo(nonExistentUsername);
        assertThat(userByName1).isNull();
        assertThat(redisTemplate.hasKey(usernameKey)).isTrue();

        // 验证 Redis 缓存中为 dummy 用户（userId 为 -1）
        Users cachedDummyUserByName = (Users) redisTemplate.opsForValue().get(usernameKey);
        assertThat(cachedDummyUserByName).isNotNull();
        assertThat(cachedDummyUserByName.getUserId()).isEqualTo(-1L);

        // 第二次查询：拦截并返回 null
        Users userByName2 = usersService.getUserInfo(nonExistentUsername);
        assertThat(userByName2).isNull();

        // ========== 4. 测试查询不存在的用户 Profile ==========
        // 第一次查询：返回 null，且缓存空 Map
        Map<String, Object> profile1 = usersService.getUserProfile(nonExistentUserId);
        assertThat(profile1).isNull();
        assertThat(redisTemplate.hasKey(profileKey)).isTrue();

        // 验证 Redis 缓存中为包含 isNullPlaceholder 的 Map
        Map<String, Object> cachedDummyProfile = (Map<String, Object>) redisTemplate.opsForValue().get(profileKey);
        assertThat(cachedDummyProfile).isNotNull();
        assertThat(cachedDummyProfile.get("isNullPlaceholder")).isEqualTo(true);

        // 第二次查询：直接返回 null
        Map<String, Object> profile2 = usersService.getUserProfile(nonExistentUserId);
        assertThat(profile2).isNull();

        // ========== 5. 测试注册新用户时的空值缓存清除 ==========
        String registerUsername = "penetrate_reg_user";
        String regUserKey = "user:info:username:" + registerUsername;

        // 清理缓存与数据库中已有的测试数据（以防上次残留）
        redisTemplate.delete(regUserKey);
        Users oldUser = usersService.getUserInfo(registerUsername);
        if (oldUser != null) {
            usersService.deleteUser(oldUser.getUserId());
        }
        redisTemplate.delete(regUserKey); // 再次清理因 getUserInfo 产生的空值缓存

        // 第一次查询该新用户名：由于数据库中没有，会生成空值缓存
        Users beforeReg = usersService.getUserInfo(registerUsername);
        assertThat(beforeReg).isNull();
        assertThat(redisTemplate.hasKey(regUserKey)).isTrue();

        // 注册用户
        Users newUser = new Users();
        newUser.setUsername(registerUsername);
        newUser.setPassword("password123");
        newUser.setEmail("reg_penetrate@dbex.com");
        newUser.setRole("author");
        newUser.setAccountStatus("normal");

        boolean regSuccess = usersService.register(newUser);
        assertThat(regSuccess).isTrue();

        // 验证注册成功后，之前的空值缓存已被清理
        assertThat(redisTemplate.hasKey(regUserKey)).isFalse();

        // 再次查询该用户名：应该能从数据库加载出来，不再是 null
        Users afterReg = usersService.getUserInfo(registerUsername);
        assertThat(afterReg).isNotNull();
        assertThat(afterReg.getUsername()).isEqualTo(registerUsername);

        // 清理测试产生的数据
        usersService.deleteUser(afterReg.getUserId());
    }
}
