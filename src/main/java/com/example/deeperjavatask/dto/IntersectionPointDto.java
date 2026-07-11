package com.example.deeperjavatask.dto;

public record IntersectionPointDto(double x, double y) {

    @Override
    public String toString() {
        return String.format("(%.2f, %.2f)", x, y);
    }
}
