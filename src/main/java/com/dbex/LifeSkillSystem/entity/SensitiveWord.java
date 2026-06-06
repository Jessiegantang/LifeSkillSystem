package com.dbex.LifeSkillSystem.entity;

public class SensitiveWord {
    private Long wordId;           // word_id
    private String status;         // status: '启用', '禁用'
    private String word;           // word
    private String wordType;       // word_type: '政治', '广告', '暴力', '其他'

    public SensitiveWord() {
    }

    public SensitiveWord(Long wordId, String status, String word, String wordType) {
        this.wordId = wordId;
        this.status = status;
        this.word = word;
        this.wordType = wordType;
    }

    // Getter和Setter
    public Long getWordId() {
        return wordId;
    }

    public void setWordId(Long wordId) {
        this.wordId = wordId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getWordType() {
        return wordType;
    }

    public void setWordType(String wordType) {
        this.wordType = wordType;
    }

    @Override
    public String toString() {
        return "SensitiveWord{" +
                "wordId=" + wordId +
                ", word='" + word + '\'' +
                ", wordType='" + wordType + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}