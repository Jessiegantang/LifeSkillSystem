package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.ContentUser_view;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * ContentMapper — 内容核心数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库表：{@code content}
 */
@Mapper
public interface ContentMapper {

    /**
     * 1. 新增内容
     */
    @Insert("INSERT INTO content(user_id, status, title, body, category, views, admin_id, review_time, reject_reason) " +
            "VALUES(#{userId}, #{status}, #{title}, #{body}, #{category}, #{views}, #{adminId}, #{reviewTime}, #{rejectReason})")
    @Options(useGeneratedKeys = true, keyProperty = "contentId", keyColumn = "content_id")
    int insert(Content content);

    /**
     * 2. 删除内容
     */
    @Delete("DELETE FROM content WHERE content_id = #{contentId}")
    int deleteById(Long contentId);

    /**
     * 3. 更新内容
     */
    @Update("UPDATE content SET title = #{title}, body = #{body}, category = #{category}, status = #{status}, " +
            "admin_id = #{adminId}, review_time = #{reviewTime}, reject_reason = #{rejectReason} " +
            "WHERE content_id = #{contentId}")
    int update(Content content);

    /**
     * 4. 更新内容状态
     */
    @Update("UPDATE content SET status = #{status} WHERE content_id = #{contentId}")
    int updateStatus(@Param("contentId") Long contentId, @Param("status") String status);

    /**
     * 5. 更新内容状态与拒绝原因
     */
    @Update("UPDATE content SET status = #{status}, reject_reason = #{rejectReason} WHERE content_id = #{contentId}")
    int updateStatusWithReason(@Param("contentId") Long contentId, @Param("status") String status, @Param("rejectReason") String rejectReason);

    /**
     * 6. 审核内容
     */
    @Update("UPDATE content SET status = #{status}, admin_id = #{adminId}, review_time = NOW() WHERE content_id = #{contentId}")
    int reviewContent(@Param("contentId") Long contentId, @Param("status") String status, @Param("adminId") Long adminId);

    /**
     * 7. 增加浏览量
     */
    @Update("UPDATE content SET views = views + 1 WHERE content_id = #{contentId} AND status = '已发布'")
    int incrementViews(Long contentId);

    /**
     * 8. 根据ID查询内容
     */
    @Select("SELECT * FROM content WHERE content_id = #{contentId}")
    Content findById(Long contentId);

    /**
     * 9. 查询所有内容
     */
    @Select("SELECT * FROM content ORDER BY content_id DESC")
    List<Content> findAll();

    /**
     * 10. 根据用户ID查询内容
     */
    @Select("SELECT * FROM content WHERE user_id = #{userId}")
    List<Content> findByUserId(Long userId);

    /**
     * 11. 按状态查询内容
     */
    @Select("SELECT * FROM content WHERE status = #{status} ORDER BY content_id DESC")
    List<Content> findByStatus(String status);

    /**
     * 12. 按分类查询内容
     */
    @Select("SELECT * FROM content WHERE category = #{category} ORDER BY content_id DESC")
    List<Content> findByCategory(String category);

    /**
     * 13. 按分类和状态查询
     */
    @Select("SELECT * FROM content WHERE category = #{category} AND status = #{status} ORDER BY content_id DESC")
    List<Content> findByCategoryAndStatus(@Param("category") String category, @Param("status") String status);

    /**
     * 14. 搜索内容（按标题或内容）
     */
    @Select("SELECT * FROM content WHERE title LIKE #{searchPattern} OR body LIKE #{searchPattern} ORDER BY content_id DESC")
    List<Content> searchByKeyword(@Param("searchPattern") String searchPattern);

    /**
     * 15. 热门内容
     */
    @Select("SELECT * FROM content WHERE status = '已发布' ORDER BY views DESC LIMIT #{limit}")
    List<Content> findPopular(int limit);

    /**
     * 16. 分页查询内容
     */
    @Select("SELECT * FROM content ORDER BY content_id DESC LIMIT #{pageSize} OFFSET #{offset}")
    List<Content> findByPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 17. 按用户分页查询
     */
    @Select("SELECT * FROM content WHERE user_id = #{userId} ORDER BY content_id DESC LIMIT #{pageSize} OFFSET #{offset}")
    List<Content> findByPageWithUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 18. 获取内容总数
     */
    @Select("SELECT COUNT(*) FROM content")
    int countAll();

    /**
     * 19. 按状态统计数量
     */
    @Select("SELECT COUNT(*) FROM content WHERE status = #{status}")
    int countByStatus(String status);

    /**
     * 20. 按用户统计数量
     */
    @Select("SELECT COUNT(*) FROM content WHERE user_id = #{userId}")
    int countByUserId(Long userId);

    /**
     * 21. 获取待审核内容数量
     */
    @Select("SELECT COUNT(*) FROM content WHERE status = '待审核'")
    int countPending();

    /**
     * 22. 获取已发布内容数量
     */
    @Select("SELECT COUNT(*) FROM content WHERE status = '已发布'")
    int countPublished();

    /**
     * 23. 按分类和状态统计数量
     */
    @Select("SELECT COUNT(*) FROM content WHERE category = #{category} AND status = #{status}")
    int countByCategoryAndStatus(@Param("category") String category, @Param("status") String status);

    // --- 以下复杂/动态查询在 XML 中实现 ---

    /**
     * 24. 获取用户内容统计信息 (单条 SQL 聚合)
     */
    Map<String, Object> getUserContentStats(Long userId);

    /**
     * 25. 根据状态和分类查询 ContentUser_view 视图列表
     */
    List<ContentUser_view> findByStatus_con_user_view(@Param("status") String status, @Param("category") String category);

    /**
     * 26. 根据内容 ID 查询 ContentUser_view 视图详情
     */
    ContentUser_view findByConID_con_user_view(Long contentId);

    /**
     * 27. 查询所有 ContentUser_view 视图列表
     */
    List<ContentUser_view> findAll_con_user_view(@Param("category") String category);

    /**
     * 28. 获取分类下的热门 ContentUser_view 视图列表
     */
    List<ContentUser_view> findHotContentsByCategory_con_user_view(@Param("category") String category, @Param("limit") int limit);

    /**
     * 29. 获取待审核内容视图列表
     */
    List<ContentUser_view> getPendingContent();
}
