package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.ContentDocument;
import com.dbex.LifeSkillSystem.service.SearchService;
import com.dbex.LifeSkillSystem.service.SearchStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/api/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @Autowired
    private SearchStatsService searchStatsService;

    @GetMapping("/page")
    public String showSearchPage() {
        return "search-results"; // 返回HTML页面
      }

    @GetMapping("/content")
    public String SearchContent(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false, defaultValue = "") String category,
            @RequestParam(required = false, defaultValue = "relevance") String sortBy,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "6") int size,
            Model model
    ) {
        int currentPage = Math.max(page, 1);

        // 如果是搜索的第一页，且有关键字，则异步/同步记录搜索量及登录用户的搜索历史
        if (currentPage == 1 && keyword != null && !keyword.trim().isEmpty()) {
            String username = null;
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equalsIgnoreCase(auth.getName())) {
                username = auth.getName();
            }
            searchStatsService.recordSearch(keyword, username);
        }

        Page<ContentDocument> pageResult = searchService.searchContent(keyword, category, sortBy, currentPage, size);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        List<Map<String, Object>> results = pageResult.getContent().stream().map(doc -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", doc.getContentId());
            map.put("title", doc.getTitle());
            map.put("category", doc.getCategory());
            map.put("author", doc.getUsername() != null ? doc.getUsername() : "\u7cfb\u7edf\u63a8\u8350"); // "系统推荐"
            map.put("views", doc.getViews() != null ? doc.getViews() : 0);
            map.put("review_time", doc.getReviewTime() != null ? dateFormat.format(doc.getReviewTime()) : "");
            map.put("preview", doc.getPreview() != null ? doc.getPreview() : "");
            return map;
        }).collect(Collectors.toList());

        if (results.isEmpty()) {
            Map<String, Object> emptyResult = new HashMap<>();
            emptyResult.put("id", 0L);
            emptyResult.put("title", "\u672a\u627e\u5230\u76f8\u5173\u5185\u5bb9"); // "未找到相关内容"
            emptyResult.put("content", "\u8bf7\u5c1d\u8bd5\u5176\u4ed6\u5173\u952e\u8bcd"); // "请尝试其他关键词"
            emptyResult.put("category", "\u65e0"); // "无"
            emptyResult.put("author", "\u7cfb\u7edf"); // "系统"
            emptyResult.put("views", 0);
            emptyResult.put("preview", "\u8bf7\u5c1d\u8bd5\u5176\u4ed6\u5173\u952e\u8bcd"); // "请尝试其他关键词"
            results.add(emptyResult);
            model.addAttribute("isEmpty", true);
        }

        model.addAttribute("searchResults", results);
        model.addAttribute("keyword", keyword);
        model.addAttribute("resultCount", pageResult.getTotalElements());
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", pageResult.getTotalPages());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("category", category);

        int totalPages = pageResult.getTotalPages();
        List<Integer> pageNumbers = new ArrayList<>();
        if (totalPages > 0) {
            pageNumbers = IntStream.rangeClosed(1, totalPages).boxed().collect(Collectors.toList());
        }
        model.addAttribute("pageNumbers", pageNumbers);

        return "search-results";
    }

    @GetMapping("/hot")
    @ResponseBody
    public List<Map<String, Object>> getHotSearchWords(@RequestParam(defaultValue = "10") int limit) {
        return searchStatsService.getHotSearchWords(limit);
    }

    @GetMapping("/history")
    @ResponseBody
    public List<String> getSearchHistory(@RequestParam(defaultValue = "10") int limit) {
        String username = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equalsIgnoreCase(auth.getName())) {
            username = auth.getName();
        }
        if (username == null) {
            return java.util.Collections.emptyList();
        }
        return searchStatsService.getSearchHistory(username, limit);
    }

    @DeleteMapping("/history")
    @ResponseBody
    public Map<String, Object> removeHistoryItem(@RequestParam String keyword) {
        String username = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equalsIgnoreCase(auth.getName())) {
            username = auth.getName();
        }
        
        Map<String, Object> result = new HashMap<>();
        if (username != null) {
            searchStatsService.removeHistoryItem(username, keyword);
            result.put("success", true);
        } else {
            result.put("success", false);
            result.put("message", "User not logged in");
        }
        return result;
    }

    @PostMapping("/history/clear")
    @ResponseBody
    public Map<String, Object> clearSearchHistory() {
        String username = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equalsIgnoreCase(auth.getName())) {
            username = auth.getName();
        }
        
        Map<String, Object> result = new HashMap<>();
        if (username != null) {
            searchStatsService.clearSearchHistory(username);
            result.put("success", true);
        } else {
            result.put("success", false);
            result.put("message", "User not logged in");
        }
        return result;
    }

    @GetMapping("/suggest")
    @ResponseBody
    public List<String> getSuggestions(@RequestParam String keyword) {
        return searchService.getSuggestions(keyword);
    }
}
