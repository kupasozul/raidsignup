package com.example.raidsignup.service.dto;

import com.example.raidsignup.data.entity.RaidEvent;

import java.time.LocalDateTime;

public record RaidEventResponse(
        Long id,
        String title,
        LocalDateTime raidDate,
        String difficulty,
        Integer maxTanks,
        Integer maxHealers,
        Integer maxDps
) {
    public RaidEventResponse(RaidEvent event) {
        this(
                event.getId(),
                event.getTitle(),
                event.getRaidDate(),
                event.getDifficulty(),
                event.getMaxTanks(),
                event.getMaxHealers(),
                event.getMaxDps()
        );
    }
}