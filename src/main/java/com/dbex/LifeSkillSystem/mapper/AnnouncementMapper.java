package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.Announcement;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * AnnouncementMapper — 公告数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库表：{@code announcement}
 * <p>字段映射：下划线列名自动转驼峰（由全局配置保证）
 * <p>例：{@code announcement_id → announcementId}
 *
 * <p><b>迁移说明</b>：本接口替代原 JdbcTemplate 实现。
 * 其中 {@link #deleteBatch} 使用 XML Mapper（AnnouncementMapper.xml）的 {@code <foreach>}
 * 标签实现批量删除，避免手动拼接占位符的风险。
 *
 * @author refactored from JdbcTemplate
 */
@Mapper
public interface AnnouncementMapper {

    /**
     * 1. 新增公告
     * <p>使用 useGeneratedKeys 自动回填 announcementId。
     *
     * @param announcement 公告实体（announcementId 插入后自动回填）
     * @return 影响行数
     */
    @Insert("INSERT INTO announcement(type, title, body, views, status) " +
            "VALUES(#{type}, #{title}, #{body}, #{views}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "announcementId", keyColumn = "announcement_id")
    int insert(Announcement announcement);

    /**
     * 2. 根据 ID 删除单条公告
     *
     * @param announcementId 公告主键
     * @return 影响行数
     */
    @Delete("DELETE FROM announcement WHERE announcement_id = #{announcementId}")
    int deleteById(Long announcementId);

    /**
     * 3. 批量删除公告
     * <p>使用 XML Mapper 中的 {@code <foreach>} 标签实现，详见 AnnouncementMapper.xml。
     * <p><b>修复</b>：原 JdbcTemplate 手动拼接 "?,?,?" 占位符，此方法更安全可维护。
     *
     * @param ids 待删除的公告 ID 列表（不能为空）
     * @return 影响行数
     */
    int deleteBatch(@Param("ids") List<Long> ids);

    /**
     * 4. 更新公告（全字段更新，使用公告对象自带的 ID）
     *
     * @param announcement 包含完整信息的公告实体
     * @return 影响行数
     */
    @Update("UPDATE announcement SET type = #{type}, title = #{title}, body = #{body}, " +
            "status = #{status}, views = #{views} WHERE announcement_id = #{announcementId}")
    int update(Announcement announcement);

    /**
     * 4b. 根据外部 ID 参数更新公告
     * <p><b>注意</b>：与 {@link #update} 功能相同，区别在于使用独立的 {@code announcementId} 参数而非实体内的 ID。
     * 保留此方法以兼容原有调用，建议统一使用 {@link #update}。
     *
     * @param announcement   公告实体（title/body/type/status/views 将被更新）
     * @param announcementId 目标公告 ID
     * @return 影响行数
     */
    @Update("UPDATE announcement SET type = #{a.type}, title = #{a.title}, body = #{a.body}, " +
            "status = #{a.status}, views = #{a.views} WHERE announcement_id = #{announcementId}")
    int updatebyId(@Param("a") Announcement announcement, @Param("announcementId") Long announcementId);

    /**
     * 5. 更新公告状态
     *
     * @param announcementId 公告 ID
     * @param status         新状态（如 '发布中' / '已下线'）
     * @return 影响行数
     */
    @Update("UPDATE announcement SET status = #{status} WHERE announcement_id = #{announcementId}")
    int updateStatus(@Param("announcementId") Long announcementId, @Param("status") String status);

    /**
     * 6. 增加浏览量（+1）
     *
     * @param announcementId 公告 ID
     * @return 影响行数
     */
    @Update("UPDATE announcement SET views = views + 1 WHERE announcement_id = #{announcementId}")
    int incrementViews(Long announcementId);

    /**
     * 7. 根据 ID 查询公告
     *
     * @param announcementId 公告主键
     * @return 公告实体，不存在返回 null
     */
    @Select("SELECT * FROM announcement WHERE announcement_id = #{announcementId}")
    Announcement findById(Long announcementId);

    /**
     * 8. 查询所有公告（按 ID 倒序）
     *
     * @return 公告列表
     */
    @Select("SELECT * FROM announcement ORDER BY announcement_id DESC")
    List<Announcement> findAll();

    /**
     * 9. 查询活跃公告（状态为"发布中"）
     *
     * @return 发布中的公告列表
     */
    @Select("SELECT * FROM announcement WHERE status = '发布中' ORDER BY announcement_id DESC")
    List<Announcement> findActive();

    /**
     * 10. 按类型查询公告
     *
     * @param type 公告类型
     * @return 该类型的公告列表
     */
    @Select("SELECT * FROM announcement WHERE type = #{type} ORDER BY announcement_id DESC")
    List<Announcement> findByType(String type);

    /**
     * 11. 按状态查询公告
     *
     * @param status 公告状态
     * @return 该状态的公告列表
     */
    @Select("SELECT * FROM announcement WHERE status = #{status} ORDER BY announcement_id DESC")
    List<Announcement> findByStatus(String status);

    /**
     * 12. 按类型和状态查询
     *
     * @param type   公告类型
     * @param status 公告状态
     * @return 匹配的公告列表
     */
    @Select("SELECT * FROM announcement WHERE type = #{type} AND status = #{status} ORDER BY announcement_id DESC")
    List<Announcement> findByTypeAndStatus(@Param("type") String type, @Param("status") String status);

    /**
     * 13. 按关键词搜索公告（标题或内容模糊匹配）
     * <p>注意：{@code searchPattern} 需要调用方自行拼接 '%'，例如 "%" + keyword + "%"。
     *
     * @param searchPattern 搜索模式字符串（含 % 通配符）
     * @return 匹配的公告列表
     */
    @Select("SELECT * FROM announcement WHERE title LIKE #{p} OR body LIKE #{p} ORDER BY announcement_id DESC")
    List<Announcement> searchByKeyword(@Param("p") String searchPattern);

    /**
     * 14. 热门公告（按浏览量倒序，仅发布中）
     *
     * @param limit 返回数量上限
     * @return 热门公告列表
     */
    @Select("SELECT * FROM announcement WHERE status = '发布中' ORDER BY views DESC LIMIT #{limit}")
    List<Announcement> findPopular(int limit);

    /**
     * 15. 分页查询公告
     *
     * @param pageSize 每页数量
     * @param offset   偏移量
     * @return 当前页公告列表
     */
    @Select("SELECT * FROM announcement ORDER BY announcement_id DESC LIMIT #{pageSize} OFFSET #{offset}")
    List<Announcement> findByPage(@Param("pageSize") int pageSize, @Param("offset") int offset);

    /**
     * 16. 按状态分页查询
     *
     * @param status   公告状态
     * @param pageSize 每页数量
     * @param offset   偏移量
     * @return 当前页公告列表
     */
    @Select("SELECT * FROM announcement WHERE status = #{status} ORDER BY announcement_id DESC LIMIT #{pageSize} OFFSET #{offset}")
    List<Announcement> findByPageWithStatus(@Param("status") String status,
                                            @Param("pageSize") int pageSize,
                                            @Param("offset") int offset);

    /**
     * 17. 获取公告总数
     *
     * @return 公告总数
     */
    @Select("SELECT COUNT(*) FROM announcement")
    int countAll();

    /**
     * 18. 按状态统计公告数量
     *
     * @param status 公告状态
     * @return 该状态的公告数量
     */
    @Select("SELECT COUNT(*) FROM announcement WHERE status = #{status}")
    int countByStatus(String status);

    /**
     * 19. 获取所有公告的总浏览量
     * <p>使用 COALESCE 防止 SUM 在无数据时返回 null。
     *
     * @return 总浏览量
     */
    @Select("SELECT COALESCE(SUM(views), 0) FROM announcement")
    int sumViews();
}
