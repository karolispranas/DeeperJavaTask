package com.example.deeperjavatask.dto;

import jakarta.validation.constraints.NotNull;

public record LineDto(
        @NotNull(message = "Line starting point is required") PointDto startingPoint,
        @NotNull(message = "Line ending point is required") PointDto endingPoint
) {}

