package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.SkillSearchView;
import com.dbex.LifeSkillSystem.mapper.SkillSearchViewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * SkillSearchViewDao — 搜索视图数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link SkillSearchViewMapper}。
 */
@Repository
public class SkillSearchViewDao {

    @Autowired
    private SkillSearchViewMapper skillSearchViewMapper;

    public List<SkillSearchView> searchByKeyword(String keyword) {
        // 构建搜索模式（前后模糊匹配）
        String searchPattern = "%" + keyword + "%";
        return skillSearchViewMapper.searchByKeyword(searchPattern);
    }
}
