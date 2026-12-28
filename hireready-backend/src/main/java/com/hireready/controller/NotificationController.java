package com.hireready.controller;

import com.hireready.common.ApiResponse;
import com.hireready.dto.common.NotificationResponse;
import com.hireready.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "In-app notifications for authenticated users")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Get all notifications for the current user")
    public ApiResponse<List<NotificationResponse>> getMyNotifications(Authentication auth) {
        return ApiResponse.ok(notificationService.getMyNotifications(auth.getName()));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get unread notification count")
    public ApiResponse<Map<String, Long>> unreadCount(Authentication auth) {
        return ApiResponse.ok(Map.of("unreadCount", notificationService.getUnreadCount(auth.getName())));
    }

    @PatchMapping("/{id}/read")
    @Operation(summary = "Mark a notification as read")
    public ApiResponse<NotificationResponse> markRead(@PathVariable Long id, Authentication auth) {
        return ApiResponse.ok("Notification marked as read", notificationService.markAsRead(auth.getName(), id));
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    public ApiResponse<Void> markAllRead(Authentication auth) {
        notificationService.markAllAsRead(auth.getName());
        return ApiResponse.ok("All notifications marked as read", null);
    }
}
