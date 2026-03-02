package com.pod2.isfcs.service;

import com.pod2.isfcs.entity.Notification;
import com.pod2.isfcs.entity.User;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface NotificationService {
    @Async
    void sendNotification(User user, String type, String message);

    void sendNotificationToAll(List<User> users, String type, String message);

    List<Notification> getUnreadNotifications(Long userId);

    void markAsRead(Long notificationId);

    void markAllAsRead(Long userId);

    @Transactional
    void deleteNotification(Long notificationId);
}
