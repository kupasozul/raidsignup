package com.example.raidsignup.service;

import com.example.raidsignup.data.entity.RaidEvent;
import com.example.raidsignup.data.repository.RaidEventRepository;
import com.example.raidsignup.service.dto.RaidEventResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class RaidEventServiceTests {
    @Autowired
    private RaidEventService raidEventService;

    @Autowired
    private RaidEventRepository raidEventRepository;

    @Test
    void findAllOrdersRaidEventsByDateAscending() {
        LocalDateTime soonest = LocalDateTime.now().plusDays(1).withNano(0);
        LocalDateTime middle = LocalDateTime.now().plusDays(2).withNano(0);
        LocalDateTime latest = LocalDateTime.now().plusDays(3).withNano(0);

        saveRaid("Latest", latest);
        saveRaid("Soonest", soonest);
        saveRaid("Middle", middle);

        List<LocalDateTime> raidDates = raidEventService.findAll()
                .stream()
                .map(RaidEventResponse::raidDate)
                .toList();

        assertEquals(List.of(soonest, middle, latest), raidDates);
    }

    private void saveRaid(String title, LocalDateTime raidDate) {
        RaidEvent raidEvent = new RaidEvent();
        raidEvent.setTitle(title);
        raidEvent.setRaidDate(raidDate);
        raidEvent.setDifficulty("Heroic");
        raidEvent.setMaxTanks(2);
        raidEvent.setMaxHealers(4);
        raidEvent.setMaxDps(14);
        raidEventRepository.save(raidEvent);
    }
}
