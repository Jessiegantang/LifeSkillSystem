package com.dbex.LifeSkillSystem.home;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.service.ContentService;
import com.dbex.LifeSkillSystem.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 分类详情页控制器
 * 处理分类详情页的所有功能
 */
@Controller
@RequestMapping("/category-detail")
public class CategoryDetailController {

    @Autowired
    private ContentService contentService;

    @Autowired
    private UsersService usersService;

    // 分类中文名映射到对应的样式和图标
    private static final Map<String, Map<String, String>> CATEGORY_INFO = new HashMap<>();

    static {
        // 初始化分类信息
        Map<String, String> cooking = new HashMap<>();
        cooking.put("name", "美食烹饪");
        cooking.put("icon", "fas fa-utensils");
        cooking.put("gradient", "linear-gradient(135deg, #ff6b6b 0%, #ff8e8e 100%)");
        cooking.put("class", "cooking");
        CATEGORY_INFO.put("美食烹饪", cooking);

        Map<String, String> travel = new HashMap<>();
        travel.put("name", "交通出行");
        travel.put("icon", "fas fa-plane");
        travel.put("gradient", "linear-gradient(135deg, #4d94ff 0%, #80b3ff 100%)");
        travel.put("class", "travel");
        CATEGORY_INFO.put("交通出行", travel);

        Map<String, String> home = new HashMap<>();
        home.put("name", "家居生活");
        home.put("icon", "fas fa-home");
        home.put("gradient", "linear-gradient(135deg, #00c851 0%, #5de48e 100%)");
        home.put("class", "home");
        CATEGORY_INFO.put("家居生活", home);

        Map<String, String> health = new HashMap<>();
        health.put("name", "健康养生");
        health.put("icon", "fas fa-heartbeat");
        health.put("gradient", "linear-gradient(135deg, #9b59b6 0%, #b57edc 100%)");
        health.put("class", "health");
        CATEGORY_INFO.put("健康养生", health);

        Map<String, String> tech = new HashMap<>();
        tech.put("name", "数码科技");
        tech.put("icon", "fas fa-laptop");
        tech.put("gradient", "linear-gradient(135deg, #2c3e50 0%, #34495e 100%)");
        tech.put("class", "tech");
        CATEGORY_INFO.put("数码科技", tech);

        Map<String, String> efficiency = new HashMap<>();
        efficiency.put("name", "效率提升");
        efficiency.put("icon", "fas fa-tachometer-alt");
        efficiency.put("gradient", "linear-gradient(135deg, #ffb400 0%, #ffca28 100%)");
        efficiency.put("class", "efficiency");
        CATEGORY_INFO.put("效率提升", efficiency);

        Map<String, String> craft = new HashMap<>();
        craft.put("name", "手工创意");
        craft.put("icon", "fas fa-paint-brush");
        craft.put("gradient", "linear-gradient(135deg, #795548 0%, #a1887f 100%)");
        craft.put("class", "craft");
        CATEGORY_INFO.put("手工创意", craft);

        Map<String, String> money = new HashMap<>();
        money.put("name", "理财消费");
        money.put("icon", "fas fa-money-bill-wave");
        money.put("gradient", "linear-gradient(135deg, #e84393 0%, #fd79a8 100%)");
        money.put("class", "money");
        CATEGORY_INFO.put("理财消费", money);
    }

