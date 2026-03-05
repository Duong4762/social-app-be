package org.example.mobileassignment.dto.request;

import lombok.Data;

import java.util.UUID;

@Data
public class MessageRequest {

    private UUID conversationId;

    private String content;

    private UUID receiverId;

    private String messageType = "TEXT";

    private UUID repliedMessageId;
}
