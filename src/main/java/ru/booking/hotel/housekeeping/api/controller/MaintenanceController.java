package ru.booking.hotel.housekeeping.api.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import ru.booking.hotel.housekeeping.api.dto.CreateMaintenanceRequest;
import ru.booking.hotel.housekeeping.api.dto.MaintenanceRequestResponse;
import ru.booking.hotel.housekeeping.api.dto.UpdateMaintenanceStatusRequest;
import ru.booking.hotel.housekeeping.entity.MaintenanceRequest;
import ru.booking.hotel.housekeeping.entity.MaintenanceStatus;
import ru.booking.hotel.housekeeping.service.MaintenanceService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/api/v1/maintenance/requests")
@RequiredArgsConstructor
@Tag(name = "Maintenance", description = "Заявки на ремонт номеров")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaintenanceController {

    MaintenanceService maintenanceService;

    @GetMapping
    @Operation(summary = "Список заявок на ремонт")
    public List<MaintenanceRequestResponse> findAll(
            @RequestParam(name = "status", required = false) MaintenanceStatus status,
            @RequestParam(name = "roomUnitId", required = false) UUID roomUnitId) {
        return maintenanceService.findAll(status, roomUnitId).stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Заявка на ремонт по идентификатору")
    public MaintenanceRequestResponse get(@PathVariable("id") UUID id) {
        return toResponse(maintenanceService.get(id));
    }

    @PostMapping
    @Operation(summary = "Создать заявку на ремонт")
    public ResponseEntity<MaintenanceRequestResponse> create(
            @RequestHeader(value = "X-User-Id", required = false) UUID userId,
            @Valid @RequestBody CreateMaintenanceRequest request) {
        MaintenanceRequest created = maintenanceService.create(
                request.roomUnitId(), requireUser(userId), request.issue());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Изменить статус заявки")
    public MaintenanceRequestResponse updateStatus(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateMaintenanceStatusRequest request) {
        return toResponse(maintenanceService.updateStatus(id, request.status()));
    }

    private UUID requireUser(UUID userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Требуется авторизация");
        }
        return userId;
    }

    private MaintenanceRequestResponse toResponse(MaintenanceRequest request) {
        return new MaintenanceRequestResponse(
                request.getId(),
                request.getRoomUnitId(),
                request.getReportedBy(),
                request.getIssue(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getUpdatedAt(),
                request.getResolvedAt()
        );
    }
}
