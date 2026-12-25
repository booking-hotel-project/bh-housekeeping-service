package ru.booking.hotel.housekeeping.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "housekeeping_status")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HousekeepingStatus {

    @Id
    @Column(name = "room_unit_id", nullable = false)
    UUID roomUnitId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    HousekeepingState status;

    @Column(name = "updated_by")
    UUID updatedBy;

    @Column(name = "updated_at", nullable = false)
    OffsetDateTime updatedAt;
}
