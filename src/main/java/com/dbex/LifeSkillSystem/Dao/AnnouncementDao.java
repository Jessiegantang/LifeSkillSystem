package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Announcement;
import com.dbex.LifeSkillSystem.mapper.AnnouncementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AnnouncementDao — 公告数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link AnnouncementMapper}。
 *
 * <p><b>主要改进</b>：
 * <ul>
 *   <li>批量删除 {@link #deleteBatch} 改用 MyBatis {@code <foreach>} 标签，替代手动拼接占位符</li>
 *   <li>主键回填由 MyBatis {@code useGeneratedKeys} 自动完成</li>
 *   <li>{@link #searchByKeyword} 的 {@code '%' + keyword + '%'} 拼接保留在 DAO 层，Mapper 接收完整模式串</li>
 * </ul>
 */
@Repository
public class AnnouncementDao {

    @Autowired
    private AnnouncementMapper announcementMapper;

    // --- 1. 新增公告 ---
    public int insert(Announcement announcement) {
        return announcementMapper.insert(announcement);
    }

    // --- 2. 删除公告 ---
    public int deleteById(Long announcementId) {
        return announcementMapper.deleteById(announcementId);
    }

    // --- 3. 批量删除公告（使用 XML <foreach> 标签，修复原手动拼接占位符的问题）---
    public int deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return announcementMapper.deleteBatch(ids);
    }

    // --- 4. 更新公告 ---
    public int update(Announcement announcement) {
        return announcementMapper.update(announcement);
    }

    // --- 4b. 根据外部 ID 参数更新公告（保留兼容旧调用）---
    public int updatebyId(Announcement announcement, Long announcementId) {
        return announcementMapper.updatebyId(announcement, announcementId);
    }

    // --- 5. 更新公告状态 ---
    public int updateStatus(Long announcementId, String status) {
        return announcementMapper.updateStatus(announcementId, status);
    }

    // --- 6. 增加浏览量 ---
    public int incrementViews(Long announcementId) {
        return announcementMapper.incrementViews(announcementId);
    }

    // --- 7. 根据ID查询公告 ---
    public Announcement findById(Long announcementId) {
        return announcementMapper.findById(announcementId);
    }

    // --- 8. 查询所有公告 ---
    public List<Announcement> findAll() {
        return announcementMapper.findAll();
    }

    // --- 9. 查询活跃公告（发布中） ---
    public List<Announcement> findActive() {
        return announcementMapper.findActive();
    }

    // --- 10. 按类型查询公告 ---
    public List<Announcement> findByType(String type) {
        return announcementMapper.findByType(type);
    }

    // --- 11. 按状态查询公告 ---
    public List<Announcement> findByStatus(String status) {
        return announcementMapper.findByStatus(status);
    }

    // --- 12. 按类型和状态查询 ---
    public List<Announcement> findByTypeAndStatus(String type, String status) {
        return announcementMapper.findByTypeAndStatus(type, status);
    }

    // --- 13. 搜索公告（按标题或内容模糊匹配）---
    public List<Announcement> searchByKeyword(String keyword) {
        String searchPattern = "%" + keyword + "%";
        return announcementMapper.searchByKeyword(searchPattern);
    }

    // --- 14. 热门公告（按浏览量排序） ---
    public List<Announcement> findPopular(int limit) {
        return announcementMapper.findPopular(limit);
    }

    // --- 15. 分页查询公告 ---
    public List<Announcement> findByPage(int offset, int pageSize) {
        return announcementMapper.findByPage(pageSize, offset);
    }

    // --- 16. 按状态分页查询 ---
    public List<Announcement> findByPageWithStatus(String status, int offset, int pageSize) {
        return announcementMapper.findByPageWithStatus(status, pageSize, offset);
    }

    // --- 17. 获取公告总数 ---
    public int countAll() {
        return announcementMapper.countAll();
    }

    // --- 18. 按状态统计数量 ---
    public int countByStatus(String status) {
        return announcementMapper.countByStatus(status);
    }

    // --- 19. 获取总浏览量 ---
    public int sumViews() {
        return announcementMapper.sumViews();
    }
}