package com.example.deeperjavatask.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SquareDto(
        @NotNull(message = "sideA is required") @Valid LineDto sideA,
        @NotNull(message = "sideB is required") @Valid LineDto sideB,
        @NotNull(message = "sideC is required") @Valid LineDto sideC,
        @NotNull(message = "sideD is required") @Valid LineDto sideD
) {
    public List<LineDto> getLines() {
        return List.of(sideA, sideB, sideC, sideD);
    }
}