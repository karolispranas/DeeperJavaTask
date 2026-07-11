package com.example.deeperjavatask.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Data
public class SquareDto {

    @NotNull
    private LineDto sideA;
    @NotNull
    private LineDto sideB;
    @NotNull
    private LineDto sideC;
    @NotNull
    private LineDto sideD;

    public List<LineDto> getLines() {
        return Stream.of(sideA, sideB, sideC, sideD)
                .filter(Objects::nonNull)
                .toList();
    }
}
