package org.example.mobileassignment.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class PostResponse {
    private UUID id;
    private UUID userId;
    private String username;
    private String userFullName;
    private String userAvatarUrl;
    private String caption;
    private String visibility;
    private int likeCount;
    private int commentCount;
    private boolean isLiked;
    private List<PostMediaResponse> media;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}