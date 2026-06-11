package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.SensitiveWord;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * SensitiveWordMapper — 敏感词数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库表：{@code sensitiveword}
 * <p>字段映射：下划线列名自动转驼峰（由全局配置保证）
 * <p>例：{@code word_id → wordId}，{@code word_type → wordType}
 *
 * <p><b>迁移说明</b>：本接口替代原 JdbcTemplate 实现，
 * {@link com.dbex.LifeSkillSystem.Dao.SensitiveWordDao} 已改为委托本 Mapper。
 *
 * @author refactored from JdbcTemplate
 */
@Mapper
public interface SensitiveWordMapper {

    /**
     * 1. 新增敏感词
     * <p>使用 useGeneratedKeys 自动回填 wordId。
     *
     * @param sensitiveWord 敏感词实体（wordId 插入后自动回填）
     * @return 影响行数
     */
    @Insert("INSERT INTO sensitiveword(word, word_type, status) VALUES(#{word}, #{wordType}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "wordId", keyColumn = "word_id")
    int insert(SensitiveWord sensitiveWord);

    /**
     * 2. 根据 ID 删除敏感词
     *
     * @param wordId 敏感词主键
     * @return 影响行数
     */
    @Delete("DELETE FROM sensitiveword WHERE word_id = #{wordId}")
    int deleteById(Long wordId);

    /**
     * 3. 更新敏感词信息（词内容、类型、状态）
     *
     * @param sensitiveWord 包含完整信息的敏感词实体
     * @return 影响行数
     */
    @Update("UPDATE sensitiveword SET word = #{word}, word_type = #{wordType}, status = #{status} WHERE word_id = #{wordId}")
    int update(SensitiveWord sensitiveWord);

    /**
     * 4. 更新敏感词状态（启用/禁用）
     *
     * @param wordId 敏感词 ID
     * @param status 新状态（如 '启用' / '禁用'）
     * @return 影响行数
     */
    @Update("UPDATE sensitiveword SET status = #{status} WHERE word_id = #{wordId}")
    int updateStatus(@Param("wordId") Long wordId, @Param("status") String status);

    /**
     * 5. 查询所有敏感词（后台管理列表用）
     *
     * @return 所有敏感词列表
     */
    @Select("SELECT * FROM sensitiveword")
    List<SensitiveWord> findAll();

    /**
     * 6. 查询所有"启用"状态的敏感词（内容过滤用）
     *
     * @return 启用状态的敏感词列表
     */
    @Select("SELECT * FROM sensitiveword WHERE status = '启用'")
    List<SensitiveWord> findAllActive();

    /**
     * 7. 根据词内容查询（用于防重复添加）
     *
     * @param word 敏感词内容
     * @return 敏感词实体，不存在返回 null
     */
    @Select("SELECT * FROM sensitiveword WHERE word = #{word}")
    SensitiveWord findByWord(String word);
}
