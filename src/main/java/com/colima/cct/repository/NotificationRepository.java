package com.colima.cct.repository;

import com.colima.cct.model.NewNotification;
import com.colima.cct.model.Notification;
import com.colima.cct.model.enums.OrderEventType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Repository
public class NotificationRepository {

    private final JdbcClient jdbc;

    public NotificationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // False when the event had already created its notification
    public boolean insert(NewNotification notification) {
        return jdbc.sql("""
                        INSERT INTO notification
                            (event_id, store_id, user_id, type, order_id, title, message, occurred_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                        ON CONFLICT (event_id) DO NOTHING
                        """)
                .params(notification.eventId(), notification.storeId(), notification.userId(),
                        notification.type().name(), notification.orderId(), notification.title(),
                        notification.message(), Timestamp.from(notification.occurredAt()))
                .update() == 1;
    }

    public List<Notification> findByStore(long storeId, long userId, int limit, long offset) {
        return jdbc.sql("""
                        SELECT n.id, n.type, n.order_id, n.title, n.message, n.occurred_at,
                               r.user_id IS NOT NULL AS is_read
                        FROM notification n
                        LEFT JOIN notification_read r ON r.notification_id = n.id AND r.user_id = ?
                        WHERE n.store_id = ?
                        ORDER BY n.occurred_at DESC, n.id DESC LIMIT ? OFFSET ?
                        """)
                .params(userId, storeId, limit, offset)
                .query((rs, row) -> new Notification(rs.getLong("id"), OrderEventType.valueOf(rs.getString("type")),
                        rs.getString("order_id"), rs.getString("title"), rs.getString("message"),
                        rs.getTimestamp("occurred_at").toInstant(), rs.getBoolean("is_read")))
                .list();
    }

    public long countByStore(long storeId) {
        return jdbc.sql("SELECT count(*) FROM notification WHERE store_id = ?")
                .param(storeId)
                .query(Long.class)
                .single();
    }

    public long countUnread(long storeId, long userId) {
        return jdbc.sql("""
                        SELECT count(*) FROM notification n
                        WHERE n.store_id = ? AND NOT EXISTS
                            (SELECT 1 FROM notification_read r WHERE r.notification_id = n.id AND r.user_id = ?)
                        """)
                .params(storeId, userId)
                .query(Long.class)
                .single();
    }

    public boolean exists(long id, long storeId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM notification WHERE id = ? AND store_id = ?)")
                .params(id, storeId)
                .query(Boolean.class)
                .single();
    }

    public void markRead(long id, long userId, Instant now) {
        jdbc.sql("""
                        INSERT INTO notification_read (notification_id, user_id, read_at) VALUES (?, ?, ?)
                        ON CONFLICT DO NOTHING
                        """)
                .params(id, userId, Timestamp.from(now))
                .update();
    }

    public void markAllRead(long storeId, long userId, Instant now) {
        jdbc.sql("""
                        INSERT INTO notification_read (notification_id, user_id, read_at)
                        SELECT id, ?, ? FROM notification WHERE store_id = ?
                        ON CONFLICT DO NOTHING
                        """)
                .params(userId, Timestamp.from(now), storeId)
                .update();
    }
}
