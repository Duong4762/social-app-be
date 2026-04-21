package org.example.mobileassignment.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserSearchResponse {
    private String id;
    private String username;
    private String fullName;
    private String avatarUrl;
    private String bio;
    private boolean isFollowing;
    private int followerCount;
}