package ru.booking.hotel.housekeeping.api.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import ru.booking.hotel.housekeeping.entity.MaintenanceStatus;

public record MaintenanceRequestResponse(
        UUID id,
        UUID roomUnitId,
        UUID reportedBy,
        String issue,
        MaintenanceStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime resolvedAt
) {
}
