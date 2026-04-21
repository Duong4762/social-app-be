package org.example.mobileassignment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.mobileassignment.dto.request.CreatePostRequest;
import org.example.mobileassignment.dto.request.UpdatePostRequest;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.example.mobileassignment.dto.response.PostResponse;
import org.example.mobileassignment.dto.response.PageResponse;
import org.example.mobileassignment.entity.User;
import org.example.mobileassignment.service.PostService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public GeneralResponse<PostResponse> createPost(
            @RequestParam(value = "caption", required = false) String caption,
            @RequestParam(value = "visibility", defaultValue = "PUBLIC") String visibility,
            @RequestParam(value = "media", required = false) List<MultipartFile> media,
            @AuthenticationPrincipal User currentUser) {

        CreatePostRequest request = CreatePostRequest.builder()
                .caption(caption)
                .visibility(visibility)
                .media(media)
                .build();

        PostResponse post = postService.createPost(request, currentUser.getId());
        return GeneralResponse.success("Post created successfully", post);
    }

    @GetMapping
    public GeneralResponse<PageResponse<PostResponse>> getFeedPosts(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<PostResponse> posts = postService.getFeedPosts(currentUser.getId(), page, size);
        return GeneralResponse.success(posts);
    }

    @GetMapping("/user/{userId}")
    public GeneralResponse<PageResponse<PostResponse>> getUserPosts(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<PostResponse> posts = postService.getUserPosts(userId, page, size);
        return GeneralResponse.success(posts);
    }

    @GetMapping("/{postId}")
    public GeneralResponse<PostResponse> getPostById(@PathVariable UUID postId) {
        PostResponse post = postService.getPostById(postId);
        return GeneralResponse.success(post);
    }

    @PutMapping("/{postId}")
    public GeneralResponse<PostResponse> updatePost(
            @PathVariable UUID postId,
            @Valid @RequestBody UpdatePostRequest request,
            @AuthenticationPrincipal User currentUser) {
        PostResponse post = postService.updatePost(postId, request, currentUser.getId());
        return GeneralResponse.success("Post updated successfully", post);
    }

    @DeleteMapping("/{postId}")
    public GeneralResponse<Void> deletePost(
            @PathVariable UUID postId,
            @AuthenticationPrincipal User currentUser) {
        postService.deletePost(postId, currentUser.getId());
        return GeneralResponse.success("Post deleted successfully", null);
    }

    @PostMapping("/{postId}/like")
    public GeneralResponse<Void> likePost(
            @PathVariable UUID postId,
            @AuthenticationPrincipal User currentUser) {
        postService.likePost(postId, currentUser.getId());
        return GeneralResponse.success("Post liked", null);
    }

    @DeleteMapping("/{postId}/like")
    public GeneralResponse<Void> unlikePost(
            @PathVariable UUID postId,
            @AuthenticationPrincipal User currentUser) {
        postService.unlikePost(postId, currentUser.getId());
        return GeneralResponse.success("Post unliked", null);
    }
}