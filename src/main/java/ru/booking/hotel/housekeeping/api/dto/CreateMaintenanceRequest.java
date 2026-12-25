package ru.booking.hotel.housekeeping.api.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateMaintenanceRequest(
        @NotNull UUID roomUnitId,
        @NotBlank @Size(max = 3000) String issue
) {
}
