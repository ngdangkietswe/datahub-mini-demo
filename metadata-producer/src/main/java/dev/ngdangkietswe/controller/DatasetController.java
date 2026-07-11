package dev.ngdangkietswe.controller;

import dev.ngdangkietswe.model.DatasetEvent;
import dev.ngdangkietswe.service.MetadataProducerService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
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
@RequestMapping("/api/datasets")
@RequiredArgsConstructor
public class DatasetController {

    private final MetadataProducerService metadataProducerService;

    @PostMapping
    public ResponseEntity<?> publish(@RequestBody DatasetEvent event) {
        metadataProducerService.publish(event);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Dataset event published successfully",
                "dataset_name", event.getName()
        ));
    }
}
