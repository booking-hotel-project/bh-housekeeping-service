package ru.booking.hotel.housekeeping.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.booking.hotel.housekeeping.entity.HousekeepingState;
import ru.booking.hotel.housekeeping.entity.HousekeepingStatus;

public interface HousekeepingStatusRepository extends JpaRepository<HousekeepingStatus, UUID> {

    List<HousekeepingStatus> findByStatusOrderByUpdatedAtDesc(HousekeepingState status);
}
