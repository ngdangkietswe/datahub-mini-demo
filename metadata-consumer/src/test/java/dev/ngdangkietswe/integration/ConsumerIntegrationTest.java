package dev.ngdangkietswe.integration;

import dev.ngdangkietswe.common.entity.DatasetEntity;
import dev.ngdangkietswe.common.entity.DatasetLineageEntity;
import dev.ngdangkietswe.common.model.DatasetEvent;
import dev.ngdangkietswe.common.model.DatasetSchema;
import dev.ngdangkietswe.common.model.FieldType;
import dev.ngdangkietswe.common.repository.DatasetLineageRepository;
import dev.ngdangkietswe.common.repository.DatasetRepository;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@Testcontainers
@SpringBootTest
class ConsumerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:15"))
            .withDatabaseName("metadata_db")
            .withUsername("postgres")
            .withPassword("postgres");

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @Autowired
    private DatasetRepository datasetRepository;

    @Autowired
    private DatasetLineageRepository lineageRepository;

    @Autowired
    private KafkaTemplate<String, DatasetEvent> kafkaTemplate;

    private static KafkaProducer<String, DatasetEvent> producer;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @BeforeAll
    static void setUpProducer() {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, org.springframework.kafka.support.serializer.JsonSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        producer = new KafkaProducer<>(props);
    }

    @AfterAll
    static void tearDownProducer() {
        if (producer != null) {
            producer.close();
        }
    }

    @Test
    void consumeEvent_persistsDatasetAndLineage() {
        DatasetEvent event = DatasetEvent.builder()
                .name("consumer_test_dataset")
                .owner("consumer_owner")
                .description("Consumer integration test")
                .schema(List.of(
                        new DatasetSchema("id", FieldType.LONG),
                        new DatasetSchema("amount", FieldType.DECIMAL),
                        new DatasetSchema("created_at", FieldType.TIMESTAMP)
                ))
                .upstream(List.of("upstream_source_1", "upstream_source_2"))
                .build();

        producer.send(new ProducerRecord<>("metadata-events", event.getName(), event)).get();

        await().untilAsserted(() -> {
            List<DatasetEntity> datasets = datasetRepository.findAll();
            assertThat(datasets).hasSize(1);

            DatasetEntity entity = datasets.get(0);
            assertThat(entity.getName()).isEqualTo("consumer_test_dataset");
            assertThat(entity.getOwner()).isEqualTo("consumer_owner");
            assertThat(entity.getDescription()).isEqualTo("Consumer integration test");
            assertThat(entity.getSchema()).contains("LONG");
            assertThat(entity.getSchema()).contains("DECIMAL");
            assertThat(entity.getSchema()).contains("TIMESTAMP");

            List<DatasetLineageEntity> lineages = lineageRepository.findByDatasetId(entity.getId());
            assertThat(lineages).hasSize(2);
            assertThat(lineages).extracting(DatasetLineageEntity::getUpstreamDataset)
                    .containsExactlyInAnyOrder("upstream_source_1", "upstream_source_2");
        });
    }

    @Test
    void consumeDuplicateEvent_upsertsIdempotently() {
        DatasetEvent event1 = DatasetEvent.builder()
                .name("idempotent_dataset")
                .owner("owner_v1")
                .description("Version 1")
                .schema(List.of(new DatasetSchema("field1", FieldType.STRING)))
                .upstream(List.of("source_a"))
                .build();

        producer.send(new ProducerRecord<>("metadata-events", event1.getName(), event1)).get();

        await().untilAsserted(() -> {
            List<DatasetEntity> datasets = datasetRepository.findAll();
            assertThat(datasets).hasSize(1);
            assertThat(datasets.get(0).getOwner()).isEqualTo("owner_v1");
        });

        DatasetEvent event2 = DatasetEvent.builder()
                .name("idempotent_dataset")
                .owner("owner_v2")
                .description("Version 2")
                .schema(List.of(
                        new DatasetSchema("field1", FieldType.STRING),
                        new DatasetSchema("field2", FieldType.INTEGER)
                ))
                .upstream(List.of("source_b"))
                .build();

        producer.send(new ProducerRecord<>("metadata-events", event2.getName(), event2)).get();

        await().untilAsserted(() -> {
            List<DatasetEntity> datasets = datasetRepository.findAll();
            assertThat(datasets).hasSize(1);

            DatasetEntity entity = datasets.get(0);
            assertThat(entity.getOwner()).isEqualTo("owner_v2");
            assertThat(entity.getDescription()).isEqualTo("Version 2");
            assertThat(entity.getSchema()).contains("INTEGER");

            List<DatasetLineageEntity> lineages = lineageRepository.findByDatasetId(entity.getId());
            assertThat(lineages).hasSize(1);
            assertThat(lineages.get(0).getUpstreamDataset()).isEqualTo("source_b");
        });
    }
}