package com.pod2.isfcs.service.impl;

import com.pod2.isfcs.repository.NotificationRepository;
import com.pod2.isfcs.entity.Notification;
import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    @Async
    public void sendNotification(User user, String type, String message) {
        log.debug("Sending notification for user ID: {}, Type: {}",
                user != null ? user.getId() : "null", type);

        if (user == null) {
            log.error("Notification sending failed - User is required");
            throw new RuntimeException("User cannot be null");
        }

        if (type == null || type.isBlank()) {
            log.error("Notification sending failed for user ID: {} - Notification type is required", user.getId());
            throw new RuntimeException("Notification type cannot be null or empty");
        }

        if (message == null || message.isBlank()) {
            log.error("Notification sending failed for user ID: {} - Message is required", user.getId());
            throw new RuntimeException("Notification message cannot be null or empty");
        }

        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .message(message)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);

        log.info("Notification sent successfully to user ID: {}, Type: {}", user.getId(), type);
    }

    @Override
    @Transactional
    public void sendNotificationToAll(List<User> users, String type, String message) {
        log.debug("Sending notification to all users - User count: {}, Type: {}",
                users != null ? users.size() : 0, type);

        if (users == null || users.isEmpty()) {
            log.warn("Sending notification to all users - No users provided");
            return;
        }

        if (type == null || type.isBlank()) {
            log.error("Notification sending failed - Notification type is required");
            throw new RuntimeException("Notification type cannot be null or empty");
        }

        if (message == null || message.isBlank()) {
            log.error("Notification sending failed - Message is required");
            throw new RuntimeException("Notification message cannot be null or empty");
        }

        List<Notification> notifications = users.stream()
                .map(user -> Notification.builder()
                        .user(user)
                        .type(type)
                        .message(message)
                        .isRead(false)
                        .createdAt(LocalDateTime.now())
                        .build())
                .toList();
        notificationRepository.saveAll(notifications);

        log.info("Notifications sent successfully to {} users, Type: {}", users.size(), type);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(Long userId) {
        log.debug("Fetching unread notifications for user ID: {}", userId);

        if (userId == null) {
            log.error("Fetching unread notifications failed - User ID is required");
            throw new RuntimeException("User ID cannot be null");
        }

        List<Notification> notifications = notificationRepository.findByUser_IdAndIsReadFalse(userId);
        log.info("Retrieved {} unread notifications for user ID: {}", notifications.size(), userId);

        return notifications;
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        log.debug("Marking notification as read - ID: {}", notificationId);

        if (notificationId == null) {
            log.error("Marking notification as read failed - Notification ID is required");
            throw new RuntimeException("Notification ID cannot be null");
        }

        notificationRepository.findById(notificationId).ifPresentOrElse(
                notification -> {
                    notification.setRead(true);
                    notificationRepository.save(notification);
                    log.info("Notification marked as read successfully - ID: {}", notificationId);
                },
                () -> {
                    log.warn("Marking notification as read failed - Notification not found - ID: {}", notificationId);
                    throw new RuntimeException("Notification not found: " + notificationId);
                }
        );
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        log.debug("Marking all notifications as read for user ID: {}", userId);

        if (userId == null) {
            log.error("Marking all notifications as read failed - User ID is required");
            throw new RuntimeException("User ID cannot be null");
        }

        List<Notification> unread = notificationRepository.findByUser_IdAndIsReadFalse(userId);

        if (unread.isEmpty()) {
            log.debug("No unread notifications found for user ID: {}", userId);
            return;
        }

        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);

        log.info("All {} notifications marked as read for user ID: {}", unread.size(), userId);
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        log.debug("Notification deletion attempt for notification ID: {}", notificationId);

        if (notificationId == null) {
            log.error("Notification deletion failed - Notification ID is required");
            throw new RuntimeException("Notification ID cannot be null");
        }

        notificationRepository.findById(notificationId).ifPresentOrElse(
                notification -> {
                    notificationRepository.delete(notification);
                    log.info("Notification deleted successfully - ID: {}", notificationId);
                },
                () -> {
                    log.warn("Notification deletion failed - Notification not found - ID: {}", notificationId);
                    throw new RuntimeException("Notification not found: " + notificationId);
                }
        );
    }
}
