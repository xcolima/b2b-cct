package com.colima.cct.model;

import com.colima.cct.model.enums.OrderEventType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

// Mirrors OrderEvent in contracts/oms-order-events.yaml
public record OrderEvent(
        @Min(1) @Max(1) int schemaVersion,
        @NotNull UUID eventId,
        @NotNull OrderEventType type,
        @NotNull Instant occurredAt,
        @NotNull @Pattern(regexp = "CRT\\.[A-Z]{2}\\.[0-9]{8}") String orderId,
        @NotNull @Pattern(regexp = "PE|CO|AR|MX") String countryCode,
        @Positive long storeId,
        @Positive long userId,
        @PositiveOrZero BigDecimal total,
        @NotNull @Pattern(regexp = "[A-Z]{3}") String currency,
        @Size(max = 30) String reason) {
}
