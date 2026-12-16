package com.example.raidsignup.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

public record RaidEventRequest(
        @NotBlank String title,
        @NotNull LocalDateTime raidDate,
        @NotBlank String difficulty,
        @NotNull @PositiveOrZero Integer maxTanks,
        @NotNull @PositiveOrZero Integer maxHealers,
        @NotNull @PositiveOrZero Integer maxDps
) {
}