package org.example.mobileassignment.repository;

import org.example.mobileassignment.dto.response.MessageDto;
import org.example.mobileassignment.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    @Query(value = """
            SELECT m.id                    AS id,
                   m.sender_id             AS senderId,
                   u.full_name             AS senderFullName,
                   m.content               AS content,
                   m.message_type          AS messageType,
                   m.replied_message_id    AS repliedMessageId,
                   replied.content         AS repliedMessageContent,
                   m.created_at            AS createdAt
            FROM messages m
            JOIN users u ON u.id = m.sender_id
            LEFT JOIN messages replied ON replied.id = m.replied_message_id
            WHERE m.conversation_id = :conversationId
              AND (CAST(:cursorTime as text) IS NULL OR m.created_at < :cursorTime)
            ORDER BY m.created_at DESC
            LIMIT :size
            """, nativeQuery = true)
    List<Object[]> findHistory(@Param("conversationId") UUID conversationId,
                               @Param("cursorTime") LocalDateTime cursorTime,
                               @Param("size") int size);

    boolean existsByIdAndConversationId(UUID id, UUID conversationId);
}
