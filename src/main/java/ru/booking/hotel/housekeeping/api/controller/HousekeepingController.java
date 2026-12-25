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

import ru.booking.hotel.housekeeping.api.dto.HousekeepingStatusResponse;
import ru.booking.hotel.housekeeping.api.dto.OutOfServiceRequest;
import ru.booking.hotel.housekeeping.api.dto.UpdateHousekeepingStatusRequest;
import ru.booking.hotel.housekeeping.entity.HousekeepingState;
import ru.booking.hotel.housekeeping.entity.HousekeepingStatus;
import ru.booking.hotel.housekeeping.service.HousekeepingService;
import ru.booking.hotel.housekeeping.service.MaintenanceService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/api/v1/housekeeping")
@RequiredArgsConstructor
@Tag(name = "Housekeeping", description = "Уборка номеров и вывод из эксплуатации")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HousekeepingController {

    HousekeepingService housekeepingService;
    MaintenanceService maintenanceService;

    @GetMapping("/rooms")
    @Operation(summary = "Статусы уборки номеров")
    public List<HousekeepingStatusResponse> findAll(
            @RequestParam(name = "status", required = false) HousekeepingState status) {
        return housekeepingService.findAll(status).stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/rooms/{roomUnitId}")
    @Operation(summary = "Статус уборки номера")
    public HousekeepingStatusResponse get(@PathVariable("roomUnitId") UUID roomUnitId) {
        return toResponse(housekeepingService.get(roomUnitId));
    }

    @PatchMapping("/rooms/{roomUnitId}/status")
    @Operation(summary = "Изменить статус уборки")
    public HousekeepingStatusResponse updateStatus(
            @PathVariable("roomUnitId") UUID roomUnitId,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId,
            @Valid @RequestBody UpdateHousekeepingStatusRequest request) {
        return toResponse(housekeepingService.updateStatus(
                roomUnitId, request.status(), requireUser(userId)));
    }

    @PostMapping("/rooms/{roomUnitId}/out-of-service")
    @Operation(summary = "Вывести номер из эксплуатации")
    public ResponseEntity<Void> outOfService(
            @PathVariable("roomUnitId") UUID roomUnitId,
            @Valid @RequestBody(required = false) OutOfServiceRequest request) {
        maintenanceService.reportOutOfService(
                roomUnitId,
                request == null ? null : request.reason()
        );
        return ResponseEntity.accepted().build();
    }

    private UUID requireUser(UUID userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Требуется авторизация");
        }
        return userId;
    }

    private HousekeepingStatusResponse toResponse(HousekeepingStatus status) {
        return new HousekeepingStatusResponse(
                status.getRoomUnitId(),
                status.getStatus(),
                status.getUpdatedBy(),
                status.getUpdatedAt()
        );
    }
}
