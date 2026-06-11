package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.Admin;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * AdminMapper — 管理员数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库表：{@code admin}
 * <p>字段映射：下划线列名自动转驼峰（由 application.yml 中 map-underscore-to-camel-case: true 保证）
 * <p>例：{@code admin_id → adminId}，{@code admin_name → adminName}，{@code last_login → lastLogin}
 *
 * <p><b>迁移说明</b>：本接口替代原 JdbcTemplate 实现，
 * {@link com.dbex.LifeSkillSystem.Dao.AdminDao} 已改为委托本 Mapper。
 *
 * @author refactored from JdbcTemplate
 */
@Mapper
public interface AdminMapper {

    /**
     * 1. 新增管理员
     * <p>使用 useGeneratedKeys 自动回填 adminId。
     *
     * @param admin 管理员实体（adminId 插入后自动回填）
     * @return 影响行数
     */
    @Insert("INSERT INTO admin(admin_name, password, phone, email) VALUES(#{adminName}, #{password}, #{phone}, #{email})")
    @Options(useGeneratedKeys = true, keyProperty = "adminId", keyColumn = "admin_id")
    int insert(Admin admin);

    /**
     * 2. 根据 ID 删除管理员
     *
     * @param adminId 管理员主键
     * @return 影响行数
     */
    @Delete("DELETE FROM admin WHERE admin_id = #{adminId}")
    int deleteById(Long adminId);

    /**
     * 3. 更新管理员信息（名称、密码、手机、邮箱）
     *
     * @param admin 包含完整信息的管理员实体
     * @return 影响行数
     */
    @Update("UPDATE admin SET admin_name = #{adminName}, password = #{password}, " +
            "phone = #{phone}, email = #{email} WHERE admin_id = #{adminId}")
    int update(Admin admin);

    /**
     * 4. 根据 ID 查询管理员
     *
     * @param adminId 管理员主键
     * @return 管理员实体，不存在返回 null
     */
    @Select("SELECT * FROM admin WHERE admin_id = #{adminId}")
    Admin findById(Long adminId);

    /**
     * 5. 根据管理员名称查询
     *
     * @param adminName 管理员名称
     * @return 管理员实体，不存在返回 null
     */
    @Select("SELECT * FROM admin WHERE admin_name = #{adminName}")
    Admin findByAdminName(String adminName);

    /**
     * 6. 根据邮箱查询
     *
     * @param email 邮箱地址
     * @return 管理员实体，不存在返回 null
     */
    @Select("SELECT * FROM admin WHERE email = #{email}")
    Admin findByEmail(String email);

    /**
     * 7. 根据手机号查询
     *
     * @param phone 手机号码
     * @return 管理员实体，不存在返回 null
     */
    @Select("SELECT * FROM admin WHERE phone = #{phone}")
    Admin findByPhone(String phone);

    /**
     * 8. 查询所有管理员（按 admin_id 倒序）
     *
     * @return 管理员列表
     */
    @Select("SELECT * FROM admin ORDER BY admin_id DESC")
    List<Admin> findAll();

    /**
     * 9. 更新最后登录时间
     * <p>注意：原方法参数类型为 String，此处保持一致（允许传入格式化时间字符串）。
     *
     * @param adminId   管理员 ID
     * @param lastLogin 最后登录时间字符串
     * @return 影响行数
     */
    @Update("UPDATE admin SET last_login = #{lastLogin} WHERE admin_id = #{adminId}")
    int updateLastLogin(@Param("adminId") Long adminId, @Param("lastLogin") String lastLogin);

    /**
     * 10. 修改密码（需同时验证旧密码）
     *
     * @param adminId     管理员 ID
     * @param oldPassword 当前密码（验证身份）
     * @param newPassword 新密码
     * @return 影响行数（0 表示旧密码不匹配）
     */
    @Update("UPDATE admin SET password = #{newPassword} WHERE admin_id = #{adminId} AND password = #{oldPassword}")
    int changePassword(@Param("adminId") Long adminId,
                       @Param("oldPassword") String oldPassword,
                       @Param("newPassword") String newPassword);

    /**
     * 11. 检查管理员名是否已存在（用于注册查重）
     *
     * @param adminName 管理员名称
     * @return 存在数量（0 或 1）
     */
    @Select("SELECT COUNT(*) FROM admin WHERE admin_name = #{adminName}")
    int countByAdminName(String adminName);

    /**
     * 12. 检查邮箱是否已存在
     *
     * @param email 邮箱地址
     * @return 存在数量（0 或 1）
     */
    @Select("SELECT COUNT(*) FROM admin WHERE email = #{email}")
    int countByEmail(String email);

    /**
     * 13. 检查手机号是否已存在
     *
     * @param phone 手机号码
     * @return 存在数量（0 或 1）
     */
    @Select("SELECT COUNT(*) FROM admin WHERE phone = #{phone}")
    int countByPhone(String phone);

    /**
     * 14. 获取管理员总数
     *
     * @return 管理员总数
     */
    @Select("SELECT COUNT(*) FROM admin")
    int countAll();
}
