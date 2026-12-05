package com.colima.cct;

import com.colima.cct.model.OrderEvent;
import com.colima.cct.model.enums.OrderEventType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class TestEvents {

    public static final Instant NOW = Instant.parse("2026-12-05T15:00:00Z");

    private TestEvents() {
    }

    public static OrderEvent event(OrderEventType type, long storeId, String currency, BigDecimal total, String reason) {
        return new OrderEvent(1, UUID.randomUUID(), type, NOW, "CRT.PE.00000001", "PE", storeId, 1, total,
                currency, reason);
    }

    public static OrderEvent created(long storeId) {
        return event(OrderEventType.ORDER_CREATED, storeId, "PEN", new BigDecimal("1650.00"), null);
    }
}
