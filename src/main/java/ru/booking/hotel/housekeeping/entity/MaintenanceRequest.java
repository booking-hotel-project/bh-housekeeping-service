package ru.booking.hotel.housekeeping.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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
@Table(name = "maintenance_request")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MaintenanceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(name = "room_unit_id", nullable = false)
    UUID roomUnitId;

    @Column(name = "reported_by")
    UUID reportedBy;

    @Column(name = "issue", nullable = false, columnDefinition = "text")
    String issue;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    MaintenanceStatus status;

    @Column(name = "created_at", nullable = false)
    OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    OffsetDateTime updatedAt;

    @Column(name = "resolved_at")
    OffsetDateTime resolvedAt;
}
