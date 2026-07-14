package dev.ngdangkietswe.service;

import dev.ngdangkietswe.common.exception.ApiException;
import dev.ngdangkietswe.common.exception.ErrorCode;
import dev.ngdangkietswe.common.model.DatasetEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@Service
@RequiredArgsConstructor
@Log4j2
public class MetadataProducerService {

    private static final String TOPIC = "metadata-events";

    private final KafkaTemplate<String, DatasetEvent> kafkaTemplate;

    public void publish(DatasetEvent event) {
        log.info("Publishing event to topic {}: {}", TOPIC, event);

        CompletableFuture<SendResult<String, DatasetEvent>> future = kafkaTemplate.send(TOPIC, event.getName(), event);

        try {
            future.get(); // Wait for send to complete
            log.info("Event published to topic {} successfully", TOPIC);
        } catch (Exception ex) {
            log.error("Failed to publish event to topic {}", TOPIC, ex);
            throw new ApiException(ErrorCode.KAFKA_ERROR, "Unable to publish event: " + ex.getMessage(), ex);
        }
    }
}
