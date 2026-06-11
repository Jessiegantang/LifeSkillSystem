package com.dbex.LifeSkillSystem.mapper;

import com.dbex.LifeSkillSystem.entity.OperationLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * OperationLogMapper — 操作日志数据访问 MyBatis Mapper 接口
 *
 * <p>对应数据库表：{@code operation_log}
 */
@Mapper
public interface OperationLogMapper {

    /**
     * 新增操作日志记录
     */
    @Insert("INSERT INTO operation_log(operator, operation_time, interface_path, operation_type, request_params, execution_result) " +
            "VALUES(#{operator}, #{operationTime}, #{interfacePath}, #{operationType}, #{requestParams}, #{executionResult})")
    @Options(useGeneratedKeys = true, keyProperty = "logId", keyColumn = "log_id")
    int insert(OperationLog log);

    /**
     * 查询所有操作日志列表，按时间倒序排列
     */
    @Select("SELECT * FROM operation_log ORDER BY log_id DESC")
    List<OperationLog> findAll();
}
