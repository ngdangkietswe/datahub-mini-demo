package dev.ngdangkietswe.service;

import dev.ngdangkietswe.model.DatasetEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@Service
@RequiredArgsConstructor
@Log4j2
public class MetadataProducerService {

    private static final String TOPIC = "metadata-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publish(DatasetEvent event) {
        log.info("Publishing event to topic " + TOPIC + ": {}", event);

        var future = kafkaTemplate.send(TOPIC, event.getName(), event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish event to topic " + TOPIC, ex);
            } else {
                log.info("Event published to topic " + TOPIC + " with offset {}", result.getRecordMetadata().offset());
            }
        });
    }
}
