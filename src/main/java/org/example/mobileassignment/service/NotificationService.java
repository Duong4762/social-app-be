package org.example.mobileassignment.service;

import lombok.RequiredArgsConstructor;
import org.example.mobileassignment.dto.response.NotificationResponse;
import org.example.mobileassignment.entity.*;
import org.example.mobileassignment.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public List<NotificationResponse> getNotifications(UUID userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageRequest);
        
        return notifications.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markAsRead(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(UUID userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Transactional
    public void deleteNotification(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        notificationRepository.delete(notification);
    }

    public int getUnreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    public void createLikeNotification(UUID postId, UUID actorId) {
        Post post = postRepository.findById(postId).orElse(null);
        if (post == null || post.getUserId().equals(actorId)) return;
        
        User actor = userRepository.findById(actorId).orElse(null);
        if (actor == null) return;
        
        Notification notification = Notification.builder()
                .userId(post.getUserId())
                .type("LIKE")
                .referenceId(postId)
                .isRead(false)
                .build();
        
        notification = notificationRepository.save(notification);
        
        NotificationResponse response = mapToResponse(notification);
        response.setActorUsername(actor.getUsername());
        response.setActorFullName(actor.getFullName());
        response.setActorAvatarUrl(actor.getAvatarUrl());
        response.setContent("liked your post");
        response.setPreview(post.getCaption());
        
        sendRealtimeNotification(post.getUserId(), response);
    }

    public void createCommentNotification(UUID postId, UUID commentId, UUID actorId) {
        Post post = postRepository.findById(postId).orElse(null);
        if (post == null || post.getUserId().equals(actorId)) return;
        
        User actor = userRepository.findById(actorId).orElse(null);
        Comment comment = commentRepository.findById(commentId).orElse(null);
        if (actor == null || comment == null) return;
        
        Notification notification = Notification.builder()
                .userId(post.getUserId())
                .type("COMMENT")
                .referenceId(commentId)
                .isRead(false)
                .build();
        
        notification = notificationRepository.save(notification);
        
        NotificationResponse response = mapToResponse(notification);
        response.setActorUsername(actor.getUsername());
        response.setActorFullName(actor.getFullName());
        response.setActorAvatarUrl(actor.getAvatarUrl());
        response.setContent("commented on your post");
        response.setPreview(comment.getContent());
        
        sendRealtimeNotification(post.getUserId(), response);
    }

    public void createFollowNotification(UUID followingId, UUID actorId) {
        User actor = userRepository.findById(actorId).orElse(null);
        if (actor == null) return;
        
        Notification notification = Notification.builder()
                .userId(followingId)
                .type("FOLLOW")
                .referenceId(actorId)
                .isRead(false)
                .build();
        
        notification = notificationRepository.save(notification);
        
        NotificationResponse response = mapToResponse(notification);
        response.setActorUsername(actor.getUsername());
        response.setActorFullName(actor.getFullName());
        response.setActorAvatarUrl(actor.getAvatarUrl());
        response.setContent("started following you");
        
        sendRealtimeNotification(followingId, response);
    }

    private void sendRealtimeNotification(UUID userId, NotificationResponse response) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications",
                response
        );
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .type(notification.getType())
                .referenceId(notification.getReferenceId())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}