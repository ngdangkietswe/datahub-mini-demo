package dev.ngdangkietswe.service;

import dev.ngdangkietswe.common.entity.DatasetEntity;
import dev.ngdangkietswe.common.exception.ApiException;
import dev.ngdangkietswe.common.exception.ErrorCode;
import dev.ngdangkietswe.common.repository.DatasetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatasetServiceTest {

    @Mock
    private DatasetRepository datasetRepository;

    private DatasetService service;

    @BeforeEach
    void setUp() {
        service = new DatasetService(datasetRepository);
    }

    @Test
    void findAll_returnsAllDatasets() {
        DatasetEntity entity1 = DatasetEntity.builder()
                .id(1L)
                .name("dataset1")
                .owner("owner1")
                .build();
        DatasetEntity entity2 = DatasetEntity.builder()
                .id(2L)
                .name("dataset2")
                .owner("owner2")
                .build();

        when(datasetRepository.findAll()).thenReturn(List.of(entity1, entity2));

        List<DatasetEntity> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(DatasetEntity::getName).containsExactly("dataset1", "dataset2");
        verify(datasetRepository).findAll();
    }

    @Test
    void findByName_returnsDataset_whenExists() {
        DatasetEntity entity = DatasetEntity.builder()
                .id(1L)
                .name("test_dataset")
                .owner("owner")
                .description("Description")
                .schema("{\"fields\":[{\"field_name\":\"id\",\"field_type\":\"INTEGER\"}]}")
                .upstream(List.of("upstream1"))
                .createdAt(OffsetDateTime.now())
                .build();

        when(datasetRepository.findByName("test_dataset")).thenReturn(Optional.of(entity));

        DatasetEntity result = service.findByName("test_dataset");

        assertThat(result).isEqualTo(entity);
        verify(datasetRepository).findByName("test_dataset");
    }

    @Test
    void findByName_throwsApiException_whenNotFound() {
        when(datasetRepository.findByName("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByName("unknown"))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DATASET_NOT_FOUND)
                .hasMessageContaining("Dataset not found: unknown");
    }
}