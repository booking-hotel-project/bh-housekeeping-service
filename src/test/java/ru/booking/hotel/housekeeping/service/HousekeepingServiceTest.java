package ru.booking.hotel.housekeeping.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.booking.hotel.housekeeping.entity.HousekeepingState;
import ru.booking.hotel.housekeeping.entity.HousekeepingStatus;
import ru.booking.hotel.housekeeping.exception.HousekeepingNotFoundException;
import ru.booking.hotel.housekeeping.kafka.RoomEventPublisher;
import ru.booking.hotel.housekeeping.repository.HousekeepingStatusRepository;

@ExtendWith(MockitoExtension.class)
class HousekeepingServiceTest {

    @Mock
    HousekeepingStatusRepository repository;

    @Mock
    RoomEventPublisher eventPublisher;

    HousekeepingService service;

    @BeforeEach
    void setUp() {
        service = new HousekeepingService(repository, eventPublisher);
    }

    @Test
    void updatesStatusAndPublishesInventoryState() {
        UUID roomUnitId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(repository.findById(roomUnitId)).thenReturn(Optional.empty());
        when(repository.save(any(HousekeepingStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        HousekeepingStatus result = service.updateStatus(
                roomUnitId, HousekeepingState.CLEAN, userId);

        assertEquals(HousekeepingState.CLEAN, result.getStatus());
        assertEquals(userId, result.getUpdatedBy());
        verify(eventPublisher).publishStatusChanged(roomUnitId, "OPEN");
    }

    @Test
    void checkoutMarksRoomDirty() {
        UUID roomUnitId = UUID.randomUUID();
        when(repository.findById(roomUnitId)).thenReturn(Optional.of(
                HousekeepingStatus.builder()
                        .roomUnitId(roomUnitId)
                        .status(HousekeepingState.CLEAN)
                        .updatedAt(OffsetDateTime.now())
                        .build()));
        when(repository.save(any(HousekeepingStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        HousekeepingStatus result = service.markDirtyAfterCheckout(
                roomUnitId, UUID.randomUUID());

        assertEquals(HousekeepingState.DIRTY, result.getStatus());
        verify(eventPublisher).publishStatusChanged(roomUnitId, "DIRTY");
    }

    @Test
    void returnsNotFoundForUnknownRoom() {
        UUID roomUnitId = UUID.randomUUID();
        when(repository.findById(roomUnitId)).thenReturn(Optional.empty());

        assertThrows(HousekeepingNotFoundException.class, () -> service.get(roomUnitId));
    }
}
