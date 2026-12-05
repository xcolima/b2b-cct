package com.colima.cct.service;

import com.colima.cct.TestEvents;
import com.colima.cct.exception.NotificationNotFoundException;
import com.colima.cct.model.NewNotification;
import com.colima.cct.model.NotificationPage;
import com.colima.cct.model.enums.OrderEventType;
import com.colima.cct.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

class NotificationServiceTest {

    private final NotificationRepository notifications = mock(NotificationRepository.class);
    private final NotificationService service =
            new NotificationService(notifications, Clock.fixed(TestEvents.NOW, ZoneOffset.UTC));

    // Each event gets its own text, with the amount in the order currency
    @ParameterizedTest
    @CsvSource(value = {
            "ORDER_CREATED, PEN, 1650.00, null, Orden por pagar, S/ 1,650.00",
            "ORDER_CONFIRMED, COP, 295.5, null, Pago confirmado, COP 295.50",
            "ORDER_CREATED, MXN, null, null, Orden por pagar, MXN",
            "ORDER_CANCELLED, PEN, 10, REQUESTED, Orden anulada, fue anulada",
            "ORDER_CANCELLED, PEN, 10, EXPIRED, Orden vencida, venció sin pago",
            "ORDER_REJECTED, PEN, null, INSUFFICIENT_STOCK, Orden rechazada, no hay stock suficiente",
            "ORDER_REJECTED, PEN, null, BELOW_MIN_QUANTITY, Orden rechazada, por debajo del mínimo",
            "ORDER_REJECTED, PEN, null, null, Orden rechazada, no se pudo procesar"}, nullValues = "null")
    void writesTheNotificationOfAnEvent(OrderEventType type, String currency, BigDecimal total, String reason,
                                        String title, String fragment) {
        var event = TestEvents.event(type, 3, currency, total, reason);
        given(notifications.insert(any())).willReturn(true);

        service.register(event);

        ArgumentCaptor<NewNotification> saved = ArgumentCaptor.forClass(NewNotification.class);
        then(notifications).should().insert(saved.capture());
        assertThat(saved.getValue().eventId()).isEqualTo(event.eventId());
        assertThat(saved.getValue().title()).isEqualTo(title);
        assertThat(saved.getValue().message()).contains("CRT.PE.00000001", fragment);
    }

    // A repeated event is accepted without failing
    @Test
    void ignoresARepeatedEvent() {
        given(notifications.insert(any())).willReturn(false);

        service.register(TestEvents.created(3));

        then(notifications).should().insert(any());
    }

    // The page carries the unread count of the user
    @Test
    void listsWithTheUnreadCount() {
        given(notifications.findByStore(3, 7, 20, 40)).willReturn(List.of());
        given(notifications.countByStore(3)).willReturn(41L);
        given(notifications.countUnread(3, 7)).willReturn(5L);

        NotificationPage page = service.list(3, 7, 2, 20);

        assertThat(page.totalPages()).isEqualTo(3);
        assertThat(page.unread()).isEqualTo(5);
        assertThat(service.unread(3, 7).unread()).isEqualTo(5);
    }

    // A notification of another store cannot be marked
    @Test
    void marksOnlyNotificationsOfTheStore() {
        given(notifications.exists(1, 3)).willReturn(true);

        service.markRead(1, 3, 7);
        service.markAllRead(3, 7);

        assertThatThrownBy(() -> service.markRead(2, 3, 7)).isInstanceOf(NotificationNotFoundException.class);
        then(notifications).should().markRead(1, 7, TestEvents.NOW);
        then(notifications).should(never()).markRead(org.mockito.ArgumentMatchers.eq(2L), anyLong(), any());
        then(notifications).should().markAllRead(3, 7, TestEvents.NOW);
    }
}
