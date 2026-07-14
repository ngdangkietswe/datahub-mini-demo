package dev.ngdangkietswe.controller;

import dev.ngdangkietswe.common.model.DatasetEvent;
import dev.ngdangkietswe.common.response.ApiResponse;
import dev.ngdangkietswe.service.MetadataProducerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@RestController
@RequestMapping("/api/v1/datasets")
@RequiredArgsConstructor
public class DatasetController {

    private final MetadataProducerService metadataProducerService;

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> publish(@Valid @RequestBody DatasetEvent event) {
        metadataProducerService.publish(event);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(Map.of("message", "Dataset event published successfully", "dataset_name", event.getName())));
    }
}
