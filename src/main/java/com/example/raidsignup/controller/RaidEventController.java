package com.example.raidsignup.controller;

import com.example.raidsignup.service.RaidEventService;
import com.example.raidsignup.service.dto.RaidEventRequest;
import com.example.raidsignup.service.dto.RaidEventResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/raids")
public class RaidEventController {
    private final RaidEventService raidEventService;

    public RaidEventController(RaidEventService raidEventService) {
        this.raidEventService = raidEventService;
    }

    @GetMapping
    public List<RaidEventResponse> findAll() {
        return raidEventService.findAll();
    }

    @GetMapping("/{id}")
    public RaidEventResponse findById(@PathVariable Long id) {
        return raidEventService.findById(id);
    }

    @PostMapping
    public ResponseEntity<RaidEventResponse> create(@Valid @RequestBody RaidEventRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(raidEventService.create(req));
    }

    @PutMapping("/{id}")
    public RaidEventResponse update(
            @PathVariable Long id,
            @Valid @RequestBody RaidEventRequest req
    ) {
        return raidEventService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        raidEventService.delete(id);
        return ResponseEntity.noContent().build();
    }
}