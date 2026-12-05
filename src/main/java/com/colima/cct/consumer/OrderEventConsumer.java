package com.colima.cct.consumer;

import com.colima.cct.exception.InvalidEventException;
import com.colima.cct.model.OrderEvent;
import com.colima.cct.service.NotificationService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.Set;

@Component
class OrderEventConsumer {

    private final NotificationService notifications;
    private final JsonMapper json;
    private final Validator validator;

    OrderEventConsumer(NotificationService notifications, JsonMapper json, Validator validator) {
        this.notifications = notifications;
        this.json = json;
        this.validator = validator;
    }

    @KafkaListener(topics = "${cct.topics.order-events}")
    void receive(String payload) {
        notifications.register(read(payload));
    }

    private OrderEvent read(String payload) {
        OrderEvent event;
        try {
            event = json.readValue(payload, OrderEvent.class);
        } catch (JacksonException e) {
            throw new InvalidEventException("Unreadable event", e);
        }
        Set<ConstraintViolation<OrderEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            throw new InvalidEventException("Invalid event: " + violations.stream()
                    .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                    .sorted()
                    .toList());
        }
        return event;
    }
}
