package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.AnnouncementDao;
import com.dbex.LifeSkillSystem.entity.Announcement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import org.springframework.data.redis.core.RedisTemplate;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.type.TypeReference;
import java.util.concurrent.TimeUnit;

@Service
public class AnnouncementService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AnnouncementDao announcementDao;

    // ========== 缓存清理辅助方法 ==========
    private void clearActiveAnnouncementsCache() {
        try {
            redisTemplate.delete("announcement:active");
            System.out.println("已清除活跃公告缓存");
        } catch (Exception e) {
            System.err.println("清除活跃公告缓存失败: " + e.getMessage());
        }
    }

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
        clearActiveAnnouncementsCache();
        return announcement;
    }

    // ========== 删 ==========
    @Transactional
    public boolean deleteAnnouncement(Long announcementId) {
        int result = announcementDao.deleteById(announcementId);
        clearActiveAnnouncementsCache();
        return result > 0;
    }

    @Transactional
    public boolean deleteAnnouncements(List<Long> announcementIds) {
        int result = announcementDao.deleteBatch(announcementIds);
        clearActiveAnnouncementsCache();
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
        String key = "announcement:active";
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            try {
                System.out.println("活跃公告列表缓存命中！");
                return objectMapper.convertValue(cached, new TypeReference<List<Announcement>>() {});
            } catch (Exception e) {
                System.err.println("解析缓存的活跃公告列表失败: " + e.getMessage());
            }
        }

        System.out.println("活跃公告列表缓存未命中，从数据库加载...");
        List<Announcement> announcements = announcementDao.findActive();
        // 写入 Redis 缓存，过期时间为 1 小时 + 随机秒数防雪崩
        int randomSeconds = 3600 + java.util.concurrent.ThreadLocalRandom.current().nextInt(301);
        redisTemplate.opsForValue().set(key, announcements, randomSeconds, TimeUnit.SECONDS);
        return announcements;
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
        clearActiveAnnouncementsCache();
        return existingAnnouncement;
    }

    @Transactional
    public Announcement updateAnnouncementStatus(Long announcementId, String status) {
        int result = announcementDao.updateStatus(announcementId, status);
        if (result == 0) {
            throw new RuntimeException("更新失败，公告可能不存在");
        }
        clearActiveAnnouncementsCache();
        return getAnnouncementById(announcementId);
    }

    @Transactional
    public Announcement incrementViews(Long announcementId) {
        announcementDao.incrementViews(announcementId);
        clearActiveAnnouncementsCache();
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