package com.colima.cct.service;

import com.colima.cct.exception.NotificationNotFoundException;
import com.colima.cct.model.NewNotification;
import com.colima.cct.model.NotificationPage;
import com.colima.cct.model.OrderEvent;
import com.colima.cct.model.UnreadCount;
import com.colima.cct.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notifications;
    private final Clock clock;

    public NotificationService(NotificationRepository notifications, Clock clock) {
        this.notifications = notifications;
        this.clock = clock;
    }

    // Today the only channel is the in-app list; email or SMS would start here
    public void register(OrderEvent event) {
        NotificationTexts.Text text = NotificationTexts.of(event);
        boolean added = notifications.insert(new NewNotification(event.eventId(), event.storeId(), event.userId(),
                event.type(), event.orderId(), text.title(), text.message(), event.occurredAt()));
        if (added) {
            log.info("Notification {} of {} for store {}", event.type(), event.orderId(), event.storeId());
        }
    }

    public NotificationPage list(long storeId, long userId, int page, int size) {
        return NotificationPage.of(notifications.findByStore(storeId, userId, size, (long) page * size), page, size,
                notifications.countByStore(storeId), notifications.countUnread(storeId, userId));
    }

    public UnreadCount unread(long storeId, long userId) {
        return new UnreadCount(notifications.countUnread(storeId, userId));
    }

    public void markRead(long id, long storeId, long userId) {
        if (!notifications.exists(id, storeId)) {
            throw new NotificationNotFoundException();
        }
        notifications.markRead(id, userId, clock.instant());
    }

    public void markAllRead(long storeId, long userId) {
        notifications.markAllRead(storeId, userId, clock.instant());
    }
}
