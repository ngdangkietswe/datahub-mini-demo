package dev.ngdangkietswe.service;

import dev.ngdangkietswe.common.entity.DatasetEntity;
import dev.ngdangkietswe.common.entity.DatasetLineageEntity;
import dev.ngdangkietswe.common.model.DatasetEvent;
import dev.ngdangkietswe.common.model.DatasetSchema;
import dev.ngdangkietswe.common.model.FieldType;
import dev.ngdangkietswe.common.repository.DatasetLineageRepository;
import dev.ngdangkietswe.common.repository.DatasetRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetadataConsumerServiceTest {

    @Mock
    private DatasetRepository datasetRepository;
    @Mock
    private DatasetLineageRepository datasetLineageRepository;
    @Mock
    private Acknowledgment acknowledgment;

    private MetadataConsumerService service;

    @BeforeEach
    void setUp() {
        service = new MetadataConsumerService(datasetRepository, datasetLineageRepository);
    }

    @Test
    void consume_createsNewDatasetAndLineage() {
        DatasetEvent event = DatasetEvent.builder()
                .name("new_dataset")
                .owner("owner1")
                .description("New dataset")
                .schema(List.of(new DatasetSchema("id", FieldType.INTEGER)))
                .upstream(List.of("source1", "source2"))
                .build();

        DatasetEntity savedEntity = DatasetEntity.builder()
                .id(1L)
                .name("new_dataset")
                .owner("owner1")
                .description("New dataset")
                .schema("[{\"fieldName\":\"id\",\"fieldType\":\"INTEGER\"}]")
                .createdAt(OffsetDateTime.now())
                .build();

        when(datasetRepository.findByName("new_dataset")).thenReturn(Optional.empty());
        when(datasetRepository.save(any(DatasetEntity.class))).thenReturn(savedEntity);
        when(datasetLineageRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        ConsumerRecord<String, DatasetEvent> record = new ConsumerRecord<>("metadata-events", 0, 0, "new_dataset", event);

        service.consume(record, acknowledgment);

        verify(datasetRepository).findByName("new_dataset");
        verify(datasetRepository).save(any(DatasetEntity.class));

        ArgumentCaptor<DatasetEntity> entityCaptor = ArgumentCaptor.forClass(DatasetEntity.class);
        verify(datasetRepository).save(entityCaptor.capture());
        DatasetEntity captured = entityCaptor.getValue();
        assertThat(captured.getName()).isEqualTo("new_dataset");
        assertThat(captured.getOwner()).isEqualTo("owner1");
        assertThat(captured.getSchema()).contains("INTEGER");

        verify(datasetLineageRepository).deleteByDatasetId(1L);
        ArgumentCaptor<List<DatasetLineageEntity>> lineageCaptor = ArgumentCaptor.forClass(List.class);
        verify(datasetLineageRepository).saveAll(lineageCaptor.capture());
        List<DatasetLineageEntity> lineages = lineageCaptor.getValue();
        assertThat(lineages).hasSize(2);
        assertThat(lineages).extracting(DatasetLineageEntity::getUpstreamDataset).containsExactlyInAnyOrder("source1", "source2");

        verify(acknowledgment).acknowledge();
    }

    @Test
    void consume_updatesExistingDatasetAndReplacesLineage() {
        DatasetEvent event = DatasetEvent.builder()
                .name("existing_dataset")
                .owner("new_owner")
                .description("Updated description")
                .schema(List.of(new DatasetSchema("name", FieldType.STRING)))
                .upstream(List.of("new_source"))
                .build();

        DatasetEntity existingEntity = DatasetEntity.builder()
                .id(5L)
                .name("existing_dataset")
                .owner("old_owner")
                .description("Old description")
                .schema("[{\"fieldName\":\"old\",\"fieldType\":\"STRING\"}]")
                .createdAt(OffsetDateTime.now().minusDays(1))
                .build();

        DatasetEntity savedEntity = DatasetEntity.builder()
                .id(5L)
                .name("existing_dataset")
                .owner("new_owner")
                .description("Updated description")
                .schema("[{\"fieldName\":\"name\",\"fieldType\":\"STRING\"}]")
                .createdAt(existingEntity.getCreatedAt())
                .build();

        when(datasetRepository.findByName("existing_dataset")).thenReturn(Optional.of(existingEntity));
        when(datasetRepository.save(any(DatasetEntity.class))).thenReturn(savedEntity);

        ConsumerRecord<String, DatasetEvent> record = new ConsumerRecord<>("metadata-events", 0, 0, "existing_dataset", event);

        service.consume(record, acknowledgment);

        verify(datasetRepository).findByName("existing_dataset");

        ArgumentCaptor<DatasetEntity> entityCaptor = ArgumentCaptor.forClass(DatasetEntity.class);
        verify(datasetRepository).save(entityCaptor.capture());
        DatasetEntity captured = entityCaptor.getValue();
        assertThat(captured.getId()).isEqualTo(5L);
        assertThat(captured.getOwner()).isEqualTo("new_owner");
        assertThat(captured.getDescription()).isEqualTo("Updated description");
        assertThat(captured.getSchema()).contains("STRING");

        verify(datasetLineageRepository).deleteByDatasetId(5L);
        ArgumentCaptor<List<DatasetLineageEntity>> lineageCaptor = ArgumentCaptor.forClass(List.class);
        verify(datasetLineageRepository).saveAll(lineageCaptor.capture());
        List<DatasetLineageEntity> lineages = lineageCaptor.getValue();
        assertThat(lineages).hasSize(1);
        assertThat(lineages.get(0).getUpstreamDataset()).isEqualTo("new_source");

        verify(acknowledgment).acknowledge();
    }

    @Test
    void consume_handlesNullSchemaAndUpstream() {
        DatasetEvent event = DatasetEvent.builder()
                .name("minimal_dataset")
                .owner("owner")
                .description("desc")
                .schema(null)
                .upstream(null)
                .build();

        DatasetEntity savedEntity = DatasetEntity.builder()
                .id(10L)
                .name("minimal_dataset")
                .owner("owner")
                .description("desc")
                .schema(null)
                .createdAt(OffsetDateTime.now())
                .build();

        when(datasetRepository.findByName("minimal_dataset")).thenReturn(Optional.empty());
        when(datasetRepository.save(any(DatasetEntity.class))).thenReturn(savedEntity);

        ConsumerRecord<String, DatasetEvent> record = new ConsumerRecord<>("metadata-events", 0, 0, "minimal_dataset", event);

        service.consume(record, acknowledgment);

        verify(datasetLineageRepository).deleteByDatasetId(10L);
        verify(datasetLineageRepository, never()).saveAll(anyList());
        verify(acknowledgment).acknowledge();
    }
}