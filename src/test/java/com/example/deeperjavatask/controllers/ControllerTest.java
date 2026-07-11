package com.example.deeperjavatask.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ControllerTest {

    private static final String USERNAME = "User";
    private static final String PASSWORD = "SecurePassword";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void statsEndpoint_shouldReject_whenNoCredentialsProvided() throws Exception {
        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void statsEndpoint_shouldReject_whenCredentialsAreWrong() throws Exception {
        mockMvc.perform(get("/api/stats").header("Authorization", basicAuthHeader(USERNAME, "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void statsEndpoint_shouldSucceed_whenCredentialsAreCorrect() throws Exception {
        mockMvc.perform(get("/api/stats").header("Authorization", basicAuthHeader(USERNAME, PASSWORD)))
                .andExpect(status().isOk());
    }

    private static String basicAuthHeader(String username, String password) {
        String credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void intersectionsEndpoint_shouldRemainPublic_withoutCredentials() throws Exception {
        String body = """
                {
                  "square": {
                    "sideA": {"startingPoint": {"x": 0, "y": 0}, "endingPoint": {"x": 10, "y": 0}},
                    "sideB": {"startingPoint": {"x": 10, "y": 0}, "endingPoint": {"x": 10, "y": 10}},
                    "sideC": {"startingPoint": {"x": 10, "y": 10}, "endingPoint": {"x": 0, "y": 10}},
                    "sideD": {"startingPoint": {"x": 0, "y": 10}, "endingPoint": {"x": 0, "y": 0}}
                  },
                  "line": {"startingPoint": {"x": -5, "y": 5}, "endingPoint": {"x": 15, "y": 5}}
                }
                """;

        mockMvc.perform(post("/api/intersections")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk());
    }
}
