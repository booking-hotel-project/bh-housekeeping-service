package ru.booking.hotel.housekeeping.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.safoev.audit.aop.Audit;
import ru.safoev.audit.aop.AuditDetail;
import ru.booking.hotel.housekeeping.entity.HousekeepingState;
import ru.booking.hotel.housekeeping.entity.HousekeepingStatus;
import ru.booking.hotel.housekeeping.exception.HousekeepingNotFoundException;
import ru.booking.hotel.housekeeping.kafka.RoomEventPublisher;
import ru.booking.hotel.housekeeping.repository.HousekeepingStatusRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HousekeepingService {

    HousekeepingStatusRepository repository;
    RoomEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<HousekeepingStatus> findAll(HousekeepingState status) {
        return status == null
                ? repository.findAll()
                : repository.findByStatusOrderByUpdatedAtDesc(status);
    }

    @Transactional(readOnly = true)
    public HousekeepingStatus get(UUID roomUnitId) {
        return repository.findById(roomUnitId)
                .orElseThrow(() -> new HousekeepingNotFoundException(
                        "Статус уборки для номера " + roomUnitId + " не найден"));
    }

    @Audit(
            eventType = "HOUSEKEEPING_STATUS_CHANGED",
            actorId = "#updatedBy",
            targetId = "#roomUnitId",
            details = {
                    @AuditDetail(key = "status", value = "#state")
            }
    )
    @Transactional
    public HousekeepingStatus updateStatus(
            UUID roomUnitId, HousekeepingState state, UUID updatedBy) {
        if (state == null) {
            throw new IllegalArgumentException("status обязателен");
        }

        HousekeepingStatus status = repository.findById(roomUnitId)
                .orElseGet(() -> HousekeepingStatus.builder()
                        .roomUnitId(roomUnitId)
                        .build());

        status.setStatus(state);
        status.setUpdatedBy(updatedBy);
        status.setUpdatedAt(OffsetDateTime.now());

        HousekeepingStatus saved = repository.save(status);
        eventPublisher.publishStatusChanged(roomUnitId, toInventoryStatus(state));

        log.info("Статус уборки обновлён: roomUnitId={}, status={}, updatedBy={}",
                roomUnitId, state, updatedBy);

        return saved;
    }

    @Audit(
            eventType = "ROOM_MARKED_DIRTY_AFTER_CHECKOUT",
            actorId = "#userId",
            targetId = "#roomUnitId"
    )
    @Transactional
    public HousekeepingStatus markDirtyAfterCheckout(UUID roomUnitId, UUID userId) {
        if (roomUnitId == null) {
            log.warn("booking.checked_out без roomUnitId проигнорирован");
            return null;
        }
        return updateStatus(roomUnitId, HousekeepingState.DIRTY, userId);
    }

    public static String toInventoryStatus(HousekeepingState state) {
        return switch (state) {
            case CLEAN -> "OPEN";
            case DIRTY -> "DIRTY";
            case INSPECTED -> "INSPECTION";
        };
    }
}
