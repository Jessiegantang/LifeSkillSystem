package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.ContentDao;
import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.Users;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LeaderboardService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ContentDao contentDao;

    @Autowired
    private UsersService usersService;

    /**
     * 获取热门内容 TOP 10
     */
    public List<Map<String, Object>> getHotContentsTop10() {
        String key = "content:leaderboard";
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            initializeLeaderboards();
        }

        Set<ZSetOperations.TypedTuple<Object>> range = redisTemplate.opsForZSet().reverseRangeWithScores(key, 0, 9);
        List<Map<String, Object>> result = new ArrayList<>();
        
        if (range != null) {
            for (ZSetOperations.TypedTuple<Object> tuple : range) {
                if (tuple.getValue() == null) continue;
                Long contentId = Long.valueOf(tuple.getValue().toString());
                Content content = contentDao.findById(contentId);
                
                if (content != null && "已发布".equals(content.getStatus())) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("contentId", content.getContentId());
                    map.put("title", content.getTitle());
                    map.put("category", content.getCategory());
                    map.put("userId", content.getUserId());
                    map.put("views", tuple.getScore().intValue());
                    result.add(map);
                }
            }
        }
        return result;
    }

    /**
     * 获取热门作者 TOP 10
     */
    public List<Map<String, Object>> getHotAuthorsTop10() {
        String key = "author:leaderboard";
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            initializeLeaderboards();
        }

        Set<ZSetOperations.TypedTuple<Object>> range = redisTemplate.opsForZSet().reverseRangeWithScores(key, 0, 9);
        List<Map<String, Object>> result = new ArrayList<>();
        
        if (range != null) {
            for (ZSetOperations.TypedTuple<Object> tuple : range) {
                if (tuple.getValue() == null) continue;
                Long userId = Long.valueOf(tuple.getValue().toString());
                Users user = usersService.getUserById(userId);
                
                if (user != null) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("userId", user.getUserId());
                    map.put("username", user.getUsername());
                    map.put("totalViews", tuple.getScore().intValue());
                    result.add(map);
                }
            }
        }
        return result;
    }

    /**
     * 增量更新文章和作者的浏览量分数
     */
    public void incrementContentViews(Long contentId, Long userId, double increment) {
        String contentKey = "content:leaderboard";
        String authorKey = "author:leaderboard";

        // 仅当排行榜在 Redis 中已存在（已初始化）时，才直接累加
        if (Boolean.TRUE.equals(redisTemplate.hasKey(contentKey))) {
            redisTemplate.opsForZSet().incrementScore(contentKey, String.valueOf(contentId), increment);
        }
        if (Boolean.TRUE.equals(redisTemplate.hasKey(authorKey))) {
            redisTemplate.opsForZSet().incrementScore(authorKey, String.valueOf(userId), increment);
        }
    }

    /**
     * 处理文章状态变更（如审核通过或下架撤回）对排行榜的影响
     */
    public void handleContentStatusChange(Long contentId, Long userId, String oldStatus, String newStatus, int views) {
        String contentKey = "content:leaderboard";
        String authorKey = "author:leaderboard";

        boolean isOldPublished = "已发布".equals(oldStatus);
        boolean isNewPublished = "已发布".equals(newStatus);

        if (isNewPublished && !isOldPublished) {
            // 从非已发布状态变成已发布，加入排行榜
            if (Boolean.TRUE.equals(redisTemplate.hasKey(contentKey))) {
                redisTemplate.opsForZSet().add(contentKey, String.valueOf(contentId), views);
            }
            if (Boolean.TRUE.equals(redisTemplate.hasKey(authorKey))) {
                redisTemplate.opsForZSet().incrementScore(authorKey, String.valueOf(userId), views);
            }
        } else if (!isNewPublished && isOldPublished) {
            // 从已发布状态下架或违规隐藏，移出排行榜并扣减作者浏览量
            if (Boolean.TRUE.equals(redisTemplate.hasKey(contentKey))) {
                redisTemplate.opsForZSet().remove(contentKey, String.valueOf(contentId));
            }
            if (Boolean.TRUE.equals(redisTemplate.hasKey(authorKey))) {
                redisTemplate.opsForZSet().incrementScore(authorKey, String.valueOf(userId), -views);
            }
        }
    }

    /**
     * 移除文章（如删除文章）对排行榜的影响
     */
    public void removeContent(Long contentId, Long userId, int views) {
        String contentKey = "content:leaderboard";
        String authorKey = "author:leaderboard";

        if (Boolean.TRUE.equals(redisTemplate.hasKey(contentKey))) {
            redisTemplate.opsForZSet().remove(contentKey, String.valueOf(contentId));
        }
        if (Boolean.TRUE.equals(redisTemplate.hasKey(authorKey))) {
            redisTemplate.opsForZSet().incrementScore(authorKey, String.valueOf(userId), -views);
        }
    }

    /**
     * 初始化排行榜（全量加载已发布的数据）
     */
    public synchronized void initializeLeaderboards() {
        String contentKey = "content:leaderboard";
        String authorKey = "author:leaderboard";

        // 双重检测以防止并发情况下重复构建
        if (Boolean.TRUE.equals(redisTemplate.hasKey(contentKey))) {
            return;
        }

        System.out.println("开始初始化 Redis 排行榜...");
        List<Content> allPublished = contentDao.findByStatus("已发布");

        redisTemplate.delete(contentKey);
        redisTemplate.delete(authorKey);

        Map<Long, Integer> authorViewsMap = new HashMap<>();

        for (Content content : allPublished) {
            Long cid = content.getContentId();
            int views = content.getViews() != null ? content.getViews() : 0;
            Long uid = content.getUserId();

            // 写入文章排行榜
            redisTemplate.opsForZSet().add(contentKey, String.valueOf(cid), views);

            // 统计作者总浏览量
            authorViewsMap.put(uid, authorViewsMap.getOrDefault(uid, 0) + views);
        }

        // 写入作者排行榜
        for (Map.Entry<Long, Integer> entry : authorViewsMap.entrySet()) {
            redisTemplate.opsForZSet().add(authorKey, String.valueOf(entry.getKey()), entry.getValue());
        }
        System.out.println("Redis 排行榜初始化完成！");
    }
}
