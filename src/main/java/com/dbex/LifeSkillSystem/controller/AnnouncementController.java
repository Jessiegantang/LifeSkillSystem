package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Announcement;
import com.dbex.LifeSkillSystem.service.AnnouncementService;
import com.dbex.LifeSkillSystem.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/announcements")
@CrossOrigin(origins = "*")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    // 创建公告
    @PostMapping("/create")
    public Result<?> createAnnouncement(@RequestBody Announcement announcement) {
        try {
            Announcement createdAnnouncement = announcementService.createAnnouncement(announcement);
            return Result.success("公告创建成功", createdAnnouncement);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 删除公告
    @DeleteMapping("/delete/{announcementId}")
    public Result<?> deleteAnnouncement(@PathVariable Long announcementId) {
        try {
            boolean result = announcementService.deleteAnnouncement(announcementId);
            return Result.success("公告删除成功", result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 根据ID查询公告
    @GetMapping("/{announcementId}")
    public Result<?> getAnnouncementById(@PathVariable Long announcementId) {
        try {
            Announcement announcement = announcementService.getAnnouncementById(announcementId);
            return Result.success("查询成功", announcement);
        } catch (RuntimeException e) {
            return Result.error(404, e.getMessage());
        }
    }

    // 查询所有公告
    @GetMapping("/all")
    public Result<?> getAllAnnouncements() {
        try {
            List<Announcement> announcements = announcementService.getAllAnnouncements();
            return Result.success("查询成功", announcements);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 查询活跃公告
    @GetMapping("/active")
    public Result<?> getActiveAnnouncements() {
        try {
            List<Announcement> announcements = announcementService.getActiveAnnouncements();
            return Result.success("查询成功", announcements);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 按类型查询公告
    @GetMapping("/type/{type}")
    public Result<?> getAnnouncementsByType(@PathVariable String type) {
        try {
            List<Announcement> announcements = announcementService.getAnnouncementsByType(type);
            return Result.success("查询成功", announcements);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 热门公告
    @GetMapping("/popular/{limit}")
    public Result<?> getPopularAnnouncements(@PathVariable int limit) {
        try {
            List<Announcement> announcements = announcementService.getPopularAnnouncements(limit);
            return Result.success("查询成功", announcements);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 搜索公告
    @GetMapping("/search")
    public Result<?> searchAnnouncements(@RequestParam String keyword) {
        try {
            List<Announcement> announcements = announcementService.searchAnnouncements(keyword);
            return Result.success("搜索成功", announcements);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 更新公告
    @PutMapping("/update/{announcementId}")
    public Result<?> updateAnnouncement(
            @PathVariable Long announcementId,
            @RequestBody Announcement announcementUpdate) {
        try {
            Announcement updatedAnnouncement = announcementService.updateAnnouncement(announcementId, announcementUpdate);
            return Result.success("公告更新成功", updatedAnnouncement);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 更新公告状态
    @PutMapping("/update-status/{announcementId}")
    public Result<?> updateAnnouncementStatus(
            @PathVariable Long announcementId,
            @RequestParam String status) {
        try {
            Announcement updatedAnnouncement = announcementService.updateAnnouncementStatus(announcementId, status);
            return Result.success("公告状态更新成功", updatedAnnouncement);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 测试接口
    @GetMapping("/test")
    public Result<?> test() {
        Map<String, String> data = new HashMap<>();
        data.put("status", "ok");
        data.put("message", "Announcement API 正常运行");
        return Result.success("测试成功", data);
    }
}