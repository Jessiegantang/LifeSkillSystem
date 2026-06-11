package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.ContentDetailView;
import org.apache.ibatis.annotations.*;

/**
 * ContentDetailViewMapper — 内容详情视图 MyBatis Mapper 接口
 *
 * <p>对应数据库视图：{@code v_content_published}
 */
@Mapper
public interface ContentDetailViewMapper {

    /**
     * 根据主键 ID 查询已发布内容的详情
     *
     * @param cid 内容主键 ID
     * @return 内容详情视图实体
     */
    @Select("SELECT * FROM v_content_published WHERE content_id = #{cid}")
    ContentDetailView findById(Integer cid);

    /**
     * 增加文章浏览量
     *
     * @param cid 内容主键 ID
     * @return 影响行数
     */
    @Update("UPDATE content SET views = COALESCE(views, 0) + 1 WHERE content_id = #{cid}")
    int incrementViews(Integer cid);
}
