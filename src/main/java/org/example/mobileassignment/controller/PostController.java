package org.example.mobileassignment.controller;

import org.example.mobileassignment.dto.request.PostRequest;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.example.mobileassignment.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/posts")
public class PostController {
    @Autowired
    private PostService postService;

    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<GeneralResponse> createPost(@RequestHeader("Authorization") String authorization,
                                                     @Valid @RequestBody PostRequest postRequest) {
        return postService.createPost(authorization, postRequest);
    }

    @PutMapping("/update")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<GeneralResponse> updatePost(@RequestHeader("Authorization") String authorization,
                                                     @Valid @RequestBody PostRequest postRequest) {
        return postService.updatePost(authorization, postRequest);
    }

    @DeleteMapping("/{postId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<GeneralResponse> deletePost(@RequestHeader("Authorization") String authorization,
                                                     @PathVariable UUID postId) {
        return postService.deletePost(authorization, postId);
    }
}
