package com.dbex.LifeSkillSystem.controller;
import com.dbex.LifeSkillSystem.service.SearchService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/api/search")
public class SearchController {
    @Autowired
    private SearchService searchService;
    @GetMapping("/page")
    public String showSearchPage() {
        return "search-results"; // 返回HTML页面
    }
    @GetMapping("/content")
    public String SearchContent(@RequestParam String keyword, Model model) {
        List<Map<String, Object>> results = searchService.SearchContent(keyword);
        model.addAttribute("searchResults", results);
        model.addAttribute("keyword", keyword);  // 传递关键词
        model.addAttribute("resultCount", results.size());// 传递结果数量

        if (results.size() == 1 && results.get(0).get("id").equals(0)) {
            model.addAttribute("isEmpty", true);
        }
        return "search-results";
    }

}
