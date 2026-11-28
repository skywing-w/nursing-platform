package com.care.nursing.ai.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.care.common.core.domain.AjaxResult;
import com.care.common.utils.SecurityUtils;
import com.care.nursing.ai.domain.AiConversation;
import com.care.nursing.ai.domain.AiMessage;
import com.care.nursing.ai.service.AiChatService;

/**
 * AI 助手基础对话接口（对应前端 aiChat 页面）。
 * <p>
 * 重要：{@code /ai/chat} 必须返回<b>纯文本</b>。
 * 前端 aiChat/index.vue 是 `const data = await resp.text()` 直接渲染的，
 * 如果包成 Result JSON，页面会显示一整串 JSON，功能等于失败。
 *
 * @author wwty
 * @date 2026-11-28
 */
@RestController
@RequestMapping("/ai")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    /**
     * 单轮对话，返回纯文本。
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8")
    public String chat(@RequestParam("prompt") String prompt,
                       @RequestParam(value = "chatId", required = false) String chatId) {
        Long userId = currentUserId();
        return aiChatService.chat(prompt, chatId, userId);
    }

    /**
     * 会话列表，返回会话号数组（前端只用到 id）。
     */
    @GetMapping("/history")
    public AjaxResult history() {
        Long userId = currentUserId();
        List<AiConversation> list = aiChatService.listConversations(userId);
        List<String> ids = list.stream().map(AiConversation::getConversationId).collect(Collectors.toList());
        return AjaxResult.success(ids);
    }

    /**
     * 某个会话的消息明细。
     */
    @GetMapping("/history/{chatId}")
    public AjaxResult historyDetail(@PathVariable("chatId") String chatId) {
        Long userId = currentUserId();
        List<AiMessage> messages = aiChatService.listMessages(chatId, userId);
        return AjaxResult.success(messages);
    }

    /**
     * 删除会话。
     */
    @DeleteMapping("/history/{chatId}")
    public AjaxResult deleteHistory(@PathVariable("chatId") String chatId) {
        Long userId = currentUserId();
        aiChatService.deleteConversation(chatId, userId);
        return AjaxResult.success();
    }

    /**
     * 取当前登录用户ID，取不到时返回 null（不阻断对话，只是不做归属校验）。
     */
    private Long currentUserId() {
        try {
            return SecurityUtils.getUserId();
        } catch (Exception e) {
            return null;
        }
    }
}