    /**
     * 显示分类详情页
     * 默认显示"全部"内容
     *
     * @param categoryName 分类名称
     * @param model Spring MVC模型
     * @return 分类详情页视图
     */
    @GetMapping("/{categoryName}")
    public String showCategoryDetail(
            @PathVariable String categoryName,
            @RequestParam(defaultValue = "all") String filter,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {

        // 验证分类是否存在
        if (!CATEGORY_INFO.containsKey(categoryName)) {
            model.addAttribute("error", "分类不存在");
            return "error";
        }

        try {
            // ========== 1. 获取分类基本信息 ==========
            Map<String, String> categoryInfo = CATEGORY_INFO.get(categoryName);
            model.addAttribute("category", categoryInfo);
            model.addAttribute("categoryName", categoryName);

            // ========== 2. 获取分类下的所有已发布内容 ==========
            List<Content> allContents = contentService.getPublishedContentsByCategory(categoryName);

            // ========== 3. 根据筛选条件过滤内容 ==========
            List<Content> filteredContents = filterContents(allContents, filter);

            // ========== 4. 分页处理 ==========
            List<Content> pageContents = paginateContents(filteredContents, page, size);

            // ========== 5. 计算关注者数量（该分类的作者）用于趋势 ==========
            long followerCount = calculateFollowerCount(allContents);
            model.addAttribute("followerCount", followerCount);

            // ========== 6. 处理内容显示格式 ==========
            List<Map<String, Object>> displayContents = processContentsForDisplay(pageContents);
            model.addAttribute("contents", displayContents);

            // ========== 7. 分页信息 ==========
            model.addAttribute("currentPage", page);
            model.addAttribute("pageSize", size);
            model.addAttribute("totalContents", filteredContents.size());
            model.addAttribute("totalPages", (int) Math.ceil((double) filteredContents.size() / size));

            // ========== 8. 筛选条件信息 ==========
            model.addAttribute("currentFilter", filter);
            model.addAttribute("totalElements", filteredContents.size());
            return "category-detail";

        } catch (Exception e) {
            model.addAttribute("error", "加载分类详情失败: " + e.getMessage());
            return "error";
        }
    }

    /**
     * 根据筛选条件过滤内容
     */
    private List<Content> filterContents(List<Content> contents, String filter) {
        if (contents == null || contents.isEmpty()) {
            return Collections.emptyList();
        }

        List<Content> filteredContents = new ArrayList<>(contents);

        switch (filter.toLowerCase()) {
            case "all":
                break;
            case "hot":
            case "most-viewed":
                // 热门/最多浏览：按浏览量从高到低排序
                filteredContents.sort((c1, c2) -> {
                    Integer views1 = c1.getViews() != null ? c1.getViews() : 0;
                    Integer views2 = c2.getViews() != null ? c2.getViews() : 0;
                    return views2.compareTo(views1);
                });
                // 只取前10个
                filteredContents = filteredContents.stream().limit(10).collect(Collectors.toList());
                break;
            case "new":
                // 最新：按发布时间从近到远排序
                filteredContents.sort((c1, c2) -> {
                    Date time1 = c1.getReviewTime() != null ? c1.getReviewTime() : new Date(0);
                    Date time2 = c2.getReviewTime() != null ? c2.getReviewTime() : new Date(0);
                    return time2.compareTo(time1);
                });
                // 只取前10个
                filteredContents = filteredContents.stream().limit(10).collect(Collectors.toList());
                break;

            case "trending":
                // 趋势：最近三个月发布的浏览量最多的内容
                Date threeMonthsAgo = Date.from(
                        LocalDateTime.now()
                                .minus(3, ChronoUnit.MONTHS)
                                .atZone(ZoneId.systemDefault())
                                .toInstant()
                );

                filteredContents = filteredContents.stream()
                        .filter(content -> content.getReviewTime() != null &&
                                content.getReviewTime().after(threeMonthsAgo))
                        .sorted((c1, c2) -> {
                            Integer views1 = c1.getViews() != null ? c1.getViews() : 0;
                            Integer views2 = c2.getViews() != null ? c2.getViews() : 0;
                            return views2.compareTo(views1);
                        })
                        .limit(10)
                        .collect(Collectors.toList());
                break;

            default:
                // 默认按时间倒序
                filteredContents.sort((c1, c2) -> {
                    Date time1 = c1.getReviewTime() != null ? c1.getReviewTime() : new Date(0);;
                    Date time2 = c2.getReviewTime() != null ? c2.getReviewTime() : new Date(0);;
                    return time2.compareTo(time1);
                });
        }

        return filteredContents;
    }

    /**
     * 分页处理
     */
    private List<Content> paginateContents(List<Content> contents, int page, int size) {
        if (contents == null || contents.isEmpty()) {
            return Collections.emptyList();
        }

        int startIndex = (page - 1) * size;
        if (startIndex >= contents.size()) {
            return Collections.emptyList();
        }

        int endIndex = Math.min(startIndex + size, contents.size());
        return contents.subList(startIndex, endIndex);
    }

    /**
     * 计算关注者数量
     */
    private long calculateFollowerCount(List<Content> contents) {
        if (contents == null || contents.isEmpty()) {
            return 0;
        }
        // 统计有多少个不同的作者
        Set<Long> authorIds = contents.stream()
                .map(Content::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return authorIds.size();
    }

    /**
     * 处理内容显示格式
     */
    private List<Map<String, Object>> processContentsForDisplay(List<Content> contents) {
        return contents.stream().map(content -> {
            Map<String, Object> processedContent = new HashMap<>();

            // 基本字段
            processedContent.put("contentId", content.getContentId());
            processedContent.put("title", content.getTitle());
            processedContent.put("category", content.getCategory());
            processedContent.put("views", content.getViews() != null ? content.getViews() : 1420);/////////////////////////////////////////////////////////////
//            processedContent.put("likeCount", 0); // 暂时设为0，后续可以扩展
//            processedContent.put("collectCount", 0); // 暂时设为0

            // 摘要：正文前30个字符
            String body = content.getBody();
            if (body != null && body.length() > 30) {
                processedContent.put("summary", body.substring(0, 30) + "...");
            } else {
                processedContent.put("summary", body);
            }

            // 作者信息（需要从用户服务获取）
            Long userId = content.getUserId();
            if (userId != null) {
                try {
                    com.dbex.LifeSkillSystem.entity.Users user = usersService.getUserById(userId);
                    if (user != null) {
                        processedContent.put("author", user.getUsername());
                        processedContent.put("authorId", userId);
                        processedContent.put("authorAvatar", user.getAvatar());
                    }
                } catch (Exception e) {
                    processedContent.put("author", "用户" + userId);
                }
            } else {
                processedContent.put("author", "匿名用户");
            }

            // 发布日期
            Date reviewTime = content.getReviewTime();
            if (reviewTime != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(reviewTime);
                int month = cal.get(Calendar.MONTH) + 1;// 月份从0开始
                int day = cal.get(Calendar.DAY_OF_MONTH);

                String monthStr = String.format("%02d", month);
                String dayStr = String.format("%02d", day);
                processedContent.put("createdTime", monthStr + "-" + dayStr);
                processedContent.put("fullDate", reviewTime);
            } else {
                processedContent.put("createdTime", "未知");
                processedContent.put("fullDate", null);
            }

            // 用户是否点赞/收藏（暂时设为false）
//            processedContent.put("likedByCurrentUser", false);
//            processedContent.put("collectedByCurrentUser", false);

            return processedContent;
        }).collect(Collectors.toList());
    }

    /**
     * 处理页面跳转（返回首页）
     */
    @GetMapping("/back-to-home")
    public String backToHome() {
        return "redirect:/";
    }

    /**
     * 处理内容详情跳转
     */
    @GetMapping("/content/{contentId}")
    public String contentDetailRedirect(@PathVariable Long contentId) {
        return "redirect:/note-detail/" + contentId;
    }

    /**
     * 获取分类统计数据（API接口，前端可能需要）
     */
    @GetMapping("/api/stats/{categoryName}")
    @ResponseBody
    public Map<String, Object> getCategoryStats(@PathVariable String categoryName) {
        Map<String, Object> stats = new HashMap<>();

        try {
            List<Content> contents = contentService.getPublishedContentsByCategory(categoryName);

            // 分类信息
            if (CATEGORY_INFO.containsKey(categoryName)) {
                stats.put("categoryInfo", CATEGORY_INFO.get(categoryName));
            }

            // 内容数量
            stats.put("contentCount", contents.size());

            // 总浏览量
            int totalViews = contents.stream()
                    .mapToInt(c -> c.getViews() != null ? c.getViews() : 0)
                    .sum();
            stats.put("totalViews", totalViews);

            // 关注者数量
            long followerCount = calculateFollowerCount(contents);
            stats.put("followerCount", followerCount);

            // 最新内容时间
            Optional<Date> latestTime = contents.stream()
                    .map(Content::getReviewTime)
                    .filter(Objects::nonNull)
                    .max(Date::compareTo);

            if (latestTime.isPresent()) {
                stats.put("latestUpdate", latestTime.get());
            }

            stats.put("success", true);

        } catch (Exception e) {
            stats.put("success", false);
            stats.put("error", e.getMessage());
        }

        return stats;
    }
}