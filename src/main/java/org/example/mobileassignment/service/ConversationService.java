package org.example.mobileassignment.service;

import org.example.mobileassignment.dto.request.MessageRequest;
import org.example.mobileassignment.dto.response.MessageDto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ConversationService {
    UUID sendMessage(MessageRequest request);
    List<MessageDto> getHistory(UUID conversationId, int size, LocalDateTime cursorTime);
}
