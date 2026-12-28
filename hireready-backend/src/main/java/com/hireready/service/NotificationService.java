package com.hireready.service;

import com.hireready.dto.common.NotificationResponse;
import com.hireready.entity.User;
import com.hireready.entity.enums.NotificationType;

import java.util.List;

public interface NotificationService {
    void create(User recipient, String title, String message, NotificationType type, Long referenceId);
    List<NotificationResponse> getMyNotifications(String email);
    long getUnreadCount(String email);
    NotificationResponse markAsRead(String email, Long notificationId);
    void markAllAsRead(String email);
}
