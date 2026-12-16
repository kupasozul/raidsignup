package com.example.raidsignup.service.dto;

import com.example.raidsignup.data.entity.SignupStatus;
import jakarta.validation.constraints.NotNull;

public record SignupStatusRequest(
        @NotNull SignupStatus status
) {
}