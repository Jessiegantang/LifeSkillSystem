package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.Users;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * UsersMapper — 用户数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库表：{@code users}
 * <p>字段映射：下划线列名自动转驼峰（由 application.yml 中 map-underscore-to-camel-case: true 保证）
 *
 * <p><b>迁移说明</b>：本接口替代原 JdbcTemplate 实现，
 * {@link com.dbex.LifeSkillSystem.Dao.UsersDao} 已改为委托本 Mapper。
 *
 * @author refactored from JdbcTemplate
 */
@Mapper
public interface UsersMapper {

    /**
     * 1. 新增用户（注册）
     * <p>使用 useGeneratedKeys 自动回填 userId，无需手动处理 KeyHolder。
     *
     * @param user 用户实体（userId 插入后自动回填）
     * @return 影响行数
     */
    @Insert("INSERT INTO users(username, password, email, role, account_status, register_time) " +
            "VALUES(#{username}, #{password}, #{email}, #{role}, #{accountStatus}, #{registerTime})")
    @Options(useGeneratedKeys = true, keyProperty = "userId", keyColumn = "user_id")
    int insert(Users user);

    /**
     * 2. 根据用户名查询（登录用）
     *
     * @param username 用户名
     * @return 匹配的用户，不存在返回 null
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    Users findByUsername(String username);

    /**
     * 3. 根据用户名和密码查询（登录验证）
     *
     * @param username 用户名
     * @param password 密码（加密后）
     * @return 匹配的用户，不存在返回 null
     */
    @Select("SELECT * FROM users WHERE username = #{username} AND password = #{password}")
    Users findByUsernameAndPassword(@Param("username") String username, @Param("password") String password);

    /**
     * 4. 根据 ID 查询（获取个人信息）
     *
     * @param userId 用户主键
     * @return 用户实体，不存在返回 null
     */
    @Select("SELECT * FROM users WHERE user_id = #{userId}")
    Users findById(Long userId);

    /**
     * 5. 更新个人信息（邮箱、密码）
     *
     * @param user 包含 userId、email、password 的用户实体
     * @return 影响行数
     */
    @Update("UPDATE users SET email = #{email}, password = #{password} WHERE user_id = #{userId}")
    int updateInfo(Users user);

    /**
     * 6. 更新密码
     *
     * @param username    用户名
     * @param newPassword 新密码（加密后）
     * @return 影响行数 > 0 表示成功
     */
    @Update("UPDATE users SET password = #{newPassword} WHERE username = #{username}")
    int updatePassword(@Param("username") String username, @Param("newPassword") String newPassword);

    /**
     * 7. 管理员修改用户账号状态
     *
     * @param userId        目标用户 ID
     * @param accountStatus 新状态（如 'normal' / 'restricted' / 'banned'）
     * @return 影响行数
     */
    @Update("UPDATE users SET account_status = #{accountStatus} WHERE user_id = #{userId}")
    int updateStatus(@Param("userId") Long userId, @Param("accountStatus") String accountStatus);

    /**
     * 8. 获取所有用户列表（管理员用）
     *
     * @return 按 user_id 倒序的用户列表
     */
    @Select("SELECT * FROM users ORDER BY user_id DESC")
    List<Users> findAll();

    /**
     * 9. 检查用户名是否已存在（注册前查重）
     *
     * @param username 待检查的用户名
     * @return 存在返回 true
     */
    @Select("SELECT COUNT(*) FROM users WHERE username = #{username}")
    int countByUsername(String username);

    /**
     * 10. 更新用户完整信息（管理员编辑用户）
     *
     * @param user 包含完整信息的用户实体
     * @return 影响行数
     */
    @Update("UPDATE users SET username = #{username}, email = #{email}, role = #{role}, " +
            "account_status = #{accountStatus} WHERE user_id = #{userId}")
    int update(Users user);

    /**
     * 11. 删除用户
     *
     * @param userId 目标用户 ID
     * @return 影响行数
     */
    @Delete("DELETE FROM users WHERE user_id = #{userId}")
    int delete(Long userId);
}
