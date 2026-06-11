package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.CreatorApplication;
import com.dbex.LifeSkillSystem.mapper.CreatorApplicationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * CreatorApplicationDao — 创作者申请数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link CreatorApplicationMapper}。
 */
@Repository
public class CreatorApplicationDao {

    @Autowired
    private CreatorApplicationMapper creatorApplicationMapper;

    // --- 1. 提交申请 (新增) ---
    public int insert(CreatorApplication application) {
        return creatorApplicationMapper.insert(application);
    }

    // --- 2. 根据ID查询单条申请 ---
    public CreatorApplication findById(Long applicationId) {
        return creatorApplicationMapper.findById(applicationId);
    }

    // --- 3. 查询某用户的所有申请 ---
    public List<CreatorApplication> findByUserId(Long userId) {
        return creatorApplicationMapper.findByUserId(userId);
    }

    // --- 4. 查询所有申请 (管理员用，按状态筛选) ---
    public List<CreatorApplication> findByStatus(String status) {
        return creatorApplicationMapper.findByStatus(status);
    }

    // --- 5. 查询所有申请 ---
    public List<CreatorApplication> findAll() {
        return creatorApplicationMapper.findAll();
    }

    // --- 6. 更新审核状态 ---
    public int updateStatus(Long applicationId, String status) {
        return creatorApplicationMapper.updateStatus(applicationId, status);
    }
}