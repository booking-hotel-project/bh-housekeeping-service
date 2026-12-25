package ru.booking.hotel.housekeeping.api.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import ru.booking.hotel.housekeeping.entity.HousekeepingState;

public record HousekeepingStatusResponse(
        UUID roomUnitId,
        HousekeepingState status,
        UUID updatedBy,
        OffsetDateTime updatedAt
) {
}
