package com.colima.cct.consumer;

import com.colima.cct.TestAuth;
import com.colima.cct.TestContracts;
import com.colima.cct.TestEnvironment;
import com.colima.cct.TestEvents;
import com.colima.cct.TestcontainersConfiguration;
import com.colima.cct.repository.NotificationRepository;
import org.apache.kafka.clients.consumer.Consumer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@Tag("component")
@Import({TestcontainersConfiguration.class, TestEnvironment.class, TestAuth.class})
@SpringBootTest
class OrderEventConsumerTest {

    @Autowired
    KafkaTemplate<Object, Object> oms;

    @Autowired
    ConsumerFactory<Object, Object> consumers;

    @Autowired
    NotificationRepository notifications;

    @Autowired
    JsonMapper json;

    @Test
    void createsOneNotificationEvenIfTheEventIsRepeated() {
        String event = json.writeValueAsString(TestEvents.created(80));
        TestContracts.assertMatchesEventContract(event);

        oms.send("oms.order-events", event);
        oms.send("oms.order-events", event);
        oms.send("oms.order-events", json.writeValueAsString(TestEvents.created(81)));

        // The last event proves the repeated one was already consumed
        await().atMost(Duration.ofSeconds(30)).until(() -> notifications.countByStore(81) == 1);
        assertThat(notifications.countByStore(80)).isEqualTo(1);
    }

    @Test
    void sendsUnreadableEventsToTheDeadLetterTopic() {
        try (Consumer<Object, Object> deadLetters = consumers.createConsumer("test-dlt-" + UUID.randomUUID(), "dlt")) {
            deadLetters.subscribe(List.of("oms.order-events.dlt"));
            for (String payload : List.of("not json", "{\"type\":\"OTHER\"}", "{\"schemaVersion\":1}")) {
                oms.send("oms.order-events", payload);
            }

            assertThat(KafkaTestUtils.getRecords(deadLetters, Duration.ofSeconds(30), 3).count()).isGreaterThanOrEqualTo(3);
        }
    }
}
