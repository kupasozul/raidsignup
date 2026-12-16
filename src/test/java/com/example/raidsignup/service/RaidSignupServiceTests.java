package com.example.raidsignup.service;

import com.example.raidsignup.data.entity.CombatRole;
import com.example.raidsignup.data.entity.RaidEvent;
import com.example.raidsignup.data.entity.Role;
import com.example.raidsignup.data.entity.SignupStatus;
import com.example.raidsignup.data.entity.User;
import com.example.raidsignup.data.repository.RaidEventRepository;
import com.example.raidsignup.data.repository.UserRepository;
import com.example.raidsignup.service.dto.RaidSignupRequest;
import com.example.raidsignup.service.dto.RaidSignupResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class RaidSignupServiceTests {
    @Autowired
    private RaidSignupService raidSignupService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RaidEventRepository raidEventRepository;

    @Test
    void signupRosterMarksOnlyTheOwnerAsMine() {
        User user = createUser("roster-player");
        RaidEvent raidEvent = createRaid();

        raidSignupService.create(
                user.getUsername(),
                raidEvent.getId(),
                new RaidSignupRequest("Mira", "Druid", CombatRole.DPS)
        );

        List<RaidSignupResponse> ownerRoster =
                raidSignupService.findByRaidEventId(raidEvent.getId(), user.getUsername());
        List<RaidSignupResponse> otherRoster =
                raidSignupService.findByRaidEventId(raidEvent.getId(), "another-player");

        assertTrue(ownerRoster.get(0).mine());
        assertFalse(otherRoster.get(0).mine());
    }

    @Test
    void userCanSignUpAgainAfterPreviousSignupWasDeclined() {
        User user = createUser("retry-player");
        RaidEvent raidEvent = createRaid();
        RaidSignupResponse firstSignup = raidSignupService.create(
                user.getUsername(),
                raidEvent.getId(),
                new RaidSignupRequest("Mira", "Druid", CombatRole.DPS)
        );

        raidSignupService.cancel(raidEvent.getId(), firstSignup.id(), user.getUsername());

        RaidSignupResponse retry = raidSignupService.create(
                user.getUsername(),
                raidEvent.getId(),
                new RaidSignupRequest("Mira", "Druid", CombatRole.DPS)
        );

        assertEquals(SignupStatus.PENDING, retry.status());
    }

    @Test
    void userCannotHaveMoreThanOneActiveSignupForARaid() {
        User user = createUser("active-player");
        RaidEvent raidEvent = createRaid();
        RaidSignupRequest req = new RaidSignupRequest("Mira", "Druid", CombatRole.DPS);
        raidSignupService.create(user.getUsername(), raidEvent.getId(), req);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> raidSignupService.create(user.getUsername(), raidEvent.getId(), req)
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void userCannotSignUpForAPastRaid() {
        User user = createUser("past-raid-player");
        RaidEvent raidEvent = createRaid();
        raidEvent.setRaidDate(LocalDateTime.now().minusMinutes(1));
        raidEventRepository.saveAndFlush(raidEvent);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> raidSignupService.create(
                        user.getUsername(),
                        raidEvent.getId(),
                        new RaidSignupRequest("Mira", "Druid", CombatRole.DPS)
                )
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    private User createUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash("encoded-password");
        user.getRoles().add(Role.ROLE_USER);
        return userRepository.saveAndFlush(user);
    }

    private RaidEvent createRaid() {
        RaidEvent raidEvent = new RaidEvent();
        raidEvent.setTitle("Weekly Raid");
        raidEvent.setRaidDate(LocalDateTime.now().plusDays(1));
        raidEvent.setDifficulty("Heroic");
        raidEvent.setMaxTanks(2);
        raidEvent.setMaxHealers(4);
        raidEvent.setMaxDps(14);
        return raidEventRepository.saveAndFlush(raidEvent);
    }
}
