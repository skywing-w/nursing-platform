package com.care.nursing.ai.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * AI 消息明细对象 ai_message
 *
 * @author wwty
 * @date 2026-11-28
 */
public class AiMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 所属会话号 */
    private String conversationId;

    /** 角色：user / assistant / tool / system */
    private String role;

    /** 消息内容 */
    private String content;

    /** 本轮模型调用耗时(ms) */
    private Integer costMs;

    /** 输入 token */
    private Integer promptTokens;

    /** 输出 token */
    private Integer outputTokens;

    /** 创建时间 */
    private Date createTime;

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getCostMs() {
        return costMs;
    }

    public void setCostMs(Integer costMs) {
        this.costMs = costMs;
    }

    public Integer getPromptTokens() {
        return promptTokens;
    }

    public void setPromptTokens(Integer promptTokens) {
        this.promptTokens = promptTokens;
    }

    public Integer getOutputTokens() {
        return outputTokens;
    }

    public void setOutputTokens(Integer outputTokens) {
        this.outputTokens = outputTokens;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
