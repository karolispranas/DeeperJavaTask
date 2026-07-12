package com.example.deeperjavatask.controllers;

import com.example.deeperjavatask.dto.IntersectionRequest;
import com.example.deeperjavatask.dto.IntersectionResponse;
import com.example.deeperjavatask.services.IntersectionService;
import com.example.deeperjavatask.tracking.RequestCounterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IntersectionController {

    private final IntersectionService intersectionService;

    private final RequestCounterService requestCounterService;

    @PostMapping("/intersections")
    public ResponseEntity<IntersectionResponse> calculateIntersection(@Valid @RequestBody IntersectionRequest request) {
        log.info("Received intersection request");
        IntersectionResponse response = intersectionService.findIntersection(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Integer>> getActiveRequests() {
        int count = requestCounterService.getCurrentActiveRequests();
        return ResponseEntity.ok(Map.of("activeRequests", count));
    }
}
