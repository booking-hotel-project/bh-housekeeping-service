package ru.booking.hotel.housekeeping.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import ru.booking.hotel.housekeeping.service.HousekeepingService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HousekeepingEventListener {

    ObjectMapper objectMapper;
    HousekeepingService housekeepingService;

    @KafkaListener(
            topics = "${app.kafka.topics.booking-checked-out}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void onBookingCheckedOut(String payload) {
        try {
            BookingCheckedOutEvent event = objectMapper.readValue(
                    payload, BookingCheckedOutEvent.class);

            if (event.roomUnitId() == null) {
                log.warn("booking.checked_out без roomUnitId проигнорирован");
                return;
            }

            housekeepingService.markDirtyAfterCheckout(
                    event.roomUnitId(),
                    event.userId()
            );

            log.info("После выселения номер {} переведён в DIRTY", event.roomUnitId());
        } catch (Exception ex) {
            log.error("Ошибка обработки booking.checked_out", ex);
            throw new IllegalStateException("Ошибка обработки booking.checked_out", ex);
        }
    }
}
