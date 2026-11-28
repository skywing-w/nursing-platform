package com.care.nursing.ai.service.impl;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

import com.care.nursing.ai.config.AiAssistantProperties;
import com.care.nursing.ai.domain.AiConversation;
import com.care.nursing.ai.domain.AiMessage;
import com.care.nursing.ai.mapper.AiConversationMapper;
import com.care.nursing.ai.mapper.AiMessageMapper;
import com.care.nursing.ai.service.AiChatService;

import reactor.core.publisher.Flux;

/**
 * AI 助手服务实现。
 * <p>
 * 三个必须守住的点：
 * <ol>
 *   <li><b>conversationId 必传</b>：Spring AI 2.0 移除了默认会话常量，不传会抛异常；
 *       而且共享默认 id 会把不同用户的对话混进同一记忆窗口，等于数据泄漏。</li>
 *   <li><b>输出上限</b>：max-tokens 在 application.yml 里配置，这是单次调用成本的唯一硬约束。</li>
 *   <li><b>异常降级</b>：模型是第三方慢调用，挂了要返回友好文案，不能把堆栈抛给前端。</li>
 * </ol>
 *
 * @author wwty
 * @date 2026-11-28
 */
@Service
public class AiChatServiceImpl implements AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatServiceImpl.class);

    private final ChatClient chatClient;
    private final AiAssistantProperties properties;
    private final AiConversationMapper conversationMapper;
    private final AiMessageMapper messageMapper;

    public AiChatServiceImpl(ChatClient chatClient,
                             AiAssistantProperties properties,
                             AiConversationMapper conversationMapper,
                             AiMessageMapper messageMapper) {
        this.chatClient = chatClient;
        this.properties = properties;
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
    }

    @Override
    public String chat(String prompt, String conversationId, Long userId) {
        String cid = ensureConversationId(conversationId, userId);
        long start = System.currentTimeMillis();
        String answer;
        try {
            answer = chatClient.prompt()
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, cid))
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            // 模型不可用属于可预期故障：记日志 + 返回降级话术，不中断用户体验
            log.error("AI 对话调用失败，conversationId={}", cid, e);
            answer = properties.getFallbackReply();
        }
        int cost = (int) (System.currentTimeMillis() - start);
        if (properties.isPersist()) {
            saveMessage(cid, "user", prompt, null);
            saveMessage(cid, "assistant", answer, cost);
            conversationMapper.increaseMessageCount(cid, 2, new Date());
        }
        return answer;
    }

    @Override
    public Flux<String> chatStream(String query, String conversationId, Long userId) {
        String cid = ensureConversationId(conversationId, userId);
        long start = System.currentTimeMillis();
        StringBuilder buffer = new StringBuilder();

        if (properties.isPersist()) {
            saveMessage(cid, "user", query, null);
        }

        return chatClient.prompt()
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, cid))
                .user(query)
                .stream()
                .content()
                .doOnNext(buffer::append)
                .doOnComplete(() -> {
                    if (properties.isPersist()) {
                        saveMessage(cid, "assistant", buffer.toString(),
                                (int) (System.currentTimeMillis() - start));
                        conversationMapper.increaseMessageCount(cid, 2, new Date());
                    }
                })
                .onErrorResume(e -> {
                    log.error("AI 流式对话失败，conversationId={}", cid, e);
                    return Flux.just(properties.getFallbackReply());
                });
    }

    @Override
    public String ensureConversationId(String conversationId, Long userId) {
        if (conversationId != null && !conversationId.isBlank()) {
            AiConversation exist = conversationMapper.selectByConversationId(conversationId);
            if (exist != null) {
                return conversationId;
            }
            // 前端传了一个库里没有的 id（例如 local-时间戳），落一条会话记录
            insertConversation(conversationId, userId);
            return conversationId;
        }
        String cid = "cv_" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        insertConversation(cid, userId);
        return cid;
    }

    @Override
    public List<AiConversation> listConversations(Long userId) {
        return conversationMapper.selectByUserId(userId);
    }

    @Override
    public List<AiMessage> listMessages(String conversationId, Long userId) {
        AiConversation conv = conversationMapper.selectByConversationId(conversationId);
        if (conv == null) {
            return List.of();
        }
        // 归属校验：防止越权读取他人会话
        if (conv.getUserId() != null && !conv.getUserId().equals(userId)) {
            log.warn("越权访问会话，conversationId={}，请求用户={}", conversationId, userId);
            return List.of();
        }
        return messageMapper.selectByConversationId(conversationId);
    }

    @Override
    public void deleteConversation(String conversationId, Long userId) {
        AiConversation conv = conversationMapper.selectByConversationId(conversationId);
        if (conv == null) {
            return;
        }
        if (conv.getUserId() != null && !conv.getUserId().equals(userId)) {
            log.warn("越权删除会话，conversationId={}，请求用户={}", conversationId, userId);
            return;
        }
        messageMapper.deleteByConversationId(conversationId);
        conversationMapper.deleteByConversationId(conversationId);
    }

    private void insertConversation(String conversationId, Long userId) {
        AiConversation conv = new AiConversation();
        conv.setConversationId(conversationId);
        conv.setUserId(userId);
        conv.setTitle("新对话");
        conv.setMessageCount(0);
        Date now = new Date();
        conv.setCreateTime(now);
        conv.setUpdateTime(now);
        try {
            conversationMapper.insert(conv);
        } catch (Exception e) {
            // 并发下可能重复插入，唯一索引会拦，忽略即可
            log.debug("会话已存在或插入失败：{}", conversationId);
        }
    }

    private void saveMessage(String conversationId, String role, String content, Integer costMs) {
        try {
            AiMessage msg = new AiMessage();
            msg.setConversationId(conversationId);
            msg.setRole(role);
            msg.setContent(content);
            msg.setCostMs(costMs);
            msg.setCreateTime(new Date());
            messageMapper.insert(msg);
        } catch (Exception e) {
            // 落库失败不能影响对话本身
            log.warn("消息落库失败，conversationId={}，role={}", conversationId, role, e);
        }
    }
}
