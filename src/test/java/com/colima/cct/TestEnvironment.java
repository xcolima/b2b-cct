package com.colima.cct;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration(proxyBeanMethods = false)
public class TestEnvironment {

    @Bean
    NewTopic events() {
        return new NewTopic("oms.order-events", 1, (short) 1);
    }

    @Bean
    NewTopic deadLetters() {
        return new NewTopic("oms.order-events.dlt", 1, (short) 1);
    }
}
