package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.Users;
import com.dbex.LifeSkillSystem.service.UsersService;
import com.dbex.LifeSkillSystem.service.ContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;

@Controller
@RequestMapping("/")
@CrossOrigin(origins = "*")
public class HomeController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ContentService contentService;

    @Autowired
    private UsersService usersService;

    /**
     * 【核心功能】显示网站首页
     *
     * 访问方式：
     * 1. http://localhost:8888/
     * 2. http://localhost:8888/index
     *
     * 首页显示内容：
     * 1. 热门分类标签导航
     * 2. 每个分类的4个热门内容（按浏览量排序）
     * 3. 最新内容区域
     * 4. 分类统计信息
     *
     * @param model 用于向页面传递数据
     * @return 显示index.html首页
     */
    @GetMapping({"", "/", "/index"})
    public String indexPage(Model model) {
        try {
            // ========== 第一部分：系统所有分类 (Cache Aside) ==========
            String categoriesKey = "home:categories";
            List<String> allCategoriesList = (List<String>) redisTemplate.opsForValue().get(categoriesKey);
            if (allCategoriesList == null) {
                String[] defaultCategories = {
                        "美食烹饪", "家居生活" , "健康养生", "交通出行",
                        "数码科技", "效率提升", "手工创意", "理财消费"
                };
                allCategoriesList = Arrays.asList(defaultCategories);
                int randomHours = 24 + java.util.concurrent.ThreadLocalRandom.current().nextInt(3); // 24~26小时随机
                redisTemplate.opsForValue().set(categoriesKey, allCategoriesList, randomHours, TimeUnit.HOURS);
            }
            String[] allCategories = allCategoriesList.toArray(new String[0]);

            // ========== 第二部分：各个分类的热门内容 (Cache Aside) ==========
            Map<String, List<Map<String, Object>>> categoryHotContents = new HashMap<>();
            Map<String, Integer> categoryStats = new HashMap<>();

            // 调试输出，查看每个分类的内容数量
            System.out.println("=== 分类内容统计 ===");

            for (String category : allCategories) {
                String hotContentsKey = "home:hot_contents:" + category;
                String statsKey = "home:category_stats:" + category;

                // 尝试从缓存中获取
                List<Map<String, Object>> displayContents = (List<Map<String, Object>>) redisTemplate.opsForValue().get(hotContentsKey);
                Integer statsSize = (Integer) redisTemplate.opsForValue().get(statsKey);

                if (displayContents == null || statsSize == null) {
                    // 缓存未命中，开始互斥锁加载防止击穿
                    String lockKey = "lock:home:category:" + category;
                    int maxRetries = 10;
                    int retryCount = 0;
                    boolean loadSuccess = false;

                    while (retryCount < maxRetries) {
                        // Double-Check 1
                        displayContents = (List<Map<String, Object>>) redisTemplate.opsForValue().get(hotContentsKey);
                        statsSize = (Integer) redisTemplate.opsForValue().get(statsKey);
                        if (displayContents != null && statsSize != null) {
                            loadSuccess = true;
                            break;
                        }

                        // 尝试获取锁
                        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);
                        if (Boolean.TRUE.equals(acquired)) {
                            try {
                                // Double-Check 2
                                displayContents = (List<Map<String, Object>>) redisTemplate.opsForValue().get(hotContentsKey);
                                statsSize = (Integer) redisTemplate.opsForValue().get(statsKey);
                                if (displayContents != null && statsSize != null) {
                                    loadSuccess = true;
                                    break;
                                }

                                // 缓存未命中，从数据库获取并重建
                                List<Content> categoryContents = contentService.getPublishedContentsByCategory(category);
                                statsSize = categoryContents.size();
                                System.out.println("分类 " + category + " 互斥锁获取成功，已从数据库加载: " + statsSize + " 条内容");

                                if (categoryContents.isEmpty()) {
                                    displayContents = new ArrayList<>();
                                } else {
                                    // 按浏览量从高到低排序，取前4个最热门的内容
                                    List<Content> top4Contents = categoryContents.stream()
                                            .sorted((c1, c2) -> {
                                                int views1 = c1.getViews() != null ? c1.getViews() : 0;
                                                int views2 = c2.getViews() != null ? c2.getViews() : 0;
                                                return Integer.compare(views2, views1);  // 降序，热门在前
                                            })
                                            .limit(4)
                                            .toList();

                                    // 处理成适合首页显示的格式
                                    displayContents = processContentsForHomeDisplay(top4Contents);
                                }

                                // 写入 Redis 缓存，过期时间为 10 分钟 + 随机秒数防雪崩
                                int randomSeconds = 600 + java.util.concurrent.ThreadLocalRandom.current().nextInt(181);
                                redisTemplate.opsForValue().set(hotContentsKey, displayContents, randomSeconds, TimeUnit.SECONDS);
                                redisTemplate.opsForValue().set(statsKey, statsSize, randomSeconds, TimeUnit.SECONDS);
                                loadSuccess = true;
                                break;
                            } finally {
                                // 释放互斥锁
                                redisTemplate.delete(lockKey);
                            }
                        } else {
                            // 获取锁失败，休眠等待并重试
                            try {
                                TimeUnit.MILLISECONDS.sleep(50);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                break;
                            }
                            retryCount++;
                        }
                    }

                    if (!loadSuccess) {
                        // 兜底查库，不写缓存
                        System.err.println("获取分类 " + category + " 互斥锁超时，执行直接查库");
                        List<Content> categoryContents = contentService.getPublishedContentsByCategory(category);
                        statsSize = categoryContents.size();
                        if (categoryContents.isEmpty()) {
                            displayContents = new ArrayList<>();
                        } else {
                            List<Content> top4Contents = categoryContents.stream()
                                    .sorted((c1, c2) -> {
                                        int views1 = c1.getViews() != null ? c1.getViews() : 0;
                                        int views2 = c2.getViews() != null ? c2.getViews() : 0;
                                        return Integer.compare(views2, views1);
                                    })
                                    .limit(4)
                                    .toList();
                            displayContents = processContentsForHomeDisplay(top4Contents);
                        }
                    }
                } else {
                    System.out.println("分类 " + category + " 缓存命中！");
                }

                categoryHotContents.put(category, displayContents);
                categoryStats.put(category, statsSize);
            }

            // ========== 将数据添加到Model ==========
            model.addAttribute("allCategories", allCategories);
            model.addAttribute("categoryHotContents", categoryHotContents);
            model.addAttribute("categoryStats", categoryStats);

            // 添加调试信息到页面（开发环境使用）
            model.addAttribute("debugInfo", "页面加载完成，共处理 " + allCategories.length + " 个分类");

            return "index";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "加载首页数据失败：" + e.getMessage());
            return "error";
        }
    }

