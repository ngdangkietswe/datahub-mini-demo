package dev.ngdangkietswe.integration;

import dev.ngdangkietswe.common.model.DatasetEvent;
import dev.ngdangkietswe.common.model.DatasetSchema;
import dev.ngdangkietswe.common.model.FieldType;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProducerIntegrationTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private KafkaTemplate<String, DatasetEvent> kafkaTemplate;

    private static KafkaConsumer<String, DatasetEvent> consumer;

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @BeforeAll
    static void setUpConsumer() {
        consumer = new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-consumer-group",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, org.springframework.kafka.support.serializer.JsonDeserializer.class,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false",
                "spring.json.trusted.packages", "*",
                "spring.json.value.default.type", "dev.ngdangkietswe.common.model.DatasetEvent"
        ));
        consumer.subscribe(Collections.singletonList("metadata-events"));
    }

    @AfterAll
    static void tearDownConsumer() {
        if (consumer != null) {
            consumer.close();
        }
    }

    @Test
    void postDatasets_publishesEventToKafka() {
        DatasetEvent request = DatasetEvent.builder()
                .name("integration_test_dataset")
                .owner("test_owner")
                .description("Integration test dataset")
                .schema(List.of(
                        new DatasetSchema("id", FieldType.INTEGER),
                        new DatasetSchema("name", FieldType.STRING)
                ))
                .upstream(List.of("source1"))
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DatasetEvent> entity = new HttpEntity<>(request, headers);

        var response = restTemplate.postForEntity("/api/v1/datasets", entity, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).containsEntry("status", "success");
        assertThat(response.getBody()).containsEntry("dataset_name", "integration_test_dataset");

        ConsumerRecords<String, DatasetEvent> records = consumer.poll(Duration.ofSeconds(10));
        ConsumerRecord<String, DatasetEvent> record = records.isEmpty() ? null : records.iterator().next();

        assertThat(record).isNotNull();
        assertThat(record.key()).isEqualTo("integration_test_dataset");
        assertThat(record.value().getName()).isEqualTo("integration_test_dataset");
        assertThat(record.value().getOwner()).isEqualTo("test_owner");
        assertThat(record.value().getSchema()).hasSize(2);
        assertThat(record.value().getUpstream()).containsExactly("source1");
    }
}