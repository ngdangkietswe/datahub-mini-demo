package dev.ngdangkietswe.service;

import dev.ngdangkietswe.common.exception.ApiException;
import dev.ngdangkietswe.common.exception.ErrorCode;
import dev.ngdangkietswe.common.model.DatasetEvent;
import dev.ngdangkietswe.common.model.DatasetSchema;
import dev.ngdangkietswe.common.model.FieldType;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetadataProducerServiceTest {

    @Mock
    private KafkaTemplate<String, DatasetEvent> kafkaTemplate;

    private MetadataProducerService service;

    @BeforeEach
    void setUp() {
        service = new MetadataProducerService(kafkaTemplate);
    }

    @Test
    void publish_sendsEventWithCorrectKey() {
        DatasetEvent event = DatasetEvent.builder()
                .name("test_dataset")
                .owner("test_owner")
                .description("Test description")
                .schema(List.of(new DatasetSchema("field1", FieldType.STRING)))
                .upstream(List.of("upstream1"))
                .build();

        CompletableFuture<SendResult<String, DatasetEvent>> future = CompletableFuture.completedFuture(
                mock(SendResult.class)
        );
        when(kafkaTemplate.send(anyString(), anyString(), any(DatasetEvent.class))).thenReturn(future);

        service.publish(event);

        ArgumentCaptor<ProducerRecord<String, DatasetEvent>> captor = ArgumentCaptor.forClass(ProducerRecord.class);
        verify(kafkaTemplate).send(captor.capture());

        ProducerRecord<String, DatasetEvent> record = captor.getValue();
        assertThat(record.topic()).isEqualTo("metadata-events");
        assertThat(record.key()).isEqualTo("test_dataset");
        assertThat(record.value()).isEqualTo(event);
    }

    @Test
    void publish_throwsApiException_whenKafkaFails() {
        DatasetEvent event = DatasetEvent.builder()
                .name("test_dataset")
                .build();

        CompletableFuture<SendResult<String, DatasetEvent>> future = CompletableFuture.failedFuture(
                new RuntimeException("Kafka timeout")
        );
        when(kafkaTemplate.send(anyString(), anyString(), any(DatasetEvent.class))).thenReturn(future);

        assertThatThrownBy(() -> service.publish(event))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.KAFKA_ERROR)
                .hasMessageContaining("Unable to publish event");
    }
}