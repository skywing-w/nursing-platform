package com.care.nursing.ai.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.care.nursing.ai.domain.AiConversation;

/**
 * AI 会话 Mapper。
 * <p>
 * 注意：本项目的 MyBatis 未开启 mapUnderscoreToCamelCase（mybatis-config.xml 中被注释），
 * 因此所有查询字段都必须显式写别名，不能依赖自动驼峰映射。
 *
 * @author wwty
 * @date 2026-11-28
 */
public interface AiConversationMapper {

    String BASE_COLUMNS = "id, conversation_id AS conversationId, user_id AS userId, "
            + "user_name AS userName, title, message_count AS messageCount, "
            + "create_time AS createTime, update_time AS updateTime";

    @Insert("INSERT INTO ai_conversation(conversation_id, user_id, user_name, title, message_count, create_time, update_time) "
            + "VALUES(#{conversationId}, #{userId}, #{userName}, #{title}, #{messageCount}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AiConversation conversation);

    @Select("SELECT " + BASE_COLUMNS + " FROM ai_conversation WHERE conversation_id = #{conversationId}")
    AiConversation selectByConversationId(@Param("conversationId") String conversationId);

    @Select("SELECT " + BASE_COLUMNS + " FROM ai_conversation WHERE user_id = #{userId} ORDER BY update_time DESC")
    List<AiConversation> selectByUserId(@Param("userId") Long userId);

    @Update("UPDATE ai_conversation SET message_count = message_count + #{delta}, update_time = #{updateTime} "
            + "WHERE conversation_id = #{conversationId}")
    int increaseMessageCount(@Param("conversationId") String conversationId,
                             @Param("delta") int delta,
                             @Param("updateTime") Date updateTime);

    @Delete("DELETE FROM ai_conversation WHERE conversation_id = #{conversationId}")
    int deleteByConversationId(@Param("conversationId") String conversationId);
}
