package org.example.mobileassignment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {
    private UUID id;
    private UUID senderId;
    private String senderFullName;
    private String content;
    private String messageType;
    private UUID repliedMessageId;
    private String repliedMessageContent;
    private LocalDateTime createdAt;
}
