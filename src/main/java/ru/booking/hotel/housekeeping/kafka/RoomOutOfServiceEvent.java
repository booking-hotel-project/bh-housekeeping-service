package ru.booking.hotel.housekeeping.kafka;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RoomOutOfServiceEvent(
        UUID eventId,
        UUID roomUnitId,
        String reason,
        OffsetDateTime occurredAt
) {
}
