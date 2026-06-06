package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Announcement;
import com.dbex.LifeSkillSystem.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<?> createAnnouncement(@RequestBody Announcement announcement) {
        try {
            Announcement createdAnnouncement = announcementService.createAnnouncement(announcement);
            return ResponseEntity.ok(createResponse(true, "公告创建成功", createdAnnouncement));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 删除公告
    @DeleteMapping("/delete/{announcementId}")
    public ResponseEntity<?> deleteAnnouncement(@PathVariable Long announcementId) {
        try {
            boolean result = announcementService.deleteAnnouncement(announcementId);
            return ResponseEntity.ok(createResponse(true, "公告删除成功", result));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 根据ID查询公告
    @GetMapping("/{announcementId}")
    public ResponseEntity<?> getAnnouncementById(@PathVariable Long announcementId) {
        try {
            Announcement announcement = announcementService.getAnnouncementById(announcementId);
            return ResponseEntity.ok(createResponse(true, "查询成功", announcement));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 查询所有公告
    @GetMapping("/all")
    public ResponseEntity<?> getAllAnnouncements() {
        try {
            List<Announcement> announcements = announcementService.getAllAnnouncements();
            return ResponseEntity.ok(createResponse(true, "查询成功", announcements));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 查询活跃公告
    @GetMapping("/active")
    public ResponseEntity<?> getActiveAnnouncements() {
        try {
            List<Announcement> announcements = announcementService.getActiveAnnouncements();
            return ResponseEntity.ok(createResponse(true, "查询成功", announcements));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 按类型查询公告
    @GetMapping("/type/{type}")
    public ResponseEntity<?> getAnnouncementsByType(@PathVariable String type) {
        try {
            List<Announcement> announcements = announcementService.getAnnouncementsByType(type);
            return ResponseEntity.ok(createResponse(true, "查询成功", announcements));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 热门公告
    @GetMapping("/popular/{limit}")
    public ResponseEntity<?> getPopularAnnouncements(@PathVariable int limit) {
        try {
            List<Announcement> announcements = announcementService.getPopularAnnouncements(limit);
            return ResponseEntity.ok(createResponse(true, "查询成功", announcements));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 搜索公告
    @GetMapping("/search")
    public ResponseEntity<?> searchAnnouncements(@RequestParam String keyword) {
        try {
            List<Announcement> announcements = announcementService.searchAnnouncements(keyword);
            return ResponseEntity.ok(createResponse(true, "搜索成功", announcements));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 更新公告
    @PutMapping("/update/{announcementId}")
    public ResponseEntity<?> updateAnnouncement(
            @PathVariable Long announcementId,
            @RequestBody Announcement announcementUpdate) {
        try {
            Announcement updatedAnnouncement = announcementService.updateAnnouncement(announcementId, announcementUpdate);
            return ResponseEntity.ok(createResponse(true, "公告更新成功", updatedAnnouncement));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 更新公告状态
    @PutMapping("/update-status/{announcementId}")
    public ResponseEntity<?> updateAnnouncementStatus(
            @PathVariable Long announcementId,
            @RequestParam String status) {
        try {
            Announcement updatedAnnouncement = announcementService.updateAnnouncementStatus(announcementId, status);
            return ResponseEntity.ok(createResponse(true, "公告状态更新成功", updatedAnnouncement));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 测试接口
    @GetMapping("/test")
    public ResponseEntity<?> test() {
        Map<String, String> data = new HashMap<>();
        data.put("status", "ok");
        data.put("message", "Announcement API 正常运行");
        return ResponseEntity.ok(createResponse(true, "测试成功", data));
    }

    // 辅助方法
    private Map<String, Object> createResponse(boolean success, String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("message", message);
        response.put("data", data);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}