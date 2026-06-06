package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.SensitiveWordDao;
import com.dbex.LifeSkillSystem.entity.SensitiveWord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SensitiveWordService {

    @Autowired
    private SensitiveWordDao sensitiveWordDao;

    /**
     * 添加敏感词
     * 业务逻辑：添加前先检查是否已存在
     */
    public boolean addSensitiveWord(SensitiveWord sensitiveWord) {
        // 1. 查重
        SensitiveWord existing = sensitiveWordDao.findByWord(sensitiveWord.getWord());
        if (existing != null) {
            return false; // 词已存在
        }
        // 2. 默认状态
        if (sensitiveWord.getStatus() == null) {
            sensitiveWord.setStatus("启用");
        }
        return sensitiveWordDao.insert(sensitiveWord) > 0;
    }

    /**
     * 删除敏感词
     */
    public boolean deleteSensitiveWord(Long wordId) {
        return sensitiveWordDao.deleteById(wordId) > 0;
    }

    /**
     * 更新敏感词
     */
    public boolean updateSensitiveWord(SensitiveWord sensitiveWord) {
        return sensitiveWordDao.update(sensitiveWord) > 0;
    }

    /**
     * 获取所有敏感词列表
     */
    public List<SensitiveWord> getAllWords() {
        return sensitiveWordDao.findAll();
    }

    /**
     * 【核心功能】文本过滤
     * 输入一段文本，检查其中是否包含启用状态的敏感词。
     * 如果包含，将其替换为 "**"
     * * @param text 用户输入的原始文本
     * @return 过滤后的文本
     */
    public String filterText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        // 获取所有启用的敏感词
        // 优化提示：在实际大并发项目中，这个列表通常会缓存到 Redis 中，避免每次都查数据库
        List<SensitiveWord> activeWords = sensitiveWordDao.findAllActive();

        String filteredText = text;
        for (SensitiveWord sw : activeWords) {
            if (filteredText.contains(sw.getWord())) {
                // 将敏感词替换为等长的星号，或者统一替换为 "**"
                filteredText = filteredText.replace(sw.getWord(), "**");
            }
        }
        return filteredText;
    }

    /**
     * 检查文本是否包含敏感词 (用于直接拦截，不予发布的情况)
     */
    public boolean containsSensitiveWord(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        List<SensitiveWord> activeWords = sensitiveWordDao.findAllActive();
        for (SensitiveWord sw : activeWords) {
            if (text.contains(sw.getWord())) {
                return true; // 包含敏感词
            }
        }
        return false;
    }
}