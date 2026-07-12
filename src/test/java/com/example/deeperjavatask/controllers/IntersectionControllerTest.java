package com.example.deeperjavatask.controllers;

import com.example.deeperjavatask.dto.IntersectionPointDto;
import com.example.deeperjavatask.dto.IntersectionResponse;
import com.example.deeperjavatask.security.SecurityConfig;
import com.example.deeperjavatask.services.IntersectionService;
import com.example.deeperjavatask.tracking.RequestCounterService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IntersectionController.class)
@Import(SecurityConfig.class)
public class IntersectionControllerTest {

    private static final String USERNAME = "User";
    private static final String PASSWORD = "SecurePassword";

    private static final String VALID_REQUEST_BODY = """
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

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IntersectionService intersectionService;

    @MockitoBean
    private RequestCounterService requestCounterService;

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
    void statsEndpoint_shouldReturnActiveRequestCount_whenCredentialsAreCorrect() throws Exception {
        when(requestCounterService.getCurrentActiveRequests()).thenReturn(3);

        mockMvc.perform(get("/api/stats").header("Authorization", basicAuthHeader(USERNAME, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeRequests").value(3));
    }

    @Test
    void intersectionsEndpoint_shouldRemainPublic_andReturnComputedPoints() throws Exception {
        IntersectionResponse mockResponse = new IntersectionResponse(
                List.of(new IntersectionPointDto(0, 5), new IntersectionPointDto(10, 5)),
                "The line intersects the square in 2 point(s): (0.00, 5.00), (10.00, 5.00)"
        );
        when(intersectionService.findIntersection(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/intersections")
                        .contentType("application/json")
                        .content(VALID_REQUEST_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.points.length()").value(2))
                .andExpect(jsonPath("$.points[0].x").value(0.0))
                .andExpect(jsonPath("$.points[0].y").value(5.0))
                .andExpect(jsonPath("$.points[1].x").value(10.0))
                .andExpect(jsonPath("$.message").value(mockResponse.message()));
    }

    @Test
    void intersectionsEndpoint_shouldReturnBadRequest_whenSquareIsMissing() throws Exception {
        String bodyMissingSquare = """
                {
                  "line": {"startingPoint": {"x": -5, "y": 5}, "endingPoint": {"x": 15, "y": 5}}
                }
                """;

        mockMvc.perform(post("/api/intersections")
                        .contentType("application/json")
                        .content(bodyMissingSquare))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    private static String basicAuthHeader(String username, String password) {
        String credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}

