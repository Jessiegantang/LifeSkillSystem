package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.ContentUser_view;
import com.dbex.LifeSkillSystem.mapper.ContentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ContentDao — 内容核心数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link ContentMapper}。
 */
@Repository
public class ContentDao {

    @Autowired
    private ContentMapper contentMapper;

    // --- 1. 新增内容 ---
    public int insert(Content content) {
        return contentMapper.insert(content);
    }

    // --- 2. 删除内容 ---
    public int deleteById(Long contentId) {
        return contentMapper.deleteById(contentId);
    }

    // --- 5. 更新内容 ---
    public int update(Content content) {
        return contentMapper.update(content);
    }

    // --- 6. 更新内容状态 ---
    public int updateStatus(Long contentId, String status) {
        return contentMapper.updateStatus(contentId, status);
    }

    // 新增：更新内容状态与拒绝原因
    public int updateStatusWithReason(Long contentId, String status, String rejectReason) {
        return contentMapper.updateStatusWithReason(contentId, status, rejectReason);
    }

    // --- 7. 审核内容 ---
    public int reviewContent(Long contentId, String status, Long adminId) {
        return contentMapper.reviewContent(contentId, status, adminId);
    }

    // --- 8. 增加浏览量 ---
    public int incrementViews(Long contentId) {
        return contentMapper.incrementViews(contentId);
    }

    // --- 9. 根据ID查询内容 ---
    public Content findById(Long contentId) {
        return contentMapper.findById(contentId);
    }

    // --- 10. 查询所有内容 ---
    public List<Content> findAll() {
        return contentMapper.findAll();
    }

    // --- 11. 根据用户ID查询内容 ---
    public List<Content> findByUserId(Long userId) {
        return contentMapper.findByUserId(userId);
    }

    // --- 12. 按状态查询内容 ---
    public List<Content> findByStatus(String status) {
        return contentMapper.findByStatus(status);
    }

    // --- 12.1. 按状态和分类查询视图列表 (关联用户表) ---
    public List<ContentUser_view> findByStatus_con_user_view(String status, String category) {
        return contentMapper.findByStatus_con_user_view(status, category);
    }

    // --- 12.2. 根据内容 ID 查询视图详情 (关联用户表) ---
    public ContentUser_view findByConID_con_user_view(Long contentId) {
        return contentMapper.findByConID_con_user_view(contentId);
    }

    // --- 12.3. 查询所有视图列表 (按分类过滤，关联用户表) ---
    public List<ContentUser_view> findAll_con_user_view(String category) {
        return contentMapper.findAll_con_user_view(category);
    }

    // --- 12.4. 获取分类下的热门视图列表 ---
    public List<ContentUser_view> findHotContentsByCategory_con_user_view(String category, int limit) {
        return contentMapper.findHotContentsByCategory_con_user_view(category, limit);
    }

    // --- 12.5. 按分类和状态统计数量 ---
    public int countByCategoryAndStatus(String category, String status) {
        return contentMapper.countByCategoryAndStatus(category, status);
    }

    // --- 13. 按分类查询内容 ---
    public List<Content> findByCategory(String category) {
        return contentMapper.findByCategory(category);
    }

    // --- 14. 按分类和状态查询 ---
    public List<Content> findByCategoryAndStatus(String category, String status) {
        return contentMapper.findByCategoryAndStatus(category, status);
    }

    // --- 16. 搜索内容（按标题或内容） ---
    public List<Content> searchByKeyword(String keyword) {
        String searchPattern = "%" + keyword + "%";
        return contentMapper.searchByKeyword(searchPattern);
    }

    // --- 17. 热门内容（按浏览量排序，只查询已发布） ---
    public List<Content> findPopular(int limit) {
        return contentMapper.findPopular(limit);
    }

    // --- 18. 分页查询内容 ---
    public List<Content> findByPage(int offset, int pageSize) {
        return contentMapper.findByPage(offset, pageSize);
    }

    // --- 20. 按用户分页查询 ---
    public List<Content> findByPageWithUserId(Long userId, int offset, int pageSize) {
        return contentMapper.findByPageWithUserId(userId, offset, pageSize);
    }

    // --- 21. 获取内容总数 ---
    public int countAll() {
        return contentMapper.countAll();
    }

    // --- 22. 按状态统计数量 ---
    public int countByStatus(String status) {
        return contentMapper.countByStatus(status);
    }

    // --- 23. 按用户统计数量 ---
    public int countByUserId(Long userId) {
        return contentMapper.countByUserId(userId);
    }

    // --- 24. 获取待审核内容数量（管理员用） ---
    public int countPending() {
        return contentMapper.countPending();
    }

    // --- 25. 获取已发布内容数量 ---
    public int countPublished() {
        return contentMapper.countPublished();
    }

    // --- 26. 获取用户的内容统计信息 (单条 SQL 聚合，类型转换确保与原方法签名和消费端 100% 兼容) ---
    public Map<String, Object> getUserContentStats(Long userId) {
        Map<String, Object> rawStats = contentMapper.getUserContentStats(userId);
        if (rawStats == null) {
            Map<String, Object> stats = new HashMap<>();
            stats.put("total", 0);
            stats.put("draftCount", 0L);
            stats.put("pendingCount", 0L);
            stats.put("publishedCount", 0L);
            stats.put("totalViews", 0);
            return stats;
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", ((Number) rawStats.getOrDefault("total", 0)).intValue());
        stats.put("draftCount", ((Number) rawStats.getOrDefault("draftCount", 0)).longValue());
        stats.put("pendingCount", ((Number) rawStats.getOrDefault("pendingCount", 0)).longValue());
        stats.put("publishedCount", ((Number) rawStats.getOrDefault("publishedCount", 0)).longValue());
        stats.put("totalViews", ((Number) rawStats.getOrDefault("totalViews", 0)).intValue());
        return stats;
    }

    // --- 27. 获取待审核内容信息 ---
    public List<ContentUser_view> getPendingContent() {
        return contentMapper.getPendingContent();
    }
}