package ru.booking.hotel.housekeeping.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.booking.hotel.housekeeping.entity.MaintenanceRequest;
import ru.booking.hotel.housekeeping.entity.MaintenanceStatus;

public interface MaintenanceRequestRepository
        extends JpaRepository<MaintenanceRequest, UUID> {

    List<MaintenanceRequest> findByStatusOrderByCreatedAtDesc(MaintenanceStatus status);

    List<MaintenanceRequest> findByRoomUnitIdOrderByCreatedAtDesc(UUID roomUnitId);

    List<MaintenanceRequest> findByStatusAndRoomUnitIdOrderByCreatedAtDesc(
            MaintenanceStatus status, UUID roomUnitId);
}
