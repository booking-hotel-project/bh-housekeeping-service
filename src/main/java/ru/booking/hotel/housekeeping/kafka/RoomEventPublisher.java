package ru.booking.hotel.housekeeping.kafka;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoomEventPublisher {

    ObjectMapper objectMapper;
    KafkaTemplate<String, String> kafkaTemplate;

    @NonFinal
    @Value("${app.kafka.topics.room-status-changed}")
    String roomStatusChangedTopic;

    @NonFinal
    @Value("${app.kafka.topics.room-out-of-service}")
    String roomOutOfServiceTopic;

    public void publishStatusChanged(UUID roomUnitId, String status) {
        publish(
                roomStatusChangedTopic,
                roomUnitId,
                new RoomStatusChangedEvent(
                        UUID.randomUUID(),
                        roomUnitId,
                        status,
                        OffsetDateTime.now()
                )
        );
    }

    public void publishOutOfService(UUID roomUnitId, String reason) {
        publish(
                roomOutOfServiceTopic,
                roomUnitId,
                new RoomOutOfServiceEvent(
                        UUID.randomUUID(),
                        roomUnitId,
                        reason,
                        OffsetDateTime.now()
                )
        );
    }

    private void publish(String topic, UUID key, Object event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, key == null ? "unknown" : key.toString(), payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Не удалось отправить событие в топик {}: {}", topic, payload, ex);
                        }
                    });
        } catch (Exception ex) {
            log.error("Ошибка сериализации события для топика {}", topic, ex);
        }
    }
}
