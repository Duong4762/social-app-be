package org.example.mobileassignment.controller;

import lombok.RequiredArgsConstructor;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.example.mobileassignment.dto.response.NotificationResponse;
import org.example.mobileassignment.entity.User;
import org.example.mobileassignment.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public GeneralResponse<List<NotificationResponse>> getNotifications(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<NotificationResponse> notifications = notificationService.getNotifications(currentUser.getId(), page, size);
        return GeneralResponse.success(notifications);
    }

    @PutMapping("/{notificationId}/read")
    public GeneralResponse<Void> markAsRead(
            @PathVariable UUID notificationId,
            @AuthenticationPrincipal User currentUser) {
        notificationService.markAsRead(notificationId, currentUser.getId());
        return GeneralResponse.success("Notification marked as read", null);
    }

    @PutMapping("/read-all")
    public GeneralResponse<Void> markAllAsRead(@AuthenticationPrincipal User currentUser) {
        notificationService.markAllAsRead(currentUser.getId());
        return GeneralResponse.success("All notifications marked as read", null);
    }

    @DeleteMapping("/{notificationId}")
    public GeneralResponse<Void> deleteNotification(
            @PathVariable UUID notificationId,
            @AuthenticationPrincipal User currentUser) {
        notificationService.deleteNotification(notificationId, currentUser.getId());
        return GeneralResponse.success("Notification deleted", null);
    }

    @GetMapping("/unread-count")
    public GeneralResponse<Integer> getUnreadCount(@AuthenticationPrincipal User currentUser) {
        int count = notificationService.getUnreadCount(currentUser.getId());
        return GeneralResponse.success(count);
    }
}