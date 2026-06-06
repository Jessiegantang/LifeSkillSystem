package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.CreatorApplicationDao;
import com.dbex.LifeSkillSystem.entity.CreatorApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CreatorApplicationService {

    @Autowired
    private CreatorApplicationDao creatorApplicationDao;

    /**
     * 用户提交申请
     * 业务逻辑：自动补充申请时间，初始状态设为"待审核"
     */
    public boolean submitApplication(CreatorApplication application) {
        if (application.getUserId() == null || application.getType() == null) {
            throw new IllegalArgumentException("用户ID和申请类型不能为空");
        }

        // 自动填充字段
        application.setApplyTime(LocalDateTime.now());
        application.setStatus("待审核");

        int rows = creatorApplicationDao.insert(application);
        return rows > 0;
    }

    /**
     * 获取指定用户的申请记录
     */
    public List<CreatorApplication> getUserApplications(Long userId) {
        return creatorApplicationDao.findByUserId(userId);
    }

    /**
     * 获取所有待审核的申请 (供管理员后台使用)
     */
    public List<CreatorApplication> getPendingApplications() {
        return creatorApplicationDao.findByStatus("待审核");
    }

    /**
     * 审核通过
     */
    public boolean approveApplication(Long applicationId) {
        // 这里以后可以扩展逻辑：比如修改用户表，把用户角色改成'Creator'
        return creatorApplicationDao.updateStatus(applicationId, "已通过") > 0;
    }

    /**
     * 审核拒绝
     */
    public boolean rejectApplication(Long applicationId) {
        return creatorApplicationDao.updateStatus(applicationId, "已拒绝") > 0;
    }
}