package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.entity.SkillSearchView;
import org.springframework.stereotype.Service;
import com.dbex.LifeSkillSystem.Dao.SkillSearchViewDao;
import com.dbex.LifeSkillSystem.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private SkillSearchViewDao skillSearchViewDao;

    @Override
    public  List<Map<String, Object>>  SearchContent(String keyword) {
        System.out.println("调用Dao搜索" + keyword);
        List<SkillSearchView> searchResults = skillSearchViewDao.searchByKeyword(keyword);
        if (searchResults.isEmpty()) {
            Map<String, Object> emptyResult = new HashMap<>();
            emptyResult.put("id", 0);
            emptyResult.put("title", "未找到相关内容");
            emptyResult.put("content", "请尝试其他关键词");
            emptyResult.put("category", "无");
            emptyResult.put("author", "系统");
            emptyResult.put("views", 0);
            return List.of(emptyResult);
        }
        return searchResults.stream()
                .map(view -> {
                    Map<String, Object> resultMap = new HashMap<>();

                    // 添加所有需要的信息
                    resultMap.put("id", view.getContentId());  // 关键：用于跳转的ID
                    resultMap.put("title", view.getTitle());
                    resultMap.put("category", view.getCategory());
                    resultMap.put("author", view.getUsername());
                    resultMap.put("views", view.getViews());
                    resultMap.put("review_time", view.getReviewTime());

                    // 处理预览内容
                    String preview = view.getFormattedPreview() != null
                            ? view.getFormattedPreview()
                            : (view.getPreview() != null ? view.getPreview() : "");
                    resultMap.put("preview", preview);

//                     创建显示文本（可选，保持你原有的格式）
//                    String displayText = "标题: " + view.getTitle() +
//                            " | 分类: " + view.getCategory() +
//                            " | 预览: " + preview +
//                            " | 浏览量: " + view.getViews() +
//                            " | 作者: " + view.getUsername();
//                    resultMap.put("displayText", displayText);

                    return resultMap;
                })
                .collect(Collectors.toList());
    }
}
