package com.care.nursing.ai.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.care.nursing.ai.domain.AiMessage;

/**
 * AI 消息明细 Mapper。
 * <p>
 * 同样不依赖驼峰自动映射，字段全部写别名。
 *
 * @author wwty
 * @date 2026-11-28
 */
public interface AiMessageMapper {

    String BASE_COLUMNS = "id, conversation_id AS conversationId, role, content, "
            + "cost_ms AS costMs, prompt_tokens AS promptTokens, output_tokens AS outputTokens, "
            + "create_time AS createTime";

    @Insert("INSERT INTO ai_message(conversation_id, role, content, cost_ms, prompt_tokens, output_tokens, create_time) "
            + "VALUES(#{conversationId}, #{role}, #{content}, #{costMs}, #{promptTokens}, #{outputTokens}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AiMessage message);

    @Select("SELECT " + BASE_COLUMNS + " FROM ai_message WHERE conversation_id = #{conversationId} ORDER BY id ASC")
    List<AiMessage> selectByConversationId(@Param("conversationId") String conversationId);

    @Delete("DELETE FROM ai_message WHERE conversation_id = #{conversationId}")
    int deleteByConversationId(@Param("conversationId") String conversationId);

    @Select("SELECT COUNT(1) FROM ai_message WHERE conversation_id = #{conversationId}")
    int countByConversationId(@Param("conversationId") String conversationId);

    @Select("SELECT MAX(id) FROM ai_message WHERE conversation_id = #{conversationId}")
    Long selectMaxId(@Param("conversationId") String conversationId);

    /**
     * 供前端「拉增量消息」使用：firstId 之后的消息
     */
    @Select("SELECT " + BASE_COLUMNS + " FROM ai_message WHERE conversation_id = #{conversationId} "
            + "AND id > #{firstId} ORDER BY id ASC")
    List<AiMessage> selectAfterId(@Param("conversationId") String conversationId, @Param("firstId") Long firstId);

    /**
     * 用于计算 conversation 活跃时间，避免额外再查一次
     */
    @Select("SELECT MAX(create_time) FROM ai_message WHERE conversation_id = #{conversationId}")
    Date selectLastTime(@Param("conversationId") String conversationId);
}
