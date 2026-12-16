package com.example.raidsignup.data.repository;

import com.example.raidsignup.data.entity.RaidEvent;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RaidEventRepository extends JpaRepository<RaidEvent, Long> {
    List<RaidEvent> findAllByOrderByRaidDateAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select raid from RaidEvent raid where raid.id = :id")
    Optional<RaidEvent> findByIdForUpdate(@Param("id") Long id);
}