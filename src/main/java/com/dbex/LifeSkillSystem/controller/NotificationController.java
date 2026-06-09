package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.common.Result;
import com.dbex.LifeSkillSystem.entity.Notification;
import com.dbex.LifeSkillSystem.service.NotificationService;
import com.dbex.LifeSkillSystem.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JwtUtils jwtUtils;

    private Long getUserIdFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtils.getUserIdFromToken(token);
    }

    // 获取所有通知列表
    @GetMapping("/list")
    public Result<?> getMyNotifications(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        List<Notification> notifications = notificationService.getNotificationsByUserId(userId);
        return Result.success("查询成功", notifications);
    }

    // 分页获取通知列表
    @GetMapping("/page")
    public Result<?> getMyNotificationsPaged(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        List<Notification> list = notificationService.getNotificationsByUserIdPaged(userId, page, size);
        int total = notificationService.getTotalCount(userId);

        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("list", list);
        data.put("total", total);
        data.put("page", page);
        data.put("size", size);
        data.put("pages", (int) Math.ceil((double) total / size));

        return Result.success("查询成功", data);
    }

    // 获取未读通知数量
    @GetMapping("/unread-count")
    public Result<?> getUnreadCount(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        int count = notificationService.getUnreadCount(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("unreadCount", count);
        return Result.success("查询成功", data);
    }

    // 标记单条通知为已读
    @PostMapping("/{notificationId}/read")
    public Result<?> markAsRead(@PathVariable Long notificationId,
                                @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        boolean success = notificationService.markAsRead(notificationId, userId);
        return success ? Result.success("标记成功", null) : Result.error(400, "操作失败");
    }

    // 标记所有通知为已读
    @PostMapping("/read-all")
    public Result<?> markAllAsRead(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserIdFromToken(token);
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        notificationService.markAllAsRead(userId);
        return Result.success("已全部标记为已读", null);
    }
}
