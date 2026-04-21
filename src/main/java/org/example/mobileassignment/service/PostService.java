package org.example.mobileassignment.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.example.mobileassignment.dto.request.CreatePostRequest;
import org.example.mobileassignment.dto.request.UpdatePostRequest;
import org.example.mobileassignment.dto.response.*;
import org.example.mobileassignment.entity.*;
import org.example.mobileassignment.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final PostMediaRepository postMediaRepository;
    private final PostLikeRepository postLikeRepository;
    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final Cloudinary cloudinary;
    private final NotificationService notificationService;

    @Transactional
    public PostResponse createPost(CreatePostRequest request, UUID userId) {
        Post post = Post.builder()
                .userId(userId)
                .caption(request.getCaption())
                .visibility(request.getVisibility() != null ? request.getVisibility() : "PUBLIC")
                .likeCount(0)
                .commentCount(0)
                .build();

        post = postRepository.save(post);

        if (request.getMedia() != null && !request.getMedia().isEmpty()) {
            for (int i = 0; i < request.getMedia().size(); i++) {
                MultipartFile file = request.getMedia().get(i);
                try {
                    Map uploadResult = cloudinary.uploader().upload(file.getBytes(),
                            ObjectUtils.asMap("folder", "posts/" + userId));

                    String mediaType = file.getContentType() != null && file.getContentType().startsWith("video")
                            ? "VIDEO" : "IMAGE";

                    PostMedia media = PostMedia.builder()
                            .postId(post.getId())
                            .mediaUrl((String) uploadResult.get("secure_url"))
                            .mediaType(mediaType)
                            .order(i)
                            .build();

                    postMediaRepository.save(media);
                } catch (IOException e) {
                    throw new RuntimeException("Failed to upload media: " + e.getMessage());
                }
            }
        }

        return mapToPostResponse(post, userId);
    }

    public PageResponse<PostResponse> getFeedPosts(UUID userId, int page, int size) {
        List<UUID> followingIds = followRepository.findFollowingIdsByFollowerId(userId);
        followingIds.add(userId);

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Post> postPage = postRepository.findFeedPosts(followingIds, pageRequest);

        List<PostResponse> posts = postPage.getContent().stream()
                .map(p -> mapToPostResponse(p, userId))
                .collect(Collectors.toList());

        return PageResponse.<PostResponse>builder()
                .content(posts)
                .page(postPage.getNumber())
                .size(postPage.getSize())
                .totalElements(postPage.getTotalElements())
                .totalPages(postPage.getTotalPages())
                .last(postPage.isLast())
                .build();
    }

    public PageResponse<PostResponse> getUserPosts(UUID userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Post> postPage = postRepository.findByUserId(userId, pageRequest);

        List<PostResponse> posts = postPage.getContent().stream()
                .map(p -> mapToPostResponse(p, userId))
                .collect(Collectors.toList());

        return PageResponse.<PostResponse>builder()
                .content(posts)
                .page(postPage.getNumber())
                .size(postPage.getSize())
                .totalElements(postPage.getTotalElements())
                .totalPages(postPage.getTotalPages())
                .last(postPage.isLast())
                .build();
    }

    public PostResponse getPostById(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        return mapToPostResponse(post, null);
    }

    @Transactional
    public PostResponse updatePost(UUID postId, UpdatePostRequest request, UUID userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        if (!post.getUserId().equals(userId)) {
            throw new IllegalArgumentException("You can only edit your own posts");
        }

        if (request.getCaption() != null) {
            post.setCaption(request.getCaption());
        }
        if (request.getVisibility() != null) {
            post.setVisibility(request.getVisibility());
        }

        post = postRepository.save(post);
        return mapToPostResponse(post, userId);
    }

    @Transactional
    public void deletePost(UUID postId, UUID userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        if (!post.getUserId().equals(userId)) {
            throw new IllegalArgumentException("You can only delete your own posts");
        }

        postMediaRepository.deleteByPostId(postId);
        postRepository.delete(post);
    }

    @Transactional
    public void likePost(UUID postId, UUID userId) {
        if (postLikeRepository.existsByPostIdAndUserId(postId, userId)) {
            return;
        }

        PostLike like = PostLike.builder()
                .postId(postId)
                .userId(userId)
                .build();
        postLikeRepository.save(like);
        postRepository.incrementLikeCount(postId);

        notificationService.createLikeNotification(postId, userId);
    }

    @Transactional
    public void unlikePost(UUID postId, UUID userId) {
        postLikeRepository.deleteByPostIdAndUserId(postId, userId);
        postRepository.decrementLikeCount(postId);
    }

    private PostResponse mapToPostResponse(Post post, UUID currentUserId) {
        User user = userRepository.findById(post.getUserId()).orElse(null);
        List<PostMedia> mediaList = postMediaRepository.findByPostIdOrderByOrderAsc(post.getId());
        boolean isLiked = currentUserId != null && postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUserId);

        List<PostMediaResponse> mediaResponses = mediaList.stream()
                .map(m -> PostMediaResponse.builder()
                        .id(m.getId())
                        .mediaUrl(m.getMediaUrl())
                        .mediaType(m.getMediaType())
                        .order(m.getOrder())
                        .build())
                .collect(Collectors.toList());

        return PostResponse.builder()
                .id(post.getId())
                .userId(post.getUserId())
                .username(user != null ? user.getUsername() : "unknown")
                .userFullName(user != null ? user.getFullName() : "Unknown User")
                .userAvatarUrl(user != null ? user.getAvatarUrl() : null)
                .caption(post.getCaption())
                .visibility(post.getVisibility())
                .likeCount(post.getLikeCount())
                .commentCount(post.getCommentCount())
                .isLiked(isLiked)
                .media(mediaResponses)
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}