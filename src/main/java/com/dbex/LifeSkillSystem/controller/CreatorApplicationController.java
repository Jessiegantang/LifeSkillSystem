package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.CreatorApplication;
import com.dbex.LifeSkillSystem.entity.Users;
import com.dbex.LifeSkillSystem.service.CreatorApplicationService;
import com.dbex.LifeSkillSystem.service.UsersService;
import com.dbex.LifeSkillSystem.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 创作者申请控制器
 * 负责接收前端的请求（提交申请、审核、查询列表）
 */
@RestController // 标记这是一个返回 JSON 数据的控制器
@RequestMapping("/api/creator-applications") // 统一的基础 URL，前端访问时要加这个前缀
@CrossOrigin // 允许跨域，方便前端（Vue/React）调用接口，防止报 CORS 错误
public class CreatorApplicationController {

    @Autowired
    private CreatorApplicationService creatorApplicationService;

    @Autowired
    private UsersService usersService;

    /**
     * 1. 用户提交申请
     * 请求方式: POST
     * URL: /api/creator-applications/submit
     * 参数(JSON): { "userId": 1, "type": "美食达人" }
     */
    @PostMapping("/submit")
    public Result<?> submitApplication(@RequestBody CreatorApplication application) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return Result.error(401, "请先登录");
            }
            String username = auth.getName();
            Users user = usersService.getUserInfo(username);
            if (user == null) {
                return Result.error(401, "用户不存在");
            }
            application.setUserId(user.getUserId());

            boolean success = creatorApplicationService.submitApplication(application);
            if (success) {
                return Result.success("申请提交成功，请等待审核", null);
            } else {
                return Result.error(400, "申请提交失败");
            }
        } catch (Exception e) {
            return Result.error(500, "发生错误: " + e.getMessage());
        }
    }

    /**
     * 2. 查询某个用户的申请记录
     * 请求方式: GET
     * URL: /api/creator-applications/user/1
     */
    @GetMapping("/user/{userId}")
    public Result<?> getUserApplications(@PathVariable Long userId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return Result.error(401, "请先登录");
            }
            String username = auth.getName();
            Users user = usersService.getUserInfo(username);
            if (user == null) {
                return Result.error(401, "用户不存在");
            }
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (!user.getUserId().equals(userId) && !isAdmin) {
                return Result.error(403, "无权访问此用户的申请记录");
            }

            List<CreatorApplication> list = creatorApplicationService.getUserApplications(userId);
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 3. 管理员获取所有“待审核”的申请
     * 请求方式: GET
     * URL: /api/creator-applications/pending
     */
    @GetMapping("/pending")
    public Result<?> getPendingApplications() {
        try {
            List<CreatorApplication> list = creatorApplicationService.getPendingApplications();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 4. 管理员通过审核
     * 请求方式: POST
     * URL: /api/creator-applications/approve/5  (5是申请ID)
     */
    @PostMapping("/approve/{applicationId}")
    public Result<?> approveApplication(@PathVariable Long applicationId) {
        try {
            boolean success = creatorApplicationService.approveApplication(applicationId);
            return success ? Result.success("审核已通过", null) : Result.error(400, "操作失败");
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 5. 管理员拒绝申请
     * 请求方式: POST
     * URL: /api/creator-applications/reject/5
     */
    @PostMapping("/reject/{applicationId}")
    public Result<?> rejectApplication(@PathVariable Long applicationId) {
        try {
            boolean success = creatorApplicationService.rejectApplication(applicationId);
            return success ? Result.success("申请已拒绝", null) : Result.error(400, "操作失败");
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
}