//    /**
//     * 【功能2】搜索功能（首页顶部搜索框）
//     * @param keyword 搜索关键词
//     * @return 重定向到搜索结果页
//     */
//    @GetMapping("/search")
//    public String searchRedirect(@RequestParam String keyword) {
//        // 重定向到搜索控制器处理搜索结果
//        return "redirect:/search?keyword=" + keyword;
//    }

    @GetMapping("/category/{categoryName}")
    public String categoryRedirect(@PathVariable String categoryName) {
        // 重定向到分类详情页面
        // 这里假设分类详情页面的路径就是 /category-detail/分类名
        return "redirect:/category-detail/" + categoryName;
    }

    @GetMapping("/note/{contentId}")
    public String noteRedirect(@PathVariable Long contentId) {
        // 重定向到帖子详情页面
        // 这里假设详情页面的路径就是 /detail/帖子ID
        return "redirect:/detail/" + contentId;
    }

    /**
     * 【辅助方法】处理内容数据显示格式（用于首页）
     *
     * 将数据库中的Content对象转换成适合首页显示的格式
     * 处理规则：
     * 1. 保留完整标题
     * 2. 预览内容最多30个字
     * 3. 确保浏览量不为null
     * 4. 添加作者ID信息
     *
     * @param contents 原始内容列表
     * @return 处理后的内容列表
     */
    private List<Map<String, Object>> processContentsForHomeDisplay(List<Content> contents) {
        if (contents == null || contents.isEmpty()) {
            System.out.println("警告: 传入的内容列表为空或为null");
            return new ArrayList<>();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Content content : contents) {
            try {
                Map<String, Object> processedContent = new HashMap<>();

                // 1. 基本字段（增加null检查）
                processedContent.put("id", content.getContentId() != null ? content.getContentId() : 0L);
                processedContent.put("title", content.getTitle() != null ? content.getTitle() : "无标题");
                processedContent.put("category", content.getCategory() != null ? content.getCategory() : "未分类");
                Long userId = content.getUserId();
                if(userId != null){
                    try{
                        Users user = usersService.getUserById(userId);
                        if (user != null) processedContent.put("author", user.getUsername());
                        else processedContent.put("author", "用户" + userId);
                    } catch (Exception e) {
                        System.err.println("获取用户信息失败（ID=" + userId + "): " + e.getMessage());
                        processedContent.put("author", "用户" + userId);
                    }
                } else {
                    processedContent.put("author", "匿名用户");
                }

//                processedContent.put("authorId", content.getUserId());

                // 2. 浏览量（确保不为null）
                int views = content.getViews() != null ? content.getViews() : 1521;
                processedContent.put("views", views);

                // 3. 预览内容：正文前30个字
                String body = content.getBody();
                String preview;
                if (body != null && !body.trim().isEmpty()) {
                    // 去除HTML标签和换行符
                    String plainText = body.replaceAll("<[^>]*>", "")
                            .replaceAll("\n", " ")
                            .trim();
                    if (plainText.length() > 30) {
                        preview = plainText.substring(0, 30) + "...";
                    } else {
                        preview = plainText;
                    }
                } else {
                    preview = "暂无内容预览";
                }
                processedContent.put("preview", preview);

                // 4. 完整标题
                processedContent.put("fullTitle", content.getTitle() != null ? content.getTitle() : "无标题");

                result.add(processedContent);

            } catch (Exception e) {
                System.err.println("处理内容时出错: " + e.getMessage());
            }
        }
        return result;
    }
}