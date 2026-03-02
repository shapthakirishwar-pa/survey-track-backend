package com.pod2.isfcs.controller;

import com.pod2.isfcs.helper.common.SuccessResponse;
import com.pod2.isfcs.service.NotificationService;
import com.pod2.isfcs.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getUserNotifications(@AuthenticationPrincipal SecurityUser currentUser) {
        return SuccessResponse.response(
                HttpStatus.OK,
                "Unread notifications retrieved successfully",
                notificationService.getUnreadNotifications(currentUser.getUser().getId())
        );
    }

    @GetMapping("/count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getNotificationsCount(@AuthenticationPrincipal SecurityUser currentUser) {
        int count = notificationService.getUnreadNotifications(currentUser.getUser().getId()).size();
        return SuccessResponse.response(
                HttpStatus.OK,
                "Unread notifications count retrieved successfully",
                count
        );
    }

    @PatchMapping("/read-all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> readAllNotifications(
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        notificationService.markAllAsRead(currentUser.getUser().getId());
        return SuccessResponse.response(
                HttpStatus.OK,
                "All notifications marked as read",
                null
        );
    }

    @PatchMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> readNotification(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        notificationService.markAsRead(id);
        return SuccessResponse.response(
                HttpStatus.OK,
                "Notification marked as read",
                null
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteNotification(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        notificationService.deleteNotification(id);
        return SuccessResponse.response(
                HttpStatus.OK,
                "Notification deleted successfully",
                null
        );
    }
}
