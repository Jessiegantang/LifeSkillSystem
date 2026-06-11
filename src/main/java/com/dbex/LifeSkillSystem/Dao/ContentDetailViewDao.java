// src/main/java/com/dbex/LifeSkillSystem/Dao/ContentDetailDao.java
package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.ContentDetailView;
import com.dbex.LifeSkillSystem.mapper.ContentDetailViewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * ContentDetailViewDao — 内容详情视图数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link ContentDetailViewMapper}。
 */
@Repository
public class ContentDetailViewDao {

    @Autowired
    private ContentDetailViewMapper contentDetailViewMapper;

    public ContentDetailView findById(Integer cid) {
        try {
            return contentDetailViewMapper.findById(cid);
        } catch (Exception e) {
            System.err.println("查询内容详情失败，ID: " + cid + ", 错误: " + e.getMessage());
            return null;
        }
    }

    /**
     * 增加浏览量
     */
    public int incrementViews(Integer cid) {
        return contentDetailViewMapper.incrementViews(cid);
    }
}