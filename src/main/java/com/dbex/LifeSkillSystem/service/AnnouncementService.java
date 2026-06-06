package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.AnnouncementDao;
import com.dbex.LifeSkillSystem.entity.Announcement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementDao announcementDao;

    // ========== 增 ==========
    @Transactional
    public Announcement createAnnouncement(Announcement announcement) {
        // 设置默认值
        if (announcement.getViews() == null) {
            announcement.setViews(0);
        }
        if (announcement.getStatus() == null) {
            announcement.setStatus("发布中");
        }

        announcementDao.insert(announcement);
        return announcement;
    }

    // ========== 删 ==========
    @Transactional
    public boolean deleteAnnouncement(Long announcementId) {
        int result = announcementDao.deleteById(announcementId);
        return result > 0;
    }

    @Transactional
    public boolean deleteAnnouncements(List<Long> announcementIds) {
        int result = announcementDao.deleteBatch(announcementIds);
        return result > 0;
    }

    // ========== 查 ==========
    public Announcement getAnnouncementById(Long announcementId) {
        Announcement announcement = announcementDao.findById(announcementId);
        if (announcement == null) {
            throw new RuntimeException("公告不存在，ID: " + announcementId);
        }
        return announcement;
    }

    public List<Announcement> getAllAnnouncements() {
        return announcementDao.findAll();
    }

    public List<Announcement> getActiveAnnouncements() {
        return announcementDao.findActive();
    }

    public List<Announcement> getAnnouncementsByType(String type) {
        return announcementDao.findByType(type);
    }

    public List<Announcement> getAnnouncementsByStatus(String status) {
        return announcementDao.findByStatus(status);
    }

    public List<Announcement> getPopularAnnouncements(int limit) {
        return announcementDao.findPopular(limit);
    }

    public List<Announcement> searchAnnouncements(String keyword) {
        return announcementDao.searchByKeyword(keyword);
    }

    // ========== 改 ==========
    @Transactional
    public Announcement updateAnnouncement(Long announcementId, Announcement announcementUpdate) {
        Announcement existingAnnouncement = getAnnouncementById(announcementId);

        if (announcementUpdate.getType() != null) {
            existingAnnouncement.setType(announcementUpdate.getType());
        }

        if (announcementUpdate.getTitle() != null) {
            existingAnnouncement.setTitle(announcementUpdate.getTitle());
        }

        if (announcementUpdate.getBody() != null) {
            existingAnnouncement.setBody(announcementUpdate.getBody());
        }

        if (announcementUpdate.getStatus() != null) {
            existingAnnouncement.setStatus(announcementUpdate.getStatus());
        }

        if (announcementUpdate.getViews() != null) {
            existingAnnouncement.setViews(announcementUpdate.getViews());
        }

//        announcementDao.update(existingAnnouncement);
        return existingAnnouncement;
    }

    @Transactional
    public Announcement updateAnnouncementStatus(Long announcementId, String status) {
        int result = announcementDao.updateStatus(announcementId, status);
        if (result == 0) {
            throw new RuntimeException("更新失败，公告可能不存在");
        }
        return getAnnouncementById(announcementId);
    }

    @Transactional
    public Announcement incrementViews(Long announcementId) {
        announcementDao.incrementViews(announcementId);
        return getAnnouncementById(announcementId);
    }

    // ========== 统计方法 ==========
    public long getAnnouncementCount() {
        return announcementDao.countAll();
    }

    public long getActiveAnnouncementCount() {
        return announcementDao.countByStatus("发布中");
    }

    public long getTotalViews() {
        return announcementDao.sumViews();
    }
}