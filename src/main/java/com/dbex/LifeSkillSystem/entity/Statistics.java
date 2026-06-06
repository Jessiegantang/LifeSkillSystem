package com.dbex.LifeSkillSystem.entity;

public class Statistics {
    private Long statId;           // stat_id
    private String statType;       // stat_type: '日活跃', '内容量'
    private String result;         // result
    private String dateRange;      // date_range

    public Statistics() {
    }

    public Statistics(Long statId, String statType, String result, String dateRange) {
        this.statId = statId;
        this.statType = statType;
        this.result = result;
        this.dateRange = dateRange;
    }

    // Getter和Setter
    public Long getStatId() {
        return statId;
    }

    public void setStatId(Long statId) {
        this.statId = statId;
    }

    public String getStatType() {
        return statType;
    }

    public void setStatType(String statType) {
        this.statType = statType;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getDateRange() {
        return dateRange;
    }

    public void setDateRange(String dateRange) {
        this.dateRange = dateRange;
    }

    @Override
    public String toString() {
        return "Statistics{" +
                "statId=" + statId +
                ", statType='" + statType + '\'' +
                ", result='" + result + '\'' +
                ", dateRange='" + dateRange + '\'' +
                '}';
    }
}