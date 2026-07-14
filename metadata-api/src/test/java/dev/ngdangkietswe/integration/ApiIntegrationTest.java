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
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:15"))
            .withDatabaseName("metadata_db")
            .withUsername("postgres")
            .withPassword("postgres");

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private DatasetRepository datasetRepository;

    @Autowired
    private DatasetLineageRepository lineageRepository;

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

    private void sendEventAndWait(DatasetEvent event) {
        producer.send(new ProducerRecord<>("metadata-events", event.getName(), event)).join();
        await().untilAsserted(() -> {
            assertThat(datasetRepository.findByName(event.getName())).isPresent();
        });
    }

    @Test
    void getAllDatasets_returnsDatasetsWithSchemaAndLineage() {
        DatasetEvent event = DatasetEvent.builder()
                .name("api_test_dataset")
                .owner("api_owner")
                .description("API test dataset")
                .schema(List.of(
                        new DatasetSchema("order_id", FieldType.STRING),
                        new DatasetSchema("total", FieldType.DECIMAL),
                        new DatasetSchema("is_active", FieldType.BOOLEAN)
                ))
                .upstream(List.of("kafka.orders", "mysql.customers"))
                .build();

        sendEventAndWait(event);

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<?> entity = new HttpEntity<>(headers);

        var response = restTemplate.exchange("/api/v1/datasets", org.springframework.http.HttpMethod.GET, entity, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("status", "success");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> data = (List<Map<String, Object>>) response.getBody().get("data");
        assertThat(data).hasSize(1);

        Map<String, Object> dataset = data.get(0);
        assertThat(dataset.get("name")).isEqualTo("api_test_dataset");
        assertThat(dataset.get("owner")).isEqualTo("api_owner");
        assertThat(dataset.get("description")).isEqualTo("API test dataset");

        Map<String, Object> schema = (Map<String, Object>) dataset.get("schema");
        assertThat(schema).isNotNull();
        @SuppressWarnings("unchecked")
        List<Map<String, String>> fields = (List<Map<String, String>>) schema.get("fields");
        assertThat(fields).hasSize(3);
        assertThat(fields).extracting(f -> f.get("field_name")).containsExactlyInAnyOrder("order_id", "total", "is_active");
        assertThat(fields).extracting(f -> f.get("field_type")).containsExactlyInAnyOrder("STRING", "DECIMAL", "BOOLEAN");

        @SuppressWarnings("unchecked")
        List<String> upstream = (List<String>) dataset.get("upstream");
        assertThat(upstream).containsExactlyInAnyOrder("kafka.orders", "mysql.customers");
    }

    @Test
    void getDatasetByName_returnsDatasetWithSchema() {
        DatasetEvent event = DatasetEvent.builder()
                .name("single_dataset")
                .owner("single_owner")
                .description("Single dataset")
                .schema(List.of(new DatasetSchema("id", FieldType.INTEGER)))
                .upstream(List.of("source1"))
                .build();

        sendEventAndWait(event);

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<?> entity = new HttpEntity<>(headers);

        var response = restTemplate.exchange("/api/v1/datasets/single_dataset", org.springframework.http.HttpMethod.GET, entity, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("status", "success");

        Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
        assertThat(data.get("name")).isEqualTo("single_dataset");
        assertThat(data.get("owner")).isEqualTo("single_owner");

        Map<String, Object> schema = (Map<String, Object>) data.get("schema");
        @SuppressWarnings("unchecked")
        List<Map<String, String>> fields = (List<Map<String, String>>) schema.get("fields");
        assertThat(fields).hasSize(1);
        assertThat(fields.get(0).get("field_name")).isEqualTo("id");
        assertThat(fields.get(0).get("field_type")).isEqualTo("INTEGER");
    }

    @Test
    void getDatasetByName_notFound_returns404WithErrorEnvelope() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<?> entity = new HttpEntity<>(headers);

        var response = restTemplate.exchange("/api/v1/datasets/nonexistent", org.springframework.http.HttpMethod.GET, entity, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("status", "error");

        Map<String, Object> error = (Map<String, Object>) response.getBody().get("error");
        assertThat(error.get("code")).isEqualTo("DATASET_NOT_FOUND");
        assertThat(error.get("message")).contains("Dataset not found: nonexistent");
        assertThat(error.get("timestamp")).isNotNull();
    }
}