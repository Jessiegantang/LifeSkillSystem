package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Admin;
import com.dbex.LifeSkillSystem.mapper.AdminMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AdminDao — 管理员数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link AdminMapper}。
 *
 * <p><b>主要改进</b>：
 * <ul>
 *   <li>主键回填由 MyBatis {@code useGeneratedKeys} 自动完成</li>
 *   <li>原 {@code EmptyResultDataAccessException} try-catch 已不再需要，MyBatis 返回 null</li>
 *   <li>字段映射由 {@code map-underscore-to-camel-case} 统一处理</li>
 * </ul>
 */
@Repository
public class AdminDao {

    @Autowired
    private AdminMapper adminMapper;

    // --- 1. 新增管理员 ---
    public int insert(Admin admin) {
        return adminMapper.insert(admin);
    }

    // --- 2. 根据ID删除管理员 ---
    public int deleteById(Long adminId) {
        return adminMapper.deleteById(adminId);
    }

    // --- 3. 更新管理员信息 ---
    public int update(Admin admin) {
        return adminMapper.update(admin);
    }

    // --- 4. 根据ID查询管理员 ---
    public Admin findById(Long adminId) {
        return adminMapper.findById(adminId);
    }

    // --- 5. 根据管理员名称查询 ---
    public Admin findByAdminName(String adminName) {
        return adminMapper.findByAdminName(adminName);
    }

    // --- 6. 根据邮箱查询 ---
    public Admin findByEmail(String email) {
        return adminMapper.findByEmail(email);
    }

    // --- 7. 根据手机号查询 ---
    public Admin findByPhone(String phone) {
        return adminMapper.findByPhone(phone);
    }

    // --- 8. 查询所有管理员 ---
    public List<Admin> findAll() {
        return adminMapper.findAll();
    }

    // --- 9. 更新最后登录时间 ---
    public int updateLastLogin(Long adminId, String lastLogin) {
        return adminMapper.updateLastLogin(adminId, lastLogin);
    }

    // --- 10. 修改密码 ---
    public int changePassword(Long adminId, String oldPassword, String newPassword) {
        return adminMapper.changePassword(adminId, oldPassword, newPassword);
    }

    // --- 11. 检查管理员是否存在 ---
    public int countByAdminName(String adminName) {
        return adminMapper.countByAdminName(adminName);
    }

    // --- 12. 检查邮箱是否已存在 ---
    public int countByEmail(String email) {
        return adminMapper.countByEmail(email);
    }

    // --- 13. 检查手机号是否已存在 ---
    public int countByPhone(String phone) {
        return adminMapper.countByPhone(phone);
    }

    // --- 14. 获取管理员总数 ---
    public int countAll() {
        return adminMapper.countAll();
    }
}