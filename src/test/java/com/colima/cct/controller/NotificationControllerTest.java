package com.colima.cct.controller;

import com.colima.cct.TestAuth;
import com.colima.cct.TestEnvironment;
import com.colima.cct.TestEvents;
import com.colima.cct.TestcontainersConfiguration;
import com.colima.cct.service.NotificationService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("component")
@Import({TestcontainersConfiguration.class, TestEnvironment.class, TestAuth.class})
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NotificationControllerTest {

    private static final String CONTRACT = "contracts/cct-notifications.yaml";

    @Autowired
    MockMvc mvc;

    @Autowired
    NotificationService notifications;

    @Autowired
    JsonMapper json;

    @Test
    void keepsReadMarksPerUser() throws Exception {
        var event = TestEvents.created(70);
        notifications.register(event);
        notifications.register(event);
        notifications.register(TestEvents.created(70));
        String list = call(get("/api/v1/notifications?storeId=70&userId=1"))
                .andExpect(status().isOk())
                .andExpect(openApi().isValid(CONTRACT))
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.unread").value(2))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(list).path("items").get(0).path("id").asLong();

        call(put("/api/v1/notifications/" + id + "/read?storeId=70&userId=1"))
                .andExpect(status().isNoContent())
                .andExpect(openApi().isValid(CONTRACT));
        call(put("/api/v1/notifications/" + id + "/read?storeId=70&userId=1")).andExpect(status().isNoContent());

        unread(1).andExpect(openApi().isValid(CONTRACT)).andExpect(jsonPath("$.unread").value(1));
        unread(2).andExpect(jsonPath("$.unread").value(2));
        call(post("/api/v1/notifications/read-all?storeId=70&userId=2"))
                .andExpect(status().isNoContent())
                .andExpect(openApi().isValid(CONTRACT));
        unread(2).andExpect(jsonPath("$.unread").value(0));
        unread(1).andExpect(jsonPath("$.unread").value(1));
    }

    @Test
    void hidesNotificationsOfOtherStores() throws Exception {
        call(put("/api/v1/notifications/999999/read?storeId=70&userId=1"))
                .andExpect(status().isNotFound())
                .andExpect(openApi().isValid(CONTRACT));
        call(get("/api/v1/notifications?storeId=0&userId=1")).andExpect(status().isBadRequest());
    }

    // Wrong audience, unknown caller, missing scope or a long-lived token are refused
    @ParameterizedTest
    @CsvSource({
            "b2b-bff, b2b-oms, notifications:read, 120, 401",
            "b2b-bff, b2b-cct, notifications:read, 3600, 401",
            "b2b-oms, b2b-cct, notifications:read, 120, 403",
            "b2b-bff, b2b-cct, notifications:write, 120, 403"})
    void refusesTokensWithoutPermission(String client, String audience, String scope, long seconds, int expected)
            throws Exception {
        String token = TestAuth.token(client, audience, scope, Duration.ofSeconds(seconds));

        mvc.perform(get("/api/v1/notifications?storeId=70&userId=1").header("Authorization", "Bearer " + token))
                .andExpect(status().is(expected));
    }

    private ResultActions unread(long userId) throws Exception {
        return call(get("/api/v1/notifications/unread-count?storeId=70&userId=" + userId));
    }

    private ResultActions call(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.header("Authorization", "Bearer " + TestAuth.bffToken()));
    }
}
