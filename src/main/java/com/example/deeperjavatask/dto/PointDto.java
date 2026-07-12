package com.example.deeperjavatask.dto;

import jakarta.validation.constraints.NotNull;

public record PointDto(
        @NotNull(message = "x is required") Double x,
        @NotNull(message = "y is required") Double y
) {}
