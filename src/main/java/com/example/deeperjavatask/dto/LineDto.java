package com.example.deeperjavatask.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record LineDto(
        @NotNull(message = "Line starting point is required") @Valid PointDto startingPoint,
        @NotNull(message = "Line ending point is required") @Valid PointDto endingPoint
) {}

