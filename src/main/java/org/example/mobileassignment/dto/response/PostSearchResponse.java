package org.example.mobileassignment.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PostSearchResponse {
    private String id;
    private String userId;
    private String username;
    private String userFullName;
    private String userAvatarUrl;
    private String caption;
    private String mediaUrl;
    private String mediaType;
    private int likeCount;
    private int commentCount;
    private String visibility;
    private String createdAt;
}