package ru.booking.hotel.housekeeping.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.safoev.audit.aop.Audit;
import ru.safoev.audit.aop.AuditDetail;
import ru.booking.hotel.housekeeping.entity.MaintenanceRequest;
import ru.booking.hotel.housekeeping.entity.MaintenanceStatus;
import ru.booking.hotel.housekeeping.exception.HousekeepingConflictException;
import ru.booking.hotel.housekeeping.exception.HousekeepingNotFoundException;
import ru.booking.hotel.housekeeping.kafka.RoomEventPublisher;
import ru.booking.hotel.housekeeping.repository.MaintenanceRequestRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaintenanceService {

    MaintenanceRequestRepository repository;
    RoomEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<MaintenanceRequest> findAll(MaintenanceStatus status, UUID roomUnitId) {
        if (status != null && roomUnitId != null) {
            return repository.findByStatusAndRoomUnitIdOrderByCreatedAtDesc(
                    status, roomUnitId);
        }
        if (status != null) {
            return repository.findByStatusOrderByCreatedAtDesc(status);
        }
        if (roomUnitId != null) {
            return repository.findByRoomUnitIdOrderByCreatedAtDesc(roomUnitId);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public MaintenanceRequest get(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new HousekeepingNotFoundException(
                        "Заявка на ремонт " + id + " не найдена"));
    }

    @Audit(
            eventType = "MAINTENANCE_REQUEST_CREATED",
            actorId = "#reportedBy",
            targetId = "#result.id",
            details = {
                    @AuditDetail(key = "roomUnitId", value = "#roomUnitId"),
                    @AuditDetail(key = "issue", value = "#issue")
            }
    )
    @Transactional
    public MaintenanceRequest create(
            UUID roomUnitId, UUID reportedBy, String issue) {
        if (roomUnitId == null || issue == null || issue.isBlank()) {
            throw new HousekeepingConflictException("roomUnitId и issue обязательны");
        }

        OffsetDateTime now = OffsetDateTime.now();
        MaintenanceRequest request = MaintenanceRequest.builder()
                .roomUnitId(roomUnitId)
                .reportedBy(reportedBy)
                .issue(issue)
                .status(MaintenanceStatus.OPEN)
                .createdAt(now)
                .updatedAt(now)
                .build();

        MaintenanceRequest saved = repository.save(request);
        eventPublisher.publishStatusChanged(roomUnitId, "MAINTENANCE");

        log.info("Создана заявка на ремонт: id={}, roomUnitId={}, reportedBy={}",
                saved.getId(), roomUnitId, reportedBy);

        return saved;
    }

    @Audit(
            eventType = "MAINTENANCE_REQUEST_STATUS_CHANGED",
            targetId = "#id",
            details = {
                    @AuditDetail(key = "status", value = "#status")
            }
    )
    @Transactional
    public MaintenanceRequest updateStatus(UUID id, MaintenanceStatus status) {
        if (status == null) {
            throw new HousekeepingConflictException("status обязателен");
        }

        MaintenanceRequest request = get(id);
        if (request.getStatus() == MaintenanceStatus.RESOLVED
                && status != MaintenanceStatus.RESOLVED) {
            throw new HousekeepingConflictException(
                    "Решённую заявку нельзя вернуть в работу");
        }

        request.setStatus(status);
        request.setUpdatedAt(OffsetDateTime.now());
        request.setResolvedAt(status == MaintenanceStatus.RESOLVED
                ? OffsetDateTime.now()
                : null);

        MaintenanceRequest saved = repository.save(request);

        if (status == MaintenanceStatus.RESOLVED) {
            eventPublisher.publishStatusChanged(request.getRoomUnitId(), "DIRTY");
        } else {
            eventPublisher.publishStatusChanged(request.getRoomUnitId(), "MAINTENANCE");
        }

        log.info("Статус заявки на ремонт обновлён: id={}, status={}", id, status);
        return saved;
    }

    @Audit(
            eventType = "ROOM_OUT_OF_SERVICE",
            targetId = "#roomUnitId",
            details = {
                    @AuditDetail(key = "reason", value = "#reason")
            }
    )
    public void reportOutOfService(UUID roomUnitId, String reason) {
        if (roomUnitId == null) {
            throw new HousekeepingConflictException("roomUnitId обязателен");
        }
        eventPublisher.publishOutOfService(
                roomUnitId,
                reason == null || reason.isBlank() ? "Выведен из эксплуатации" : reason
        );
        log.info("Номер выведен из эксплуатации: roomUnitId={}, reason={}", roomUnitId, reason);
    }
}
