package com.dbex.LifeSkillSystem.entity;

import java.io.Serializable;
import java.util.Date;

public class OperationLog implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long logId;
    private String operator;
    private Date operationTime;
    private String interfacePath;
    private String operationType;
    private String requestParams;
    private String executionResult;

    // Getters and Setters
    public Long getLogId() {
        return logId;
    }

    public void setLogId(Long logId) {
        this.logId = logId;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public Date getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(Date operationTime) {
        this.operationTime = operationTime;
    }

    public String getInterfacePath() {
        return interfacePath;
    }

    public void setInterfacePath(String interfacePath) {
        this.interfacePath = interfacePath;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getRequestParams() {
        return requestParams;
    }

    public void setRequestParams(String requestParams) {
        this.requestParams = requestParams;
    }

    public String getExecutionResult() {
        return executionResult;
    }

    public void setExecutionResult(String executionResult) {
        this.executionResult = executionResult;
    }

    @Override
    public String toString() {
        return "OperationLog{" +
                "logId=" + logId +
                ", operator='" + operator + '\'' +
                ", operationTime=" + operationTime +
                ", interfacePath='" + interfacePath + '\'' +
                ", operationType='" + operationType + '\'' +
                ", requestParams='" + requestParams + '\'' +
                ", executionResult='" + executionResult + '\'' +
                '}';
    }
}
