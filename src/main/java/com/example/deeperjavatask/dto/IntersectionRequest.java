package com.example.deeperjavatask.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class IntersectionRequest {

    @NotNull(message = "Square is required")
    @Valid
    private SquareDto square;

    @NotNull(message = "Line is required")
    @Valid
    private LineDto line;
}
