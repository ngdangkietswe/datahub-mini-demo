package dev.ngdangkietswe.service;

import dev.ngdangkietswe.entity.DatasetEntity;
import dev.ngdangkietswe.entity.DatasetLinageEntity;
import dev.ngdangkietswe.entity.DatasetSchemaEntity;
import dev.ngdangkietswe.model.DatasetEvent;
import dev.ngdangkietswe.repository.DatasetLinageRepository;
import dev.ngdangkietswe.repository.DatasetRepository;
import dev.ngdangkietswe.repository.DatasetSchemaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.OffsetDateTime;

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
    private final DatasetSchemaRepository datasetSchemaRepository;
    private final DatasetLinageRepository datasetLinageRepository;

    @KafkaListener(topics = TOPIC)
    @Transactional
    public void consume(DatasetEvent event) {
        var dataset = DatasetEntity.builder()
                .name(event.getName())
                .owner(event.getOwner())
                .description(event.getDescription())
                .createdAt(OffsetDateTime.now())
                .build();

        datasetRepository.save(dataset);

        if (!CollectionUtils.isEmpty(event.getSchema())) {
            var datasetSchemas = event.getSchema().stream()
                    .map(s -> DatasetSchemaEntity.builder()
                            .datasetId(dataset.getId())
                            .fieldName(s.getFieldName())
                            .fieldType(s.getFieldType())
                            .build())
                    .toList();

            datasetSchemaRepository.saveAll(datasetSchemas);
        }

        if (!CollectionUtils.isEmpty(event.getUpstream())) {
            var datasetLinages = event.getUpstream().stream()
                    .map(up -> DatasetLinageEntity.builder()
                            .datasetId(dataset.getId())
                            .upstreamDataset(up)
                            .build())
                    .toList();

            datasetLinageRepository.saveAll(datasetLinages);
        }
    }
}
