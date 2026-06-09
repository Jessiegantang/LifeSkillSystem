package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.common.Result;
import com.dbex.LifeSkillSystem.controller.CreatorApplicationController;
import com.dbex.LifeSkillSystem.controller.UsersController;
import com.dbex.LifeSkillSystem.entity.CreatorApplication;
import com.dbex.LifeSkillSystem.entity.Users;
import com.dbex.LifeSkillSystem.security.JwtUtils;
import com.dbex.LifeSkillSystem.service.UsersService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class SecurityHarkeningTest {

    @Autowired
    private UsersController usersController;

    @Autowired
    private CreatorApplicationController creatorApplicationController;

    @Autowired
    private UsersService usersService;

    @Autowired
    private JwtUtils jwtUtils;

    @AfterEach
    public void cleanup() {
        SecurityContextHolder.clearContext();
    }

    private void mockLoginUser(String username, String role) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                username, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    public void testUserInfoHorizontalProtection() {
        // Mock 登录用户为 jessie (角色 USER)
        mockLoginUser("jessie", "USER");

        String token = jwtUtils.generateToken(1L, "jessie", "author");

        // 1. 查询自己，应该允许通过 (返回成功或非 403 错误)
        Result<?> selfResult = usersController.getUserInfo("jessie", token);
        assertThat(selfResult.getCode()).isNotEqualTo(403);

        // 2. 越权查询他人 user2，应该返回 403
        Result<?> otherResult = usersController.getUserInfo("user2", token);
        assertThat(otherResult.getCode()).isEqualTo(403);
        assertThat(otherResult.getMessage()).contains("无权访问此用户信息");

        // 3. Mock 登录用户为 admin01 (角色 ADMIN)
        mockLoginUser("admin01", "ADMIN");
        String adminToken = jwtUtils.generateToken(100L, "admin01", "admin");

        // 4. 管理员查询他人 user2，应该越过 403 检查
        Result<?> adminQueryResult = usersController.getUserInfo("user2", adminToken);
        assertThat(adminQueryResult.getCode()).isNotEqualTo(403);
    }

    @Test
    public void testUpdatePasswordHorizontalProtection() {
        // Mock 登录用户为 jessie (角色 USER)
        mockLoginUser("jessie", "USER");

        Map<String, String> body = new HashMap<>();
        body.put("username", "jessie");
        body.put("oldPassword", "123456");
        body.put("newPassword", "654321");
        body.put("confirmPassword", "654321");

        // 1. 修改自己密码，应该允许通过
        Result<?> selfResult = usersController.updatePassword(body);
        assertThat(selfResult.getCode()).isNotEqualTo(403);

        // 2. 越权修改他人密码，应该返回 403
        body.put("username", "user2");
        Result<?> otherResult = usersController.updatePassword(body);
        assertThat(otherResult.getCode()).isEqualTo(403);
        assertThat(otherResult.getMessage()).contains("无权修改其他用户的密码");
    }

    @Test
    public void testCreatorApplicationsUserHorizontalProtection() {
        // 获取真实存在的用户 "jessie"
        Users user = usersService.getUserInfo("jessie");
        Long myUserId = (user != null) ? user.getUserId() : 1L;
        Long otherUserId = myUserId + 1000L;

        // Mock 登录用户为 jessie
        mockLoginUser("jessie", "USER");

        // 1. 查询自己 的申请记录，应当允许
        Result<?> selfResult = creatorApplicationController.getUserApplications(myUserId);
        assertThat(selfResult.getCode()).isNotEqualTo(403);

        // 2. 越权查询他人 的申请记录，应当被拦截并返回 403
        Result<?> otherResult = creatorApplicationController.getUserApplications(otherUserId);
        assertThat(otherResult.getCode()).isEqualTo(403);
        assertThat(otherResult.getMessage()).contains("无权访问此用户的申请记录");

        // 3. Mock 登录用户为管理员
        mockLoginUser("admin01", "ADMIN");

        // 4. 管理员查询他人 的申请记录，应当允许
        Result<?> adminResult = creatorApplicationController.getUserApplications(otherUserId);
        assertThat(adminResult.getCode()).isNotEqualTo(403);
    }

    @Test
    public void testCreatorApplicationSubmitForceUserId() {
        // 获取真实存在的用户 "jessie"
        Users user = usersService.getUserInfo("jessie");
        Long myUserId = (user != null) ? user.getUserId() : 1L;

        // Mock 登录用户为 jessie
        mockLoginUser("jessie", "USER");

        CreatorApplication app = new CreatorApplication();
        app.setUserId(myUserId + 1000L); // 故意伪造他人用户 ID
        app.setType("美食达人");

        // 提交申请，控制器内部会强制覆盖为当前登录用户 ID
        creatorApplicationController.submitApplication(app);

        // 验证被覆盖的 ID
        assertThat(app.getUserId()).isEqualTo(myUserId);
    }
}
