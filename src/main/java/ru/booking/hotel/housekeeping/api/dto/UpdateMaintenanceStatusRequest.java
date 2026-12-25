package ru.booking.hotel.housekeeping.api.dto;

import jakarta.validation.constraints.NotNull;

import ru.booking.hotel.housekeeping.entity.MaintenanceStatus;

public record UpdateMaintenanceStatusRequest(@NotNull MaintenanceStatus status) {
}
