package org.example.mobileassignment.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class NotificationResponse {
    private UUID id;
    private String type;
    private UUID referenceId;
    private UUID actorId;
    private String actorUsername;
    private String actorFullName;
    private String actorAvatarUrl;
    private String content;
    private String preview;
    private boolean isRead;
    private LocalDateTime createdAt;
}