package com.care.nursing.ai.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * AI 会话对象 ai_conversation
 *
 * @author wwty
 * @date 2026-11-28
 */
public class AiConversation implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 会话号，对外暴露，前端持有 */
    private String conversationId;

    /** 所属用户ID */
    private Long userId;

    /** 所属用户名（冗余，便于排查） */
    private String userName;

    /** 会话标题，取首条提问前 20 字 */
    private String title;

    /** 消息条数 */
    private Integer messageCount;

    /** 创建时间 */
    private Date createTime;

    /** 最后活跃时间 */
    private Date updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(Integer messageCount) {
        this.messageCount = messageCount;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
