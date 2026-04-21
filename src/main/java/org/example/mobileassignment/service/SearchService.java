package org.example.mobileassignment.service;

import lombok.RequiredArgsConstructor;
import org.example.mobileassignment.dto.response.*;
import org.example.mobileassignment.entity.Post;
import org.example.mobileassignment.entity.PostMedia;
import org.example.mobileassignment.entity.User;
import org.example.mobileassignment.repository.FollowRepository;
import org.example.mobileassignment.repository.PostMediaRepository;
import org.example.mobileassignment.repository.PostRepository;
import org.example.mobileassignment.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PostMediaRepository postMediaRepository;
    private final FollowRepository followRepository;

    public SearchResultResponse search(String keyword, int page, int size) {
        String keywordLower = keyword.toLowerCase();
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<User> userPage = userRepository.searchByKeyword(keywordLower, pageRequest);
        List<UserSearchResponse> users = userPage.getContent().stream()
                .map(this::mapToUserSearchResponse)
                .collect(Collectors.toList());

        Page<Post> postPage = postRepository.searchByKeyword(keywordLower, pageRequest);
        List<PostSearchResponse> posts = postPage.getContent().stream()
                .map(this::mapToPostSearchResponse)
                .collect(Collectors.toList());

        return SearchResultResponse.builder()
                .users(users)
                .posts(posts)
                .totalUsers((int) userPage.getTotalElements())
                .totalPosts((int) postPage.getTotalElements())
                .build();
    }

    public PageResponse<UserSearchResponse> getAllUsers(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("fullName").ascending());
        Page<User> userPage = userRepository.findAll(pageRequest);

        List<UserSearchResponse> users = userPage.getContent().stream()
                .map(this::mapToUserSearchResponse)
                .collect(Collectors.toList());

        return PageResponse.<UserSearchResponse>builder()
                .content(users)
                .page(userPage.getNumber())
                .size(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .last(userPage.isLast())
                .build();
    }

    private UserSearchResponse mapToUserSearchResponse(User user) {
        int followerCount = followRepository.countByFollowingId(user.getId());

        return UserSearchResponse.builder()
                .id(user.getId().toString())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .followerCount(followerCount)
                .isFollowing(false)
                .build();
    }

    private PostSearchResponse mapToPostSearchResponse(Post post) {
        User user = userRepository.findById(post.getUserId()).orElse(null);
        List<PostMedia> mediaList = postMediaRepository.findByPostIdOrderByOrderAsc(post.getId());
        PostMedia firstMedia = mediaList.isEmpty() ? null : mediaList.get(0);

        return PostSearchResponse.builder()
                .id(post.getId().toString())
                .userId(post.getUserId().toString())
                .username(user != null ? user.getUsername() : "unknown")
                .userFullName(user != null ? user.getFullName() : "Unknown User")
                .userAvatarUrl(user != null ? user.getAvatarUrl() : null)
                .caption(post.getCaption())
                .mediaUrl(firstMedia != null ? firstMedia.getMediaUrl() : null)
                .mediaType(firstMedia != null ? firstMedia.getMediaType() : null)
                .likeCount(post.getLikeCount())
                .commentCount(post.getCommentCount())
                .visibility(post.getVisibility())
                .createdAt(post.getCreatedAt().toString())
                .build();
    }
}