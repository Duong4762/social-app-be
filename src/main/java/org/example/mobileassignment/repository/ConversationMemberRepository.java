package org.example.mobileassignment.repository;

import org.example.mobileassignment.entity.ConversationMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ConversationMemberRepository extends JpaRepository<ConversationMember, UUID> {

    @Query("""
            SELECT cm.conversationId
            FROM ConversationMember cm
            WHERE cm.conversationId IN (
                SELECT cm1.conversationId FROM ConversationMember cm1 WHERE cm1.userId = :user1Id
            )
            AND cm.conversationId IN (
                SELECT cm2.conversationId FROM ConversationMember cm2 WHERE cm2.userId = :user2Id
            )
            GROUP BY cm.conversationId
            HAVING COUNT(cm.id) = 2
            """)
    Optional<UUID> findDirectConversation(@Param("user1Id") UUID user1Id,
                                          @Param("user2Id") UUID user2Id);

    boolean existsByConversationIdAndUserId(UUID conversationId, UUID userId);
}
