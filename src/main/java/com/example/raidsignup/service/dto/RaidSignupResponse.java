package com.example.raidsignup.service.dto;

import com.example.raidsignup.data.entity.CombatRole;
import com.example.raidsignup.data.entity.RaidSignup;
import com.example.raidsignup.data.entity.SignupStatus;

public record RaidSignupResponse(
        Long id,
        String characterName,
        String characterClass,
        CombatRole combatRole,
        SignupStatus status,
        boolean mine
) {
    public RaidSignupResponse(RaidSignup signup, boolean mine) {
        this(
                signup.getId(),
                signup.getCharacterName(),
                signup.getCharacterClass(),
                signup.getCombatRole(),
                signup.getStatus(),
                mine
        );
    }
}