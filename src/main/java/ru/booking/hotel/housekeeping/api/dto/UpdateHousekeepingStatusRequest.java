package ru.booking.hotel.housekeeping.api.dto;

import jakarta.validation.constraints.NotNull;

import ru.booking.hotel.housekeeping.entity.HousekeepingState;

public record UpdateHousekeepingStatusRequest(@NotNull HousekeepingState status) {
}
