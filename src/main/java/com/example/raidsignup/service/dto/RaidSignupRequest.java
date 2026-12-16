package com.example.raidsignup.service.dto;

import com.example.raidsignup.data.entity.CombatRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RaidSignupRequest(
        @NotBlank String characterName,
        @NotBlank String characterClass,
        @NotNull CombatRole combatRole
) {
}