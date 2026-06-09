package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.ContentDao;
import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.ContentUser_view;
import com.dbex.LifeSkillSystem.config.RabbitMQConfig;
import com.dbex.LifeSkillSystem.mq.producer.RabbitProducer;
import com.dbex.LifeSkillSystem.mq.message.EsSyncMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.time.ZoneId;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

import java.util.Collections;
import java.util.Comparator;

import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;

@Service
public class ContentService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ContentDao contentDao;

    @Autowired
    private LeaderboardService leaderboardService;

    @Autowired
    private RabbitProducer rabbitProducer;

    /**
     * 发布内容
     * 返回值改为 Content 对象，这样 Controller 才能拿到 ID
     */
    public Content addContent(Content content) {
        // 1. 补全默认信息
        if (content.getReviewTime() == null) {
            content.setReviewTime(new Date());
        }

        if (content.getViews() == null) {
            content.setViews(0);
        }

        // 如果前端没传状态，默认设为草稿
        if (content.getStatus() == null || content.getStatus().isEmpty()) {
            content.setStatus("草稿");
        }

        // 2. 插入数据库
        // 注意：Dao 的 insert 方法会把生成的 ID 回填到 content 对象中
        int rows = contentDao.insert(content);

        if (rows > 0) {
            clearUserStatsCache(content.getUserId());
            if ("待审核".equals(content.getStatus())) {
                sendAuditMessage(content.getContentId());
            }
            sendEsSyncMessage("SAVE", content.getContentId());
            return content; // 返回包含 ID 的完整对象
        } else {
            return null; // 插入失败
        }
    }

    public List<Content> getContentsByUserId(Long userId) {
        // 调用 Dao 或者 Mapper
        return contentDao.findByUserId(userId);
    }

    /**
     * 获取用户内容统计
     */
    public Map<String, Object> getUserContentStats(Long userId) {
        if (userId == null) return null;
        String key = "user:stats:" + userId;
        Map<String, Object> stats = (Map<String, Object>) redisTemplate.opsForValue().get(key);
        if (stats != null) {
            return stats;
        }

        stats = new HashMap<>();
        List<Content> contentList = contentDao.findByUserId(userId);

        // 统计各种状态
        long draftCount = contentList.stream()
                .filter(c -> "草稿".equals(c.getStatus()))
                .count();

        long pendingCount = contentList.stream()
                .filter(c -> "待审核".equals(c.getStatus()))
                .count();

        long publishedCount = contentList.stream()
                .filter(c -> "已发布".equals(c.getStatus()))
                .count();

        // 总浏览量
        int totalViews = contentList.stream()
                .mapToInt(c -> c.getViews() != null ? c.getViews() : 0)
                .sum();

        stats.put("total", contentList.size());
        stats.put("draftCount", draftCount);
        stats.put("pendingCount", pendingCount);
        stats.put("publishedCount", publishedCount);
        stats.put("totalViews", totalViews);

        // 写入 Redis 缓存，过期时间为 30 分钟 + 随机秒数防雪崩
        int randomSeconds = 1800 + java.util.concurrent.ThreadLocalRandom.current().nextInt(301);
        redisTemplate.opsForValue().set(key, stats, randomSeconds, TimeUnit.SECONDS);
        return stats;
    }

    // ========== 增 ==========
    // 发布内容（提交审核）
    @Transactional
    public Content publishContent(Long contentId) {
        Content content = getContentById(contentId);

        if (!"草稿".equals(content.getStatus())) {
            throw new RuntimeException("只有草稿状态的内容可以发布");
        }

        content.setStatus("待审核");
        contentDao.update(content);
        clearUserStatsCache(content.getUserId());
        sendAuditMessage(contentId);
        sendEsSyncMessage("SAVE", contentId);
        return content;
    }

    // ========== 查 ==========
    public Content getContentById(Long contentId) {
        Content content = contentDao.findById(contentId);
        if (content == null) {
            throw new RuntimeException("内容不存在，ID: " + contentId);
        }
        return content;
    }

    public List<Content> getAllContents() {
        return contentDao.findAll();
    }

    public List<Content> getContentsByStatus(String status) {
        return contentDao.findByStatus(status);
    }

    public List<Content> getContentsByCategory(String category) {
        return contentDao.findByCategory(category);
    }

    public List<Content> getPublishedContentsByCategory(String category) {
        return contentDao.findByCategoryAndStatus(category, "已发布");
    }

    public List<ContentUser_view> getHotPublishedContentsByCategory(String category, int limit) {
        return contentDao.findHotContentsByCategory_con_user_view(category, limit);
    }

    public int getPublishedCountByCategory(String category) {
        return contentDao.countByCategoryAndStatus(category, "已发布");
    }

    public List<Content> getPublishedContents() {
        return contentDao.findByStatus("已发布");
    }

    public List<Content> getPopularContents(int limit) {
        return contentDao.findPopular(limit);
    }

    public List<Content> searchContents(String keyword) {
        return contentDao.searchByKeyword(keyword);
    }

    // ========== 新增：分类详情页专用方法 ==========

    /**
     * 获取分类的热门内容（按浏览量从高到低排序）
     * @param category 分类名称
     * @param limit 限制数量，0表示不限制
     * @return 热门内容列表
     */
    public List<Content> getHotContentsByCategory(String category, int limit) {
        List<Content> contents = getPublishedContentsByCategory(category);

        // 按浏览量从高到低排序
        contents.sort((c1, c2) -> {
            Integer views1 = c1.getViews() != null ? c1.getViews() : 0;
            Integer views2 = c2.getViews() != null ? c2.getViews() : 0;
            return views2.compareTo(views1); // 降序排序
        });

        // 如果有限制，则截取前limit个
        if (limit > 0 && contents.size() > limit) {
            return contents.subList(0, limit);
        }

        return contents;
    }

    /**
     * 获取分类的最新内容（按发布时间从近到远排序）
     * @param category 分类名称
     * @param limit 限制数量，0表示不限制
     * @return 最新内容列表
     */
    public List<Content> getLatestContentsByCategory(String category, int limit) {
        List<Content> contents = getPublishedContentsByCategory(category);

        // 按发布时间从近到远排序
        contents.sort((c1, c2) -> {
            Date time1 = c1.getReviewTime() != null ? c1.getReviewTime() : new Date(0);
            Date time2 = c2.getReviewTime() != null ? c2.getReviewTime() : new Date(0);
            return time2.compareTo(time1); // 降序排序，最新的在前
        });

        // 如果有限制，则截取前limit个
        if (limit > 0 && contents.size() > limit) {
            return contents.subList(0, limit);
        }

        return contents;
    }

    /**
     * 获取分类的趋势内容（最近三个月发布的，按浏览量从高到低排序）
     * @param category 分类名称
     * @param limit 限制数量，0表示不限制
     * @return 趋势内容列表
     */
    public List<Content> getTrendingContentsByCategory(String category, int limit) {
        List<Content> contents = getPublishedContentsByCategory(category);
        Date threeMonthsAgo = Date.from(
                LocalDateTime.now()
                        .minus(3,ChronoUnit.MONTHS)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
        );
        // 过滤最近三个月的内容
        List<Content> recentContents = contents.stream()
                .filter(content -> content.getReviewTime() != null &&
                        content.getReviewTime().after(threeMonthsAgo))
                .collect(Collectors.toList());

        // 按浏览量从高到低排序
        recentContents.sort((c1, c2) -> {
            Integer views1 = c1.getViews() != null ? c1.getViews() : 0;
            Integer views2 = c2.getViews() != null ? c2.getViews() : 0;
            return views2.compareTo(views1); // 降序排序
        });

        // 如果有限制，则截取前limit个
        if (limit > 0 && recentContents.size() > limit) {
            return recentContents.subList(0, limit);
        }

        return recentContents;
    }

    /**
     * 获取分类的全部内容（按发布时间从近到远排序）
     * @param category 分类名称
     * @return 全部内容列表
     */
    public List<Content> getAllContentsByCategory(String category) {
        return getLatestContentsByCategory(category, 0); // 0表示不限制数量
    }

    /**
     * 根据筛选条件获取分类内容
     * @param category 分类名称
     * @param filter 筛选条件：all/hot/new/trending/most-viewed
     * @param limit 限制数量
     * @return 筛选后的内容列表
     */
    public List<Content> getContentsByCategoryAndFilter(String category, String filter, int limit) {
        switch (filter.toLowerCase()) {
            case "all":
                return getAllContentsByCategory(category);
            case "hot":
            case "most-viewed":
                return getHotContentsByCategory(category, limit);
            case "new":
                return getLatestContentsByCategory(category, limit);
            case "trending":
                return getTrendingContentsByCategory(category, limit);
            default:
                return getAllContentsByCategory(category);
        }
    }

    /**
     * 获取分类的关注者数量（不同的作者数量）
     * @param category 分类名称
     * @return 关注者数量
     */
    public long getCategoryFollowerCount(String category) {
        List<Content> contents = getPublishedContentsByCategory(category);

        // 统计不同的作者ID数量
        return contents.stream()
                .map(Content::getUserId)
                .filter(userId -> userId != null)
                .distinct()
                .count();
    }

    /**
     * 获取分类的统计信息
     * @param category 分类名称
     * @return 统计信息Map
     */
    public Map<String, Object> getCategoryStatistics(String category) {
        Map<String, Object> stats = new HashMap<>();
        List<Content> contents = getPublishedContentsByCategory(category);

        // 内容数量
        stats.put("contentCount", contents.size());

        // 总浏览量
        int totalViews = contents.stream()
                .mapToInt(c -> c.getViews() != null ? c.getViews() : 0)
                .sum();
        stats.put("totalViews", totalViews);

        // 平均浏览量
        double avgViews = contents.isEmpty() ? 0 : (double) totalViews / contents.size();
        stats.put("averageViews", String.format("%.1f", avgViews));

        // 关注者数量
        stats.put("followerCount", getCategoryFollowerCount(category));

        // 最新内容时间
        java.util.Optional<Date> latestTime = contents.stream()
                .map(Content::getReviewTime)
                .filter(time -> time != null)
                .max(Date::compareTo);

        if (latestTime.isPresent()) {
            stats.put("latestUpdate", latestTime.get());
        } else {
            stats.put("latestUpdate", null);
        }

        // 热门内容（前4个）
        List<Content> hotContents = getHotContentsByCategory(category, 4);
        stats.put("hotContents", hotContents);

        return stats;
    }

    // ========== 缓存清理辅助方法 ==========
    private void clearCategoryCache(String category) {
        if (category != null && !category.trim().isEmpty()) {
            try {
                redisTemplate.delete("home:hot_contents:" + category);
                redisTemplate.delete("home:category_stats:" + category);
                System.out.println("已清除分类缓存: " + category);
            } catch (Exception e) {
                System.err.println("清除分类缓存失败 (" + category + "): " + e.getMessage());
            }
        }
    }

    private void clearUserStatsCache(Long userId) {
        if (userId != null) {
            try {
                redisTemplate.delete("user:stats:" + userId);
                System.out.println("已清除用户统计缓存: " + userId);
            } catch (Exception e) {
                System.err.println("清除用户统计缓存失败 (" + userId + "): " + e.getMessage());
            }
        }
    }

    // ========== 改 ==========
    @Transactional
    public Content updateContent(Long contentId, Content contentUpdate) {
        Content existingContent = getContentById(contentId);
        String oldCategory = existingContent.getCategory();

        if (contentUpdate.getTitle() != null) {
            existingContent.setTitle(contentUpdate.getTitle());
        }

        if (contentUpdate.getBody() != null) {
            existingContent.setBody(contentUpdate.getBody());
        }

        if (contentUpdate.getCategory() != null) {
            existingContent.setCategory(contentUpdate.getCategory());
        }

        if (contentUpdate.getStatus() != null) {
            existingContent.setStatus(contentUpdate.getStatus());
            if (!"违规".equals(contentUpdate.getStatus())) {
                existingContent.setRejectReason(null);
            }
        }

        if ("已发布".equals(existingContent.getStatus()) &&
                (contentUpdate.getTitle() != null || contentUpdate.getBody() != null || contentUpdate.getCategory() != null)) {
            existingContent.setStatus("待审核");
            existingContent.setRejectReason(null);
        }

        contentDao.update(existingContent);

        // 清除缓存
        clearCategoryCache(oldCategory);
        String newCategory = existingContent.getCategory();
        if (newCategory != null && !newCategory.equals(oldCategory)) {
            clearCategoryCache(newCategory);
        }
        clearUserStatsCache(existingContent.getUserId());

        if ("待审核".equals(existingContent.getStatus())) {
            sendAuditMessage(contentId);
        }
        sendEsSyncMessage("SAVE", contentId);
        return existingContent;
    }

    @Transactional
    public Content updateContentStatus(Long contentId, String status) {
        return updateContentStatus(contentId, status, null);
    }

    @Transactional
    public Content updateContentStatus(Long contentId, String status, String rejectReason) {
        Content content = getContentById(contentId);
        String oldStatus = content.getStatus();
        String category = content.getCategory();

        int result = contentDao.updateStatusWithReason(contentId, status, rejectReason);
        if (result == 0) {
            throw new RuntimeException("更新失败，内容可能不存在");
        }

        // 清除缓存
        clearCategoryCache(category);
        clearUserStatsCache(content.getUserId());

        // 同步更新排行榜
        leaderboardService.handleContentStatusChange(contentId, content.getUserId(), oldStatus, status, content.getViews() != null ? content.getViews() : 0);
        sendEsSyncMessage("SAVE", contentId);
        return getContentById(contentId);
    }

    @Transactional
    public Content incrementViews(Long contentId) {
        Content content = getContentById(contentId);
        // 只有已发布的内容才增加浏览量
        if ("已发布".equals(content.getStatus())) {
            contentDao.incrementViews(contentId);
            // 清除缓存，以保证最热门内容和浏览量是最新状态
            clearCategoryCache(content.getCategory());
            clearUserStatsCache(content.getUserId());

            // 同步更新排行榜
            leaderboardService.incrementContentViews(contentId, content.getUserId(), 1);
        }
        return getContentById(contentId);
    }

    public long getUserContentCount(Long userId) {
        return contentDao.countByUserId(userId);
    }

    private void sendAuditMessage(Long contentId) {
        try {
            System.out.println("[ContentService] 发送文章审核消息, ID: " + contentId);
            rabbitProducer.send(RabbitMQConfig.CONTENT_TOPIC_EXCHANGE, RabbitMQConfig.CONTENT_AUDIT_ROUTING_KEY, contentId);
        } catch (Exception e) {
            System.err.println("[ContentService] 发送文章审核消息失败, ID: " + contentId + ", 异常: " + e.getMessage());
        }
    }

    private void sendEsSyncMessage(String action, Long contentId) {
        try {
            System.out.println("[ContentService] 发送ES同步消息, ID: " + contentId + ", Action: " + action);
            rabbitProducer.send(RabbitMQConfig.ES_SYNC_EXCHANGE, RabbitMQConfig.ES_SYNC_CONTENT_ROUTING_KEY, new EsSyncMessage(action, contentId));
        } catch (Exception e) {
            System.err.println("[ContentService] 发送ES同步消息失败, ID: " + contentId + ", 异常: " + e.getMessage());
        }
    }
}