package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.service.ContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Controller
@CrossOrigin
public class ContentController {

    @Autowired
    private ContentService contentService;

    @GetMapping("/content/create")
    public String createContentPage() {
        return "content-create";
    }

    @PostMapping("/api/content")
    @ResponseBody
    public Map<String, Object> create(@RequestBody Content content,
                                      @RequestHeader(value = "Authorization", required = false) String token) {

        // 1. 从token中获取用户ID
        Long userId = getUserIdFromToken(token);

        Map<String, Object> response = new HashMap<>();

        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            response.put("redirect_url", "/login");
            return response;
        }

        // 2. 设置用户ID到内容中
        content.setUserId(userId);

        // 3. 如果状态为空，默认为草稿
        if (content.getStatus() == null || content.getStatus().isEmpty()) {
            content.setStatus("草稿");
        }

        // 4. 调用 Service
        Content savedContent = contentService.addContent(content);

        // 5. 返回 JSON
        if (savedContent != null) {
            response.put("success", true);
            response.put("content_id", savedContent.getContentId());

            // 根据状态返回不同的消息
            if ("待审核".equals(savedContent.getStatus())) {
                response.put("message", "内容已提交审核，请等待管理员审核");
            } else if ("草稿".equals(savedContent.getStatus())) {
                response.put("message", "草稿保存成功");
            } else {
                response.put("message", "操作成功");
            }

            // 跳转到个人中心
            response.put("redirect_url", "/profile?refresh=true");
        } else {
            response.put("success", false);
            response.put("message", "保存失败，请稍后重试");
        }
        return response;
    }

    @GetMapping("/api/content/list")
    @ResponseBody
    public Map<String, Object> getMyContent(@RequestHeader(value = "Authorization", required = false) String token) {
        // 1. 从token中获取用户ID
        Long userId = getUserIdFromToken(token);

        Map<String, Object> response = new HashMap<>();

        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return response;
        }

        // 2. 获取该用户的内容列表
        List<Content> contentList = contentService.getContentsByUserId(userId);

        // 3. 返回结果
        response.put("success", true);
        response.put("data", contentList);
        response.put("total", contentList.size());

        // 4. 统计各种状态的数量
        long draftCount = contentList.stream()
                .filter(c -> "草稿".equals(c.getStatus()))
                .count();

        long pendingCount = contentList.stream()
                .filter(c -> "待审核".equals(c.getStatus()))
                .count();

        long publishedCount = contentList.stream()
                .filter(c -> "已发布".equals(c.getStatus()))
                .count();

        // 总浏览量
        int totalViews = contentList.stream()
                .mapToInt(c -> c.getViews() != null ? c.getViews() : 0)
                .sum();

        response.put("stats", Map.of(
                "draftCount", draftCount,
                "pendingCount", pendingCount,
                "publishedCount", publishedCount,
                "totalViews", totalViews
        ));

        return response;
    }

    @GetMapping("/api/content/stats")
    @ResponseBody
    public Map<String, Object> getUserContentStats(@RequestHeader(value = "Authorization", required = false) String token) {
        Map<String, Object> response = new HashMap<>();

        // 1. 从token中获取用户ID
        Long userId = getUserIdFromToken(token);

        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return response;
        }

        // 2. 获取用户的所有内容
        List<Content> contentList = contentService.getContentsByUserId(userId);

        // 3. 统计各种状态
        long draftCount = contentList.stream()
                .filter(c -> "草稿".equals(c.getStatus()))
                .count();

        long pendingCount = contentList.stream()
                .filter(c -> "待审核".equals(c.getStatus()))
                .count();

        long publishedCount = contentList.stream()
                .filter(c -> "已发布".equals(c.getStatus()))
                .count();

        // 总浏览量
        int totalViews = contentList.stream()
                .mapToInt(c -> c.getViews() != null ? c.getViews() : 0)
                .sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", contentList.size());
        stats.put("draftCount", draftCount);
        stats.put("pendingCount", pendingCount);
        stats.put("publishedCount", publishedCount);
        stats.put("totalViews", totalViews);

        response.put("success", true);
        response.put("data", stats);

        return response;
    }

    /**
     * 从token中解析用户ID
     */
    private Long getUserIdFromToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }

        // 移除可能的Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 检查是否为有效的token格式
        if (!token.startsWith("token-")) {
            return null;
        }

        try {
            // 解析token格式：token-userId-timestamp-random
            String[] parts = token.split("-");
            if (parts.length < 2) {
                return null;
            }

            return Long.parseLong(parts[1]);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ====================================== Z ==========================================

    @GetMapping("/detail/{contentId}")
    public String contentDetailPage(@PathVariable Long contentId, Model model) {
        try {
            // 获取内容详情
            Content content = contentService.getContentById(contentId);
            // 浏览量增加
            contentService.incrementViews(contentId);
            // 将内容数据添加到Model
            model.addAttribute("content", content);
            return "note-detail";
        } catch (RuntimeException e) {
            return "redirect:/content/list?error=" + e.getMessage();
        }
    }

    // 个人主页
    @GetMapping("/my")
    public String myContentPage(Model model) {
        // 这里可以添加获取当前用户内容的逻辑
        // Long currentUserId = getCurrentUserId();
        // List<Content> myContents = contentService.getContentsByUserId(currentUserId);
        // model.addAttribute("contents", myContents);
        return "profile";
    }

    // 搜索结果页
    @GetMapping("/search")
    public String searchResultPage(@RequestParam(required = false) String keyword, Model model) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 执行搜索
            List<Content> searchResults = contentService.searchContents(keyword);
            model.addAttribute("searchResults", searchResults);
            model.addAttribute("keyword", keyword);
        }
        return "search-results";
    }
}