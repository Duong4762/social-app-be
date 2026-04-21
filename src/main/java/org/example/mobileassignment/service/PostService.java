package org.example.mobileassignment.service;

import org.example.mobileassignment.dto.request.PostRequest;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

public interface PostService {
    ResponseEntity<GeneralResponse> createPost(String authorization, PostRequest postRequest);
    ResponseEntity<GeneralResponse> updatePost(String authorization, PostRequest postRequest);
    ResponseEntity<GeneralResponse> deletePost(String authorization, UUID postId);
}
