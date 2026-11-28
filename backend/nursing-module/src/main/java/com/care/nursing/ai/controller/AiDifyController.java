package com.care.nursing.ai.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.care.common.core.domain.AjaxResult;
import com.care.common.utils.SecurityUtils;
import com.care.nursing.ai.domain.AiConversation;
import com.care.nursing.ai.domain.AiMessage;
import com.care.nursing.ai.service.AiChatService;

import reactor.core.publisher.Flux;

/**
 * Dify 兼容层。
 * <p>
 * 前端 difyAi 页面是按 Dify 的接口契约写的（SSE 事件名、会话列表、问答对结构），
 * 这里用 Spring AI 自研实现，但保持同一套契约，前端零改动。
 * 这是真实项目里前后端并行开发时的常见做法：契约由前端先定，后端负责适配。
 *
 * @author wwty
 * @date 2026-11-28
 */
@RestController
@RequestMapping("/ai/dify")
public class AiDifyController {

    private static final Logger log = LoggerFactory.getLogger(AiDifyController.class);

    private final AiChatService aiChatService;

    public AiDifyController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    /**
     * 流式对话。事件名必须与前端约定一致：agent_message / message_end / error。
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE + ";charset=UTF-8")
    public Flux<ServerSentEvent<String>> chat(@RequestBody DifyChatRequest request) {
        Long userId = request.getUserId() != null ? request.getUserId() : currentUserId();
        String cid = aiChatService.ensureConversationId(request.getConversationId(), userId);
        String query = request.getQuery() == null ? "" : request.getQuery();

        Flux<ServerSentEvent<String>> body = aiChatService.chatStream(query, cid, userId)
                .filter(chunk -> chunk != null && !chunk.isEmpty())
                .map(chunk -> ServerSentEvent.<String>builder()
                        .event("agent_message")
                        .data(eventJson("agent_message", cid, chunk, null))
                        .build());

        Flux<ServerSentEvent<String>> end = Flux.just(ServerSentEvent.<String>builder()
                .event("message_end")
                .data(eventJson("message_end", cid, null, null))
                .build());

        return body.concatWith(end)
                .onErrorResume(e -> {
                    log.error("SSE 流式对话失败，conversationId={}", cid, e);
                    return Flux.just(ServerSentEvent.<String>builder()
                            .event("error")
                            .data(eventJson("error", cid, null, "AI 服务暂时不可用，请稍后重试"))
                            .build());
                });
    }

    /**
     * 会话列表。
     */
    @GetMapping("/conversations")
    public AjaxResult conversations(@RequestParam(value = "userId", required = false) Long userId,
                                    @RequestParam(value = "limit", defaultValue = "20") Integer limit) {
        Long uid = userId != null ? userId : currentUserId();
        List<AiConversation> list = aiChatService.listConversations(uid);
        List<Map<String, Object>> items = new ArrayList<>();
        for (AiConversation c : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            // 前端用 item.id 作为会话标识，因此这里返回内部 conversationId
            item.put("id", c.getConversationId());
            item.put("name", c.getTitle() == null ? "未命名会话" : c.getTitle());
            item.put("created_at", toEpochSecond(c.getCreateTime()));
            item.put("updated_at", toEpochSecond(c.getUpdateTime()));
            item.put("message_count", c.getMessageCount());
            items.add(item);
            if (limit != null && items.size() >= limit) {
                break;
            }
        }
        Map<String, Object> data = new HashMap<>();
        data.put("data", items);
        data.put("has_more", false);
        data.put("limit", limit);
        return AjaxResult.success(data);
    }

    /**
     * 会话历史消息。
     * 前端需要的是「问答对」结构：{query, answer, created_at}，
     * 所以要把 user / assistant 两条消息聚合成一条，不能直接返回原始消息列表。
     */
    @GetMapping("/messages")
    public AjaxResult messages(@RequestParam("conversationId") String conversationId,
                               @RequestParam(value = "userId", required = false) Long userId) {
        Long uid = userId != null ? userId : currentUserId();
        List<AiMessage> raw = aiChatService.listMessages(conversationId, uid);
        List<Map<String, Object>> pairs = new ArrayList<>();
        String pendingQuery = null;
        Date pendingTime = null;
        long seq = 0;
        for (AiMessage m : raw) {
            if ("user".equals(m.getRole())) {
                pendingQuery = m.getContent();
                pendingTime = m.getCreateTime();
            } else if ("assistant".equals(m.getRole())) {
                Map<String, Object> pair = new LinkedHashMap<>();
                pair.put("id", "msg_" + (++seq));
                pair.put("conversation_id", conversationId);
                pair.put("query", pendingQuery == null ? "" : pendingQuery);
                pair.put("answer", m.getContent());
                pair.put("created_at", toEpochSecond(pendingTime != null ? pendingTime : m.getCreateTime()));
                pairs.add(pair);
                pendingQuery = null;
                pendingTime = null;
            }
        }
        Map<String, Object> data = new HashMap<>();
        data.put("data", pairs);
        data.put("limit", pairs.size());
        data.put("has_more", false);
        return AjaxResult.success(data);
    }

    /**
     * 删除会话。
     */
    @DeleteMapping("/conversation/{conversationId}")
    public AjaxResult delete(@PathVariable("conversationId") String conversationId,
                             @RequestParam(value = "userId", required = false) Long userId) {
        Long uid = userId != null ? userId : currentUserId();
        aiChatService.deleteConversation(conversationId, uid);
        return AjaxResult.success(Boolean.TRUE);
    }

    private String eventJson(String event, String conversationId, String answer, String message) {
        StringBuilder sb = new StringBuilder(64);
        sb.append("{\"event\":\"").append(escape(event)).append("\"");
        if (conversationId != null) {
            sb.append(",\"conversation_id\":\"").append(escape(conversationId)).append("\"");
        }
        if (answer != null) {
            sb.append(",\"answer\":\"").append(escape(answer)).append("\"");
        }
        if (message != null) {
            sb.append(",\"message\":\"").append(escape(message)).append("\"");
        }
        sb.append("}");
        return sb.toString();
    }

    /**
     * 手写 JSON 字符串转义。
     * 不用 JSON 库是为了避免模块间依赖顺序问题（nursing-module 未直接声明 fastjson2 / jackson）。
     * 流式增量文本里出现引号、换行、制表符都会破坏 SSE 的 data 行，必须转义。
     */
    private String escape(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(raw.length() + 16);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    private long toEpochSecond(Date date) {
        return date == null ? System.currentTimeMillis() / 1000 : date.getTime() / 1000;
    }

    private Long currentUserId() {
        try {
            return SecurityUtils.getUserId();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 请求体，字段与前端 dify.js 的 sendDifyChat 保持一致。
     */
    public static class DifyChatRequest {
        private String query;
        private String conversationId;
        private Long userId;
        private Map<String, Object> inputs;

        public String getQuery() {
            return query;
        }

        public void setQuery(String query) {
            this.query = query;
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

        public Map<String, Object> getInputs() {
            return inputs;
        }

        public void setInputs(Map<String, Object> inputs) {
            this.inputs = inputs;
        }
    }
}
