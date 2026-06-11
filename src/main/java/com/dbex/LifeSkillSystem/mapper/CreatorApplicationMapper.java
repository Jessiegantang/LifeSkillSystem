package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.CreatorApplication;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * CreatorApplicationMapper — 创作者申请数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库表：{@code creatorapplication}
 */
@Mapper
public interface CreatorApplicationMapper {

    /**
     * 1. 提交申请 (新增)
     */
    @Insert("INSERT INTO creatorapplication(user_id, type, status, apply_time) " +
            "VALUES(#{userId}, #{type}, #{status}, #{applyTime})")
    @Options(useGeneratedKeys = true, keyProperty = "applicationId", keyColumn = "application_id")
    int insert(CreatorApplication application);

    /**
     * 2. 根据ID查询单条申请
     */
    @Select("SELECT * FROM creatorapplication WHERE application_id = #{applicationId}")
    CreatorApplication findById(Long applicationId);

    /**
     * 3. 查询某用户的所有申请
     */
    @Select("SELECT * FROM creatorapplication WHERE user_id = #{userId}")
    List<CreatorApplication> findByUserId(Long userId);

    /**
     * 4. 查询所有申请 (按状态筛选)
     */
    @Select("SELECT * FROM creatorapplication WHERE status = #{status}")
    List<CreatorApplication> findByStatus(String status);

    /**
     * 5. 查询所有申请
     */
    @Select("SELECT * FROM creatorapplication")
    List<CreatorApplication> findAll();

    /**
     * 6. 更新审核状态
     */
    @Update("UPDATE creatorapplication SET status = #{status} WHERE application_id = #{applicationId}")
    int updateStatus(@Param("applicationId") Long applicationId, @Param("status") String status);
}
