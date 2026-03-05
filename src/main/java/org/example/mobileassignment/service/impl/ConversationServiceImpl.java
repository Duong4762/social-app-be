package org.example.mobileassignment.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.mobileassignment.dto.request.MessageRequest;
import org.example.mobileassignment.dto.response.MessageDto;
import org.example.mobileassignment.entity.Conversation;
import org.example.mobileassignment.entity.ConversationMember;
import org.example.mobileassignment.entity.Message;
import org.example.mobileassignment.exception.ResponseException;
import org.example.mobileassignment.repository.ConversationMemberRepository;
import org.example.mobileassignment.repository.ConversationRepository;
import org.example.mobileassignment.repository.MessageRepository;
import org.example.mobileassignment.service.ConversationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository conversationMemberRepository;

    private static final UUID HARDCODED_SENDER_ID = UUID.fromString("a0000000-0000-0000-0000-000000000001");
    private static final int MAX_SIZE = 100;

    @Override
    @Transactional
    public UUID sendMessage(MessageRequest request) {
        if (request.getReceiverId() == null && request.getConversationId() == null) {
            throw new ResponseException(HttpStatus.BAD_REQUEST) {
                {
                    setMessage("Either receiverId or conversationId must be provided");
                }
            };
        }

        if (HARDCODED_SENDER_ID.equals(request.getReceiverId())) {
            throw new ResponseException(HttpStatus.BAD_REQUEST) {
                {
                    setMessage("Cannot send message to yourself");
                }
            };
        }

        if (request.getContent() == null || request.getContent().isBlank()) {
            throw new ResponseException(HttpStatus.BAD_REQUEST) {
                {
                    setMessage("Message content must not be empty");
                }
            };
        }

        UUID conversationId;
        if (request.getReceiverId() != null) {
            conversationId = conversationMemberRepository
                    .findDirectConversation(HARDCODED_SENDER_ID, request.getReceiverId())
                    .orElseGet(() -> createDirectConversation(HARDCODED_SENDER_ID, request.getReceiverId()));
        } else {
            conversationId = request.getConversationId();

            boolean exists = conversationRepository.existsById(conversationId);
            if (!exists) {
                throw new ResponseException(HttpStatus.NOT_FOUND) {
                    {
                        setMessage("Conversation not found with id: " + conversationId);
                    }
                };
            }

            boolean isMember = conversationMemberRepository.existsByConversationIdAndUserId(conversationId,
                    HARDCODED_SENDER_ID);
            if (!isMember) {
                throw new ResponseException(HttpStatus.FORBIDDEN) {
                    {
                        setMessage("You are not a member of this conversation");
                    }
                };
            }
        }

        if (request.getRepliedMessageId() != null) {
            boolean repliedExists = messageRepository.existsByIdAndConversationId(
                    request.getRepliedMessageId(), conversationId);
            if (!repliedExists) {
                throw new ResponseException(HttpStatus.BAD_REQUEST) {
                    {
                        setMessage("Replied message not found in this conversation");
                    }
                };
            }
        }

        Message message = Message.builder()
                .conversationId(conversationId)
                .senderId(HARDCODED_SENDER_ID)
                .content(request.getContent().trim())
                .messageType(request.getMessageType())
                .repliedMessageId(request.getRepliedMessageId())
                .build();

        Message saved = messageRepository.save(message);
        log.info("Message sent: id={}, conversationId={}", saved.getId(), saved.getConversationId());
        return conversationId;
    }

    @Override
    public List<MessageDto> getHistory(UUID conversationId, int size, LocalDateTime cursorTime) {

        if (conversationId == null) {
            throw new ResponseException(HttpStatus.BAD_REQUEST) {
                {
                    setMessage("conversationId must not be null");
                }
            };
        }

        boolean exists = conversationRepository.existsById(conversationId);
        if (!exists) {
            throw new ResponseException(HttpStatus.NOT_FOUND) {
                {
                    setMessage("Conversation not found with id: " + conversationId);
                }
            };
        }

        if (size <= 0) {
            throw new ResponseException(HttpStatus.BAD_REQUEST) {
                {
                    setMessage("Size must be greater than 0");
                }
            };
        }
        if (size > MAX_SIZE) {
            throw new ResponseException(HttpStatus.BAD_REQUEST) {
                {
                    setMessage("Size must not exceed " + MAX_SIZE);
                }
            };
        }

        List<Object[]> rows = messageRepository.findHistory(conversationId, cursorTime, size);
        return rows.stream().map(row -> MessageDto.builder()
                .id(row[0] != null ? UUID.fromString(row[0].toString()) : null)
                .senderId(row[1] != null ? UUID.fromString(row[1].toString()) : null)
                .senderFullName(row[2] != null ? row[2].toString() : null)
                .content(row[3] != null ? row[3].toString() : null)
                .messageType(row[4] != null ? row[4].toString() : null)
                .repliedMessageId(row[5] != null ? UUID.fromString(row[5].toString()) : null)
                .repliedMessageContent(row[6] != null ? row[6].toString() : null)
                .createdAt(row[7] != null ? (LocalDateTime) row[7] : null)
                .build()).toList();
    }

    private UUID createDirectConversation(UUID senderId, UUID receiverId) {
        Conversation conversation = conversationRepository.save(new Conversation());
        log.info("Created new direct conversation: id={}", conversation.getId());

        conversationMemberRepository.save(ConversationMember.builder()
                .conversationId(conversation.getId())
                .userId(senderId)
                .build());

        conversationMemberRepository.save(ConversationMember.builder()
                .conversationId(conversation.getId())
                .userId(receiverId)
                .build());

        return conversation.getId();
    }
}
