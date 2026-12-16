package com.example.raidsignup.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "raid_events")
public class RaidEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime raidDate;

    @NotBlank
    @Column(nullable = false)
    private String difficulty;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer maxTanks;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer maxHealers;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer maxDps;
}