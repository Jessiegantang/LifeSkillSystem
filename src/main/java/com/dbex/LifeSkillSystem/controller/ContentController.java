package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.service.ContentService;
import com.dbex.LifeSkillSystem.service.UsersService;
import com.dbex.LifeSkillSystem.security.JwtUtils;
import com.dbex.LifeSkillSystem.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@CrossOrigin(origins = "*")
public class ContentController {

    @Autowired
    private ContentService contentService;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/content/create")
    public String createContentPage() {
        return "content-create";
    }

    @PostMapping("/api/content")
    @ResponseBody
    public Result<?> create(@RequestBody Content content,
                                      @RequestHeader(value = "Authorization", required = false) String token) {

        // 1. 从token中获取用户ID
        Long userId = getUserIdFromToken(token);

        if (userId == null) {
            return Result.error(401, "用户未登录");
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
            Map<String, Object> data = new HashMap<>();
            data.put("content_id", savedContent.getContentId());
            data.put("redirect_url", "/profile?refresh=true");

            String message = "操作成功";
            if ("待审核".equals(savedContent.getStatus())) {
                message = "内容已提交审核，请等待管理员审核";
            } else if ("草稿".equals(savedContent.getStatus())) {
                message = "草稿保存成功";
            }
            return Result.success(message, data);
        } else {
            return Result.error(400, "保存失败，请稍后重试");
        }
    }

    @GetMapping("/api/content/list")
    @ResponseBody
    public Result<?> getMyContent(@RequestHeader(value = "Authorization", required = false) String token) {
        // 1. 从token中获取用户ID
        Long userId = getUserIdFromToken(token);

        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        // 2. 获取该用户的内容列表
        List<Content> contentList = contentService.getContentsByUserId(userId);

        // 3. 统计各种状态的数量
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

        Map<String, Object> data = new HashMap<>();
        data.put("list", contentList);
        data.put("total", contentList.size());
        data.put("stats", Map.of(
                "draftCount", draftCount,
                "pendingCount", pendingCount,
                "publishedCount", publishedCount,
                "totalViews", totalViews
        ));

        return Result.success("查询成功", data);
    }

    @GetMapping("/api/content/stats")
    @ResponseBody
    public Result<?> getUserContentStats(@RequestHeader(value = "Authorization", required = false) String token) {
        // 1. 从token中获取用户ID
        Long userId = getUserIdFromToken(token);

        if (userId == null) {
            return Result.error(401, "用户未登录");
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

        return Result.success("查询成功", stats);
    }

    /**
     * 从token中解析用户ID
     */
    private Long getUserIdFromToken(String token) {
        return jwtUtils.getUserIdFromToken(token);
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