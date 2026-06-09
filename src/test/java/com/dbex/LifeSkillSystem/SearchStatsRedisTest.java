package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.service.SearchStatsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class SearchStatsRedisTest {

    @Autowired
    private SearchStatsService searchStatsService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TEST_USER = "test_user_stats";
    private static final String HOT_WORDS_KEY = "search:hot_words";
    private static final String HISTORY_KEY = "search:history:test_user_stats";

    @BeforeEach
    @AfterEach
    public void cleanUp() {
        redisTemplate.delete(HOT_WORDS_KEY);
        redisTemplate.delete(HISTORY_KEY);
    }

    @Test
    public void testRecordAndGetHotSearchWords() {
        // 1. 模拟多次搜索不同词
        searchStatsService.recordSearch("5分钟", TEST_USER);
        searchStatsService.recordSearch("5分钟", TEST_USER);
        searchStatsService.recordSearch("美味早餐", TEST_USER);
        searchStatsService.recordSearch("收纳技巧", TEST_USER);
        searchStatsService.recordSearch("5分钟", TEST_USER);
        searchStatsService.recordSearch("收纳技巧", TEST_USER);

        // 2. 检查全局热门搜索词排行
        List<Map<String, Object>> hotWords = searchStatsService.getHotSearchWords(10);
        assertThat(hotWords).isNotEmpty();
        
        // 排在第一位的应该是 "5分钟" (搜索 3 次)
        assertThat(hotWords.get(0).get("word")).isEqualTo("5分钟");
        assertThat(Integer.parseInt(hotWords.get(0).get("score").toString())).isEqualTo(3);

        // 排在第二位的应该是 "收纳技巧" (搜索 2 次)
        assertThat(hotWords.get(1).get("word")).isEqualTo("收纳技巧");
        assertThat(Integer.parseInt(hotWords.get(1).get("score").toString())).isEqualTo(2);

        // 排在第三位的应该是 "美味早餐" (搜索 1 次)
        assertThat(hotWords.get(2).get("word")).isEqualTo("美味早餐");
    }

    @Test
    public void testSearchHistoryAndClipping() throws Exception {
        // 1. 验证记录个人搜索历史并自动去重
        searchStatsService.recordSearch("5分钟", TEST_USER);
        Thread.sleep(5);
        searchStatsService.recordSearch("美味早餐", TEST_USER);
        Thread.sleep(5);
        searchStatsService.recordSearch("5分钟", TEST_USER); // 重复搜索

        List<String> history = searchStatsService.getSearchHistory(TEST_USER, 10);
        // 去重后应该只有 2 个
        assertThat(history).hasSize(2);
        // 最新的搜索词 "5分钟" 应该排在最前面
        assertThat(history.get(0)).isEqualTo("5分钟");
        assertThat(history.get(1)).isEqualTo("美味早餐");

        // 2. 验证限制最大 10 条裁切
        for (int i = 1; i <= 15; i++) {
            searchStatsService.recordSearch("key_" + i, TEST_USER);
            try {
                // 微小睡眠保证时间戳变化
                Thread.sleep(2);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        List<String> historyClipping = searchStatsService.getSearchHistory(TEST_USER, 20);
        // 裁切上限应为 10 条
        assertThat(historyClipping).hasSize(10);
        // 最新的应该是 "key_15"
        assertThat(historyClipping.get(0)).isEqualTo("key_15");
        // 最旧的应该是 "key_6"
        assertThat(historyClipping.get(9)).isEqualTo("key_6");
    }

    @Test
    public void testRemoveAndClearHistory() throws Exception {
        searchStatsService.recordSearch("word_1", TEST_USER);
        Thread.sleep(5);
        searchStatsService.recordSearch("word_2", TEST_USER);
        Thread.sleep(5);
        searchStatsService.recordSearch("word_3", TEST_USER);

        // 验证删除单条
        searchStatsService.removeHistoryItem(TEST_USER, "word_2");
        List<String> historyAfterRemove = searchStatsService.getSearchHistory(TEST_USER, 10);
        assertThat(historyAfterRemove).hasSize(2);
        assertThat(historyAfterRemove).containsExactly("word_3", "word_1");

        // 验证全部清空
        searchStatsService.clearSearchHistory(TEST_USER);
        List<String> historyAfterClear = searchStatsService.getSearchHistory(TEST_USER, 10);
        assertThat(historyAfterClear).isEmpty();
    }
}
