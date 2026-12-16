package com.example.raidsignup.data.repository;

import com.example.raidsignup.data.entity.CombatRole;
import com.example.raidsignup.data.entity.RaidSignup;
import com.example.raidsignup.data.entity.SignupStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RaidSignupRepository extends JpaRepository<RaidSignup, Long> {
    List<RaidSignup> findAllByRaidEventIdOrderByIdAsc(Long raidEventId);

    boolean existsByUserIdAndRaidEventIdAndStatusIn(
            Long userId,
            Long raidEventId,
            Collection<SignupStatus> statuses
    );

    long countByRaidEventIdAndCombatRoleAndStatusIn(
            Long raidEventId,
            CombatRole combatRole,
            Collection<SignupStatus> statuses
    );

    boolean existsByRaidEventId(Long raidEventId);

    Optional<RaidSignup> findByIdAndRaidEventId(Long id, Long raidEventId);

    Optional<RaidSignup> findByIdAndRaidEventIdAndUserUsername(
            Long id,
            Long raidEventId,
            String username
    );
}