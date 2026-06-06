// src/main/java/com/dbex/LifeSkillSystem/Dao/ContentDetailDao.java
package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.ContentDetailView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public class ContentDetailViewDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 自动映射字段
    private final RowMapper<ContentDetailView> rowMapper = new BeanPropertyRowMapper<>(ContentDetailView.class);


    public ContentDetailView findById(Integer cid) {
        String sql = "SELECT * FROM v_content_published WHERE content_id = ?";

        try {
            List<ContentDetailView> results = jdbcTemplate.query(sql, rowMapper, cid);
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            System.err.println("查询内容详情失败，ID: " + cid + ", 错误: " + e.getMessage());
            return null;
        }
    }

    /**
     * 增加浏览量

     */
    public int incrementViews(Integer cid) {
        String sql = "UPDATE content SET views = COALESCE(views, 0) + 1 WHERE content_id = ?";
        return jdbcTemplate.update(sql, cid);
    }
}