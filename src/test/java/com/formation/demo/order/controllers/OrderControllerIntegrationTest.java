package com.formation.demo.order.controllers;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.ldap.embedded.port=0")
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void createReadUpdateDeleteFlowPersistsTheOrderAcrossRequests() throws Exception {
        String customerName = "Integration " + UUID.randomUUID();

        MvcResult createResult = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": null,
                                  "customerName": "%s",
                                  "status": "PENDING",
                                  "totalAmount": 321.50,
                                  "createdAt": "2026-12-09T15:16:59"
                                }
                                """.formatted(customerName)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.customerName").value(customerName))
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Matcher idMatcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(response);
        assertThat(idMatcher.find()).isTrue();
        long id = Long.parseLong(idMatcher.group(1));

        mockMvc.perform(get("/api/orders/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value(customerName));

        mockMvc.perform(put("/api/orders/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": %d,
                                  "customerName": "Updated %s",
                                  "status": "CONFIRMED",
                                  "totalAmount": 399.75,
                                  "createdAt": "2026-12-09T15:16:59"
                                }
                                """.formatted(id, customerName)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.customerName").value("Updated " + customerName));

        mockMvc.perform(delete("/api/orders/" + id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders/" + id))
                .andExpect(status().isNotFound());

        assertThat(id).isPositive();
    }

    @Test
    void listOrdersReturnsExistingSeedData() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void unknownOrderReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/orders/999999"))
                .andExpect(status().isNotFound());
    }
}
