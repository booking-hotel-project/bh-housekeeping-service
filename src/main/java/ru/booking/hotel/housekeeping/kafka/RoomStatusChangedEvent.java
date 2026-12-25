package ru.booking.hotel.housekeeping.kafka;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RoomStatusChangedEvent(
        UUID eventId,
        UUID roomUnitId,
        String status,
        OffsetDateTime occurredAt
) {
}
