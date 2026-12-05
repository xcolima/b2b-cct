package com.colima.cct.model;

import java.util.List;

public record NotificationPage(List<Notification> items, int page, int size, long totalItems, int totalPages,
                               long unread) {

    public static NotificationPage of(List<Notification> items, int page, int size, long totalItems, long unread) {
        return new NotificationPage(items, page, size, totalItems, (int) Math.ceilDiv(totalItems, (long) size), unread);
    }
}
