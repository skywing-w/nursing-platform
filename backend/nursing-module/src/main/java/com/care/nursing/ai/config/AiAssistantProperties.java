package com.care.nursing.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI 助手业务配置，对应 application.yml 中的 ai.assistant.*
 *
 * @author wwty
 * @date 2026-11-28
 */
@Component
@ConfigurationProperties(prefix = "ai.assistant")
public class AiAssistantProperties {

    /** 系统提示：角色、边界、回答风格 */
    private String systemPrompt = "你是养老护理管理平台的智能助手。";

    /** 记忆窗口保留的最大消息条数 */
    private int maxHistoryMessages = 20;

    /** 是否把每轮问答落库 */
    private boolean persist = true;

    /** 单轮调用超时时间（毫秒），超时走降级话术 */
    private long timeoutMs = 30000L;

    /** 模型不可用时的降级话术 */
    private String fallbackReply = "抱歉，AI 助手当前繁忙，请稍后再试。如需紧急处理请直接联系护理站。";

    /** 向量模型配置（bge-m3，独立于对话模型） */
    private Embedding embedding = new Embedding();

    /** RAG 检索配置 */
    private Rag rag = new Rag();

    public Embedding getEmbedding() {
        return embedding;
    }

    public void setEmbedding(Embedding embedding) {
        this.embedding = embedding;
    }

    public Rag getRag() {
        return rag;
    }

    public void setRag(Rag rag) {
        this.rag = rag;
    }

    /**
     * 向量模型配置。
     * DeepSeek 没有 embedding 接口，所以这里单独指向 bge-m3 的 OpenAI 兼容端点。
     * <p>
     * 默认走本地 Ollama（零成本、离线可用）：
     * base-url=http://localhost:11434/v1，model=bge-m3，api-key 随意填。
     * 也可切到硅基流动：base-url=https://api.siliconflow.cn/v1，model=BAAI/bge-m3。
     */
    public static class Embedding {
        private String baseUrl = "http://localhost:11434/v1";
        private String apiKey = "ollama";
        private String model = "bge-m3";
        /**
         * 输出维度。留空则不向接口传该参数：
         * bge-m3 本身固定 1024 维，而 Ollama 的兼容层不保证支持 dimensions 参数，
         * 传了可能被忽略甚至报错，所以默认不传。
         */
        private Integer dimensions;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public Integer getDimensions() {
            return dimensions;
        }

        public void setDimensions(Integer dimensions) {
            this.dimensions = dimensions;
        }
    }

    /**
     * RAG 检索配置。
     */
    public static class Rag {
        private boolean enabled = true;
        private int topK = 4;
        private double similarityThreshold = 0.45;
        private boolean bootstrap = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getTopK() {
            return topK;
        }

        public void setTopK(int topK) {
            this.topK = topK;
        }

        public double getSimilarityThreshold() {
            return similarityThreshold;
        }

        public void setSimilarityThreshold(double similarityThreshold) {
            this.similarityThreshold = similarityThreshold;
        }

        public boolean isBootstrap() {
            return bootstrap;
        }

        public void setBootstrap(boolean bootstrap) {
            this.bootstrap = bootstrap;
        }
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    public int getMaxHistoryMessages() {
        return maxHistoryMessages;
    }

    public void setMaxHistoryMessages(int maxHistoryMessages) {
        this.maxHistoryMessages = maxHistoryMessages;
    }

    public boolean isPersist() {
        return persist;
    }

    public void setPersist(boolean persist) {
        this.persist = persist;
    }

    public long getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(long timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public String getFallbackReply() {
        return fallbackReply;
    }

    public void setFallbackReply(String fallbackReply) {
        this.fallbackReply = fallbackReply;
    }
}
