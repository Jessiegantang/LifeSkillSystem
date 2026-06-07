// src/main/java/com/dbex/LifeSkillSystem/service/ContentDetailService.java
package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.ContentDetailViewDao;
import com.dbex.LifeSkillSystem.entity.ContentDetailView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.dbex.LifeSkillSystem.service.ContentDetailService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContentDetailServiceImpl implements ContentDetailService{

    @Autowired
    private ContentDetailViewDao contentDetailViewDao;

    @Autowired
    private LeaderboardService leaderboardService;

    @Override
    @Transactional
    public ContentDetailView getContentDetail(Integer cid) {
        // 1. 先获取内容
        ContentDetailView contents = contentDetailViewDao.findById(cid);

        // 2. 如果内容存在，增加浏览量
        if (contents != null) {
            contentDetailViewDao.incrementViews(cid);

            // 更新内存中的浏览量
            if (contents.getViews() != null) {
                contents.setViews(contents.getViews() + 1);
            } else {
                contents.setViews(1);
            }

            // 同步更新排行榜
            leaderboardService.incrementContentViews(Long.valueOf(cid), contents.getUserId(), 1);
        }
        return contents;

    }

}