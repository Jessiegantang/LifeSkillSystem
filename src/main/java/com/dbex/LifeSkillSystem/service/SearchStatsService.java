package com.dbex.LifeSkillSystem.service;

import java.util.List;
import java.util.Map;

public interface SearchStatsService {

    /**
     * 记录一次搜索行为，同时累加全局热度并更新个人搜索历史
     * 
     * @param keyword  搜索关键词
     * @param username 当前登录用户名（匿名用户传 null 或 "anonymousUser"）
     */
    void recordSearch(String keyword, String username);

    /**
     * 获取热门搜索排行榜
     * 
     * @param limit 获取的前几名
     * @return 包含关键词 "word" 和搜索次数 "score" 的 Map 列表
     */
    List<Map<String, Object>> getHotSearchWords(int limit);

    /**
     * 获取登录用户的搜索历史记录
     * 
     * @param username 用户名
     * @param limit    最多获取多少条
     * @return 搜索词列表
     */
    List<String> getSearchHistory(String username, int limit);

    /**
     * 删除单条个人历史记录
     * 
     * @param username 用户名
     * @param keyword  搜索词
     */
    void removeHistoryItem(String username, String keyword);

    /**
     * 清空指定用户的全部搜索历史
     * 
     * @param username 用户名
     */
    void clearSearchHistory(String username);
}
