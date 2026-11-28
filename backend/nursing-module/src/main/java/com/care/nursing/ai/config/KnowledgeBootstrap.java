package com.care.nursing.ai.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 知识库冷启动加载器。
 * <p>
 * 应用启动后把 ai_knowledge_chunk 里的切片整体向量化并写入向量库。
 * <p>
 * 几个注意点：
 * <ol>
 *   <li>向量化是慢操作且按调用计费，必须放在启动期，不能放进请求链路；</li>
 *   <li>任何异常都要吞掉——embedding 服务不可用时不能让整个应用起不来，
 *       此时 RAG 退化为无检索模式，对话仍可用；</li>
 *   <li>数据量大时应改成分批写入 + 增量更新（按 embedding_state 标记），
 *       当前实现是每次全量重建，适合演示与小规模知识库。</li>
 * </ol>
 *
 * @author wwty
 * @date 2026-11-28
 */
@Component
public class KnowledgeBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeBootstrap.class);

    private final JdbcTemplate jdbcTemplate;
    private final SimpleVectorStore vectorStore;
    private final AiAssistantProperties properties;

    public KnowledgeBootstrap(JdbcTemplate jdbcTemplate,
                              SimpleVectorStore vectorStore,
                              AiAssistantProperties properties) {
        this.jdbcTemplate = jdbcTemplate;
        this.vectorStore = vectorStore;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.getRag().isEnabled() || !properties.getRag().isBootstrap()) {
            log.info("RAG 未启用或已关闭冷启动加载，跳过知识库初始化");
            return;
        }
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT id, category, title, content FROM ai_knowledge_chunk LIMIT 500");
            if (rows.isEmpty()) {
                log.warn("知识库为空，RAG 将没有可检索内容。请先执行 06-ai-knowledge-data.sql");
                return;
            }
            List<Document> documents = new ArrayList<>(rows.size());
            for (Map<String, Object> row : rows) {
                Map<String, Object> metadata = new HashMap<>(4);
                metadata.put("category", row.get("category"));
                metadata.put("title", row.get("title"));
                String content = row.get("title") + "\n" + row.get("content");
                documents.add(new Document(String.valueOf(row.get("id")), content, metadata));
            }
            vectorStore.add(documents);
            log.info("知识库加载完成：共 {} 条切片已写入向量库（model={}）",
                    documents.size(), properties.getEmbedding().getModel());
        } catch (Exception e) {
            // 关键：不能让向量服务故障阻断应用启动
            log.error("知识库加载失败，RAG 将退化为无检索模式。请检查 EMBEDDING_API_KEY 与 EMBEDDING_BASE_URL。原因：{}",
                    e.getMessage());
        }
    }
}
