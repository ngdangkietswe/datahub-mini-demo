package dev.ngdangkietswe.service;

import dev.ngdangkietswe.common.entity.DatasetEntity;
import dev.ngdangkietswe.common.entity.DatasetLineageEntity;
import dev.ngdangkietswe.common.model.DatasetEvent;
import dev.ngdangkietswe.common.model.DatasetSchema;
import dev.ngdangkietswe.common.repository.DatasetLineageRepository;
import dev.ngdangkietswe.common.repository.DatasetRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@Service
@RequiredArgsConstructor
@Log4j2
public class MetadataConsumerService {

    private static final String TOPIC = "metadata-events";

    private final DatasetRepository datasetRepository;
    private final DatasetLineageRepository datasetLineageRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = TOPIC, groupId = "metadata-consumer-group")
    @Transactional
    public void consume(ConsumerRecord<String, DatasetEvent> record, Acknowledgment ack) {
        DatasetEvent event = record.value();
        log.info("Consuming event for dataset: {}", event.getName());

        // Idempotent upsert by name
        DatasetEntity entity = datasetRepository.findByName(event.getName())
                .orElse(new DatasetEntity());

        entity.setName(event.getName());
        entity.setOwner(event.getOwner());
        entity.setDescription(event.getDescription());

        // Serialize schema to JSONB
        if (!CollectionUtils.isEmpty(event.getSchema())) {
            try {
                entity.setSchema(objectMapper.writeValueAsString(event.getSchema()));
            } catch (Exception e) {
                log.error("Failed to serialize schema for dataset: {}", event.getName(), e);
                throw new RuntimeException("Failed to serialize schema", e);
            }
        }

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(OffsetDateTime.now());
        }
        entity = datasetRepository.save(entity);

        // Lineage: delete old, insert new
        Long datasetId = entity.getId();
        datasetLineageRepository.deleteByDatasetId(datasetId);
        if (!CollectionUtils.isEmpty(event.getUpstream())) {
            List<DatasetLineageEntity> lineages = event.getUpstream().stream()
                    .map(u -> DatasetLineageEntity.builder()
                            .datasetId(datasetId)
                            .upstreamDataset(u)
                            .build())
                    .toList();
            datasetLineageRepository.saveAll(lineages);
        }

        ack.acknowledge();
        log.info("Successfully processed and acknowledged event for dataset: {}", event.getName());
    }
}
