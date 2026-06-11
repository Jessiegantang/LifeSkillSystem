package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Users;
import com.dbex.LifeSkillSystem.mapper.UsersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UsersDao — 用户数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link UsersMapper}。
 *
 * <p><b>主要改进</b>：
 * <ul>
 *   <li>主键回填由 MyBatis {@code useGeneratedKeys} 自动完成，不再需要 KeyHolder + 大小写兼容处理</li>
 *   <li>字段映射由 {@code map-underscore-to-camel-case} 统一处理，不再需要手写 RowMapper</li>
 *   <li>查不到数据时 MyBatis 自动返回 null，无需 try-catch EmptyResultDataAccessException</li>
 * </ul>
 */
@Repository
public class UsersDao {

    @Autowired
    private UsersMapper usersMapper;

    // --- 1. 新增用户 (注册) ---
    public int insert(Users user) {
        return usersMapper.insert(user);
    }

    // --- 2. 根据用户名查询 (用于登录) ---
    public Users findByUsername(String username) {
        return usersMapper.findByUsername(username);
    }

    // --- 3. 根据用户名和密码查询 (用于登录验证) ---
    public Users findByUsernameAndPassword(String username, String password) {
        return usersMapper.findByUsernameAndPassword(username, password);
    }

    // --- 4. 根据ID查询 (用于获取个人信息) ---
    public Users findById(Long userId) {
        return usersMapper.findById(userId);
    }

    // --- 5. 更新个人信息 (邮箱, 密码) ---
    public int updateInfo(Users user) {
        return usersMapper.updateInfo(user);
    }

    // --- 6. 更新密码 ---
    public boolean updatePassword(String username, String newPassword) {
        int rows = usersMapper.updatePassword(username, newPassword);
        return rows > 0;
    }

    // --- 7. 管理员修改用户状态 ---
    public int updateStatus(Long userId, String accountStatus) {
        return usersMapper.updateStatus(userId, accountStatus);
    }

    // --- 8. 获取所有用户列表 (管理员用) ---
    public List<Users> findAll() {
        return usersMapper.findAll();
    }

    // --- 9. 检查用户名是否存在 ---
    public boolean existsByUsername(String username) {
        return usersMapper.countByUsername(username) > 0;
    }

    // --- 10. 更新用户信息（完整）---
    public int update(Users user) {
        return usersMapper.update(user);
    }

    // --- 11. 删除用户 ---
    public int delete(Long userId) {
        return usersMapper.delete(userId);
    }
}