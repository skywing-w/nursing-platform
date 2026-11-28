package com.care.nursing.ai.service;

import java.util.List;

import com.care.nursing.ai.domain.AiConversation;
import com.care.nursing.ai.domain.AiMessage;

import reactor.core.publisher.Flux;

/**
 * AI 助手服务。
 *
 * @author wwty
 * @date 2026-11-28
 */
public interface AiChatService {

    /**
     * 非流式对话，返回纯文本回答。
     * 供 aiChat 页面使用（前端以 resp.text() 渲染，不能包成 JSON）。
     *
     * @param prompt         用户提问
     * @param conversationId 会话号，为空时自动新建
     * @param userId         当前用户
     * @return 回答文本；模型异常时返回降级话术
     */
    String chat(String prompt, String conversationId, Long userId);

    /**
     * 流式对话，逐段返回增量内容。
     * 供 difyAi 页面使用（前端按 SSE 事件拼接）。
     *
     * @param query          用户提问
     * @param conversationId 会话号，为空时自动新建（调用方需先通过 ensureConversationId 拿到）
     * @param userId         当前用户
     * @return 增量文本流
     */
    Flux<String> chatStream(String query, String conversationId, Long userId);

    /**
     * 确保会话存在，返回可用的 conversationId。
     */
    String ensureConversationId(String conversationId, Long userId);

    /**
     * 查询某用户的会话列表。
     */
    List<AiConversation> listConversations(Long userId);

    /**
     * 查询某会话的消息明细，并校验归属。
     */
    List<AiMessage> listMessages(String conversationId, Long userId);

    /**
     * 删除会话及其消息，并校验归属。
     */
    void deleteConversation(String conversationId, Long userId);
}
