package com.example.raidsignup.controller;

import com.example.raidsignup.data.entity.RaidEvent;
import com.example.raidsignup.data.entity.Role;
import com.example.raidsignup.data.entity.User;
import com.example.raidsignup.data.repository.RaidEventRepository;
import com.example.raidsignup.data.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RaidSignupControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RaidEventRepository raidEventRepository;

    @Test
    @WithMockUser(username = "signup-player", authorities = "ROLE_USER")
    void regularUserCanSignUpButCannotCreateRaid() throws Exception {
        createUser("signup-player");
        RaidEvent raidEvent = createRaid();

        mockMvc.perform(post("/api/raids/{raidEventId}/signups", raidEvent.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "characterName": "Mira",
                                  "characterClass": "Druid",
                                  "combatRole": "DPS"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));

        mockMvc.perform(post("/api/raids")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Weekly Raid",
                                  "raidDate": "2030-01-01T18:00:00",
                                  "difficulty": "Heroic",
                                  "maxTanks": 2,
                                  "maxHealers": 4,
                                  "maxDps": 14
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    private void createUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash("encoded-password");
        user.getRoles().add(Role.ROLE_USER);
        userRepository.saveAndFlush(user);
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
