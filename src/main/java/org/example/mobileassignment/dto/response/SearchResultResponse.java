package org.example.mobileassignment.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class SearchResultResponse {
    private List<UserSearchResponse> users;
    private List<PostSearchResponse> posts;
    private int totalUsers;
    private int totalPosts;
}