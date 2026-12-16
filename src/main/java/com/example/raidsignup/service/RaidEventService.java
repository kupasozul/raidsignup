package com.example.raidsignup.service;

import com.example.raidsignup.data.entity.CombatRole;
import com.example.raidsignup.data.entity.RaidEvent;
import com.example.raidsignup.data.entity.SignupStatus;
import com.example.raidsignup.data.repository.RaidEventRepository;
import com.example.raidsignup.data.repository.RaidSignupRepository;
import com.example.raidsignup.service.dto.RaidEventRequest;
import com.example.raidsignup.service.dto.RaidEventResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RaidEventService {
    private final RaidEventRepository raidEventRepository;
    private final RaidSignupRepository raidSignupRepository;

    public RaidEventService(
            RaidEventRepository raidEventRepository,
            RaidSignupRepository raidSignupRepository
    ) {
        this.raidEventRepository = raidEventRepository;
        this.raidSignupRepository = raidSignupRepository;
    }

    public List<RaidEventResponse> findAll() {
        return raidEventRepository.findAllByOrderByRaidDateAsc()
                .stream()
                .map(RaidEventResponse::new)
                .toList();
    }

    public RaidEventResponse findById(Long id) {
        return new RaidEventResponse(getEvent(id));
    }

    @Transactional
    public RaidEventResponse create(RaidEventRequest req) {
        RaidEvent event = new RaidEvent();
        apply(event, req);
        return new RaidEventResponse(raidEventRepository.save(event));
    }

    @Transactional
    public RaidEventResponse update(Long id, RaidEventRequest req) {
        RaidEvent event = getEventForUpdate(id);
        ensureCapacity(event.getId(), CombatRole.TANK, req.maxTanks());
        ensureCapacity(event.getId(), CombatRole.HEALER, req.maxHealers());
        ensureCapacity(event.getId(), CombatRole.DPS, req.maxDps());
        apply(event, req);
        return new RaidEventResponse(raidEventRepository.save(event));
    }

    @Transactional
    public void delete(Long id) {
        RaidEvent event = getEventForUpdate(id);

        if (raidSignupRepository.existsByRaidEventId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a raid event that has signups"
            );
        }

        raidEventRepository.delete(event);
    }

    private RaidEvent getEvent(Long id) {
        return raidEventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Raid event not found"
                ));
    }

    private RaidEvent getEventForUpdate(Long id) {
        return raidEventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Raid event not found"
                ));
    }

    private void ensureCapacity(Long raidEventId, CombatRole role, Integer newCapacity) {
        long activeSignups = raidSignupRepository.countByRaidEventIdAndCombatRoleAndStatusIn(
                raidEventId,
                role,
                List.of(SignupStatus.PENDING, SignupStatus.CONFIRMED)
        );

        if (newCapacity < activeSignups) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Capacity cannot be lower than the number of active signups"
            );
        }
    }

    private void apply(RaidEvent event, RaidEventRequest req) {
        event.setTitle(req.title());
        event.setRaidDate(req.raidDate());
        event.setDifficulty(req.difficulty());
        event.setMaxTanks(req.maxTanks());
        event.setMaxHealers(req.maxHealers());
        event.setMaxDps(req.maxDps());
    }
}