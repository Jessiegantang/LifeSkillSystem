package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.OperationLog;
import com.dbex.LifeSkillSystem.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * OperationLogDao — 操作日志数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link OperationLogMapper}。
 */
@Repository
public class OperationLogDao {

    @Autowired
    private OperationLogMapper operationLogMapper;

    public int insert(OperationLog log) {
        return operationLogMapper.insert(log);
    }

    public List<OperationLog> findAll() {
        return operationLogMapper.findAll();
    }
}
