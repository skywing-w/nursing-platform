package com.care.nursing.ai.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.care.nursing.ai.tools.NursingTools;

/**
 * Spring AI 配置。
 * <p>
 * 版本约束：本项目为 Spring Boot 4.x，必须搭配 Spring AI 2.x。
 * <p>
 * 与 1.x 的差异（写代码时容易踩）：
 * <ul>
 *   <li>{@code InMemoryChatMemory} 已移除，改用 {@link MessageWindowChatMemory}；</li>
 *   <li>Advisor 只能用 builder 构造；</li>
 *   <li>{@code ChatMemory.DEFAULT_CONVERSATION_ID} 已移除，调用记忆 Advisor 必须显式传 conversationId；</li>
 *   <li>{@code QuestionAnswerAdvisor} 迁到 {@code spring-ai-vector-store-advisor}，
 *       包名变为 {@code org.springframework.ai.chat.client.advisor.vectorstore}。</li>
 * </ul>
 *
 * @author wwty
 * @date 2026-11-28
 */
@Configuration
public class AiConfig {

    private static final Logger log = LoggerFactory.getLogger(AiConfig.class);

    /**
     * 记忆窗口：限制保留的消息条数。
     * 不设上限时历史会一路增长，最终撑爆上下文窗口，且每次调用成本线性上升。
     */
    @Bean
    public ChatMemory chatMemory(AiAssistantProperties properties) {
        return MessageWindowChatMemory.builder()
                .maxMessages(properties.getMaxHistoryMessages())
                .build();
    }

    /**
     * 向量模型：bge-m3。
     * <p>
     * 这里<b>不用自动配置</b>的 EmbeddingModel，原因是 DeepSeek 没有 embedding 接口，
     * 而自动配置的 OpenAI EmbeddingModel 会复用 chat 的 base-url。
     * 因此单独构造一个指向 bge-m3 兼容端点（硅基流动 / 本地 Ollama）的实例，并标 {@code @Primary}。
     */
    @Bean
    @Primary
    public EmbeddingModel embeddingModel(AiAssistantProperties properties) {
        AiAssistantProperties.Embedding cfg = properties.getEmbedding();
        OpenAiEmbeddingOptions.Builder optionsBuilder = OpenAiEmbeddingOptions.builder()
                .baseUrl(cfg.getBaseUrl())
                .apiKey(cfg.getApiKey())
                .model(cfg.getModel());
        // dimensions 只在显式配置时才传：Ollama 的兼容层不保证支持该参数，
        // 而 bge-m3 本身固定 1024 维，不传即可。
        if (cfg.getDimensions() != null && cfg.getDimensions() > 0) {
            optionsBuilder.dimensions(cfg.getDimensions());
        }
        log.info("初始化向量模型：model={}，baseUrl={}", cfg.getModel(), cfg.getBaseUrl());
        return new OpenAiEmbeddingModel(optionsBuilder.build());
    }

    /**
     * 向量库：先用进程内的 SimpleVectorStore，零外部依赖。
     * 知识库切片在启动时由 KnowledgeBootstrap 灌入。
     * 要上生产可换成 Elasticsearch / Milvus 实现，业务代码不用改。
     */
    @Bean
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    /**
     * 全局默认 ChatClient：系统提示 + 记忆 Advisor + RAG 检索 Advisor + 业务工具。
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 ChatMemory chatMemory,
                                 NursingTools nursingTools,
                                 VectorStore vectorStore,
                                 AiAssistantProperties properties) {
        ChatClient.Builder b = builder
                .defaultSystem(properties.getSystemPrompt())
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(nursingTools);

        if (properties.getRag().isEnabled()) {
            // similarityThreshold 必须设：否则 topK 会把最不相关的几条也塞进上下文，模型照样自信作答
            SearchRequest searchRequest = SearchRequest.builder()
                    .topK(properties.getRag().getTopK())
                    .similarityThreshold(properties.getRag().getSimilarityThreshold())
                    .build();
            b = b.defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore)
                    .searchRequest(searchRequest)
                    .build());
            log.info("RAG 已启用：topK={}，similarityThreshold={}",
                    properties.getRag().getTopK(), properties.getRag().getSimilarityThreshold());
        }
        return b.build();
    }
}
