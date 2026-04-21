package org.example.mobileassignment.service.impl;

import org.example.mobileassignment.dto.request.PostRequest;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.example.mobileassignment.entity.Post;
import org.example.mobileassignment.entity.PostMedia;
import org.example.mobileassignment.repository.PostRepository;
import org.example.mobileassignment.repository.UserRepository;
import org.example.mobileassignment.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PostServiceImpl implements PostService {
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private UserRepository userRepository;
    // TODO: Inject other needed repositories (PostMedia, Tag, etc.)

    @Override
    @Transactional
    public ResponseEntity<GeneralResponse> createPost(String authorization, PostRequest postRequest) {
        try {
            // TODO: Validate user from authorization
            // TODO: Map PostRequest to Post entity
            Post post = new Post();
            post.setCaption(postRequest.getCaption());
            post.setVisibility(postRequest.getVisibility());
            post.setLocation(postRequest.getLocation());
            // TODO: Set user, media, tags, etc.
            postRepository.save(post);
            return ResponseEntity.ok(new GeneralResponse(true, "Tạo bài viết thành công", post.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new GeneralResponse(false, "Tạo bài viết thất bại: " + e.getMessage()));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<GeneralResponse> updatePost(String authorization, PostRequest postRequest) {
        try {
            // TODO: Validate user from authorization
            if (postRequest.getPostId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new GeneralResponse(false, "Thiếu postId để cập nhật"));
            }
            Optional<Post> postOpt = postRepository.findById(UUID.fromString(postRequest.getPostId()));
            if (postOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new GeneralResponse(false, "Không tìm thấy bài viết"));
            }
            Post post = postOpt.get();
            post.setCaption(postRequest.getCaption());
            post.setVisibility(postRequest.getVisibility());
            post.setLocation(postRequest.getLocation());
            // TODO: Update media, tags, etc.
            postRepository.save(post);
            return ResponseEntity.ok(new GeneralResponse(true, "Cập nhật bài viết thành công", post.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new GeneralResponse(false, "Cập nhật bài viết thất bại: " + e.getMessage()));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<GeneralResponse> deletePost(String authorization, UUID postId) {
        try {
            // TODO: Validate user from authorization
            Optional<Post> postOpt = postRepository.findById(postId);
            if (postOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new GeneralResponse(false, "Không tìm thấy bài viết"));
            }
            postRepository.deleteById(postId);
            return ResponseEntity.ok(new GeneralResponse(true, "Xoá bài viết thành công"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new GeneralResponse(false, "Xoá bài viết thất bại: " + e.getMessage()));
        }
    }
}
