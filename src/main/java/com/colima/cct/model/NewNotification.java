package com.colima.cct.model;

import com.colima.cct.model.enums.OrderEventType;

import java.time.Instant;
import java.util.UUID;

public record NewNotification(
        UUID eventId,
        long storeId,
        long userId,
        OrderEventType type,
        String orderId,
        String title,
        String message,
        Instant occurredAt) {
}
