package com.dbex.LifeSkillSystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.io.Serializable;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class RedisConnectionTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Test
    public void testRedisConnectionAndSerialization() {
        String key = "test:connection:string";
        String value = "Hello Redis!";

        // 1. 测试字符串读写
        redisTemplate.opsForValue().set(key, value);
        Object retrievedValue = redisTemplate.opsForValue().get(key);
        
        assertThat(retrievedValue).isEqualTo(value);

        // 2. 测试对象序列化与反序列化
        String userKey = "test:connection:user";
        TestUser user = new TestUser("Admin", 25);
        redisTemplate.opsForValue().set(userKey, user);
        
        Object retrievedUser = redisTemplate.opsForValue().get(userKey);
        assertThat(retrievedUser).isNotNull();
        assertThat(retrievedUser).isInstanceOf(TestUser.class);
        
        TestUser deserializedUser = (TestUser) retrievedUser;
        assertThat(deserializedUser.getName()).isEqualTo("Admin");
        assertThat(deserializedUser.getAge()).isEqualTo(25);

        // 清理测试数据
        redisTemplate.delete(key);
        redisTemplate.delete(userKey);
    }

    // 用于测试序列化的静态内部类
    public static class TestUser implements Serializable {
        private String name;
        private int age;

        // 必须保留无参构造函数以供反序列化
        public TestUser() {
        }

        public TestUser(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }
}
