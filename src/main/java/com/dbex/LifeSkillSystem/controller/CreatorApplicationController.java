package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.CreatorApplication;
import com.dbex.LifeSkillSystem.service.CreatorApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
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

    /**
     * 1. 用户提交申请
     * 请求方式: POST
     * URL: /api/creator-applications/submit
     * 参数(JSON): { "userId": 1, "type": "美食达人" }
     */
    @PostMapping("/submit")
    public String submitApplication(@RequestBody CreatorApplication application) {
        try {
            boolean success = creatorApplicationService.submitApplication(application);
            if (success) {
                return "申请提交成功，请等待审核";
            } else {
                return "申请提交失败";
            }
        } catch (Exception e) {
            return "发生错误: " + e.getMessage();
        }
    }

    /**
     * 2. 查询某个用户的申请记录
     * 请求方式: GET
     * URL: /api/creator-applications/user/1
     */
    @GetMapping("/user/{userId}")
    public List<CreatorApplication> getUserApplications(@PathVariable Long userId) {
        return creatorApplicationService.getUserApplications(userId);
    }

    /**
     * 3. 管理员获取所有“待审核”的申请
     * 请求方式: GET
     * URL: /api/creator-applications/pending
     */
    @GetMapping("/pending")
    public List<CreatorApplication> getPendingApplications() {
        return creatorApplicationService.getPendingApplications();
    }

    /**
     * 4. 管理员通过审核
     * 请求方式: POST
     * URL: /api/creator-applications/approve/5  (5是申请ID)
     */
    @PostMapping("/approve/{applicationId}")
    public String approveApplication(@PathVariable Long applicationId) {
        boolean success = creatorApplicationService.approveApplication(applicationId);
        return success ? "审核已通过" : "操作失败";
    }

    /**
     * 5. 管理员拒绝申请
     * 请求方式: POST
     * URL: /api/creator-applications/reject/5
     */
    @PostMapping("/reject/{applicationId}")
    public String rejectApplication(@PathVariable Long applicationId) {
        boolean success = creatorApplicationService.rejectApplication(applicationId);
        return success ? "申请已拒绝" : "操作失败";
    }
}