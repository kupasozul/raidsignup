package com.example.raidsignup.service;

import com.example.raidsignup.data.entity.CombatRole;
import com.example.raidsignup.data.entity.RaidEvent;
import com.example.raidsignup.data.entity.RaidSignup;
import com.example.raidsignup.data.entity.SignupStatus;
import com.example.raidsignup.data.entity.User;
import com.example.raidsignup.data.repository.RaidEventRepository;
import com.example.raidsignup.data.repository.RaidSignupRepository;
import com.example.raidsignup.data.repository.UserRepository;
import com.example.raidsignup.service.dto.RaidSignupRequest;
import com.example.raidsignup.service.dto.RaidSignupResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RaidSignupService {
    private final RaidSignupRepository raidSignupRepository;
    private final RaidEventRepository raidEventRepository;
    private final UserRepository userRepository;

    public RaidSignupService(
            RaidSignupRepository raidSignupRepository,
            RaidEventRepository raidEventRepository,
            UserRepository userRepository
    ) {
        this.raidSignupRepository = raidSignupRepository;
        this.raidEventRepository = raidEventRepository;
        this.userRepository = userRepository;
    }

    public List<RaidSignupResponse> findByRaidEventId(Long raidEventId, String username) {
        if (!raidEventRepository.existsById(raidEventId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Raid event not found");
        }

        return raidSignupRepository.findAllByRaidEventIdOrderByIdAsc(raidEventId)
                .stream()
                .map(signup -> new RaidSignupResponse(
                        signup,
                        signup.getUser().getUsername().equals(username)
                ))
                .toList();
    }

    @Transactional
    public RaidSignupResponse create(
            String username,
            Long raidEventId,
            RaidSignupRequest req
    ) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        RaidEvent raidEvent = raidEventRepository.findByIdForUpdate(raidEventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Raid event not found"
                ));

        if (!raidEvent.getRaidDate().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Signups are closed for this raid"
            );
        }

        List<SignupStatus> activeStatuses = List.of(
                SignupStatus.PENDING,
                SignupStatus.CONFIRMED
        );

        if (raidSignupRepository.existsByUserIdAndRaidEventIdAndStatusIn(
                user.getId(),
                raidEventId,
                activeStatuses
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User has already signed up for this raid"
            );
        }

        int capacity = getCapacity(raidEvent, req.combatRole());
        long activeSignups = raidSignupRepository.countByRaidEventIdAndCombatRoleAndStatusIn(
                raidEventId,
                req.combatRole(),
                activeStatuses
        );

        if (activeSignups >= capacity) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No available slots for this role"
            );
        }

        RaidSignup signup = new RaidSignup();
        signup.setCharacterName(req.characterName());
        signup.setCharacterClass(req.characterClass());
        signup.setCombatRole(req.combatRole());
        signup.setStatus(SignupStatus.PENDING);
        signup.setUser(user);
        signup.setRaidEvent(raidEvent);

        return new RaidSignupResponse(raidSignupRepository.save(signup), true);
    }

    private int getCapacity(RaidEvent raidEvent, CombatRole combatRole) {
        return switch (combatRole) {
            case TANK -> raidEvent.getMaxTanks();
            case HEALER -> raidEvent.getMaxHealers();
            case DPS -> raidEvent.getMaxDps();
        };
    }
    @Transactional
    public void cancel(Long raidEventId, Long signupId, String username) {
        RaidSignup signup = raidSignupRepository
                .findByIdAndRaidEventIdAndUserUsername(signupId, raidEventId, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Signup not found"
                ));

        signup.setStatus(SignupStatus.DECLINED);
    }

    @Transactional
    public RaidSignupResponse updateStatus(
            Long raidEventId,
            Long signupId,
            SignupStatus status,
            String username
    ) {
        if (status != SignupStatus.CONFIRMED && status != SignupStatus.DECLINED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be CONFIRMED or DECLINED"
            );
        }

        RaidSignup signup = raidSignupRepository
                .findByIdAndRaidEventId(signupId, raidEventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Signup not found"
                ));

        if (signup.getStatus() != SignupStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending signups can be reviewed"
            );
        }

        signup.setStatus(status);
        return new RaidSignupResponse(
                raidSignupRepository.save(signup),
                signup.getUser().getUsername().equals(username)
        );
    }
}