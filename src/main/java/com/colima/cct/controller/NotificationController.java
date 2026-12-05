package com.colima.cct.controller;

import com.colima.cct.model.NotificationPage;
import com.colima.cct.model.UnreadCount;
import com.colima.cct.service.NotificationService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController {

    private final NotificationService notifications;

    NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    NotificationPage list(
            @RequestParam @Min(1) long storeId,
            @RequestParam @Min(1) long userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return notifications.list(storeId, userId, page, size);
    }

    @GetMapping("/unread-count")
    UnreadCount unread(@RequestParam @Min(1) long storeId, @RequestParam @Min(1) long userId) {
        return notifications.unread(storeId, userId);
    }

    @PutMapping("/{notificationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void markRead(
            @PathVariable @Min(1) long notificationId,
            @RequestParam @Min(1) long storeId,
            @RequestParam @Min(1) long userId) {
        notifications.markRead(notificationId, storeId, userId);
    }

    @PostMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void markAllRead(@RequestParam @Min(1) long storeId, @RequestParam @Min(1) long userId) {
        notifications.markAllRead(storeId, userId);
    }
}
