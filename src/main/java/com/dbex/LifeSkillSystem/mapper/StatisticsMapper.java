package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.Statistics;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * StatisticsMapper — 统计数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库表：{@code statistics}
 */
@Mapper
public interface StatisticsMapper {

    /**
     * 新增一条统计记录
     */
    @Insert("INSERT INTO statistics(stat_type, result, date_range) VALUES(#{statType}, #{result}, #{dateRange})")
    @Options(useGeneratedKeys = true, keyProperty = "statId", keyColumn = "stat_id")
    int insert(Statistics statistics);

    /**
     * 查询所有统计数据
     */
    @Select("SELECT * FROM statistics ORDER BY stat_id DESC")
    List<Statistics> findAll();

    /**
     * 根据类型查询统计数据 (例如只查 '日活跃')
     */
    @Select("SELECT * FROM statistics WHERE stat_type = #{statType} ORDER BY date_range DESC")
    List<Statistics> findByType(String statType);

    /**
     * 删除统计记录
     */
    @Delete("DELETE FROM statistics WHERE stat_id = #{statId}")
    int deleteById(Long statId);

    /**
     * 查询某时间范围的数据
     */
    @Select("SELECT * FROM statistics WHERE date_range = #{dateRange}")
    List<Statistics> findByDateRange(String dateRange);
}
