package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.OperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OperationLogDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public int insert(OperationLog log) {
        String sql = "INSERT INTO operation_log(operator, operation_time, interface_path, operation_type, request_params, execution_result) " +
                     "VALUES(?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                log.getOperator(),
                new java.sql.Timestamp(log.getOperationTime().getTime()),
                log.getInterfacePath(),
                log.getOperationType(),
                log.getRequestParams(),
                log.getExecutionResult());
    }

    public List<OperationLog> findAll() {
        String sql = "SELECT * FROM operation_log ORDER BY log_id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(OperationLog.class));
    }
}
