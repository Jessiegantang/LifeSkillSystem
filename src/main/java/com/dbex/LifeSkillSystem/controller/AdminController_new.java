package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.*;
import com.dbex.LifeSkillSystem.service.AdminService_new;
import com.dbex.LifeSkillSystem.security.JwtUtils;
import com.dbex.LifeSkillSystem.common.Result;
import com.dbex.LifeSkillSystem.mq.annotation.OperationLog;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController_new {

    @Autowired
    private AdminService_new adminServiceNew;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping
    public String adminPage(Model model) {
        return "admin"; // 返回 admin.html 模板
    }

    // 管理员登录页面
    @GetMapping("/login")
    public String loginPage() {
        return "admin-login"; // 返回登录页面模板
    }

    // 管理员登录处理
    @PostMapping("/login")
    public String login(@RequestParam String adminName, 
                       @RequestParam String password, 
                       HttpServletResponse response,
                       Model model) {
        try {
            Admin admin = adminServiceNew.login(adminName, password);
            model.addAttribute("admin", admin);
            
            // Set token cookie
            String token = jwtUtils.generateToken(admin.getAdminId(), admin.getAdminName(), "admin");
            Cookie cookie = new Cookie("token", token);
            cookie.setPath("/");
            cookie.setMaxAge(86400); // 1 day
            response.addCookie(cookie);

            return "redirect:/admin/dashboard"; // 登录成功跳转到仪表板
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin-login"; // 登录失败返回登录页面
        }
    }

    // 管理员仪表板
    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public Result<?> getDashboardStats() {
        try {
            Map<String, Object> stats = adminServiceNew.getDashboardStats();
            return Result.success("查询成功", stats);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 内容审核列表
    @GetMapping("/content-review")
    @ResponseBody
    public Result<?> getContentReviewbyStatus(
            @RequestParam(required = false, defaultValue = "全部内容") String status,
            @RequestParam (required = false, defaultValue = "all-content") String category
    ) {
        try {
            List<ContentUser_view> list = adminServiceNew.getContentReviewbyStatus_con_user_view(status, category);
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    //内容详情
    @GetMapping("/api/content/{contentId}")
    @ResponseBody
    public Result<?> getContent(@PathVariable Long contentId) {
        try {
            ContentUser_view view = adminServiceNew.getConbyConID_con_user_view(contentId);
            return Result.success("查询成功", view);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 用户管理列表
    @GetMapping("/users")
    @ResponseBody
    public Result<?> getUsers() {
        try {
            List<Users> list = adminServiceNew.getUsers();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 获取单个用户详情
    @GetMapping("/users/{userId}")
    @ResponseBody
    public Result<?> getUser(@PathVariable Long userId) {
        try {
            Users user = adminServiceNew.getUserById(userId);
            return Result.success("查询成功", user);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 敏感词管理列表
    @GetMapping("/sensitive-words")
    @ResponseBody
    public Result<?> getSensitiveWords() {
        try {
            List<SensitiveWord> list = adminServiceNew.getSensitiveWords();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 公告管理列表
    @GetMapping("/announcements")
    @ResponseBody
    public Result<?> getAnnouncements() {
        try {
            List<Announcement> list = adminServiceNew.getAnnouncements();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 获取单个公告详情
    @GetMapping("/announcements/{announcementId}")
    @ResponseBody
    public Result<?> getAnnouncement(@PathVariable Long announcementId) {
        try {
            Announcement announcement = adminServiceNew.getAnnouncementById(announcementId);
            return Result.success("查询成功", announcement);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 创作者申请列表
    @GetMapping("/creator-applications")
    @ResponseBody
    public Result<?> getCreatorApplications(@RequestParam(required = false, defaultValue = "all") String status) {
        try {
            List<CreatorApplication> list = adminServiceNew.getCreatorApplications(status);
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 管理员管理列表
    @GetMapping("/admins")
    @ResponseBody
    public Result<?> getAdmins() {
        try {
            List<Admin> list = adminServiceNew.getAdmins();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 审核内容 - 通过或拒绝
    @PostMapping("/content/{contentId}/review")
    @ResponseBody
    @OperationLog("审核内容")
    public Result<?> reviewContent(@PathVariable Long contentId,
                                           @RequestParam String decision,
                                           @RequestParam(required = false) Long adminId) {
        try {
            adminServiceNew.reviewContent(contentId, decision, adminId);
            return Result.success("内容审核处理成功", null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 删除内容
    @DeleteMapping("/content/{contentId}")
    @ResponseBody
    @OperationLog("删除内容")
    public Result<?> deleteContent(@PathVariable Long contentId) {
        try {
            boolean result = adminServiceNew.deleteContent(contentId);
            if (result) {
                return Result.success("内容删除成功", null);
            } else {
                return Result.error(400, "内容删除失败");
            }
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 添加敏感词
    @PostMapping("/sensitive-words")
    @ResponseBody
    @OperationLog("添加敏感词")
    public Result<?> addSensitiveWord(@RequestBody SensitiveWord sensitiveWord) {
        try {
            boolean result = adminServiceNew.addSensitiveWord(sensitiveWord);
            if (result) {
                return Result.success("敏感词添加成功", sensitiveWord);
            } else {
                return Result.error(400, "敏感词添加失败");
            }
        } catch (Exception e) {
            return Result.error(500, "添加敏感词时发生错误: " + e.getMessage());
        }
    }

    // 删除敏感词
    @DeleteMapping("/sensitive-words/{wordId}")
    @ResponseBody
    @OperationLog("删除敏感词")
    public Result<?> deleteSensitiveWord(@PathVariable Long wordId) {
        try {
            boolean result = adminServiceNew.deleteSensitiveWord(wordId);
            if (result) {
                return Result.success("敏感词删除成功", null);
            } else {
                return Result.error(400, "敏感词删除失败");
            }
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    //启用/禁用敏感词
    @PostMapping("/sensitive-words/{wordId}/{nextStatus}")
    @ResponseBody
    @OperationLog("修改敏感词状态")
    public Result<?> changeSensitiveWordStatus(@PathVariable Long wordId, @PathVariable String nextStatus) {
        try {
            boolean result = adminServiceNew.changeSensitiveWordStatus(wordId, nextStatus);
            if (result) {
                return Result.success("敏感词状态修改成功", null);
            } else {
                return Result.error(400, "敏感词状态修改失败");
            }
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 发布公告
    @PostMapping("/announcements")
    @ResponseBody
    public Result<?> createAnnouncement(@RequestBody Announcement announcement) {
        try {
            if (announcement.getStatus() == null || announcement.getStatus().isEmpty()) {
                announcement.setStatus("发布中");
            }
            Announcement createdAnnouncement = adminServiceNew.createAnnouncement(announcement);
            return Result.success("公告发布成功", createdAnnouncement);
        } catch (Exception e) {
            return Result.error(500, "公告发布失败: " + e.getMessage());
        }
    }

    // 更新公告
    @PutMapping("/announcements/{announcementId}")
    @ResponseBody
    public Result<?> updateAnnouncement(@PathVariable Long announcementId, @RequestBody Announcement announcement) {
        if (announcement.getViews()==null){
            announcement.setViews(0);
        }
        if (announcement.getStatus()==null){
            announcement.setStatus("发布中");
        }
        try {
            boolean result = adminServiceNew.updateAnnouncement(announcementId, announcement);
            if (result) {
                return Result.success("公告更新成功", null);
            } else {
                return Result.error(400, "公告更新失败");
            }
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 删除公告
    @DeleteMapping("/announcements/{announcementId}")
    @ResponseBody
    public Result<?> deleteAnnouncement(@PathVariable Long announcementId) {
        try {
            boolean result = adminServiceNew.deleteAnnouncement(announcementId);
            if (result) {
                return Result.success("公告删除成功", null);
            } else {
                return Result.error(400, "公告删除失败");
            }
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 处理创作者申请
    @PostMapping("/creator-applications/{applicationId}/{decision}")
    @ResponseBody
    public Result<?> processCreatorApplication(@PathVariable Long applicationId,
                                           @PathVariable String decision) {
        try {
            adminServiceNew.processCreatorApplication(applicationId, decision);
            return Result.success("创作者申请处理成功", null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 添加管理员
    @PostMapping("/admins")
    @ResponseBody
    public Result<?> createAdmin(@RequestBody Admin admin) {
        try {
            Admin createdAdmin = adminServiceNew.createAdmin(admin);
            return Result.success("管理员添加成功", createdAdmin);
        } catch (Exception e) {
            return Result.error(500, "管理员添加失败: " + e.getMessage());
        }
    }

    // 获取单个管理员详情
    @GetMapping("/admins/{adminId}")
    @ResponseBody
    public Result<?> getAdmin(@PathVariable Long adminId) {
        try {
            Admin admin = adminServiceNew.getAdminById(adminId);
            return Result.success("查询成功", admin);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 删除管理员
    @DeleteMapping("/admins/{adminId}")
    @ResponseBody
    public Result<?> deleteAdmin(@PathVariable Long adminId) {
        try {
            boolean result = adminServiceNew.deleteAdmin(adminId);
            if (result) {
                return Result.success("管理员删除成功", null);
            } else {
                return Result.error(400, "管理员删除失败");
            }
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 封禁/解封用户
    @PostMapping("/users/{userId}/status")
    @ResponseBody
    @OperationLog("封禁/解封用户")
    public Result<?> changeUserStatus(@PathVariable Long userId, @RequestParam String status) {
        try {
            boolean result = adminServiceNew.changeUserStatus(userId, status);
            if (result) {
                return Result.success("用户状态修改成功", null);
            } else {
                return Result.error(400, "用户状态修改失败");
            }
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
}