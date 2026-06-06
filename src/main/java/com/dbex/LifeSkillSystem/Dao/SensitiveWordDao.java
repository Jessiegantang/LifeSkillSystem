package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.SensitiveWord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class SensitiveWordDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 自动映射：word_id -> wordId, word_type -> wordType
    private final RowMapper<SensitiveWord> rowMapper = new BeanPropertyRowMapper<>(SensitiveWord.class);

    // --- 1. 新增敏感词 ---
//    ================kuang
    public int insert(SensitiveWord sensitiveWord) {
        String sql = "INSERT INTO sensitiveword(word, word_type, status) VALUES(?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, sensitiveWord.getWord());
            ps.setString(2, sensitiveWord.getWordType());
            ps.setString(3, sensitiveWord.getStatus());
            return ps;
        }, keyHolder);

        if (keyHolder.getKeys() != null && !keyHolder.getKeys().isEmpty()) {
            // 从返回的键值映射中获取 word_id
            Number generatedId = (Number) keyHolder.getKeys().get("word_id");
            if (generatedId != null) {
                sensitiveWord.setWordId(generatedId.longValue());
            }
        }
        return rows;
    }

    // --- 2. 删除敏感词 ---
    public int deleteById(Long wordId) {
        String sql = "DELETE FROM sensitiveword WHERE word_id = ?";
        return jdbcTemplate.update(sql, wordId);
    }

    // --- 3. 修改敏感词信息 ---
    public int update(SensitiveWord sensitiveWord) {
        String sql = "UPDATE sensitiveword SET word = ?, word_type = ?, status = ? WHERE word_id = ?";
        return jdbcTemplate.update(sql,
                sensitiveWord.getWord(),
                sensitiveWord.getWordType(),
                sensitiveWord.getStatus(),
                sensitiveWord.getWordId());
    }

    // --- 4. 修改状态专用 ---
    public int updateStatus(Long wordId, String status) {
        String sql = "UPDATE sensitiveword SET status = ? WHERE word_id = ?";
        return jdbcTemplate.update(sql, status, wordId);
    }

    // --- 5. 查询所有敏感词（后台管理列表用） ---
    public List<SensitiveWord> findAll() {
        String sql = "SELECT * FROM sensitiveword";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // --- 6. 查询所有“启用”状态的敏感词（过滤用） ---
    public List<SensitiveWord> findAllActive() {
        String sql = "SELECT * FROM sensitiveword WHERE status = '启用'";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // --- 7. 查重（防止添加重复的词） ---
    public SensitiveWord findByWord(String word) {
        String sql = "SELECT * FROM sensitiveword WHERE word = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, word);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}