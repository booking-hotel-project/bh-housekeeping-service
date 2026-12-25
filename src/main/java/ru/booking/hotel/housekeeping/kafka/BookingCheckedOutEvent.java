package ru.booking.hotel.housekeeping.kafka;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BookingCheckedOutEvent(
        UUID eventId,
        UUID bookingId,
        UUID userId,
        UUID roomUnitId,
        UUID roomTypeId,
        LocalDate checkOut,
        OffsetDateTime occurredAt
) {
}
