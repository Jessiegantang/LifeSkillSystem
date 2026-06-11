package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.SensitiveWord;
import com.dbex.LifeSkillSystem.mapper.SensitiveWordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * SensitiveWordDao — 敏感词数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link SensitiveWordMapper}。
 */
@Repository
public class SensitiveWordDao {

    @Autowired
    private SensitiveWordMapper sensitiveWordMapper;

    // --- 1. 新增敏感词 ---
    public int insert(SensitiveWord sensitiveWord) {
        return sensitiveWordMapper.insert(sensitiveWord);
    }

    // --- 2. 删除敏感词 ---
    public int deleteById(Long wordId) {
        return sensitiveWordMapper.deleteById(wordId);
    }

    // --- 3. 修改敏感词信息 ---
    public int update(SensitiveWord sensitiveWord) {
        return sensitiveWordMapper.update(sensitiveWord);
    }

    // --- 4. 修改状态专用 ---
    public int updateStatus(Long wordId, String status) {
        return sensitiveWordMapper.updateStatus(wordId, status);
    }

    // --- 5. 查询所有敏感词（后台管理列表用） ---
    public List<SensitiveWord> findAll() {
        return sensitiveWordMapper.findAll();
    }

    // --- 6. 查询所有“启用”状态 of 敏感词（过滤用） ---
    public List<SensitiveWord> findAllActive() {
        return sensitiveWordMapper.findAllActive();
    }

    // --- 7. 查重（防止添加重复的词） ---
    public SensitiveWord findByWord(String word) {
        return sensitiveWordMapper.findByWord(word);
    }
}