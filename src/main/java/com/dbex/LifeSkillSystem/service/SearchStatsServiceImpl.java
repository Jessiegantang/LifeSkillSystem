package com.dbex.LifeSkillSystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SearchStatsServiceImpl implements SearchStatsService {

    private static final String HOT_WORDS_KEY = "search:hot_words";
    private static final String HISTORY_KEY_PREFIX = "search:history:";
    private static final int MAX_HISTORY_LIMIT = 10;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void recordSearch(String keyword, String username) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }

        String trimmedKeyword = keyword.trim();
        // 限制关键词的最大长度，防止恶意输入导致 Redis 堆积大量过长 Key
        if (trimmedKeyword.length() > 50) {
            trimmedKeyword = trimmedKeyword.substring(0, 50);
        }

        // 1. 全局热门搜索词统计，无条件累加 1 次
        redisTemplate.opsForZSet().incrementScore(HOT_WORDS_KEY, trimmedKeyword, 1.0);

        // 2. 个人搜索历史记录（仅针对已登录用户）
        if (username != null && !username.trim().isEmpty() && !"anonymousUser".equalsIgnoreCase(username)) {
            String historyKey = HISTORY_KEY_PREFIX + username.trim();
            // 以当前时间戳作为分数，保证最新搜索的排在最前，同时实现自动去重
            redisTemplate.opsForZSet().add(historyKey, trimmedKeyword, System.currentTimeMillis());

            // 裁剪历史记录，只保留最新的 10 条
            Long size = redisTemplate.opsForZSet().size(historyKey);
            if (size != null && size > MAX_HISTORY_LIMIT) {
                // ZSET 默认按 score 从小到大排序，因此最旧的在前面 (index 为 0 起)
                // 裁切掉 index 为 0 到 size - 11 之间的元素（即除去最近 10 条之外的旧元素）
                redisTemplate.opsForZSet().removeRange(historyKey, 0, size - (MAX_HISTORY_LIMIT + 1));
            }
        }
    }

    @Override
    public List<Map<String, Object>> getHotSearchWords(int limit) {
        int maxLimit = limit > 0 ? limit : 10;
        Set<ZSetOperations.TypedTuple<Object>> range = 
                redisTemplate.opsForZSet().reverseRangeWithScores(HOT_WORDS_KEY, 0, maxLimit - 1);

        if (range == null || range.isEmpty()) {
            return Collections.emptyList();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (ZSetOperations.TypedTuple<Object> tuple : range) {
            if (tuple.getValue() == null) continue;
            Map<String, Object> map = new HashMap<>();
            map.put("word", tuple.getValue().toString());
            map.put("score", tuple.getScore() != null ? tuple.getScore().intValue() : 0);
            result.add(map);
        }
        return result;
    }

    @Override
    public List<String> getSearchHistory(String username, int limit) {
        if (username == null || username.trim().isEmpty() || "anonymousUser".equalsIgnoreCase(username)) {
            return Collections.emptyList();
        }

        int maxLimit = limit > 0 ? limit : MAX_HISTORY_LIMIT;
        String historyKey = HISTORY_KEY_PREFIX + username.trim();
        
        Set<Object> range = redisTemplate.opsForZSet().reverseRange(historyKey, 0, maxLimit - 1);
        if (range == null || range.isEmpty()) {
            return Collections.emptyList();
        }

        return range.stream()
                .filter(Objects::nonNull)
                .map(Object::toString)
                .collect(Collectors.toList());
    }

    @Override
    public void removeHistoryItem(String username, String keyword) {
        if (username == null || username.trim().isEmpty() || "anonymousUser".equalsIgnoreCase(username) ||
                keyword == null || keyword.trim().isEmpty()) {
            return;
        }

        String historyKey = HISTORY_KEY_PREFIX + username.trim();
        redisTemplate.opsForZSet().remove(historyKey, keyword.trim());
    }

    @Override
    public void clearSearchHistory(String username) {
        if (username == null || username.trim().isEmpty() || "anonymousUser".equalsIgnoreCase(username)) {
            return;
        }

        String historyKey = HISTORY_KEY_PREFIX + username.trim();
        redisTemplate.delete(historyKey);
    }
}
