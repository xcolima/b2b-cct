package com.colima.cct.model;

import com.colima.cct.model.enums.OrderEventType;

import java.time.Instant;

public record Notification(
        long id,
        OrderEventType type,
        String orderId,
        String title,
        String message,
        Instant createdAt,
        boolean read) {
}
