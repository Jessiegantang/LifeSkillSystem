package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.SkillSearchView;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * SkillSearchViewMapper — 搜索视图数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库视图：{@code v_skill_search}
 */
@Mapper
public interface SkillSearchViewMapper {

    /**
     * 根据关键字查询搜索视图列表（前后模糊匹配 title 或 preview）
     *
     * @param searchPattern 模糊匹配字符串（如 "%关键字%"）
     * @return 匹配的搜索视图实体列表
     */
    @Select("SELECT * FROM v_skill_search WHERE title LIKE #{searchPattern} OR preview LIKE #{searchPattern} ORDER BY content_id DESC")
    List<SkillSearchView> searchByKeyword(String searchPattern);
}
