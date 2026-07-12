package com.example.deeperjavatask.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record IntersectionRequest(
        @NotNull(message = "Square is required") @Valid SquareDto square,
        @NotNull(message = "Line is required") @Valid LineDto line
) {
}
