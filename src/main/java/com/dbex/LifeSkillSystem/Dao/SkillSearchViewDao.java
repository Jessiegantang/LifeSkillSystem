package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.SkillSearchView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public class SkillSearchViewDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 使用 BeanPropertyRowMapper 自动映射字段
    private final RowMapper<SkillSearchView> rowMapper = new BeanPropertyRowMapper<>(SkillSearchView.class);

    public List<SkillSearchView> searchByKeyword(String keyword) {
        // 构建搜索模式（前后模糊匹配）
        String searchPattern = "%" + keyword + "%";

        // 搜索 SQL：在标题或预览内容中查找关键词
        String sql = "SELECT * FROM v_skill_search " +
                "WHERE title LIKE ? OR preview LIKE ? " +
                "ORDER BY content_id DESC";

        // 执行查询并返回结果
        return jdbcTemplate.query(sql, rowMapper, searchPattern, searchPattern);
    }
}
