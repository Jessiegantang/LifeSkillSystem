package com.dbex.LifeSkillSystem.mq.message;

public class EsSyncMessage {
    private String action; // SAVE (新增/更新), DELETE (物理删除)
    private Long contentId;

    public EsSyncMessage() {
    }

    public EsSyncMessage(String action, Long contentId) {
        this.action = action;
        this.contentId = contentId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    @Override
    public String toString() {
        return "EsSyncMessage{" +
                "action='" + action + '\'' +
                ", contentId=" + contentId +
                '}';
    }
}
