package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.*;
import com.dbex.LifeSkillSystem.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.dbex.LifeSkillSystem.mq.producer.RabbitProducer;
import com.dbex.LifeSkillSystem.mq.message.EsSyncMessage;
import com.dbex.LifeSkillSystem.config.RabbitMQConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService_new {

    @Autowired
    private AdminDao adminDao;

    @Autowired
    private RabbitProducer rabbitProducer;

    @Autowired
    private ContentDao contentDao;

    @Autowired
    private UsersDao usersDao;

    @Autowired
    private SensitiveWordDao sensitiveWordDao;

    @Autowired
    private AnnouncementDao announcementDao;

    @Autowired
    private CreatorApplicationDao creatorApplicationDao;

    @Autowired
    private StatisticsDao statisticsDao;

    @Autowired
    private LeaderboardService leaderboardService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private UsersService usersService;

    // 管理员登录
    public Admin login(String adminName, String password) {
        Admin admin = adminDao.findByAdminName(adminName);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        return admin;
    }

    // 仪表板统计数据
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // 获取统计数据
        long userCount = usersDao.findAll().size();
        long contentCount = contentDao.countPublished();
        long pendingCount = contentDao.countPending();
        long sensitiveWordCount = sensitiveWordDao.findAll().size();

        stats.put("userCount", userCount);
        stats.put("contentCount", contentCount);
        stats.put("pendingCount", pendingCount);
        stats.put("sensitiveWordCount", sensitiveWordCount);

        return stats;
    }

    // 内容审核列表
    public List<Content> getContentReview(String status) {
        if ("all".equals(status)) {
            return contentDao.findAll();
        } else {
            return contentDao.findByStatus(status);
        }
    }

    public List<ContentUser_view> getContentReviewbyStatus_con_user_view(String status,String category) {
        if ("全部内容".equals(status)) {
            return contentDao.findAll_con_user_view(category); // 简化处理，实际应该查询所有状态
        } else {
            return contentDao.findByStatus_con_user_view(status,category);
        }
    }

    public ContentUser_view getConbyConID_con_user_view(Long contentID){
        return contentDao.findByConID_con_user_view(contentID);
    }



    // 用户管理列表
    public List<Users> getUsers() {
        return usersService.getAllUsers();
    }

    // 敏感词管理列表
    public List<SensitiveWord> getSensitiveWords() {
        return sensitiveWordDao.findAll();
    }

    // 公告管理列表
    public List<Announcement> getAnnouncements() {
        return announcementDao.findAll();
    }

    // 创作者申请列表
    public List<CreatorApplication> getCreatorApplications(String status) {
        if ("all".equals(status)) {
            return creatorApplicationDao.findAll();
        } else {
            return creatorApplicationDao.findByStatus(status);
        }
    }

    // 管理员管理列表
    public List<Admin> getAdmins() {
        return adminDao.findAll();
    }

    // 审核内容 - 通过或拒绝
    public boolean reviewContent(Long contentId, String decision, Long adminId) {
        String status;
        if ("通过".equals(decision)) {
            status = "已发布";
        } else if ("拒绝".equals(decision) || "违规".equals(decision)) {
            status = "违规";
        } else {
            throw new RuntimeException("无效的审核决定");
        }

        Content content = contentDao.findById(contentId);
        if (content == null) {
            throw new RuntimeException("审核失败，内容不存在");
        }
        String oldStatus = content.getStatus();

        int result = contentDao.reviewContent(contentId, status, adminId);
        if (result == 0) {
            throw new RuntimeException("审核失败，内容可能不存在或不在待审核状态");
        }

        // 同步更新排行榜
        leaderboardService.handleContentStatusChange(contentId, content.getUserId(), oldStatus, status, content.getViews() != null ? content.getViews() : 0);
        sendEsSyncMessage("SAVE", contentId);
        return true;
    }

    // 删除内容
    public boolean deleteContent(Long contentId) {
        Content content = contentDao.findById(contentId);
        if (content != null) {
            int result = contentDao.deleteById(contentId);
            if (result > 0) {
                // 同步从排行榜中移除
                leaderboardService.removeContent(contentId, content.getUserId(), content.getViews() != null ? content.getViews() : 0);
                sendEsSyncMessage("DELETE", contentId);
                return true;
            }
        }
        return false;
    }


    // 添加敏感词
    public boolean addSensitiveWord(SensitiveWord sensitiveWord) {
        // 检查敏感词是否为空
        if (sensitiveWord == null || sensitiveWord.getWord() == null || sensitiveWord.getWord().trim().isEmpty()) {
            throw new RuntimeException("请输入敏感词内容");
        }

        // 检查是否已存在相同的敏感词
        SensitiveWord existing = sensitiveWordDao.findByWord(sensitiveWord.getWord().trim());
        if (existing != null) {
            throw new RuntimeException("敏感词已存在");
        }

        // 清理输入数据
        sensitiveWord.setWord(sensitiveWord.getWord().trim());
        sensitiveWord.setWordType(sensitiveWord.getWordType().trim());
        sensitiveWord.setStatus(sensitiveWord.getStatus().trim());

        // 插入数据库
        int result = sensitiveWordDao.insert(sensitiveWord);
        if (result <= 0) {
            throw new RuntimeException("添加敏感词失败");
        }

        return true;
    }


    // 删除敏感词
    public boolean deleteSensitiveWord(Long wordId) {
        int result = sensitiveWordDao.deleteById(wordId);
        return result > 0;
    }

    // 发布公告
    public Announcement createAnnouncement(Announcement announcement) {
        // 检查公告标题是否为空
        if (announcement.getTitle() == null || announcement.getTitle().trim().isEmpty()) {
            throw new RuntimeException("公告标题不能为空");
        }
        // 检查公告内容是否为空
        if (announcement.getBody() == null || announcement.getBody().trim().isEmpty()) {
            throw new RuntimeException("公告内容不能为空");
        }
        // 清理输入数据
        announcement.setTitle(announcement.getTitle().trim());
        announcement.setBody(announcement.getBody().trim());
        announcement.setType(announcement.getType().trim());
        announcement.setStatus(announcement.getStatus().trim());
        announcement.setViews(0);

        try {
            // 插入数据库
            announcementDao.insert(announcement);
            return announcement;
        } catch (Exception e) {
            throw new RuntimeException("发布公告失败: " + e.getMessage());
        }
    }

    //查看公告
    public Announcement getAnnouncementById(Long announcementId) {
        return announcementDao.findById(announcementId);
    }
    //修改公告
    public boolean updateAnnouncement(Long announcementId, Announcement announcement) {
        int row= announcementDao.updatebyId(announcement,announcementId);
        return row>0;
    }
    // 删除公告
    public boolean deleteAnnouncement(Long announcementId) {
        int result = announcementDao.deleteById(announcementId);
        return result > 0;
    }

    // 处理创作者申请
    public boolean processCreatorApplication(Long applicationId, String decision) {
        String status;
        if ("approve".equals(decision)) {
            status = "已通过";
        } else if ("reject".equals(decision)) {
            status = "已拒绝";
        } else {
            return false;
        }

        int result = creatorApplicationDao.updateStatus(applicationId, status);
        return result > 0;
    }

    // 添加管理员
    public Admin createAdmin(Admin admin) {
        // 检查管理员名是否已存在
        if (adminDao.countByAdminName(admin.getAdminName()) > 0) {
            throw new RuntimeException("管理员名称已存在");
        }

        // 检查邮箱是否已存在
        if (admin.getEmail() != null && adminDao.countByEmail(admin.getEmail()) > 0) {
            throw new RuntimeException("邮箱已被使用");
        }

        // 检查手机号是否已存在
        if (admin.getPhone() != null && adminDao.countByPhone(admin.getPhone()) > 0) {
            throw new RuntimeException("手机号已被使用");
        }

        // 设置默认值
        if (admin.getPassword() == null) {
            admin.setPassword("123456"); // 默认密码
        }

        // BCrypt加密密码
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));

        // 执行插入操作
        try {
            int rowsAffected = adminDao.insert(admin);
            if (rowsAffected <= 0) {
                throw new RuntimeException("管理员创建失败，数据库未受影响");
            }
            return admin;
        } catch (Exception e) {
            // 处理插入异常
            throw new RuntimeException("创建管理员时发生错误: " + e.getMessage());
        }
    }
    // 获取单个管理员详情
    public Admin getAdminById(Long adminId) {
        Admin admin = adminDao.findById(adminId);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        return admin;
    }

    // 删除管理员
    public boolean deleteAdmin(Long adminId) {
        int result = adminDao.deleteById(adminId);
        return result > 0;
    }

    // 封禁/解封用户
    public boolean changeUserStatus(Long userId, String status) {
        return usersService.changeUserStatus(userId, status);
    }
    // 获取单个用户详情
    public Users getUserById(Long userId) {
        // 检查用户ID是否有效
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        // 通过 UserService 查找用户（带 Redis 缓存和锁机制）
        Users user = usersService.getUserById(userId);

        // 检查用户是否存在
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        return user;
    }


    //启用/禁用敏感词
    public boolean changeSensitiveWordStatus(Long wordId, String status){
        int result = sensitiveWordDao.updateStatus(wordId, status);
        return result > 0;
    }

    private void sendEsSyncMessage(String action, Long contentId) {
        try {
            System.out.println("[AdminService_new] 发送ES同步消息, ID: " + contentId + ", Action: " + action);
            rabbitProducer.send(RabbitMQConfig.ES_SYNC_EXCHANGE, RabbitMQConfig.ES_SYNC_CONTENT_ROUTING_KEY, new EsSyncMessage(action, contentId));
        } catch (Exception e) {
            System.err.println("[AdminService_new] 发送ES同步消息失败, ID: " + contentId + ", 异常: " + e.getMessage());
        }
    }
}