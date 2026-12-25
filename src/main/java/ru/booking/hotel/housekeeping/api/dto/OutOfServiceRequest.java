package ru.booking.hotel.housekeeping.api.dto;

import jakarta.validation.constraints.Size;

public record OutOfServiceRequest(@Size(max = 1000) String reason) {
}
