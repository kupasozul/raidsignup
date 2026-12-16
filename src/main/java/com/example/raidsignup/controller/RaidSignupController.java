package com.example.raidsignup.controller;

import com.example.raidsignup.service.RaidSignupService;
import com.example.raidsignup.service.dto.RaidSignupRequest;
import com.example.raidsignup.service.dto.RaidSignupResponse;
import com.example.raidsignup.service.dto.SignupStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
@RequestMapping("/api/raids/{raidEventId}/signups")
public class RaidSignupController {
    private final RaidSignupService raidSignupService;

    public RaidSignupController(RaidSignupService raidSignupService) {
        this.raidSignupService = raidSignupService;
    }

    @GetMapping
    public List<RaidSignupResponse> findByRaidEventId(
            @PathVariable Long raidEventId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return raidSignupService.findByRaidEventId(
                raidEventId,
                userDetails.getUsername()
        );
    }

    @PostMapping
    public ResponseEntity<RaidSignupResponse> create(
            @PathVariable Long raidEventId,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody RaidSignupRequest req
    ) {
        RaidSignupResponse response = raidSignupService.create(
                userDetails.getUsername(),
                raidEventId,
                req
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @DeleteMapping("/{signupId}")
    public ResponseEntity<Void> cancel(
            @PathVariable Long raidEventId,
            @PathVariable Long signupId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        raidSignupService.cancel(raidEventId, signupId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{signupId}/status")
    public RaidSignupResponse updateStatus(
            @PathVariable Long raidEventId,
            @PathVariable Long signupId,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SignupStatusRequest req
    ) {
        return raidSignupService.updateStatus(
                raidEventId,
                signupId,
                req.status(),
                userDetails.getUsername()
        );
    }
}