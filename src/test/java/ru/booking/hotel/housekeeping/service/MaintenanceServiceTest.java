package ru.booking.hotel.housekeeping.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.booking.hotel.housekeeping.entity.MaintenanceRequest;
import ru.booking.hotel.housekeeping.entity.MaintenanceStatus;
import ru.booking.hotel.housekeeping.exception.HousekeepingConflictException;
import ru.booking.hotel.housekeeping.kafka.RoomEventPublisher;
import ru.booking.hotel.housekeeping.repository.MaintenanceRequestRepository;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceTest {

    @Mock
    MaintenanceRequestRepository repository;

    @Mock
    RoomEventPublisher eventPublisher;

    MaintenanceService service;

    @BeforeEach
    void setUp() {
        service = new MaintenanceService(repository, eventPublisher);
    }

    @Test
    void createsOpenRequestAndMarksRoomMaintenance() {
        UUID roomUnitId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(repository.save(any(MaintenanceRequest.class)))
                .thenAnswer(invocation -> {
                    MaintenanceRequest request = invocation.getArgument(0);
                    request.setId(UUID.randomUUID());
                    return request;
                });

        MaintenanceRequest result = service.create(roomUnitId, userId, "Сломан кран");

        assertEquals(MaintenanceStatus.OPEN, result.getStatus());
        assertEquals(roomUnitId, result.getRoomUnitId());
        verify(eventPublisher).publishStatusChanged(roomUnitId, "MAINTENANCE");
    }

    @Test
    void resolvingRequestMarksRoomDirty() {
        UUID requestId = UUID.randomUUID();
        UUID roomUnitId = UUID.randomUUID();
        MaintenanceRequest request = MaintenanceRequest.builder()
                .id(requestId)
                .roomUnitId(roomUnitId)
                .status(MaintenanceStatus.IN_PROGRESS)
                .build();

        when(repository.findById(requestId)).thenReturn(Optional.of(request));
        when(repository.save(any(MaintenanceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MaintenanceRequest result = service.updateStatus(
                requestId, MaintenanceStatus.RESOLVED);

        assertEquals(MaintenanceStatus.RESOLVED, result.getStatus());
        assertNotNull(result.getResolvedAt());
        verify(eventPublisher).publishStatusChanged(roomUnitId, "DIRTY");
    }

    @Test
    void resolvedRequestCannotBeReopened() {
        UUID requestId = UUID.randomUUID();
        MaintenanceRequest request = MaintenanceRequest.builder()
                .id(requestId)
                .roomUnitId(UUID.randomUUID())
                .status(MaintenanceStatus.RESOLVED)
                .build();

        when(repository.findById(requestId)).thenReturn(Optional.of(request));

        assertThrows(
                HousekeepingConflictException.class,
                () -> service.updateStatus(requestId, MaintenanceStatus.OPEN)
        );
    }

    @Test
    void reportsRoomOutOfService() {
        UUID roomUnitId = UUID.randomUUID();

        service.reportOutOfService(roomUnitId, "Аварийное состояние");

        verify(eventPublisher).publishOutOfService(roomUnitId, "Аварийное состояние");
    }
}
