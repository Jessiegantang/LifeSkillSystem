package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.Notification;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * NotificationMapper — 通知数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库表：{@code notification}
 */
@Mapper
public interface NotificationMapper {

    /**
     * 新增通知
     */
    @Insert("INSERT INTO notification(user_id, content_id, type, title, message, is_read, create_time) " +
            "VALUES(#{userId}, #{contentId}, #{type}, #{title}, #{message}, #{isRead}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "notificationId", keyColumn = "notification_id")
    int insert(Notification notification);

    /**
     * 查询用户的所有通知
     */
    @Select("SELECT * FROM notification WHERE user_id = #{userId} ORDER BY notification_id DESC")
    List<Notification> findByUserId(Long userId);

    /**
     * 分页查询用户的通知
     */
    @Select("SELECT * FROM notification WHERE user_id = #{userId} ORDER BY notification_id DESC LIMIT #{limit} OFFSET #{offset}")
    List<Notification> findByUserIdPaged(@Param("userId") Long userId, @Param("limit") int limit, @Param("offset") int offset);

    /**
     * 统计用户的通知总数
     */
    @Select("SELECT COUNT(*) FROM notification WHERE user_id = #{userId}")
    int countByUserId(Long userId);

    /**
     * 查询用户未读通知列表
     */
    @Select("SELECT * FROM notification WHERE user_id = #{userId} AND is_read = 0 ORDER BY notification_id DESC")
    List<Notification> findUnreadByUserId(Long userId);

    /**
     * 更新单条通知的已读/未读状态
     */
    @Update("UPDATE notification SET is_read = #{isRead} WHERE notification_id = #{notificationId} AND user_id = #{userId}")
    int updateReadStatus(@Param("notificationId") Long notificationId, @Param("userId") Long userId, @Param("isRead") Integer isRead);

    /**
     * 一键已读用户的所有未读通知
     */
    @Update("UPDATE notification SET is_read = 1 WHERE user_id = #{userId} AND is_read = 0")
    int updateAllReadStatus(Long userId);

    /**
     * 统计用户未读通知数量
     */
    @Select("SELECT COUNT(*) FROM notification WHERE user_id = #{userId} AND is_read = 0")
    int countUnreadByUserId(Long userId);
}
